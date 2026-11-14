"""SIMULATED training data, to demonstrate the training flow (train -> village-grouped validation -> model report)
before real field-verified labels exist.

Nothing here is real. Each simulated field gets a crop, a sowing date and a season of satellite readings generated
from textbook Telangana Kharif crop calendars (how fast each crop greens up after sowing, how long it stays green,
paddy's standing water at transplanting), plus monsoon cloud gaps, sensor noise, pre-sowing weeds and a few wrong
labels. The model trained on it is therefore:

* named cropsakshi-rf-SIMULATED and always experimental (no officer-verified field, so the release gate cannot pass);
* saved in <model_dir>/simulated/, a folder the prediction run never looks in, so it can never label a real field;
* reported with accuracy on SIMULATED fields only. That number shows the method works on curves like these; it says
  nothing about accuracy on real fields and must not be quoted as such. Use the backtest (--model-dir) to see how it
  behaves on real imagery.
"""
from __future__ import annotations

import math
import random
from dataclasses import dataclass
from datetime import date, datetime, timedelta, timezone
from pathlib import Path

from . import train

MODEL_NAME = "cropsakshi-rf-SIMULATED"
SOURCE = "SIMULATED"


@dataclass(frozen=True)
class CropShape:
    """Double-logistic NDVI curve on the days-after-sowing axis, with per-field spread (+-)."""
    sow_window: tuple[int, int]     # sowing (paddy: transplanting) day after season start, uniform
    green_up: tuple[float, float]   # DAS at half green-up, spread
    rate_up: float
    senesce: tuple[float, float]    # DAS at half senescence, spread
    rate_down: float
    peak: tuple[float, float]
    share: float                    # share of simulated fields


# Telangana Kharif, season starting 1 June. Rough agronomy, not tuned to any real village.
SHAPES: dict[str, CropShape] = {
    "PADDY":   CropShape((35, 75), (28, 5), 7, (105, 8), 6, (0.82, 0.04), 0.30),
    "COTTON":  CropShape((10, 45), (45, 8), 10, (160, 12), 10, (0.72, 0.06), 0.30),
    "MAIZE":   CropShape((10, 45), (25, 5), 6, (88, 8), 6, (0.78, 0.05), 0.20),
    "REDGRAM": CropShape((15, 45), (50, 10), 12, (165, 15), 10, (0.62, 0.06), 0.10),
    "FALLOW":  CropShape((0, 0), (0, 0), 1, (0, 0), 1, (0.0, 0.0), 0.10),
}


def _ndvi(crop: str, das: float, f: dict, rng: random.Random) -> float:
    base = f["base"]
    if crop == "FALLOW" or das < 0:
        weeds = f["weed_peak"] * math.exp(-((das + f["sow"] - f["weed_day"]) / 25) ** 2) if f["weedy"] else 0.0
        v = base + weeds
    else:
        up = 1 / (1 + math.exp(-(das - f["gu"]) / f["ru"]))
        down = 1 / (1 + math.exp(-(das - f["se"]) / f["rd"]))
        v = base + (f["peak"] - base) * max(up - down, 0.0)
    return min(max(v + rng.gauss(0, 0.025), -0.1), 0.95)


def _field(crop: str, rng: random.Random) -> dict:
    s = SHAPES[crop]
    return {"crop": crop, "sow": rng.randint(*s.sow_window) if crop != "FALLOW" else rng.randint(20, 50),
            "gu": rng.gauss(*s.green_up), "ru": s.rate_up, "se": rng.gauss(*s.senesce), "rd": s.rate_down,
            "peak": rng.gauss(*s.peak), "base": rng.uniform(0.14, 0.24),
            "weedy": rng.random() < 0.35, "weed_day": rng.randint(15, 45), "weed_peak": rng.uniform(0.10, 0.25)}


def _clear_prob(day: int) -> float:
    """Chance an optical pass is cloud-free: monsoon July-August is mostly cloudy."""
    if day < 25:
        return 0.45
    if day < 95:
        return 0.12
    if day < 120:
        return 0.40
    return 0.70


def _ts(start: date, day: int) -> str:
    return datetime.combine(start + timedelta(days=day), datetime.min.time(), timezone.utc).isoformat()


