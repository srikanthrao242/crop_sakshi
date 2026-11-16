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
        self.season_type = bundle.get("seasonType", "KHARIF")   # models saved before 15 Nov 2026 were all Kharif

    def predict_proba(self, ph: Phenology) -> dict[str, float]:
        p = self.estimator.predict_proba(np.array([ph.vector()], dtype=float))[0]
        return {str(c): float(v) for c, v in zip(self.estimator.classes_, p)}

    def explain(self, ph: Phenology) -> str:
        return f"{self.meta.algorithm}; {ph.n_obs} clear scenes"


class NoModel:
    """A season type with no trained model and no rules (the rules model knows Kharif crops only). Every field is
    INSUFFICIENT_DATA, which asks for a field visit: the verified crops from those visits are what train the model."""

    def __init__(self, season_type: str):
        self.season_type = season_type
        self.meta = ModelMeta("cropsakshi-no-model", season_type.lower(),
                              f"No model yet for {season_type}: needs officer-verified fields (15 per crop, 3 villages)",
                              (), experimental=True)

    def reason(self) -> str:
        return (f"No crop model for {self.season_type.title()} yet: officer verifications in this season train one "
                f"(15 verified fields per crop from 3 villages)")


def decide(model, ph: Phenology, *, parcel_id: str, season_id: str, cutoff, is_illustrative: bool) -> dict:
    """Build the prediction/write record. Never forces a crop when the evidence is not there."""
    base = {
        "parcelId": parcel_id, "seasonId": season_id, "modelName": model.meta.name, "modelVersion": model.meta.version,
        "evidenceCutoff": cutoff.isoformat(), "observationCount": ph.n_obs,
        "validPixelCount": ph.valid_pixels or None, "isIllustrative": is_illustrative,
    }
    if isinstance(model, NoModel):
        return base | {"cropCode": None, "confidence": None, "probabilities": None,
                       "statusCode": "INSUFFICIENT_DATA", "statusReason": model.reason()}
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


def decide_early(em, cutoff_day: int, proba: dict[str, float], ph: Phenology, *, parcel_id: str, season_id: str,
                 cutoff, is_illustrative: bool) -> dict:
    """Early-season result (before the full-season model can answer). Sure (top >= PREDICT_MIN_CONFIDENCE) ->
    EARLY_ESTIMATE with the crop; otherwise TOO_EARLY without one. Neither enters the register or opens a task
    (CropRepository.writePredictions); the farmer is asked to confirm an early estimate like any other."""
    base = {
        "parcelId": parcel_id, "seasonId": season_id, "modelName": em.name, "modelVersion": em.version,
        "evidenceCutoff": cutoff.isoformat(), "observationCount": ph.n_obs,
        "validPixelCount": ph.valid_pixels or None, "isIllustrative": is_illustrative,
    }
    ranked = sorted(proba.items(), key=lambda kv: kv[1], reverse=True)
    (top, p1) = ranked[0]
    m = em.day_metrics(cutoff_day)
    measured = ""
    if m.get("sureAccuracy") is not None:
        where = "mandals" if em.metrics.get("byDayNewMandal") else "villages"
        measured = (f"; day-{cutoff_day} model: right on {round(100 * m['sureAccuracy'])}% of the fields it was sure about "
                    f"in {where} it never saw ({round(100 * m['sureShare'])}% of fields were sure)")
        if m.get("oddOneOut"):
            measured += (f"; {round(100 * m['oddOneOut']['accuracy'])}% right on fields growing a different crop "
                         f"from the rest of their village")
    if p1 >= PREDICT_MIN_CONFIDENCE:
        return base | {"cropCode": top, "confidence": round(p1, 4), "probabilities": {k: round(v, 4) for k, v in ranked},
                       "statusCode": "EARLY_ESTIMATE",
                       "statusReason": (f"Early estimate on day {cutoff_day} of the season: {top} {p1:.2f}" + measured)[:500],
                       "expectedHarvestDate": None}
    second = f", {ranked[1][0]} {ranked[1][1]:.2f}" if len(ranked) > 1 else ""
    return base | {"cropCode": None, "confidence": None, "probabilities": {k: round(v, 4) for k, v in ranked},
                   "statusCode": "TOO_EARLY",
                   "statusReason": (f"Too early to tell on day {cutoff_day}: best guesses {top} {p1:.2f}{second}" + measured)[:500]}


def load_model(model_dir: Path, name: str | None = None, season_type: str = "KHARIF"):
    """Which full-season model a prediction run uses for a season of `season_type`, best first:

    1. the newest trained model for that season type that passed its release check (experimental=False) - may emit
       PREDICTED;
    2. else the newest trained model for that season type (still experimental - results stay PROVISIONAL);
    3. else, for Kharif, the rules model (always experimental); for other season types NoModel (fields are
       INSUFFICIENT_DATA and go to officers, whose verifications train the first model).

    Picking simply "the newest file" let a weaker retrain silently replace a released model. Files trained with a
    different feature set are skipped, not fatal.
    """
    trained: list[TrainedModel] = []
    if model_dir.is_dir():
        for path in sorted(model_dir.glob(f"{name or '*'}*.joblib"), key=lambda p: p.stat().st_mtime, reverse=True):
            if path.name.startswith("cropsakshi-early-"):
                continue  # early-season sets are loaded by early.load
            try:
                m = TrainedModel(path)
            except Exception as e:  # noqa: BLE001 - an unreadable or outdated file must not stop the run
                log.warning("skipping model %s: %s", path.name, e)
                continue
            if m.season_type != season_type:
                continue
            if not m.meta.experimental:
                return m
            trained.append(m)
    if trained:
        return trained[0]
    return RulesModel() if season_type == "KHARIF" else NoModel(season_type)
