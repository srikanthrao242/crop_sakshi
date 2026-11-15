"""Wall-to-wall crop area estimate for one mandal.

The mandal is tiled into square cells aligned with the Sentinel-2 10 m pixel grid (default 100 m = 10 x 10 pixels
= 1 ha). For every clear scene each cell gets the median NDVI / mean LSWI of its valid pixels; the per-cell season
series goes through the same phenology + classifier as parcels; cell areas are summed per crop and per harvest week.

Cells are an analysis unit only. They are never stored as land parcels.
"""
from __future__ import annotations

import logging
import warnings
from collections import Counter, defaultdict
from concurrent.futures import ThreadPoolExecutor, as_completed
from dataclasses import dataclass
from datetime import date, datetime, timedelta, timezone

import numpy as np
import shapely
from pyproj import Transformer
from rasterio.features import geometry_mask
from shapely.geometry import mapping

from .. import indices, pipeline, s1, stac
from ..extract import read_stack
from ..phenology import compute, harvest_date

log = logging.getLogger("cropsakshi_ml.grid")
MIN_VALID_FRACTION = 0.6  # of a cell's in-mandal pixels
MIN_CROPLAND_FRACTION = 0.5
# A model trained only on crops (no FALLOW class) would give every cropland cell a crop. A cell that never got green
# during the season was not cropped: the same "never green" line the phenology rules use for fallow.
FALLOW_NDVI_MAX = 0.38
WORLDCOVER_URL = "https://esa-worldcover.s3.eu-central-1.amazonaws.com/v200/2021/map/ESA_WorldCover_10m_2021_v200_{tile}_Map.tif"
WORLDCOVER_CROPLAND = 40  # ESA WorldCover 2021 class "Cropland"


def cropland_mask(transform, crs, shape_hw) -> np.ndarray:
    """ESA WorldCover 2021 cropland (class 40) resampled onto the Sentinel-2 window grid. Trees, built-up, water and
    grassland are excluded, so forest is not counted as a long-season crop such as cotton."""
    import rasterio
    from rasterio.enums import Resampling
    from rasterio.warp import reproject, transform_bounds
    from ..extract import GDAL_ENV
    h, w = shape_hw
    left, bottom, right, top = transform_bounds(crs, "EPSG:4326", *rasterio.transform.array_bounds(h, w, transform))
    out = np.zeros(shape_hw, dtype=np.uint8)
    tiles = {(int(np.floor(lat / 3) * 3), int(np.floor(lon / 3) * 3)) for lat in (bottom, top) for lon in (left, right)}
    with rasterio.Env(**GDAL_ENV):
        for lat, lon in tiles:
            tile = f"{'N' if lat >= 0 else 'S'}{abs(lat):02d}{'E' if lon >= 0 else 'W'}{abs(lon):03d}"
            part = np.zeros(shape_hw, dtype=np.uint8)
            with rasterio.open(WORLDCOVER_URL.format(tile=tile)) as src:
                win = rasterio.windows.from_bounds(left - 0.01, bottom - 0.01, right + 0.01, top + 0.01, src.transform)
                win = win.round_offsets().round_lengths().intersection(rasterio.windows.Window(0, 0, src.width, src.height))
                data = src.read(1, window=win)
                reproject(data, part, src_transform=src.window_transform(win), src_crs=src.crs,
                          dst_transform=transform, dst_crs=crs, resampling=Resampling.nearest)
            out = np.where(out == 0, part, out)
    return out == WORLDCOVER_CROPLAND


@dataclass
class GridResult:
    crop_ha: dict[str, float]
    weekly_ha: dict[tuple[str, date], float]
    cells_total: int
    cells_insufficient: int
    cells_not_cropland: int
    radar_scenes: int
    cell_size_m: int
    scenes_used: int
    tile: str | None


def _dominant_tile(scenes: list[stac.Scene], aoi) -> list[stac.Scene]:
    """Cells must line up across dates, so use scenes from the one MGRS tile that covers the area most often."""
    counts = Counter(s.tile for s in scenes if stac.covers(s.bbox, aoi))
    if not counts:
        counts = Counter(s.tile for s in scenes)
    tile = counts.most_common(1)[0][0]
    return [s for s in scenes if s.tile == tile]