def series(f: dict, pid: str, start: date, end: date, rng: random.Random) -> list[dict]:
    crop, days = f["crop"], (end - start).days
    out: list[dict] = []
    # Optical: Sentinel-2 every 5 days, Landsat (HLS) every 8; each pass clear or not depending on the monsoon.
    for src, step, offset, noise in (("S2_L2A", 5, rng.randint(0, 4), 0.0), ("HLS_L30", 8, rng.randint(0, 7), 0.02)):
        for day in range(-20 + offset, days + 1, step):
            if rng.random() > _clear_prob(day):
                continue
            das = day - f["sow"]
            ndvi = _ndvi(crop, das, f, rng) + rng.gauss(0, noise)
            flooded = crop == "PADDY" and -3 <= das <= 25
            water = rng.uniform(0.3, 0.6) if flooded else 0.0
            lswi = ndvi + rng.uniform(0.08, 0.2) if flooded else ndvi - rng.uniform(0.2, 0.35)
            out.append({"parcelId": pid, "acquiredAt": _ts(start, day), "sourceCode": src, "qualityOk": True,
                        "validPixels": 60, "ndviMedian": round(ndvi, 4), "eviMean": round(ndvi * 0.8, 4),
                        "extra": {"lswiMean": round(lswi, 4), "waterFraction": round(water, 3)}})
    # Radar (Sentinel-1) every 12 days, clouds do not matter: flooded paddy is dark, a canopy brightens it.
    for day in range(rng.randint(0, 11), days + 1, 12):
        das = day - f["sow"]
        if crop == "PADDY" and -3 <= das <= 20:
            vv = rng.gauss(-19, 1.0)
        else:
            green = max(_ndvi(crop, das, f, rng) - f["base"], 0)
            vv = -14 + 8 * green + rng.gauss(0, 0.8)
        out.append({"parcelId": pid, "acquiredAt": _ts(start, day), "sourceCode": "S1_RTC", "qualityOk": True,
                    "vvMeanDb": round(vv, 2)})
    return out


def generate(n_fields: int = 600, n_villages: int = 6, start: date = date(2026, 6, 1), end: date = date(2026, 11, 30),
             season_id: str = "SIMULATED-SEASON", seed: int = 2026, label_noise: float = 0.03,
             sowing_known: float = 0.8):
    """Returns (labels, series_by_season, seasons, sowing) in the shapes train.build_training_set takes."""
    rng = random.Random(seed)
    crops, weights = zip(*[(c, s.share) for c, s in SHAPES.items()])
    labels, by_parcel, sowing = [], {}, {}
    for i in range(n_fields):
        pid = f"SIM-P{i:04d}"
        crop = rng.choices(crops, weights)[0]
        f = _field(crop, rng)
        by_parcel[pid] = series(f, pid, start, end, rng)
        label = crop if rng.random() >= label_noise else rng.choice([c for c in crops if c != crop])
        labels.append({"parcelId": pid, "seasonId": season_id, "cropCode": label,
                       "villageId": f"SIM-V{i % n_villages + 1}", "source": SOURCE})
        if crop != "FALLOW" and rng.random() < sowing_known:
            sowing[(pid, season_id)] = start + timedelta(days=f["sow"])
    return labels, {season_id: by_parcel}, {season_id: (start, end)}, sowing


def run(model_dir: Path, n_fields: int = 600, n_villages: int = 6, seed: int = 2026,
        start: date = date(2026, 6, 1), end: date = date(2026, 11, 30)) -> dict:
    labels, series_by_season, seasons, sowing = generate(n_fields, n_villages, start, end, seed=seed)
    ts = train.build_training_set(labels, series_by_season, seasons, sowing)
    est, meta, metrics = train.train(ts, name=MODEL_NAME)
    metrics["dataBasis"] = (f"SIMULATED: {n_fields} generated fields in {n_villages} generated villages (seed {seed}). "
                            "Accuracy is on simulated fields only; it is not a measure of accuracy on real fields.")
    path = train.save(est, meta, metrics, model_dir / "simulated")
    return {"path": str(path), "meta": meta, "metrics": metrics, "dropped": ts.dropped, "rows": len(ts.y)}
