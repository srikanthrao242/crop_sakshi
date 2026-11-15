"""Train a crop classifier on field-verified labels and register it with honest, grouped cross-validation metrics.

Labels come from officer / supervisor verifications, optionally past-season department records (source RECORD) and
farmer-confirmed crops. Cross-validation folds are grouped by village so the score reflects performance on villages the
model has not seen, not on neighbouring fields.

A model is marked non-experimental (allowed to emit PREDICTED) only if it clears the thresholds below, and that is
judged ONLY on fields an officer or supervisor verified: records and farmer reports may help the model learn, but a
model graded on unverified labels could look good by learning the record-keeping's mistakes. Every class must have at
least MIN_RELEASE_SUPPORT verified fields for the grade to count.
"""
from __future__ import annotations

from collections import Counter
from dataclasses import dataclass
from datetime import date, datetime, timezone
from pathlib import Path

import numpy as np

from .classify import ModelMeta
from .phenology import FEATURE_NAMES, compute

MIN_PER_CLASS = 15          # mirrored in MlRepository (training readiness card) - keep in sync
MIN_VILLAGES = 3
RELEASE_MACRO_F1 = 0.80
RELEASE_MIN_RECALL = 0.60
MIN_RELEASE_SUPPORT = 5     # verified fields per class needed before the release grade means anything
FIELD_SOURCES = ("SUPERVISOR", "FIELD_OFFICER")


class NotEnoughLabels(RuntimeError):
    pass


@dataclass
class TrainingSet:
    X: np.ndarray
    y: np.ndarray
    groups: np.ndarray
    dropped: dict[str, int]
    sources: np.ndarray | None = None   # evidence source per row (FIELD_OFFICER, RECORD, ...); None = all field-verified


def build_training_set(labels: list[dict], series_by_season: dict[str, dict[str, list[dict]]],
                       seasons: dict[str, tuple[date, date]], sowing: dict[tuple[str, str], date] | None = None) -> TrainingSet:
    rows, ys, groups, sources = [], [], [], []
    dropped: Counter[str] = Counter()
    for lab in labels:
        sid = lab["seasonId"]
        if sid not in seasons:
            dropped["unknown season"] += 1
            continue
        start, end = seasons[sid]
        ph = compute(series_by_season.get(sid, {}).get(lab["parcelId"], []), start, end,
                     sowing=(sowing or {}).get((lab["parcelId"], sid)))
        if not ph.sufficient:
            dropped["insufficient imagery"] += 1
            continue
        rows.append(ph.vector())
        ys.append(lab["cropCode"])
        groups.append(lab["villageId"])
        sources.append(lab.get("source", "FIELD_OFFICER"))
    return TrainingSet(np.array(rows, dtype=float).reshape(-1, len(FEATURE_NAMES)), np.array(ys), np.array(groups), dict(dropped),
                       np.array(sources))


def check_trainable(ts: TrainingSet) -> list[str]:
    """Classes with enough labels. Raises NotEnoughLabels with a plain explanation otherwise."""
    counts = Counter(ts.y.tolist())
    usable = sorted(c for c, n in counts.items() if n >= MIN_PER_CLASS)
    villages = len(set(ts.groups.tolist()))
    problems = []
    if len(usable) < 2:
        problems.append(f"need >= {MIN_PER_CLASS} verified parcels in at least 2 crops (have {dict(counts) or 'none'})")
    if villages < MIN_VILLAGES:
        problems.append(f"need labels from >= {MIN_VILLAGES} villages for village-grouped validation (have {villages})")
    if problems:
        raise NotEnoughLabels("; ".join(problems) + (f"; dropped {ts.dropped}" if ts.dropped else ""))
    return usable


