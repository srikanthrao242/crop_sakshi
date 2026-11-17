"""Early-season crop models: a crop estimate every two weeks from the season start, before the full-season model
(phenology.MIN_SEASON_DAYS) can answer.

Why separate models per point in the season: a model trained on whole seasons and shown half a season sees numbers it
never saw in training. Each early model is trained ONLY on what would have been visible on that day of the season
(images up to the cutoff, plus the field's previous season), so its measured accuracy is the accuracy a real run on
that day would have. One model set per season type (KHARIF, RABI, ...): crops and calendars differ.

Features (satellite only; no sowing date, because the sowing date comes from the farmer's booking, and a farmer who
booked has already told us the crop):
* history - the field's previous season (HISTORY_DAYS before the start, e.g. last Rabi for Kharif): monthly greenness,
  moisture and radar. Irrigated Rabi paddy fields tend to grow paddy again in Kharif; this is what lets the day-0 model
  say anything before sowing.
* in-season - 15-day bins from 30 days before the start up to the cutoff: radar VV, VH, VH-VV (sees through monsoon
  cloud), optical NDVI and LSWI; plus the phenology summary computed on images up to the cutoff.

Validation: GroupKFold by village (the fields in a test fold come from villages the model never saw), same random
forest as train.py; and, stricter, GroupKFold by mandal (a mandal the model never saw), published next to it. Both
are also reported on "odd one out" fields (odd_one_out): labelled fields cluster by place, so a model can look good by
recognising the place; these fields show whether it recognises the crop. Published per cutoff: accuracy, macro-F1, per-crop recall, and the share of fields the model is
sure about (top probability >= classify.PREDICT_MIN_CONFIDENCE) with the accuracy on those. The thresholds are the
same as the rest of the system and are not tuned on these results.

How a result is used (classify.decide_early): sure -> EARLY_ESTIMATE (shown to farmers and officers to confirm,
never entered in the register, never opens a task); not sure -> TOO_EARLY (no crop shown, no task). From
MIN_SEASON_DAYS on, the full-season model takes over as before.
"""
from __future__ import annotations

import logging
import math
from collections import Counter
from dataclasses import dataclass
from datetime import date, datetime, timedelta, timezone
from pathlib import Path

import numpy as np

from .phenology import FEATURE_NAMES, HISTORY_DAYS, clear_optical, compute

log = logging.getLogger(__name__)

STEP_DAYS = 14                 # a new early model every two weeks of the season
FIRST_CUTOFF = 0               # day 0 = season start: history only
BIN_DAYS = 15                  # in-season bins
BIN_FROM = -30                 # in-season bins start 30 days before the season (land preparation, nursery)
HIST_BIN_DAYS = 30             # history bins (previous season), from -HISTORY_DAYS to BIN_FROM
MISSING = -999.0               # what "no clear image in this bin" looks like to the forest
FEATURE_VERSION = "early-v1"
SURE = 0.60                    # = classify.PREDICT_MIN_CONFIDENCE (imported lazily there to avoid a cycle)


def _day(value, start: date) -> int:
    d = value if isinstance(value, datetime) else datetime.fromisoformat(str(value).replace("Z", "+00:00"))
    return (d.date() - start).days


def _m(xs: list[float]) -> float:
    xs = [x for x in xs if x is not None and not (isinstance(x, float) and math.isnan(x))]
    return float(np.mean(xs)) if xs else float("nan")


def feature_names(cutoff_day: int) -> list[str]:
    names = []
    for a in range(-HISTORY_DAYS, BIN_FROM, HIST_BIN_DAYS):
        names += [f"h{a}_ndvi", f"h{a}_ndvi_max", f"h{a}_lswi", f"h{a}_vv", f"h{a}_vh"]
    for a in range(BIN_FROM, cutoff_day + 1, BIN_DAYS):
        names += [f"b{a}_vv", f"b{a}_vh", f"b{a}_vhvv", f"b{a}_ndvi", f"b{a}_lswi"]
    return names + [f"ph_{n}" for n in FEATURE_NAMES]


