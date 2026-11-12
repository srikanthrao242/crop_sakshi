"""Crop stress alerts: a growing field whose greenness falls abnormally on a recent clear image.

Per the brief: time-series anomaly detection only — compare a field with (a) its own recent baseline and (b) nearby
fields of the same crop on the SAME image. Flag for a field inspection; never guess the cause (dry spell, pest,
waterlogging, early harvest...). An officer decides, on the Crop stress page.

Rules (deliberately simple and explainable — every alert says what it compared):
  * only fields with a crop (not fallow / unknown), in their growing window: from 20 days after green-up until
    30 days before the expected harvest (normal ripening looks like a drop) and never after an observed harvest;
  * only the clear optical images of the last LOOKBACK_DAYS before the cutoff;
  * DROP: NDVI fell >= MIN_DROP below the field's own best value in the previous BASELINE_DAYS;
  * PEERS: when >= MIN_PEERS same-crop fields in the village were seen on that image, the field must also sit
    >= Z_ALERT standard deviations below them (so a village-wide cloud edge or haze does not alert everyone);
    otherwise (too few peers) the drop must be at least MIN_DROP_ALONE.
"""
from __future__ import annotations

from collections import defaultdict
from dataclasses import dataclass
from datetime import date, datetime, timedelta

import numpy as np

LOOKBACK_DAYS = 21
BASELINE_DAYS = 35
MIN_DROP = 0.15
MIN_DROP_ALONE = 0.25
MIN_PEERS = 3
Z_ALERT = -2.0
MIN_PEER_STD = 0.05
GROWTH_START_AFTER_GREENUP = 20
QUIET_BEFORE_HARVEST = 30


@dataclass
class FieldContext:
    parcel_id: str
    village_id: str
    crop: str | None
    greenup: date | None
    harvest: date | None
    harvest_observed: bool


def _when(s: dict) -> date:
    return datetime.fromisoformat(str(s["acquiredAt"]).replace("Z", "+00:00")).date()


def optical(series: list[dict]) -> list[tuple[date, float, str]]:
    """(date, NDVI, observationId) for clear Sentinel-2 points, oldest first."""
    pts = [(_when(s), float(s["ndviMedian"]), s["observationId"]) for s in series
           if s.get("sourceCode", "S2_L2A") == "S2_L2A" and s.get("qualityOk") and s.get("ndviMedian") is not None]
    return sorted(pts)


def growing(ctx: FieldContext, day: date) -> bool:
    if ctx.crop in (None, "FALLOW") or ctx.greenup is None:
        return False
    if day < ctx.greenup + timedelta(days=GROWTH_START_AFTER_GREENUP):
        return False
    if ctx.harvest is not None:
        if ctx.harvest_observed and day >= ctx.harvest:
            return False
        if not ctx.harvest_observed and day >= ctx.harvest - timedelta(days=QUIET_BEFORE_HARVEST):
            return False
    return True