def train(ts: TrainingSet, name: str = "cropsakshi-rf", random_state: int = 42):
    from sklearn.ensemble import RandomForestClassifier
    from sklearn.metrics import classification_report, confusion_matrix, f1_score
    from sklearn.model_selection import GroupKFold, cross_val_predict

    classes = check_trainable(ts)
    keep = np.isin(ts.y, classes)
    X, y, g = ts.X[keep], ts.y[keep], ts.groups[keep]
    src = (ts.sources[keep] if ts.sources is not None else np.full(len(y), "FIELD_OFFICER"))
    est = RandomForestClassifier(n_estimators=300, min_samples_leaf=2, class_weight="balanced", random_state=random_state, n_jobs=-1)
    folds = min(5, len(set(g.tolist())))
    pred = cross_val_predict(est, X, y, cv=GroupKFold(n_splits=folds), groups=g)
    report = classification_report(y, pred, labels=classes, output_dict=True, zero_division=0)
    macro_f1 = float(f1_score(y, pred, labels=classes, average="macro", zero_division=0))
    min_recall = min(report[c]["recall"] for c in classes)

    # Release grade: on the officer/supervisor-verified rows only (identical to the above when every label is verified).
    field = np.isin(src, FIELD_SOURCES)
    support = Counter(y[field].tolist())
    thin = [c for c in classes if support.get(c, 0) < MIN_RELEASE_SUPPORT]
    if field.all():
        rel_f1, rel_recall = macro_f1, min_recall
    elif field.any():
        rel_report = classification_report(y[field], pred[field], labels=classes, output_dict=True, zero_division=0)
        rel_f1 = float(f1_score(y[field], pred[field], labels=classes, average="macro", zero_division=0))
        rel_recall = min(rel_report[c]["recall"] for c in classes)
    else:
        rel_f1, rel_recall = 0.0, 0.0
    blocked = []
    if thin:
        blocked.append(f"fewer than {MIN_RELEASE_SUPPORT} officer-verified fields for {', '.join(thin)}")
    if rel_f1 < RELEASE_MACRO_F1:
        blocked.append(f"verified macro-F1 {rel_f1:.2f} < {RELEASE_MACRO_F1}")
    if rel_recall < RELEASE_MIN_RECALL:
        blocked.append(f"verified min recall {rel_recall:.2f} < {RELEASE_MIN_RECALL}")
    experimental = bool(blocked)
    by_source = {s_: {"n": int((src == s_).sum()), "accuracy": round(float((pred[src == s_] == y[src == s_]).mean()), 4)}
                 for s_ in sorted(set(src.tolist()))}
    est.fit(X, y)

    version = datetime.now(timezone.utc).strftime("%Y%m%d.%H%M%S")
    metrics = {
        "validation": f"GroupKFold by village, {folds} folds, {len(y)} parcels, {len(set(g.tolist()))} villages",
        "macroF1": round(macro_f1, 4),
        "minRecall": round(min_recall, 4),
        "releaseThresholds": {"macroF1": RELEASE_MACRO_F1, "minRecall": RELEASE_MIN_RECALL, "minVerifiedPerClass": MIN_RELEASE_SUPPORT},
        "release": {"basis": f"{int(field.sum())} officer/supervisor-verified fields", "macroF1": round(rel_f1, 4),
                    "minRecall": round(rel_recall, 4), "blockedBecause": blocked},
        "bySource": by_source,
        "perClass": {c: {k: round(float(report[c][k]), 4) for k in ("precision", "recall", "f1-score", "support")} for c in classes},
        "confusion": {"labels": classes, "matrix": confusion_matrix(y, pred, labels=classes).tolist()},
        "excludedClasses": sorted(set(ts.y.tolist()) - set(classes)),
        "dropped": ts.dropped,
    }
    meta = ModelMeta(name, version, "RandomForest on season phenology features", tuple(classes), experimental)
    return est, meta, metrics


def save(est, meta: ModelMeta, metrics: dict, model_dir: Path, season_type: str = "KHARIF") -> Path:
    """season_type: which season type (KHARIF / RABI / SUMMER) the model was trained on and may be used for; crops and
    calendars differ, so a Kharif model never labels a Rabi field (classify.load_model)."""
    import joblib
    model_dir.mkdir(parents=True, exist_ok=True)
    path = model_dir / f"{meta.name}-{meta.version}.joblib"
    joblib.dump({"estimator": est, "name": meta.name, "version": meta.version, "algorithm": meta.algorithm,
                 "classes": list(meta.classes), "experimental": meta.experimental, "feature_names": FEATURE_NAMES,
                 "metrics": metrics, "seasonType": season_type}, path)
    return path
