"""Season time-series features (phenology) from per-scene parcel statistics.

Days are counted from the season start date. Telangana Kharif windows (season starting 1 June):
early = days 0-60 (Jun-Jul, sowing/transplanting), mid = 61-120 (Aug-Sep, peak), late = 121+ (Oct-Nov, harvest).
"""
from __future__ import annotations

from dataclasses import dataclass, field
from datetime import date, datetime

import numpy as np

FEATURE_NAMES = [
    "n_obs", "ndvi_max", "ndvi_max_day", "ndvi_min", "ndvi_amplitude", "ndvi_mean",
    "ndvi_early", "ndvi_mid", "ndvi_late", "green_days", "greenup_day", "flood_score", "water_max",
    "lswi_mid", "evi_max", "s1_min_vv_db", "s1_vv_rise_db", "s1_obs",
]
S1_FLOOD_WINDOW = (0, 110)   # days after season start in which transplanting floods are looked for
S1_RISE_WINDOW = 75          # days after the minimum in which the canopy rise is measured

EARLY_END, MID_END = 60, 120
GREEN_NDVI = 0.45
GREENUP_NDVI = 0.35
MIN_OBS = 3
MIN_SEASON_DAYS = 75  # before this, no crop can be told apart; report INSUFFICIENT_DATA


@dataclass
class Point:
    day: int
    ndvi: float
    lswi: float | None
    water: float | None
    evi: float | None


@dataclass
class Phenology:
    start: date
    features: dict[str, float]
    n_obs: int
    window_counts: tuple[int, int, int]
    valid_pixels: int
    sufficient: bool
    reason: str | None = None
    points: list[Point] = field(default_factory=list)

    def vector(self) -> list[float]:
        return [self.features[n] for n in FEATURE_NAMES]


def _day(value: str | datetime, start: date) -> int:
    d = value if isinstance(value, datetime) else datetime.fromisoformat(str(value).replace("Z", "+00:00"))
    return (d.date() - start).days


def _mean(values: list[float]) -> float:
    return float(np.mean(values)) if values else float("nan")