def detect(fields: list[FieldContext], series_by_parcel: dict[str, list[dict]], season_id: str, cutoff: date) -> list[dict]:
    """Alert records for ml/stress/write (one per field at most: its most severe recent image)."""
    pts = {f.parcel_id: optical(series_by_parcel.get(f.parcel_id, [])) for f in fields}
    ctx = {f.parcel_id: f for f in fields}
    # NDVI of every growing field per (village, crop, image date) — the peer group for that image.
    peers: dict[tuple[str, str, date], dict[str, float]] = defaultdict(dict)
    for f in fields:
        for d, v, _ in pts[f.parcel_id]:
            if growing(f, d):
                peers[(f.village_id, f.crop, d)][f.parcel_id] = v

    alerts: dict[str, dict] = {}
    since = cutoff - timedelta(days=LOOKBACK_DAYS)
    for f in fields:
        for d, v, obs in pts[f.parcel_id]:
            if not (since < d <= cutoff) or not growing(f, d):
                continue
            before = [x for dd, x, _ in pts[f.parcel_id] if d - timedelta(days=BASELINE_DAYS) <= dd < d]
            if not before:
                continue
            baseline = max(before)
            drop = baseline - v
            if drop < MIN_DROP:
                continue
            others = [x for pid, x in peers[(f.village_id, f.crop, d)].items() if pid != f.parcel_id]
            if len(others) >= MIN_PEERS:
                mean, std = float(np.mean(others)), max(float(np.std(others)), MIN_PEER_STD)
                z = (v - mean) / std
                if z > Z_ALERT:
                    continue
                basis = f"{len(others)} {f.crop.lower()} fields in the village on {d}: mean NDVI {mean:.2f}; own best {baseline:.2f} in the previous {BASELINE_DAYS} days"
                expected = mean
            else:
                if drop < MIN_DROP_ALONE:
                    continue
                z = None
                basis = f"own best NDVI {baseline:.2f} in the previous {BASELINE_DAYS} days (fewer than {MIN_PEERS} same-crop fields to compare)"
                expected = baseline
            rec = {"parcelId": f.parcel_id, "seasonId": season_id, "observationId": obs, "metric": "NDVI_DROP",
                   "observedValue": round(v, 4), "expectedValue": round(expected, 4),
                   "zScore": None if z is None else round(z, 3), "comparisonBasis": basis[:300], "_drop": drop}
            if f.parcel_id not in alerts or drop > alerts[f.parcel_id]["_drop"]:
                alerts[f.parcel_id] = rec
    return [{k: v for k, v in a.items() if k != "_drop"} for a in alerts.values()]


# ---------------------------------------------------------------- area-wide drops
# The field rule above deliberately ignores a drop shared by the whole village (haze, a cloud edge...). But when most
# same-crop fields fall together on a clear image and stay comparable to each other, that is itself worth knowing
# (a dry spell, heavy rain, a pest wave...). One AREA alert per village + crop + image; the officer decides the cause.
AREA_MIN_FIELDS = 3       # growing same-crop fields seen on the image
AREA_MIN_SHARE = 0.6      # share of them that dropped >= MIN_DROP below their own recent best
AREA_MIN_MEDIAN_DROP = 0.15


def detect_area(fields: list[FieldContext], series_by_parcel: dict[str, list[dict]], season_id: str, cutoff: date) -> list[dict]:
    """Area alerts for ml/stress/area/write: the most severe image per village + crop, over the season so far
    (a repeat of the same village, crop and image date is ignored by the backend)."""
    pts = {f.parcel_id: optical(series_by_parcel.get(f.parcel_id, [])) for f in fields}
    groups: dict[tuple[str, str, date], list[tuple[float, float]]] = defaultdict(list)  # -> [(baseline, now)]
    for f in fields:
        for d, v, _ in pts[f.parcel_id]:
            if d > cutoff or not growing(f, d):
                continue
            before = [x for dd, x, _ in pts[f.parcel_id] if d - timedelta(days=BASELINE_DAYS) <= dd < d]
            if before:
                groups[(f.village_id, f.crop, d)].append((max(before), v))

    best: dict[tuple[str, str], dict] = {}
    for (village, crop, d), vals in groups.items():
        if len(vals) < AREA_MIN_FIELDS:
            continue
        drops = [b - v for b, v in vals]
        dropped = sum(1 for x in drops if x >= MIN_DROP)
        median_drop = float(np.median(drops))
        if dropped / len(vals) < AREA_MIN_SHARE or median_drop < AREA_MIN_MEDIAN_DROP:
            continue
        before_m, now_m = float(np.median([b for b, _ in vals])), float(np.median([v for _, v in vals]))
        rec = {"villageId": village, "seasonId": season_id, "cropCode": crop, "observedOn": d.isoformat(),
               "fieldsSeen": len(vals), "fieldsDropped": dropped,
               "medianBefore": round(before_m, 4), "medianNow": round(now_m, 4),
               "comparisonBasis": (f"{dropped} of {len(vals)} growing {crop.lower()} fields fell >= {MIN_DROP:.2f} NDVI below their own best "
                                   f"in the previous {BASELINE_DAYS} days; median {before_m:.2f} -> {now_m:.2f}")[:300],
               "_drop": median_drop}
        if (village, crop) not in best or median_drop > best[(village, crop)]["_drop"]:
            best[(village, crop)] = rec
    return [{k: v for k, v in a.items() if k != "_drop"} for a in best.values()]
