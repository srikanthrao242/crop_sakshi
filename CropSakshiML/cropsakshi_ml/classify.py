"""Crop classifiers and the rules that turn class probabilities into a prediction record.

Two kinds of model:
* RulesModel - knowledge-based phenology rules for Telangana Kharif (paddy / cotton / maize / fallow / other).
  It is NOT validated against field data, so it is always registered as experimental and only ever emits
  PROVISIONAL results. Its job is to give farmers and officers a starting point to confirm or correct.
* TrainedModel - a scikit-learn model trained by `train.py` on officer/supervisor-verified crops. It may emit
  PREDICTED only if its grouped cross-validation metrics passed the thresholds at training time.
"""
from __future__ import annotations

import logging
import math
from dataclasses import dataclass
from pathlib import Path

import numpy as np

from .phenology import EARLIEST_HARVEST_DAY, FEATURE_NAMES, Phenology, harvest_date

log = logging.getLogger(__name__)

PREDICT_MIN_CONFIDENCE = 0.60
PREDICT_MIN_MARGIN = 0.15


@dataclass(frozen=True)
class ModelMeta:
    name: str
    version: str
    algorithm: str
    classes: tuple[str, ...]
    experimental: bool


def _s(x: float, centre: float, width: float) -> float:
    """Logistic membership: ~0 well below centre, ~1 well above. NaN input = no evidence (0.5)."""
    if x is None or (isinstance(x, float) and math.isnan(x)):
        return 0.5
    return 1.0 / (1.0 + math.exp(-(x - centre) / width))


class RulesModel:
    meta = ModelMeta("cropsakshi-phenology-rules", "0.3.0",
                     "Knowledge-based phenology rules (S2 NDVI/LSWI time series + S1 VV flooding signal)",
                     ("PADDY", "COTTON", "MAIZE", "FALLOW", "OTHER"), experimental=True)

    def predict_proba(self, ph: Phenology) -> dict[str, float]:
        f = ph.features
        fallow = _s(-f["ndvi_max"], -0.38, 0.04)          # never got green
        veg = 1.0 - fallow
        # Flooding at transplanting = paddy. Evidence may be optical (LSWI > NDVI, SCL water) or radar
        # (VV below ~-18 dB, then a >= 5 dB rise as the canopy grows - permanent water does not rise).
        # Thresholds are from published paddy-mapping practice and are not tuned on the evaluation data.
        optical = [_s(v, c, w) for v, c, w in ((f["flood_score"], 0.0, 0.04), (f["water_max"], 0.15, 0.04)) if not math.isnan(v)]
        radar = None
        if not math.isnan(f["s1_min_vv_db"]) and not math.isnan(f["s1_vv_rise_db"]):
            radar = _s(-f["s1_min_vv_db"], 18.0, 1.0) * _s(f["s1_vv_rise_db"], 5.0, 1.0)
        evidence = optical + ([radar] if radar is not None else [])
        flooded = max(evidence) if evidence else 0.5  # no flooding evidence either way
        paddy = veg * flooded * _s(f["ndvi_max"], 0.55, 0.05)
        upland = veg * (1.0 - flooded)
        long_season = _s(f["green_days"], 100, 12)
        green_late = _s(f["ndvi_late"], 0.45, 0.05)
        season_end_unseen = ph.green_at_end or (ph.green_end_day is not None and ph.green_end_day < EARLIEST_HARVEST_DAY["MAIZE"])
        if season_end_unseen and ph.window_counts[2] == 0:
            # Nothing seen after day 120 yet, and the field is either still green or lost its greenness too early to be
            # a maize harvest (weeding, a pre-sowing weed flush being ploughed in - same rule as harvest_date). Cotton and
            # maize look alike until then (maize is harvested by Sep-Oct, cotton stays green), so they get the same score
            # and the result says "too close" instead of guessing. Before this, a short green season *so far* was read as
            # a short-season crop and every cotton field was called maize until October (backtest, FLOWS 12.2).
            cotton = maize = upland * 0.5 * _s(f["ndvi_max"], 0.50, 0.05)
        else:
            # Cotton stays green into Oct-Nov (picking runs to Jan); maize is harvested by Sep-Oct.
            cotton = upland * green_late * (0.5 + 0.5 * long_season)
            maize = upland * (1.0 - green_late) * _s(f["ndvi_max"], 0.55, 0.05) * (0.5 + 0.5 * (1.0 - long_season))
        other = upland * 0.25 + veg * 0.05
        raw = {"PADDY": paddy, "COTTON": cotton, "MAIZE": maize, "FALLOW": fallow, "OTHER": other}
        total = sum(raw.values()) or 1.0
        return {k: v / total for k, v in raw.items()}

    @staticmethod
    def explain(ph: Phenology) -> str:
        f = ph.features
        bits = [f"peak NDVI {f['ndvi_max']:.2f} on day {int(f['ndvi_max_day'])}" if not math.isnan(f["ndvi_max"]) else "no peak"]
        if not math.isnan(f["green_days"]):
            bits.append(f"{int(f['green_days'])} green days")
        if not math.isnan(f["flood_score"]) and f["flood_score"] > 0:
            bits.append("early flooding signal")
        if not math.isnan(f["s1_min_vv_db"]):
            bits.append(f"radar VV min {f['s1_min_vv_db']:.1f} dB")
        return "Experimental phenology rules: " + ", ".join(bits) + f"; {ph.n_obs} clear scenes"