def compute(series: list[dict], start: date, end: date, cutoff: date | None = None) -> Phenology:
    """series: FeaturePoint dicts for ONE parcel (any order). Optical (S2_L2A) points need qualityOk + NDVI;
    radar (S1_RTC) points contribute VV backscatter in dB."""
    cutoff = min(cutoff or end, end)
    pts: list[Point] = []
    radar: list[tuple[int, float]] = []
    pixels = 0
    for s in series:
        if s.get("sourceCode") == "S1_RTC":
            if s.get("vvMeanDb") is not None and s.get("qualityOk", True):  # too few pixels -> noise
                day = _day(s["acquiredAt"], start)
                if day <= (cutoff - start).days:
                    radar.append((day, float(s["vvMeanDb"])))
            continue
        if not s.get("qualityOk") or s.get("ndviMedian") is None or s.get("sourceCode", "S2_L2A") != "S2_L2A":
            continue
        day = _day(s["acquiredAt"], start)
        if day > (cutoff - start).days:
            continue
        extra = s.get("extra") or {}
        pts.append(Point(day, float(s["ndviMedian"]), extra.get("lswiMean"), extra.get("waterFraction"),
                         None if s.get("eviMean") is None else float(s["eviMean"])))
        pixels = max(pixels, int(s.get("validPixels") or 0))
    pts.sort(key=lambda p: p.day)

    in_season = [p for p in pts if p.day >= 0]
    early = [p.ndvi for p in in_season if p.day <= EARLY_END]
    mid = [p.ndvi for p in in_season if EARLY_END < p.day <= MID_END]
    late = [p.ndvi for p in in_season if p.day > MID_END]

    feats: dict[str, float] = {n: float("nan") for n in FEATURE_NAMES}
    feats["n_obs"] = float(len(in_season))
    if in_season:
        nd = np.array([p.ndvi for p in in_season])
        i_max = int(np.argmax(nd))
        feats.update(ndvi_max=float(nd.max()), ndvi_max_day=float(in_season[i_max].day), ndvi_min=float(nd.min()),
                     ndvi_amplitude=float(nd.max() - nd.min()), ndvi_mean=float(nd.mean()),
                     ndvi_early=_mean(early), ndvi_mid=_mean(mid), ndvi_late=_mean(late))
        # Daily linear interpolation between observations (no extrapolation past the first/last one).
        days = np.arange(in_season[0].day, in_season[-1].day + 1)
        daily = np.interp(days, [p.day for p in in_season], nd)
        feats["green_days"] = float(np.sum(daily >= GREEN_NDVI))
        up = days[daily >= GREENUP_NDVI]
        feats["greenup_day"] = float(up[0]) if up.size else float((end - start).days)
        # Paddy transplanting: standing water makes LSWI exceed NDVI while the canopy is still sparse.
        flood = [p.lswi - p.ndvi for p in pts if -15 <= p.day <= 90 and p.lswi is not None and p.ndvi < 0.5]
        feats["flood_score"] = max(flood) if flood else float("nan")
        water = [p.water for p in pts if -15 <= p.day <= 90 and p.water is not None]
        feats["water_max"] = max(water) if water else float("nan")
        lswi_mid = [p.lswi for p in in_season if EARLY_END < p.day <= MID_END and p.lswi is not None]
        feats["lswi_mid"] = _mean(lswi_mid)
        evis = [p.evi for p in in_season if p.evi is not None]
        feats["evi_max"] = max(evis) if evis else float("nan")

    radar.sort()
    feats["s1_obs"] = float(len(radar))
    window = [(d, v) for d, v in radar if S1_FLOOD_WINDOW[0] <= d <= S1_FLOOD_WINDOW[1]]
    if window:
        d_min, v_min = min(window, key=lambda x: x[1])
        after = [v for d, v in radar if d_min < d <= d_min + S1_RISE_WINDOW]
        feats["s1_min_vv_db"] = v_min
        feats["s1_vv_rise_db"] = (max(after) - v_min) if after else float("nan")

    season_days = (cutoff - start).days
    reason = None
    if season_days < MIN_SEASON_DAYS:
        reason = f"Only {season_days} days of the season observed (need {MIN_SEASON_DAYS})"
    elif len(in_season) < MIN_OBS:
        reason = f"{len(in_season)} cloud-free observations (need {MIN_OBS})"
    elif not mid and not late:
        reason = "No cloud-free observation after July"
    return Phenology(start, feats, len(in_season), (len(early), len(mid), len(late)), pixels, reason is None, reason, pts)


# Typical days from NDVI peak to harvest when the drop has not been observed yet (planning defaults, Telangana Kharif).
DAYS_PEAK_TO_HARVEST = {"PADDY": 35, "MAIZE": 40, "COTTON": 60, "REDGRAM": 60}
DEFAULT_PEAK_TO_HARVEST = 40
# Earliest plausible harvest, in days after the season start (Kharif starts 1 June). A fall in greenness before this is
# not a harvest (weeding, a pre-sowing weed flush, cloud edge); same numbers as crop_yield_norm.harvest_earliest_day.
EARLIEST_HARVEST_DAY = {"PADDY": 110, "MAIZE": 85, "COTTON": 120}


def harvest_date(ph: Phenology, crop: str | None) -> tuple[date | None, bool]:
    """Expected harvest date and whether it was observed. Observed = NDVI fell below half-way between the
    pre-peak base and the peak after the peak; the harvest is placed between the last green and first bare scene.
    Otherwise peak + crop-typical days. Fallow / unknown crops have no harvest."""
    from datetime import timedelta
    if crop in (None, "FALLOW"):
        return None, False
    pts = [p for p in ph.points if p.day >= 0]
    if len(pts) < 2:
        return None, False
    i_peak = max(range(len(pts)), key=lambda i: pts[i].ndvi)
    peak = pts[i_peak].ndvi
    base = min([p.ndvi for p in pts[:i_peak + 1]] or [peak])
    threshold = peak - 0.5 * max(peak - base, 0.2)
    earliest = EARLIEST_HARVEST_DAY.get(crop, 0)
    for prev, cur in zip(pts[i_peak:], pts[i_peak + 1:]):
        if cur.ndvi < threshold and (prev.day + cur.day) // 2 >= earliest:
            return ph.start + timedelta(days=(prev.day + cur.day) // 2), True
    expected = max(pts[i_peak].day + DAYS_PEAK_TO_HARVEST.get(crop, DEFAULT_PEAK_TO_HARVEST), earliest)
    return ph.start + timedelta(days=expected), False