def features(series: list[dict], start: date, end: date, cutoff_day: int) -> list[float]:
    """Feature vector for one field as it would have looked on day `cutoff_day` of the season."""
    rad = [(_day(x["acquiredAt"], start), x.get("vvMeanDb"), x.get("vhMeanDb")) for x in series
           if x.get("sourceCode") == "S1_RTC" and x.get("vvMeanDb") is not None and x.get("qualityOk", True)]
    opt = [(_day(x["acquiredAt"], start), float(x["ndviMedian"]), (x.get("extra") or {}).get("lswiMean"))
           for x in clear_optical(series)]
    rad = [r for r in rad if r[0] <= cutoff_day]
    opt = [o for o in opt if o[0] <= cutoff_day]
    out: list[float] = []
    for a in range(-HISTORY_DAYS, BIN_FROM, HIST_BIN_DAYS):
        b = min(a + HIST_BIN_DAYS, BIN_FROM)
        o = [x for x in opt if a <= x[0] < b]
        r = [x for x in rad if a <= x[0] < b]
        out += [_m([x[1] for x in o]), max([x[1] for x in o]) if o else float("nan"), _m([x[2] for x in o]),
                _m([x[1] for x in r]), _m([x[2] for x in r])]
    for a in range(BIN_FROM, cutoff_day + 1, BIN_DAYS):
        b = a + BIN_DAYS
        o = [x for x in opt if a <= x[0] < b]
        r = [x for x in rad if a <= x[0] < b]
        vv, vh = _m([x[1] for x in r]), _m([x[2] for x in r])
        out += [vv, vh, vh - vv, _m([x[1] for x in o]), _m([x[2] for x in o])]
    ph = compute(series, start, end, start + timedelta(days=cutoff_day))
    return out + ph.vector()


def cutoffs(season_days: int) -> list[int]:
    return list(range(FIRST_CUTOFF, season_days + 1, STEP_DAYS))


@dataclass
class Sample:
    parcel_id: str
    village_id: str
    crop: str
    series: list[dict]
    start: date
    end: date
    mandal_id: str | None = None


def odd_one_out(y: np.ndarray, villages: np.ndarray) -> np.ndarray:
    """Fields whose crop differs from the most common crop of the OTHER labelled fields in their village. Labelled
    fields cluster by place (in the Zindi sample ~89% of a village's fields share one crop), so a model can score well
    by recognising the place rather than the crop; on these fields the place gives the answer away the wrong way, so
    accuracy here shows whether the model sees the crop itself."""
    odd = np.zeros(len(y), bool)
    idx = np.arange(len(y))
    for v in set(villages.tolist()):
        members = idx[villages == v]
        for i in members:
            others = Counter(y[members[members != i]].tolist())
            odd[i] = bool(others) and others.most_common(1)[0][0] != y[i]
    return odd


def _metrics(y: np.ndarray, proba: np.ndarray, classes: list[str], odd: np.ndarray | None = None) -> dict:
    from sklearn.metrics import classification_report, f1_score
    pred = np.array(classes)[proba.argmax(1)]
    top = proba.max(1)
    rep = classification_report(y, pred, labels=classes, output_dict=True, zero_division=0)
    sure = top >= SURE
    return {
        "fields": int(len(y)),
        "accuracy": round(float((pred == y).mean()), 4),
        "macroF1": round(float(f1_score(y, pred, labels=classes, average="macro", zero_division=0)), 4),
        "recall": {c: round(float(rep[c]["recall"]), 4) for c in classes},
        "sureShare": round(float(sure.mean()), 4),
        "sureAccuracy": round(float((pred[sure] == y[sure]).mean()), 4) if sure.any() else None,
        **({"oddOneOut": {"fields": int(odd.sum()), "accuracy": round(float((pred[odd] == y[odd]).mean()), 4)}}
           if odd is not None and odd.any() else {}),
    }


