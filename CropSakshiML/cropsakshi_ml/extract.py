"""Per-parcel statistics for one optical scene (Sentinel-2 L2A, or HLS Landsat 8/9 harmonised to Sentinel-2).

Only the window covering the requested parcels is read from the cloud-optimised GeoTIFFs. Parcel boundaries are
shrunk by one pixel (10 m) before sampling so mixed edge pixels (bunds, roads, neighbours) do not leak in.
"""
from __future__ import annotations

from dataclasses import dataclass

import numpy as np
import rasterio
from pyproj import Transformer
from rasterio.enums import Resampling
from rasterio.features import geometry_mask
from rasterio.windows import Window, from_bounds
import shapely
from shapely.geometry import shape, mapping

from . import indices
from .stac import Band, Scene

EDGE_BUFFER_M = -10.0      # one 10 m pixel inwards
MIN_VALID_PIXELS = 4       # fewer than this and the statistic is noise
MAX_CLOUD_FRACTION = 0.30  # more of the parcel than this unusable -> quality_ok = False

GDAL_ENV = dict(AWS_NO_SIGN_REQUEST="YES", GDAL_DISABLE_READDIR_ON_OPEN="EMPTY_DIR",
                CPL_VSIL_CURL_ALLOWED_EXTENSIONS=".tif,.TIF,.tiff", GDAL_HTTP_MAX_RETRY="3", GDAL_HTTP_RETRY_DELAY="2")


@dataclass
class ParcelGeom:
    parcel_id: str
    geojson: dict


@dataclass
class SceneStack:
    """All bands resampled onto the 10 m grid of the window."""
    transform: rasterio.Affine
    crs: rasterio.crs.CRS
    blue: np.ndarray
    green: np.ndarray
    red: np.ndarray
    nir: np.ndarray
    swir16: np.ndarray
    scl: np.ndarray


def _r4(v: float | None) -> float | None:
    return None if v is None or not np.isfinite(v) else round(float(v), 4)


TARGET_RES_M = 10.0


def _href(href: str) -> str:
    """Planetary Computer blobs (HLS) need a short-lived SAS token, added just before reading (tokens expire ~1 h)."""
    if ".blob.core.windows.net/" in href:
        import planetary_computer
        return planetary_computer.sign(href)
    return href


def read_stack(scene: Scene, aoi: tuple[float, float, float, float]) -> SceneStack | None:
    """Read the AOI window of all bands onto a 10 m grid (30 m Landsat pixels are repeated 3x3, so parcel masks work
    the same way; the values still describe 30 m pixels - see sensorResM in the feature row). Returns None if the
    scene does not intersect the AOI."""
    with rasterio.Env(**GDAL_ENV):
        with rasterio.open(_href(scene.bands["nir"].href)) as ref:
            to_crs = Transformer.from_crs("EPSG:4326", ref.crs, always_xy=True)
            xs, ys = to_crs.transform([aoi[0], aoi[2], aoi[0], aoi[2]], [aoi[1], aoi[1], aoi[3], aoi[3]])
            win = from_bounds(min(xs) - 20, min(ys) - 20, max(xs) + 20, max(ys) + 20, ref.transform)
            win = win.round_offsets().round_lengths().intersection(Window(0, 0, ref.width, ref.height))
            if win.width < 1 or win.height < 1:
                return None
            bounds = ref.window_bounds(win)
            factor = max(1, int(round(abs(ref.res[0]) / TARGET_RES_M)))
            transform = ref.window_transform(win) * rasterio.Affine.scale(1 / factor)
            crs = ref.crs
            shape10 = (int(win.height) * factor, int(win.width) * factor)

        def load(band: Band, resampling: Resampling, fill: int = 0) -> np.ndarray:
            with rasterio.open(_href(band.href)) as ds:
                w = from_bounds(*bounds, ds.transform)
                return ds.read(1, window=w, out_shape=shape10, resampling=resampling, boundless=True, fill_value=fill)

        dn = {b: load(scene.bands[b], Resampling.nearest) for b in ("blue", "green", "red", "nir", "swir16")}
        dn["scl"] = load(scene.bands["scl"], Resampling.nearest, indices.FMASK_FILL if scene.qa == "FMASK" else 0)
    if scene.qa == "FMASK":
        dn["scl"] = indices.fmask_to_scl(dn["scl"])

    refl = {b: indices.reflectance(dn[b], scene.bands[b].scale, scene.bands[b].offset)
            for b in ("blue", "green", "red", "nir", "swir16")}
    return SceneStack(transform, crs, refl["blue"], refl["green"], refl["red"], refl["nir"], refl["swir16"], dn["scl"])