def _block(a: np.ndarray, k: int) -> np.ndarray:
    """(H, W) -> (H/k, W/k, k*k) blocks."""
    h, w = a.shape[0] // k * k, a.shape[1] // k * k
    return a[:h, :w].reshape(h // k, k, w // k, k).swapaxes(1, 2).reshape(h // k, w // k, k * k)


def estimate(settings, mandal_geom: shapely.Geometry, start: date, end: date, model, cell_m: int = 100,
             use_cropland_mask: bool = True, use_radar: bool = True) -> GridResult:
    k = cell_m // 10
    aoi = tuple(round(v, 6) for v in mandal_geom.bounds)
    scenes = stac.search_scenes(settings.stac_url, settings.stac_collection, aoi, start - timedelta(days=30), end,
                                settings.max_scene_cloud_pct)
    scenes = _dominant_tile(scenes, aoi)
    log.info("%d scenes on tile %s", len(scenes), scenes[0].tile if scenes else None)
    pipeline.PROGRESS.update(kind="area", phase="optical", scenesTotal=len(scenes), scenesRead=0, scenesFailed=0,
                             radarRead=0, radarFailed=0, cellsTotal=0, cellsDone=0, startedTs=__import__("time").time())

    per_scene: dict[datetime, tuple] = {}
    ref = {}

    def work(scene: stac.Scene):
        st = read_stack(scene, aoi)
        if st is None:
            return scene, None
        nd = indices.ndvi(st.red, st.nir)
        lw = indices.lswi(st.nir, st.swir16)
        ok = indices.valid_mask(st.scl, st.red, st.nir, st.swir16)
        return scene, (st.transform, st.crs, st.scl.shape, nd, lw, ok, st.scl == indices.SCL_WATER)

    with ThreadPoolExecutor(max_workers=settings.workers) as pool:
        for fut in as_completed([pool.submit(work, s) for s in scenes]):
            try:
                scene, data = fut.result()
            except Exception as e:
                log.warning("scene failed: %s", e)
                pipeline._bump(scenesFailed=1)
                continue
            pipeline._bump(scenesRead=1)
            pipeline._check_stop("reading the mandal's images")
            if data is None:
                continue
            transform, crs, shp, nd, lw, ok, water = data
            if not ref:
                to = Transformer.from_crs("EPSG:4326", crs, always_xy=True)
                g = shapely.transform(mandal_geom, lambda xy: np.column_stack(to.transform(xy[:, 0], xy[:, 1])))
                inside = geometry_mask([mapping(g)], out_shape=shp, transform=transform, invert=True)
                cropland = cropland_mask(transform, crs, shp) if use_cropland_mask else np.ones(shp, bool)
                ref.update(transform=transform, crs=crs, shape=shp, inside=_block(inside, k), cropland=_block(cropland & inside, k))
            if transform != ref["transform"] or shp != ref["shape"]:
                log.warning("scene %s on a different grid, skipped", scene.scene_id)
                continue
            inside_b = ref["inside"]
            ok_b = _block(ok, k) & inside_b
            n_ok = ok_b.sum(axis=2)
            n_in = inside_b.sum(axis=2)
            with np.errstate(invalid="ignore", divide="ignore"), warnings.catch_warnings():
                warnings.simplefilter("ignore", RuntimeWarning)  # fully cloudy cells give all-NaN slices
                nd_b = np.where(ok_b, _block(nd, k), np.nan)
                med = np.nanmedian(nd_b, axis=2)
                lsw = np.nanmean(np.where(ok_b, _block(lw, k), np.nan), axis=2)
                wat = np.where(n_ok > 0, (_block(water, k) & ok_b).sum(axis=2) / np.maximum(n_ok, 1), np.nan)
                good = (n_in > 0) & (n_ok >= MIN_VALID_FRACTION * n_in)
            per_scene[scene.acquired_at] = (med.astype(np.float32), lsw.astype(np.float32), wat.astype(np.float32), good)
            log.info("scene %s: %d clear cells", scene.day, int(good.sum()))

    if not ref:
        raise RuntimeError("No usable scenes for this mandal")

    # Sentinel-1 VV on the same grid for the flooding window (sowing/transplanting, cloud-proof).
    radar: dict[datetime, np.ndarray] = {}
    if use_radar:
        rscenes = s1.search(aoi, start, start + timedelta(days=130))
        log.info("%d radar scenes (relative orbit %s)", len(rscenes), rscenes[0].relative_orbit if rscenes else None)

        def rwork(rs: s1.RadarScene):
            vv = s1.read_on_grid(rs.vv_href, ref["transform"], crs_ref, ref["shape"])
            vb = np.where(ref["inside"], _block(vv, k), np.nan)
            with np.errstate(invalid="ignore", divide="ignore"), warnings.catch_warnings():
                warnings.simplefilter("ignore", RuntimeWarning)
                return rs, s1.to_db(np.nanmean(vb, axis=2)).astype(np.float32)

        crs_ref = ref["crs"]
        pipeline.PROGRESS.update(phase="radar", radarTotal=len(rscenes))
        with ThreadPoolExecutor(max_workers=settings.workers) as pool:
            for fut in as_completed([pool.submit(rwork, r) for r in rscenes]):
                try:
                    rs, db = fut.result()
                    radar[rs.acquired_at] = db
                    pipeline._bump(radarRead=1)
                except Exception as e:
                    log.warning("radar scene failed: %s", e)
                    pipeline._bump(radarFailed=1)
                pipeline._check_stop("reading the mandal's radar")
    # A cell belongs to the mandal when at least half of its pixels are inside the boundary; it is analysed only
    # when at least half of its pixels are cropland.
    in_mandal = ref["inside"].sum(axis=2) >= (k * k) / 2
    is_crop = ref["cropland"].sum(axis=2) >= MIN_CROPLAND_FRACTION * k * k
    cells = np.argwhere(in_mandal & is_crop)
    not_cropland = int((in_mandal & ~is_crop).sum())
    dates = sorted(per_scene)
    cell_ha = (cell_m / 100.0) ** 2
    crop_ha: dict[str, float] = defaultdict(float)
    weekly: dict[tuple[str, date], float] = defaultdict(float)
    insufficient = 0
    no_fallow = "FALLOW" not in model.meta.classes
    pipeline.PROGRESS.update(phase="classify", cellsTotal=len(cells), cellsDone=0)
    for i, (r, c) in enumerate(cells):
        if i % 2000 == 0:
            pipeline.PROGRESS["cellsDone"] = i
            pipeline._check_stop("classifying cells")
        series = []
        for d in dates:
            med, lsw, wat, good = per_scene[d]
            if not good[r, c]:
                continue
            series.append({"acquiredAt": d.isoformat(), "qualityOk": True, "ndviMedian": float(med[r, c]), "validPixels": k * k,
                           "extra": {"lswiMean": None if np.isnan(lsw[r, c]) else float(lsw[r, c]),
                                     "waterFraction": None if np.isnan(wat[r, c]) else float(wat[r, c])}})
        for d, db in radar.items():
            if np.isfinite(db[r, c]):
                series.append({"acquiredAt": d.isoformat(), "sourceCode": "S1_RTC", "vvMeanDb": float(db[r, c])})
        ph = compute(series, start, end)
        if not ph.sufficient:
            insufficient += 1
            continue
        if no_fallow and ph.features["ndvi_max"] < FALLOW_NDVI_MAX:
            crop_ha["FALLOW"] += cell_ha
            continue
        probs = model.predict_proba(ph)
        crop = max(probs, key=probs.get)
        crop_ha[crop] += cell_ha
        h, _ = harvest_date(ph, crop)
        if h:
            weekly[(crop, h - timedelta(days=h.weekday()))] += cell_ha
    return GridResult(dict(crop_ha), dict(weekly), len(cells), insufficient, not_cropland, len(radar), cell_m, len(dates),
                      scenes[0].tile if scenes else None)