def train_set(samples: list[Sample], season_type: str, min_per_class: int = 15, min_villages: int = 3,
              random_state: int = 42) -> dict | None:
    """One model per cutoff for one season type, each validated on unseen villages. None if too few labels."""
    from sklearn.ensemble import RandomForestClassifier
    from sklearn.model_selection import GroupKFold, cross_val_predict

    samples = [s for s in samples if s.series]          # a field with no stored image at all teaches nothing
    counts = Counter(s.crop for s in samples)
    classes = sorted(c for c, n in counts.items() if n >= min_per_class)
    samples = [s for s in samples if s.crop in classes]
    villages = sorted({s.village_id for s in samples})
    if len(classes) < 2 or len(villages) < min_villages:
        log.info("early %s: not enough labels (%s, %d villages)", season_type, dict(counts), len(villages))
        return None
    season_days = min((s.end - s.start).days for s in samples)
    y = np.array([s.crop for s in samples])
    g = np.array([s.village_id for s in samples])
    folds = min(5, len(villages))
    odd = odd_one_out(y, g)
    # Stricter check: whole mandals held out. Fields in one mandal look alike (same soils, canals, sowing habits), so
    # "villages it never saw" is optimistic for a mandal the model never saw. Both are published.
    gm = np.array([s.mandal_id or "" for s in samples])
    mandals = sorted(set(gm.tolist()) - {""})
    by_mandal = len(mandals) >= 5 and "" not in set(gm.tolist())
    models, metrics, metrics_m = {}, {}, {}
    for cd in cutoffs(season_days):
        X = np.nan_to_num(np.array([features(s.series, s.start, s.end, cd) for s in samples], dtype=float), nan=MISSING)

        def forest():
            return RandomForestClassifier(n_estimators=300, min_samples_leaf=2, class_weight="balanced",
                                          random_state=random_state, n_jobs=-1)
        proba = cross_val_predict(forest(), X, y, cv=GroupKFold(n_splits=folds), groups=g, method="predict_proba")
        metrics[cd] = _metrics(y, proba, classes, odd)
        if by_mandal:
            pm = cross_val_predict(forest(), X, y, cv=GroupKFold(n_splits=5), groups=gm, method="predict_proba")
            metrics_m[cd] = _metrics(y, pm, classes, odd)
        est = forest().fit(X, y)
        models[cd] = est
        log.info("early %s day %d: villages %s | mandals %s", season_type, cd, metrics[cd], metrics_m.get(cd))
    version = datetime.now(timezone.utc).strftime("%Y%m%d.%H%M%S")  # UTC, like train.py
    return {"name": f"cropsakshi-early-{season_type.lower()}", "version": version, "seasonType": season_type,
            "featureVersion": FEATURE_VERSION, "historyDays": HISTORY_DAYS, "classes": classes, "models": models,
            "metrics": {"validation": f"GroupKFold by village, {folds} folds, {len(y)} fields, {len(villages)} villages",
                        "labels": dict(Counter(y.tolist())), "stepDays": STEP_DAYS, "byDay": {str(k): v for k, v in metrics.items()},
                        "byDayNewMandal": {str(k): v for k, v in metrics_m.items()},
                        "validationNewMandal": f"GroupKFold by mandal, 5 folds, {len(mandals)} mandals" if by_mandal else None,
                        "oddOneOut": "fields growing a different crop from the rest of their village: the place cannot give the answer away",
                        "sureThreshold": SURE, "basis": "satellite only (no sowing date, no booking)"}}


def save(bundle: dict, model_dir: Path) -> Path:
    import joblib
    model_dir.mkdir(parents=True, exist_ok=True)
    path = model_dir / f"{bundle['name']}-{bundle['version']}.joblib"
    joblib.dump(bundle, path)
    return path


class EarlyModel:
    """A trained early-season model set for one season type."""

    def __init__(self, path: Path):
        import joblib
        b = joblib.load(path)
        if b.get("featureVersion") != FEATURE_VERSION:
            raise ValueError(f"{path.name}: feature version {b.get('featureVersion')} != {FEATURE_VERSION}; retrain")
        self.bundle = b
        self.name, self.version, self.season_type = b["name"], b["version"], b["seasonType"]
        self.classes = b["classes"]
        self.models: dict[int, object] = b["models"]
        self.metrics = b["metrics"]

    def cutoff_for(self, day: int) -> int | None:
        usable = [c for c in self.models if c <= day]
        return max(usable) if usable else None

    def predict(self, series: list[dict], start: date, end: date, day: int) -> tuple[int, dict[str, float]] | None:
        cd = self.cutoff_for(day)
        if cd is None:
            return None
        x = np.nan_to_num(np.array([features(series, start, end, cd)], dtype=float), nan=MISSING)
        est = self.models[cd]
        return cd, {str(c): float(p) for c, p in zip(est.classes_, est.predict_proba(x)[0])}

    def day_metrics(self, cutoff: int) -> dict:
        """The stricter "new mandal" measurement when there is one (what a field outside the training mandals can
        expect), else the village one."""
        return (self.metrics.get("byDayNewMandal") or {}).get(str(cutoff)) or self.metrics["byDay"].get(str(cutoff), {})


def load(model_dir: Path, season_type: str) -> EarlyModel | None:
    """Newest early model set for the season type, or None."""
    if not model_dir.is_dir():
        return None
    for path in sorted(model_dir.glob(f"cropsakshi-early-{season_type.lower()}-*.joblib"), key=lambda p: p.stat().st_mtime, reverse=True):
        try:
            return EarlyModel(path)
        except Exception as e:  # noqa: BLE001 - an outdated file must not stop the run
            log.warning("skipping early model %s: %s", path.name, e)
    return None
