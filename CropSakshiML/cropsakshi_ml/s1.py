"""Sentinel-1 radar (C-band SAR) - sees through monsoon cloud.

Source: Microsoft Planetary Computer `sentinel-1-rtc` (radiometrically terrain-corrected gamma0, 10 m, linear power).
Anonymous access: hrefs are signed with a short-lived SAS token by `planetary_computer.sign` at read time.

Why it matters here: transplanted paddy fields are flooded for weeks in Jun-Aug, when optical images are cloudy.
Open water reflects radar away from the sensor, so VV backscatter drops very low (about -18 dB and below) and then
rises sharply as the canopy grows. Permanent water stays low; dry upland crops never get that low.
"""
from __future__ import annotations

from collections import Counter
from dataclasses import dataclass
from datetime import date, datetime

import numpy as np

PC_STAC = "https://planetarycomputer.microsoft.com/api/stac/v1"
COLLECTION = "sentinel-1-rtc"


@dataclass(frozen=True)
class RadarScene:
    scene_id: str
    acquired_at: datetime
    vv_href: str
    vh_href: str
    relative_orbit: int | None
    footprint: dict | None


def search(aoi: tuple[float, float, float, float], start: date, end: date) -> list[RadarScene]:
    """One relative orbit only (the most frequent one) so the viewing geometry is the same on every date."""
    import planetary_computer
    from pystac_client import Client
    from .stac import with_retry
    items = with_retry(lambda: list(Client.open(PC_STAC).search(
        collections=[COLLECTION], bbox=list(aoi), datetime=f"{start.isoformat()}/{end.isoformat()}", max_items=300).items()))
    items = [i for i in items if "vv" in i.assets and "vh" in i.assets]
    if not items:
        return []
    orbit = Counter(i.properties.get("sat:relative_orbit") for i in items).most_common(1)[0][0]
    by_day: dict[date, RadarScene] = {}
    for i in items:
        if i.properties.get("sat:relative_orbit") != orbit:
            continue
        by_day.setdefault(i.datetime.date(), RadarScene(i.id, i.datetime, i.assets["vv"].href, i.assets["vh"].href, orbit, i.geometry))
    return [by_day[d] for d in sorted(by_day)]


def read_on_grid(href: str, transform, crs, shape_hw: tuple[int, int]) -> np.ndarray:
    """Linear backscatter resampled (average) onto a target grid; no-data -> NaN.
    hrefs are stored unsigned and signed here, just before reading: SAS tokens expire (~1 h) during long runs."""
    import planetary_computer
    import rasterio
    from rasterio.enums import Resampling
    from rasterio.warp import reproject, transform_bounds
    from .extract import GDAL_ENV
    h, w = shape_hw
    out = np.full(shape_hw, np.nan, dtype=np.float32)
    with rasterio.Env(**GDAL_ENV):
        with rasterio.open(planetary_computer.sign(href)) as src:
            b = transform_bounds(crs, src.crs, *rasterio.transform.array_bounds(h, w, transform))
            win = rasterio.windows.from_bounds(b[0] - 50, b[1] - 50, b[2] + 50, b[3] + 50, src.transform)
            win = win.round_offsets().round_lengths().intersection(rasterio.windows.Window(0, 0, src.width, src.height))
            data = src.read(1, window=win).astype(np.float32)
            data[data <= 0] = np.nan
            reproject(data, out, src_transform=src.window_transform(win), src_crs=src.crs, src_nodata=np.nan,
                      dst_transform=transform, dst_crs=crs, dst_nodata=np.nan, resampling=Resampling.average)
    return out


def to_db(linear: np.ndarray | float) -> np.ndarray | float:
    with np.errstate(divide="ignore", invalid="ignore"):
        return 10.0 * np.log10(linear)


# ---------------------------------------------------------------- per-parcel extraction (field-level ingest)

def site_grid(aoi: tuple[float, float, float, float], res_m: float = 10.0):
    """A 10 m UTM grid covering a lon/lat box: (transform, crs, (h, w)). Radar is resampled onto it so each parcel is
    measured on the same pixel grid as Sentinel-2 would use."""
    from pyproj import Transformer
    from rasterio.transform import from_origin
    lon = (aoi[0] + aoi[2]) / 2
    lat = (aoi[1] + aoi[3]) / 2
    crs = f"EPSG:{(32600 if lat >= 0 else 32700) + int((lon + 180) // 6) + 1}"
    tr = Transformer.from_crs("EPSG:4326", crs, always_xy=True)
    xs, ys = tr.transform([aoi[0], aoi[2], aoi[0], aoi[2]], [aoi[1], aoi[1], aoi[3], aoi[3]])
    x0, x1 = min(xs) - 2 * res_m, max(xs) + 2 * res_m
    y0, y1 = min(ys) - 2 * res_m, max(ys) + 2 * res_m
    w, h = int(np.ceil((x1 - x0) / res_m)), int(np.ceil((y1 - y0) / res_m))
    return from_origin(x0, y1, res_m, res_m), crs, (h, w)


def parcel_backscatter(vv: np.ndarray, vh: np.ndarray, masks) -> list[dict | None]:
    """Per parcel: mean VV / VH over its pixels, averaged in linear power then converted to dB (averaging dB values
    would bias dark pixels). None when the parcel has no usable pixel in this scene."""
    from .extract import MIN_VALID_PIXELS
    out: list[dict | None] = []
    for mask, full in masks:
        v, h = vv[mask], vh[mask]
        ok = np.isfinite(v) & np.isfinite(h)
        n = int(ok.sum())
        if n == 0:
            out.append(None)
            continue
        out.append({
            "validPixels": n, "interiorPixels": int(mask.sum()), "cloudFraction": 0,  # radar is not blocked by cloud
            "vvMeanDb": round(float(to_db(np.mean(v[ok]))), 3), "vhMeanDb": round(float(to_db(np.mean(h[ok]))), 3),
            "qualityOk": n >= MIN_VALID_PIXELS,
            "extra": {"edgeBufferSkipped": True} if full else None,
        })
    return out


def extract_scene(rs: RadarScene, parcels, aoi: tuple[float, float, float, float]) -> list[dict]:
    """Feature rows (without observationId) for every parcel this radar scene covers."""
    from .extract import parcel_masks
    transform, crs, shape_hw = site_grid(aoi)
    vv = read_on_grid(rs.vv_href, transform, crs, shape_hw)
    vh = read_on_grid(rs.vh_href, transform, crs, shape_hw)
    masks = parcel_masks(parcels, crs, transform, shape_hw)
    return [{"parcelId": p.parcel_id, **s} for p, s in zip(parcels, parcel_backscatter(vv, vh, masks)) if s is not None]
