"""Sentinel-2 L2A scene discovery through a public STAC API (default: Element 84 Earth Search, no credentials)."""
from __future__ import annotations

from dataclasses import dataclass
from datetime import date, datetime

from pystac_client import Client

BANDS = ("blue", "green", "red", "nir", "swir16", "scl")


@dataclass(frozen=True)
class Band:
    href: str
    scale: float
    offset: float


@dataclass(frozen=True)
class Scene:
    scene_id: str
    acquired_at: datetime
    cloud_cover_pct: float | None
    bbox: tuple[float, float, float, float]
    footprint: dict | None
    bands: dict[str, Band]
    tile: str | None
    processing_baseline: str | None
    source: str = "S2_L2A"   # CS_SATELLITE_SOURCE code
    qa: str = "SCL"          # "SCL" (Sentinel-2 scene classes) or "FMASK" (HLS bit flags, translated to SCL classes)

    @property
    def day(self) -> date:
        return self.acquired_at.date()


def _band(asset, offset_already_applied: bool) -> Band:
    """Scale/offset from the asset's raster:bands. Earth Search re-harmonises processing baseline >= 04.00 data
    (earthsearch:boa_offset_applied = true) but still lists the -0.1 offset; applying it twice drives dark red
    reflectance negative and saturates NDVI at 1.0, so it is dropped in that case."""
    rb = (asset.extra_fields.get("raster:bands") or [{}])[0]
    offset = 0.0 if offset_already_applied else float(rb.get("offset", 0.0))
    return Band(asset.href, float(rb.get("scale", 1e-4)), offset)


def _offset_not_needed(props: dict) -> bool:
    """The -0.1 BOA offset exists only in processing baseline >= 04.00 data, and Earth Search may already have
    removed it (earthsearch:boa_offset_applied). Older scenes (e.g. 2018) never had it."""
    if props.get("earthsearch:boa_offset_applied"):
        return True
    try:
        return float(props.get("s2:processing_baseline") or "0") < 4.0
    except ValueError:
        return False


def covers(outer: tuple[float, ...], inner: tuple[float, ...]) -> bool:
    return outer[0] <= inner[0] and outer[1] <= inner[1] and outer[2] >= inner[2] and outer[3] >= inner[3]


def pick_per_day(scenes: list[Scene], aoi: tuple[float, float, float, float]) -> list[Scene]:
    """Neighbouring MGRS tiles overlap, so one overpass can appear several times. Keep one scene per day:
    prefer a tile that fully covers the area, then the lowest cloud cover."""
    by_day: dict[date, Scene] = {}
    for s in scenes:
        best = by_day.get(s.day)
        key = (not covers(s.bbox, aoi), s.cloud_cover_pct if s.cloud_cover_pct is not None else 100.0, s.scene_id)
        if best is None or key < (not covers(best.bbox, aoi),
                                  best.cloud_cover_pct if best.cloud_cover_pct is not None else 100.0, best.scene_id):
            by_day[s.day] = s
    return [by_day[d] for d in sorted(by_day)]


def with_retry(fn, attempts: int = 4, base_delay: float = 5.0):
    """Public catalogues drop connections now and then; retry with a growing pause before giving up."""
    import time
    for i in range(attempts):
        try:
            return fn()
        except Exception:
            if i == attempts - 1:
                raise
            time.sleep(base_delay * (2 ** i))


def search_scenes(stac_url: str, collection: str, aoi: tuple[float, float, float, float], start: date, end: date,
                  max_cloud_pct: float) -> list[Scene]:
    def run():
        client = Client.open(stac_url)
        search = client.search(collections=[collection], bbox=list(aoi), datetime=f"{start.isoformat()}/{end.isoformat()}",
                               query={"eo:cloud_cover": {"lt": max_cloud_pct}}, max_items=500)
        return list(search.items())
    scenes: list[Scene] = []
    for item in with_retry(run):
        if any(b not in item.assets for b in BANDS):
            continue
        scenes.append(Scene(
            scene_id=item.id,
            acquired_at=item.datetime,
            cloud_cover_pct=item.properties.get("eo:cloud_cover"),
            bbox=tuple(item.bbox),
            footprint=item.geometry,
            bands={b: _band(item.assets[b], _offset_not_needed(item.properties)) for b in BANDS},
            tile=item.properties.get("grid:code") or item.properties.get("s2:mgrs_tile"),
            processing_baseline=item.properties.get("s2:processing_baseline"),
        ))
    return pick_per_day(scenes, aoi)