def parcel_masks(parcels: list[ParcelGeom], stack_crs, transform, shape_hw: tuple[int, int]):
    """(interior_mask, used_full_parcel) per parcel.

    The outline is shrunk one pixel inwards so neighbouring fields don't leak in. When that leaves fewer than
    MIN_VALID_PIXELS pixels - an empty interior OR a sliver of 1-3 pixels - the full outline is used instead, because
    a sliver can never be counted as a clear observation. (Before, only an *empty* interior fell back, so a slightly
    larger field kept a 1-3 pixel sliver and never got a single clear date.)"""
    tr = Transformer.from_crs("EPSG:4326", stack_crs, always_xy=True)
    to_crs = lambda xy: np.column_stack(tr.transform(xy[:, 0], xy[:, 1]))
    out = []
    for p in parcels:
        geom = shapely.transform(shape(p.geojson), to_crs)
        inner = geom.buffer(EDGE_BUFFER_M)
        mask = (geometry_mask([mapping(inner)], out_shape=shape_hw, transform=transform, invert=True)
                if not inner.is_empty else np.zeros(shape_hw, bool))
        full = False
        if mask.sum() < MIN_VALID_PIXELS:
            whole = geometry_mask([mapping(geom)], out_shape=shape_hw, transform=transform, invert=True)
            if whole.sum() > mask.sum():
                mask, full = whole, True
        out.append((mask, full))
    return out


def parcel_stats(stack: SceneStack, mask: np.ndarray) -> dict:
    """Statistics for one parcel mask. Pure function of arrays (unit-tested)."""
    nd = indices.ndvi(stack.red, stack.nir)
    interior = int(mask.sum())
    ok = mask & indices.valid_mask(stack.scl, stack.red, stack.nir, stack.green, stack.swir16, stack.blue)
    valid = int(ok.sum())
    cloud_fraction = 1.0 - valid / interior if interior else 1.0
    base = {"validPixels": valid, "interiorPixels": interior, "cloudFraction": round(cloud_fraction, 4)}
    if valid == 0:
        return base | {"qualityOk": False, "ndviMean": None, "ndviMedian": None, "ndviP10": None, "ndviP90": None,
                       "ndviStd": None, "ndwiMean": None, "eviMean": None, "extra": None}
    v = nd[ok]
    lw = indices.lswi(stack.nir, stack.swir16)[ok]
    nw = indices.ndwi(stack.green, stack.nir)[ok]
    ev = indices.evi(stack.blue, stack.red, stack.nir)[ok]
    water = float(np.mean(stack.scl[ok] == indices.SCL_WATER))
    return base | {
        "qualityOk": valid >= MIN_VALID_PIXELS and cloud_fraction <= MAX_CLOUD_FRACTION,
        "ndviMean": _r4(np.nanmean(v)),
        "ndviMedian": _r4(np.nanmedian(v)),
        "ndviP10": _r4(np.nanpercentile(v, 10)),
        "ndviP90": _r4(np.nanpercentile(v, 90)),
        "ndviStd": _r4(np.nanstd(v)),
        "ndwiMean": _r4(np.nanmean(nw)),
        "eviMean": _r4(np.nanmean(ev)),
        "extra": {"lswiMean": _r4(np.nanmean(lw)), "waterFraction": round(water, 4)},
    }


def extract_scene(scene: Scene, parcels: list[ParcelGeom], aoi: tuple[float, float, float, float]) -> list[dict]:
    """Feature rows (without observationId) for every parcel the scene covers."""
    stack = read_stack(scene, aoi)
    if stack is None:
        return []
    rows = []
    for p, (mask, full) in zip(parcels, parcel_masks(parcels, stack.crs, stack.transform, stack.scl.shape)):
        if not mask.any():
            continue
        s = parcel_stats(stack, mask)
        if s["validPixels"] == 0 and s["interiorPixels"] and np.all(stack.scl[mask] == 0):
            continue  # outside the scene's data footprint, not cloud
        if full and s["extra"] is not None:
            s["extra"]["edgeBufferSkipped"] = True
        if scene.source != "S2_L2A" and s["extra"] is not None:
            s["extra"]["sensorResM"] = 30
        rows.append({"parcelId": p.parcel_id, **s})
    return rows