class TrainedModel:
    def __init__(self, path: Path):
        import joblib  # shipped with scikit-learn
        bundle = joblib.load(path)
        if bundle.get("feature_names") != FEATURE_NAMES:
            raise ValueError(f"{path} was trained with different features; retrain it")
        self.estimator = bundle["estimator"]
        self.meta = ModelMeta(bundle["name"], bundle["version"], bundle["algorithm"], tuple(bundle["classes"]),
                              bool(bundle["experimental"]))

    def predict_proba(self, ph: Phenology) -> dict[str, float]:
        p = self.estimator.predict_proba(np.array([ph.vector()], dtype=float))[0]
        return {str(c): float(v) for c, v in zip(self.estimator.classes_, p)}

    def explain(self, ph: Phenology) -> str:
        return f"{self.meta.algorithm}; {ph.n_obs} clear scenes"


def decide(model, ph: Phenology, *, parcel_id: str, season_id: str, cutoff, is_illustrative: bool) -> dict:
    """Build the prediction/write record. Never forces a crop when the evidence is not there."""
    base = {
        "parcelId": parcel_id, "seasonId": season_id, "modelName": model.meta.name, "modelVersion": model.meta.version,
        "evidenceCutoff": cutoff.isoformat(), "observationCount": ph.n_obs,
        "validPixelCount": ph.valid_pixels or None, "isIllustrative": is_illustrative,
    }
    if not ph.sufficient:
        return base | {"cropCode": None, "confidence": None, "probabilities": None,
                       "statusCode": "INSUFFICIENT_DATA", "statusReason": ph.reason}
    probs = model.predict_proba(ph)
    ranked = sorted(probs.items(), key=lambda kv: kv[1], reverse=True)
    (top, p1), p2 = ranked[0], (ranked[1][1] if len(ranked) > 1 else 0.0)
    if model.meta.experimental:
        # An unvalidated model never PREDICTS, but a weak guess from it must not look like a confident one either:
        # below the confidence bar it NEEDS_REVIEW, which opens a low-confidence inspection (CropRepository.writePredictions).
        status = "PROVISIONAL" if p1 >= PREDICT_MIN_CONFIDENCE else "NEEDS_REVIEW"
    elif p1 >= PREDICT_MIN_CONFIDENCE and p1 - p2 >= PREDICT_MIN_MARGIN:
        status = "PREDICTED"
    else:
        status = "NEEDS_REVIEW"
    reason = model.explain(ph)
    if p1 - p2 < PREDICT_MIN_MARGIN and len(ranked) > 1:
        # Said for provisional results too: the booking check accepts either crop (CropRepository.bookingMismatchTask).
        reason += f"; top two classes too close ({ranked[0][0]} {p1:.2f} vs {ranked[1][0]} {p2:.2f})"
    harvest, observed = harvest_date(ph, top)
    if harvest:
        reason += f"; harvest {'observed' if observed else 'expected'} ~{harvest.isoformat()}"
    return base | {"cropCode": top, "confidence": round(p1, 4),
                   "probabilities": {k: round(v, 4) for k, v in ranked}, "statusCode": status, "statusReason": reason[:500],
                   "expectedHarvestDate": harvest.isoformat() if harvest else None}


def load_model(model_dir: Path, name: str | None = None):
    """Which model a prediction run uses, best first:

    1. the newest trained model that passed its release check (experimental=False) - may emit PREDICTED;
    2. else the newest trained model (still experimental - learned from local labels, results stay PROVISIONAL);
    3. else the rules model (always experimental).

    Picking simply "the newest file" let a weaker retrain silently replace a released model. Files trained with a
    different feature set are skipped, not fatal.
    """
    trained: list[TrainedModel] = []
    if model_dir.is_dir():
        for path in sorted(model_dir.glob(f"{name or '*'}*.joblib"), key=lambda p: p.stat().st_mtime, reverse=True):
            try:
                m = TrainedModel(path)
            except Exception as e:  # noqa: BLE001 - an unreadable or outdated file must not stop the run
                log.warning("skipping model %s: %s", path.name, e)
                continue
            if not m.meta.experimental:
                return m
            trained.append(m)
    return trained[0] if trained else RulesModel()
