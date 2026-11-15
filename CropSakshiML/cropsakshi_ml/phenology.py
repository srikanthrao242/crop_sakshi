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
    # Days after sowing (DAS), when the sowing date is known (booking or record); NaN otherwise. Crops differ most in
    # how fast they green up after sowing (maize closes its canopy weeks before cotton); on a calendar axis that is
    # blurred by early and late sowing, and by pre-sowing weeds that are ploughed in. Only the trained model uses these.
    "das_greenup", "ndvi_das30", "ndvi_das45", "ndvi_das60", "ndvi_rise_das15_60",
]
DAS_POINTS = (30, 45, 60)
S1_FLOOD_WINDOW = (0, 110)   # days after season start in which transplanting floods are looked for
S1_RISE_WINDOW = 75          # days after the minimum in which the canopy rise is measured

EARLY_END, MID_END = 60, 120
OPTICAL_SOURCES = ("S2_L2A", "HLS_L30")   # HLS Landsat is harmonised to Sentinel-2, so both feed one NDVI series
GREEN_NDVI = 0.45
GREENUP_NDVI = 0.35
MIN_OBS = 3
MIN_SEASON_DAYS = 75  # full-season model: before this, the season shape is not known; early-season models answer instead
# Days of imagery before the season start that are stored and read: the previous season on the same field (mirrored in
# MlRepository.HistoryDays - keep in sync).
HISTORY_DAYS = 180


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
    # Still green (NDVI >= GREEN_NDVI) on the last clear image before the cutoff: the green season has not been seen to
    # end, so green_days is only a lower bound. Before any clear image after day MID_END this says nothing about whether
    # the crop is short (maize) or long (cotton) season.
    green_at_end: bool = False
    # Day of the first clear image that is no longer green after the last green one (None = still green, or never green).
    green_end_day: int | None = None

    def vector(self) -> list[float]:
        return [self.features[n] for n in FEATURE_NAMES]


def _day(value: str | datetime, start: date) -> int:
    d = value if isinstance(value, datetime) else datetime.fromisoformat(str(value).replace("Z", "+00:00"))
    return (d.date() - start).days


def _mean(values: list[float]) -> float:
    return float(np.mean(values)) if values else float("nan")


def clear_optical(series: list[dict]) -> list[dict]:
    """Clear optical points, at most one per day: Sentinel-2 (10 m) wins over HLS Landsat (30 m) on the same day, so
    two sensors' readings of one day never look like a change in the crop."""
    pts = [s for s in series if s.get("sourceCode", "S2_L2A") in OPTICAL_SOURCES and s.get("qualityOk")
           and s.get("ndviMedian") is not None]
    s2_days = {str(s["acquiredAt"])[:10] for s in pts if s.get("sourceCode", "S2_L2A") == "S2_L2A"}
    return [s for s in pts if s.get("sourceCode", "S2_L2A") == "S2_L2A" or str(s["acquiredAt"])[:10] not in s2_days]


def _sowing_features(pts: list[Point], sowing_day: int, last_day: int) -> dict[str, float]:
    """NDVI at fixed days after sowing (interpolated between clear images on both sides, never extrapolated), the rise
    from DAS 15 to 60 per 10 days, and the green-up day after sowing. Images before sowing are ignored."""
    out = {"das_greenup": float("nan"), "ndvi_rise_das15_60": float("nan")} | {f"ndvi_das{d}": float("nan") for d in DAS_POINTS}
    after = [p for p in pts if p.day >= sowing_day and p.day <= last_day]
    if len(after) < 2:
        return out
    days = np.array([p.day - sowing_day for p in after], dtype=float)
    nd = np.array([p.ndvi for p in after])

    def at(das: float) -> float:
        return float(np.interp(das, days, nd)) if days[0] <= das <= days[-1] else float("nan")

    for d in DAS_POINTS:
        out[f"ndvi_das{d}"] = at(d)
    a, b = at(15), at(60)
    if a == a and b == b:
        out["ndvi_rise_das15_60"] = (b - a) / 4.5
    i_min = int(np.argmin(np.where(days <= 30, nd, np.inf)))   # bare soil after sowing, then the crop greens up
    up = [dd for dd, v in zip(days[i_min:], nd[i_min:]) if v >= GREENUP_NDVI]
    if up:
        out["das_greenup"] = float(up[0])
    return out


def compute(series: list[dict], start: date, end: date, cutoff: date | None = None, sowing: date | None = None) -> Phenology:
    """series: FeaturePoint dicts for ONE parcel (any order). Optical (S2_L2A, HLS_L30) points need qualityOk + NDVI;
    radar (S1_RTC) points contribute VV backscatter in dB."""
    cutoff = min(cutoff or end, end)
    pts: list[Point] = []
    radar: list[tuple[int, float]] = []
    pixels = 0
    for s in series:
        if s.get("sourceCode") == "S1_RTC" and s.get("vvMeanDb") is not None and s.get("qualityOk", True):  # few pixels -> noise
            day = _day(s["acquiredAt"], start)
            if day <= (cutoff - start).days:
                radar.append((day, float(s["vvMeanDb"])))
    for s in clear_optical(series):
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
    green_at_end = False
    green_end_day = None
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
        green_at_end = bool(daily[-1] >= GREEN_NDVI)
        last_green = max((i for i, p in enumerate(in_season) if p.ndvi >= GREEN_NDVI), default=None)
        if last_green is not None and last_green + 1 < len(in_season):
            green_end_day = in_season[last_green + 1].day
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

    if sowing is not None:
        feats.update(_sowing_features(pts, (sowing - start).days, (cutoff - start).days))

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
    return Phenology(start, feats, len(in_season), (len(early), len(mid), len(late)), pixels, reason is None, reason, pts,
                     green_at_end, green_end_day)


# Typical days from NDVI peak to harvest when the drop has not been observed yet (planning defaults, Telangana Kharif).
DAYS_PEAK_TO_HARVEST = {"PADDY": 35, "MAIZE": 40, "COTTON": 60, "REDGRAM": 60,
                        "GROUNDNUT": 35, "BENGALGRAM": 30, "SOYBEAN": 30}   # Rabi crops: same planning-default basis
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
