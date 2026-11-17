"""Early-season models: features only see the past, one model per cutoff, honest statuses."""
from __future__ import annotations

import math
import random
from datetime import datetime, timedelta, timezone

import pytest

from cropsakshi_ml import classify, early, phenology
from tests.synthetic import END, START, curve


def _radar(kind: str, rng: random.Random) -> list[dict]:
    """Radar every 12 days from the previous season on: paddy fields are flooded (low VV) in Jul, others are not;
    paddy fields were also wet in the previous Rabi (irrigated)."""
    pts = []
    for day in range(-170, 175, 12):
        if kind == "paddy":
            vv = -20.0 if 20 <= day <= 50 or -150 <= day <= -110 else -11.0
        else:
            vv = -12.0
        vv += rng.uniform(-0.8, 0.8)
        pts.append({"acquiredAt": datetime.combine(START + timedelta(days=day), datetime.min.time(), timezone.utc).isoformat(),
                    "sourceCode": "S1_RTC", "qualityOk": True, "vvMeanDb": round(vv, 2), "vhMeanDb": round(vv - 7, 2),
                    "sceneId": f"S1_{day}", "parcelId": "p"})
    return pts


def _samples(n_per_village: int = 6, villages: int = 6) -> list[early.Sample]:
    rng = random.Random(7)
    out = []
    for v in range(villages):
        for i in range(n_per_village):
            kind = "paddy" if i % 2 == 0 else "cotton"
            out.append(early.Sample(f"p{v}-{i}", f"v{v}", kind.upper(), curve(kind) + _radar(kind, rng), START, END))
    return out


def test_features_never_look_past_the_cutoff():
    s = curve("maize") + _radar("maize", random.Random(1))
    a = early.features(s, START, END, 28)
    later = [x for x in s if datetime.fromisoformat(x["acquiredAt"]).date() <= START + timedelta(days=28)]
    b = early.features(later, START, END, 28)
    assert len(a) == len(early.feature_names(28))
    assert all((x == y) or (math.isnan(x) and math.isnan(y)) for x, y in zip(a, b))


def test_history_bins_cover_the_previous_season():
    names = early.feature_names(0)
    assert names[0] == f"h-{phenology.HISTORY_DAYS}_ndvi" and any(n.startswith("b-30_") for n in names)


def test_train_set_has_one_validated_model_per_two_weeks():
    bundle = early.train_set(_samples(), "KHARIF")
    assert bundle and bundle["classes"] == ["COTTON", "PADDY"]
    days = sorted(int(d) for d in bundle["metrics"]["byDay"])
    assert days[0] == 0 and days[1] - days[0] == early.STEP_DAYS and days[-1] <= (END - START).days
    m = bundle["metrics"]["byDay"]["56"]
    assert {"accuracy", "macroF1", "recall", "sureShare", "sureAccuracy"} <= set(m)
    assert "village" in bundle["metrics"]["validation"]


def test_train_set_refuses_too_few_labels():
    assert early.train_set(_samples()[:5], "KHARIF") is None


def test_saved_set_loads_per_season_type_and_picks_the_latest_cutoff(tmp_path):
    early.save(early.train_set(_samples(), "KHARIF"), tmp_path)
    assert early.load(tmp_path, "RABI") is None
    em = early.load(tmp_path, "KHARIF")
    assert em.cutoff_for(5) == 0 and em.cutoff_for(30) == 28 and em.cutoff_for(-1) is None
    cd, proba = em.predict(curve("paddy") + _radar("paddy", random.Random(3)), START, END, 60)
    assert cd == 56 and pytest.approx(sum(proba.values())) == 1.0


def test_early_decision_shows_a_crop_only_when_sure(tmp_path):
    early.save(early.train_set(_samples(), "KHARIF"), tmp_path)
    em = early.load(tmp_path, "KHARIF")
    ph = phenology.compute([], START, END, START + timedelta(days=40))
    kw = dict(parcel_id="p", season_id="s", cutoff=START + timedelta(days=40), is_illustrative=False)
    sure = classify.decide_early(em, 28, {"PADDY": 0.8, "COTTON": 0.2}, ph, **kw)
    assert sure["statusCode"] == "EARLY_ESTIMATE" and sure["cropCode"] == "PADDY" and "day-28 model" in sure["statusReason"]
    unsure = classify.decide_early(em, 28, {"PADDY": 0.55, "COTTON": 0.45}, ph, **kw)
    assert unsure["statusCode"] == "TOO_EARLY" and unsure["cropCode"] is None and unsure["confidence"] is None


def test_odd_one_out_marks_fields_unlike_their_village():
    import numpy as np
    y = np.array(["PADDY", "PADDY", "PADDY", "COTTON", "COTTON", "MAIZE"])
    v = np.array(["a", "a", "a", "a", "b", "c"])
    # a: the cotton field is the odd one out; b and c have no other labelled field to compare with
    assert early.odd_one_out(y, v).tolist() == [False, False, False, True, False, False]


def test_metrics_report_odd_one_out_accuracy():
    bundle = early.train_set(_samples(), "KHARIF")
    # synthetic villages are half paddy, half cotton: every field's crop differs from the village's other-majority
    # only when its crop is the minority among the others, so the measure must be present and a fraction
    m = bundle["metrics"]["byDay"]["56"]
    assert "oddOneOut" in m and 0.0 <= m["oddOneOut"]["accuracy"] <= 1.0
