"""Train a crop classifier on field-verified labels and register it with honest, grouped cross-validation metrics.

Labels come only from officer / supervisor verifications (optionally farmer-confirmed). Cross-validation folds are
grouped by village so the score reflects performance on villages the model has not seen, not on neighbouring fields.
A model is marked non-experimental (allowed to emit PREDICTED) only if it clears the thresholds below.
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


class NotEnoughLabels(RuntimeError):
    pass


@dataclass
class TrainingSet:
    X: np.ndarray
    y: np.ndarray
    groups: np.ndarray
    dropped: dict[str, int]


def build_training_set(labels: list[dict], series_by_season: dict[str, dict[str, list[dict]]],
                       seasons: dict[str, tuple[date, date]]) -> TrainingSet:
    rows, ys, groups = [], [], []
    dropped: Counter[str] = Counter()
    for lab in labels:
        sid = lab["seasonId"]
        if sid not in seasons:
            dropped["unknown season"] += 1
            continue
        start, end = seasons[sid]
        ph = compute(series_by_season.get(sid, {}).get(lab["parcelId"], []), start, end)
        if not ph.sufficient:
            dropped["insufficient imagery"] += 1
            continue
        rows.append(ph.vector())
        ys.append(lab["cropCode"])
        groups.append(lab["villageId"])
    return TrainingSet(np.array(rows, dtype=float).reshape(-1, len(FEATURE_NAMES)), np.array(ys), np.array(groups), dict(dropped))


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
    est = RandomForestClassifier(n_estimators=300, min_samples_leaf=2, class_weight="balanced", random_state=random_state, n_jobs=-1)
    folds = min(5, len(set(g.tolist())))
    pred = cross_val_predict(est, X, y, cv=GroupKFold(n_splits=folds), groups=g)
    report = classification_report(y, pred, labels=classes, output_dict=True, zero_division=0)
    macro_f1 = float(f1_score(y, pred, labels=classes, average="macro", zero_division=0))
    min_recall = min(report[c]["recall"] for c in classes)
    experimental = macro_f1 < RELEASE_MACRO_F1 or min_recall < RELEASE_MIN_RECALL
    est.fit(X, y)

    version = datetime.now(timezone.utc).strftime("%Y%m%d.%H%M%S")
    metrics = {
        "validation": f"GroupKFold by village, {folds} folds, {len(y)} parcels, {len(set(g.tolist()))} villages",
        "macroF1": round(macro_f1, 4),
        "minRecall": round(min_recall, 4),
        "releaseThresholds": {"macroF1": RELEASE_MACRO_F1, "minRecall": RELEASE_MIN_RECALL},
        "perClass": {c: {k: round(float(report[c][k]), 4) for k in ("precision", "recall", "f1-score", "support")} for c in classes},
        "confusion": {"labels": classes, "matrix": confusion_matrix(y, pred, labels=classes).tolist()},
        "excludedClasses": sorted(set(ts.y.tolist()) - set(classes)),
        "dropped": ts.dropped,
    }
    meta = ModelMeta(name, version, "RandomForest on season phenology features", tuple(classes), experimental)
    return est, meta, metrics


def save(est, meta: ModelMeta, metrics: dict, model_dir: Path) -> Path:
    import joblib
    model_dir.mkdir(parents=True, exist_ok=True)
    path = model_dir / f"{meta.name}-{meta.version}.joblib"
    joblib.dump({"estimator": est, "name": meta.name, "version": meta.version, "algorithm": meta.algorithm,
                 "classes": list(meta.classes), "experimental": meta.experimental, "feature_names": FEATURE_NAMES,
                 "metrics": metrics}, path)
    return path
