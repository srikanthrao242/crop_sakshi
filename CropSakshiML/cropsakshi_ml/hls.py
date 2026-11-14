"""Landsat 8/9 through NASA's Harmonized Landsat Sentinel-2 product (HLS v2.0, collection hls2-l30) on Microsoft
Planetary Computer: anonymous access, hrefs signed at read time (extract._href).

Why: the Kharif monsoon hides the ground in the weeks after sowing. In 2026 Kokkirala had no clear Sentinel-2 image
from 28 Jun to 10 Aug, while Landsat passed on 15 Jul at 8-12 % cloud. HLS is already harmonised to Sentinel-2
(same reflectance scale, BRDF-adjusted, bandpass-adjusted), so its NDVI can sit in the same series.

Landsat pixels are 30 m: a field under ~0.4 ha is covered by only a few, partly shared with neighbours. Each feature
row records sensorResM = 30 so that can be taken into account.
"""
from __future__ import annotations

from datetime import date

from pystac_client import Client

from .stac import Band, Scene, pick_per_day, with_retry

PC_STAC = "https://planetarycomputer.microsoft.com/api/stac/v1"
COLLECTION = "hls2-l30"
SOURCE = "HLS_L30"
# Sentinel-2 names used by the extraction -> HLS L30 band names (OLI: B05 = NIR narrow, B06 = SWIR 1.6 um).
BANDS = {"blue": "B02", "green": "B03", "red": "B04", "nir": "B05", "swir16": "B06", "scl": "Fmask"}
SCALE = 1e-4   # reflectance = DN * 1e-4, no offset; fill -9999 becomes NaN in indices.reflectance


def search(aoi: tuple[float, float, float, float], start: date, end: date, max_cloud_pct: float) -> list[Scene]:
    def run():
        client = Client.open(PC_STAC)
        return list(client.search(collections=[COLLECTION], bbox=list(aoi), datetime=f"{start.isoformat()}/{end.isoformat()}",
                                  query={"eo:cloud_cover": {"lt": max_cloud_pct}}, max_items=500).items())
    scenes = []
    for item in with_retry(run):
        if any(b not in item.assets for b in BANDS.values()):
            continue
        scenes.append(Scene(
            scene_id=item.id, acquired_at=item.datetime, cloud_cover_pct=item.properties.get("eo:cloud_cover"),
            bbox=tuple(item.bbox), footprint=item.geometry,
            bands={k: Band(item.assets[v].href, SCALE, 0.0) for k, v in BANDS.items()},
            tile=item.id.split(".")[2] if item.id.count(".") >= 2 else None, processing_baseline=None,
            source=SOURCE, qa="FMASK"))
    return pick_per_day(scenes, aoi)
