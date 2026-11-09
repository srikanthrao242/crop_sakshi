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
