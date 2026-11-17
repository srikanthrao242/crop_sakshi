import math
from datetime import date, datetime, timedelta, timezone

import httpx
import numpy as np
import pytest
from rasterio.transform import from_origin

from cropsakshi_ml import classify, indices, phenology, stac, train
from cropsakshi_ml.client import ApiError, CropSakshiClient
from cropsakshi_ml.extract import MIN_VALID_PIXELS, ParcelGeom, SceneStack, parcel_masks, parcel_stats
from tests.synthetic import END, START, curve


# ---------------------------------------------------------------- indices
def test_reflectance_nodata_and_offset():
    r = indices.reflectance(np.array([0, 1100, 3000], dtype=np.uint16), 1e-4, -0.1)
    assert np.isnan(r[0]) and r[1] == pytest.approx(0.01, abs=1e-6) and r[2] == pytest.approx(0.2, abs=1e-6)


def test_negative_reflectance_is_invalid():
    r = indices.reflectance(np.array([500, 1500], dtype=np.uint16), 1e-4, -0.1)
    assert np.isnan(r[0]) and r[1] == pytest.approx(0.05, abs=1e-6)


def test_offset_dropped_when_provider_already_applied_it():
    class A:
        href = "x"
        extra_fields = {"raster:bands": [{"scale": 0.0001, "offset": -0.1}]}
    assert stac._band(A(), True).offset == 0.0 and stac._band(A(), False).offset == -0.1


def test_ndvi_and_safe_division():
    nd = indices.ndvi(np.array([0.1, 0.0, np.nan]), np.array([0.5, 0.0, 0.3]))
    assert nd[0] == pytest.approx(0.6667, abs=1e-4)
    assert np.isnan(nd[1]) and np.isnan(nd[2])


def test_valid_mask_keeps_water_drops_cloud():
    scl = np.array([4, 6, 8, 3, 9, 5])
    ok = indices.valid_mask(scl, np.ones(6))
    assert ok.tolist() == [True, True, False, False, False, True]


# ---------------------------------------------------------------- extraction
def _stack(scl_value=4):
    h = w = 20
    tr = from_origin(500000, 2000000, 10, 10)  # UTM 44N, 10 m pixels
    red, nir = np.full((h, w), 0.05, np.float32), np.full((h, w), 0.45, np.float32)
    g, b, sw = np.full((h, w), 0.08, np.float32), np.full((h, w), 0.04, np.float32), np.full((h, w), 0.2, np.float32)
    scl = np.full((h, w), scl_value, np.uint8)
    return SceneStack(tr, "EPSG:32644", b, g, red, nir, sw, scl)


def _square_parcel(stack, x0, y0, size_px):
    from pyproj import Transformer
    inv = Transformer.from_crs("EPSG:32644", "EPSG:4326", always_xy=True)
    x_min = 500000 + x0 * 10
    y_max = 2000000 - y0 * 10
    ring = [(x_min, y_max), (x_min + size_px * 10, y_max), (x_min + size_px * 10, y_max - size_px * 10), (x_min, y_max - size_px * 10)]
    ll = [list(inv.transform(x, y)) for x, y in ring]
    return ParcelGeom("p1", {"type": "Polygon", "coordinates": [ll + [ll[0]]]})


def test_parcel_stats_interior_and_ndvi():
    st = _stack()
    p = _square_parcel(st, 2, 2, 10)
    (mask, full), = parcel_masks([p], st.crs, st.transform, st.scl.shape)
    assert not full and 50 <= mask.sum() <= 70  # 10x10 shrunk by one pixel each side ~ 8x8
    s = parcel_stats(st, mask)
    assert s["qualityOk"] and s["ndviMedian"] == pytest.approx(0.8, abs=1e-3) and s["cloudFraction"] == 0


def test_small_parcel_sliver_falls_back_to_full_outline():
    st = _stack()
    # 3x3 px field: shrinking one pixel each side leaves a 1-pixel sliver -> must use the whole field (9 px)
    (mask, full), = parcel_masks([_square_parcel(st, 2, 2, 3)], st.crs, st.transform, st.scl.shape)
    assert full and mask.sum() >= MIN_VALID_PIXELS and parcel_stats(st, mask)["qualityOk"]
    # 4x4 px field: interior is 2x2 = 4 px, enough -> keep the interior
    (mask, full), = parcel_masks([_square_parcel(st, 2, 2, 4)], st.crs, st.transform, st.scl.shape)
    assert not full and mask.sum() == MIN_VALID_PIXELS


def test_parcel_stats_cloudy_is_not_quality_ok():
    st = _stack(scl_value=9)
    (mask, _), = parcel_masks([_square_parcel(st, 2, 2, 10)], st.crs, st.transform, st.scl.shape)
    s = parcel_stats(st, mask)
    assert s["validPixels"] == 0 and not s["qualityOk"] and s["ndviMedian"] is None


def test_radar_backscatter_per_parcel_in_db():
    from cropsakshi_ml import s1
    st = _stack()
    masks = parcel_masks([_square_parcel(st, 2, 2, 10), _square_parcel(st, 15, 15, 2)], st.crs, st.transform, st.scl.shape)
    vv = np.full(st.scl.shape, 0.01, np.float32)            # 0.01 linear = -20 dB (flooded paddy territory)
    vh = np.full(st.scl.shape, 0.001, np.float32)           # -30 dB
    vv[0:12, 0:12][:, :2] = np.nan                           # a no-data strip must be ignored, not averaged
    big, small = s1.parcel_backscatter(vv, vh, masks)
    assert big["vvMeanDb"] == pytest.approx(-20.0, abs=1e-3) and big["vhMeanDb"] == pytest.approx(-30.0, abs=1e-3)
    assert big["qualityOk"] and big["cloudFraction"] == 0
    assert small["extra"] == {"edgeBufferSkipped": True} and small["validPixels"] == 4
    nothing = s1.parcel_backscatter(np.full(st.scl.shape, np.nan, np.float32), vh, masks[:1])
    assert nothing == [None]


def test_site_grid_is_10m_utm_covering_the_box():
    from cropsakshi_ml import s1
    transform, crs, (h, w) = s1.site_grid((79.20, 17.05, 79.21, 17.06))  # ~1 km box in Nalgonda
    assert crs == "EPSG:32644" and transform.a == 10 and 100 <= w <= 130 and 100 <= h <= 130


def test_radar_flood_features_from_series():
    start, end = date(2026, 6, 1), date(2026, 11, 30)
    s2 = curve("paddy")
    radar = [{"sourceCode": "S1_RTC", "acquiredAt": f"2026-{m:02d}-{d:02d}T00:30:00Z", "vvMeanDb": v, "qualityOk": True}
             for (m, d), v in zip([(6, 10), (6, 22), (7, 4), (7, 16), (7, 28), (8, 9), (8, 21), (9, 2)],
                                  [-12, -19.5, -18, -14, -11, -9, -8.5, -8])]
    noisy = {"sourceCode": "S1_RTC", "acquiredAt": "2026-06-16T00:30:00Z", "vvMeanDb": -40, "qualityOk": False}
    ph = phenology.compute(s2 + radar + [noisy], start, end)
    f = ph.features
    assert f["s1_obs"] == 8 and f["s1_min_vv_db"] == pytest.approx(-19.5)   # the noisy -40 dB reading is ignored
    assert f["s1_vv_rise_db"] >= 10


# ---------------------------------------------------------------- scenes
def _scene(sid, day, cloud, bbox):
    return stac.Scene(sid, datetime(2026, 8, day, tzinfo=timezone.utc), cloud, bbox, None, {}, None, None)


def test_pick_per_day_prefers_covering_then_clear():
    aoi = (79.29, 17.94, 79.31, 17.96)
    full = (79.0, 17.0, 80.0, 18.0)
    partial = (79.30, 17.0, 80.0, 18.0)
    picked = stac.pick_per_day([_scene("a", 1, 5, partial), _scene("b", 1, 30, full), _scene("c", 6, 10, full)], aoi)
    assert [s.scene_id for s in picked] == ["b", "c"]


# ---------------------------------------------------------------- phenology + rules
@pytest.mark.parametrize("kind,crop", [("paddy", "PADDY"), ("cotton", "COTTON"), ("maize", "MAIZE"), ("fallow", "FALLOW")])
def test_rules_model_recognises_typical_curves(kind, crop):
    ph = phenology.compute(curve(kind), START, END)
    assert ph.sufficient
    probs = classify.RulesModel().predict_proba(ph)
    assert max(probs, key=probs.get) == crop
    assert sum(probs.values()) == pytest.approx(1.0)


def test_too_early_in_season_is_insufficient():
    ph = phenology.compute(curve("paddy"), START, END, cutoff=date(2026, 7, 20))
    assert not ph.sufficient and "days of the season" in ph.reason


def test_cloudy_season_is_insufficient():
    pts = curve("cotton")
    for p in pts[2:]:
        p["qualityOk"] = False
    ph = phenology.compute(pts, START, END)
    assert not ph.sufficient


def test_decide_never_forces_a_crop():
    ph = phenology.compute([], START, END)
    rec = classify.decide(classify.RulesModel(), ph, parcel_id="p", season_id="s", cutoff=END, is_illustrative=True)
    assert rec["statusCode"] == "INSUFFICIENT_DATA" and rec["cropCode"] is None and rec["confidence"] is None


def test_experimental_model_is_only_provisional():
    ph = phenology.compute(curve("paddy"), START, END)
    rec = classify.decide(classify.RulesModel(), ph, parcel_id="p", season_id="s", cutoff=END, is_illustrative=False)
    assert rec["statusCode"] == "PROVISIONAL" and rec["cropCode"] == "PADDY"


class _Fixed:
    def __init__(self, probs, experimental=False):
        self.meta = classify.ModelMeta("m", "1", "test", tuple(probs), experimental)
        self._p = probs

    def predict_proba(self, ph):
        return self._p

    def explain(self, ph):
        return "test"


def test_validated_model_close_call_needs_review():
    ph = phenology.compute(curve("cotton"), START, END)
    close = classify.decide(_Fixed({"COTTON": 0.52, "MAIZE": 0.48}), ph, parcel_id="p", season_id="s", cutoff=END, is_illustrative=False)
    clear = classify.decide(_Fixed({"COTTON": 0.9, "MAIZE": 0.1}), ph, parcel_id="p", season_id="s", cutoff=END, is_illustrative=False)
    assert close["statusCode"] == "NEEDS_REVIEW" and clear["statusCode"] == "PREDICTED"


def test_experimental_model_weak_guess_needs_review():
    """An unvalidated model is never PREDICTED; a confident guess is PROVISIONAL, a weak one opens an inspection."""
    ph = phenology.compute(curve("cotton"), START, END)
    weak = classify.decide(_Fixed({"PADDY": 0.40, "MAIZE": 0.30, "COTTON": 0.30}, experimental=True), ph,
                           parcel_id="p", season_id="s", cutoff=END, is_illustrative=False)
    sure = classify.decide(_Fixed({"COTTON": 0.85, "MAIZE": 0.15}, experimental=True), ph,
                           parcel_id="p", season_id="s", cutoff=END, is_illustrative=False)
    assert weak["statusCode"] == "NEEDS_REVIEW" and weak["cropCode"] == "PADDY"
    assert sure["statusCode"] == "PROVISIONAL"


# ---------------------------------------------------------------- training
def _labels_and_series(per_class=16, villages=4):
    rng = np.random.default_rng(1)
    labels, series = [], {}
    for kind in ("paddy", "cotton", "maize"):
        for i in range(per_class):
            pid = f"{kind}-{i}"
            pts = curve(kind)
            for p in pts:  # per-field noise
                p["ndviMedian"] = float(np.clip(p["ndviMedian"] + rng.normal(0, 0.03), -1, 1))
            series[pid] = pts
            labels.append({"parcelId": pid, "villageId": f"v{i % villages}", "seasonId": "s", "cropCode": kind.upper(), "source": "FIELD_OFFICER"})
    return labels, {"s": series}


def test_training_refuses_without_enough_labels():
    labels, series = _labels_and_series(per_class=5)
    ts = train.build_training_set(labels, series, {"s": (START, END)})
    with pytest.raises(train.NotEnoughLabels):
        train.check_trainable(ts)


def test_training_reports_grouped_metrics(tmp_path):
    labels, series = _labels_and_series()
    ts = train.build_training_set(labels, series, {"s": (START, END)})
    est, meta, metrics = train.train(ts)
    assert set(meta.classes) == {"PADDY", "COTTON", "MAIZE"}
    assert "GroupKFold by village" in metrics["validation"] and metrics["macroF1"] > 0.8
    path = train.save(est, meta, metrics, tmp_path)
    model = classify.TrainedModel(path)
    ph = phenology.compute(curve("maize"), START, END)
    assert classify.decide(model, ph, parcel_id="p", season_id="s", cutoff=END, is_illustrative=False)["cropCode"] == "MAIZE"


def test_records_train_but_never_release_a_model_on_their_own():
    labels, series = _labels_and_series()
    for lab in labels:
        lab["source"] = "RECORD"
    est, meta, metrics = train.train(train.build_training_set(labels, series, {"s": (START, END)}))
    assert metrics["macroF1"] > 0.8                       # learns fine from records...
    assert meta.experimental                               # ...but is not released: nothing verified to grade it on
    assert "officer-verified" in metrics["release"]["blockedBecause"][0]
    assert metrics["bySource"]["RECORD"]["n"] == len(labels)


def test_release_is_graded_on_verified_fields_only():
    labels, series = _labels_and_series()
    for i, lab in enumerate(labels):
        lab["source"] = "FIELD_OFFICER" if i % 3 == 0 else "RECORD"   # 6 of 18 per crop verified
    _, meta, metrics = train.train(train.build_training_set(labels, series, {"s": (START, END)}))
    assert metrics["release"]["basis"].startswith(f"{sum(l['source'] == 'FIELD_OFFICER' for l in labels)} ")
    assert not meta.experimental and metrics["release"]["blockedBecause"] == []
    assert set(metrics["bySource"]) == {"FIELD_OFFICER", "RECORD"}


def _saved(tmp_path, est, meta, metrics, version, experimental, mtime):
    import dataclasses, os
    m = dataclasses.replace(meta, version=version, experimental=experimental)
    path = train.save(est, m, metrics, tmp_path)
    os.utime(path, (mtime, mtime))
    return path


def test_load_model_prefers_newest_released_over_newer_experimental(tmp_path):
    labels, series = _labels_and_series()
    est, meta, metrics = train.train(train.build_training_set(labels, series, {"s": (START, END)}))
    assert isinstance(classify.load_model(tmp_path), classify.RulesModel)            # no files -> rules model
    _saved(tmp_path, est, meta, metrics, "1-exp", True, 1_000)
    assert classify.load_model(tmp_path).meta.version == "1-exp"                       # only experimental -> newest trained
    _saved(tmp_path, est, meta, metrics, "2-released", False, 2_000)
    _saved(tmp_path, est, meta, metrics, "3-weaker-retrain", True, 3_000)
    assert classify.load_model(tmp_path).meta.version == "2-released"                  # released beats a newer weak retrain
    assert classify.load_model(tmp_path, meta.name).meta.version == "2-released"       # name filter matches <name>-<version>
    (tmp_path / "zz-broken.joblib").write_bytes(b"not a model")
    assert classify.load_model(tmp_path).meta.version == "2-released"                  # unreadable file skipped


# ---------------------------------------------------------------- client
def test_client_logs_in_and_refreshes_on_401():
    calls = []

    def handler(req: httpx.Request):
        calls.append((req.url.path, req.headers.get("X-AUTH-TOKEN")))
        if req.url.path == "/session/login":
            return httpx.Response(200, json={"payload": {"sessionToken": "t1", "refreshToken": "r1"}})
        if req.url.path == "/session/refresh":
            return httpx.Response(200, json={"payload": {"sessionToken": "t2", "refreshToken": "r2"}})
        if req.headers.get("X-AUTH-TOKEN") == "t1":
            return httpx.Response(401, json={"message": "expired"})
        return httpx.Response(200, json={"payload": [{"id": "s"}]})

    c = CropSakshiClient("http://x", "u", "p", transport=httpx.MockTransport(handler))
    assert c.seasons() == [{"id": "s"}]
    assert [p for p, _ in calls] == ["/session/login", "/season/list", "/session/refresh", "/season/list"]


def test_client_raises_api_error():
    c = CropSakshiClient("http://x", "u", "p", transport=httpx.MockTransport(
        lambda r: httpx.Response(200, json={"payload": {"sessionToken": "t", "refreshToken": "r"}}) if r.url.path == "/session/login"
        else httpx.Response(400, json={"message": "bad"})))
    with pytest.raises(ApiError, match="bad"):
        c.parcels()


# ---------------------------------------------------------------- stress alerts
def _stress_series(values: dict[str, float], obs: str) -> dict:
    return {"acquiredAt": values["at"], "ndviMedian": values["ndvi"], "qualityOk": True, "sourceCode": "S2_L2A", "observationId": obs}


def _stress_fields(n: int, drop_last: float | None):
    from datetime import date, timedelta
    from cropsakshi_ml import stress
    start = date(2026, 6, 1)
    fields, series = [], {}
    dates = [start + timedelta(days=d) for d in (60, 75, 90, 105)]
    for i in range(n):
        pid = f"p{i}"
        fields.append(stress.FieldContext(pid, "v1", "COTTON", start + timedelta(days=30), start + timedelta(days=200), False))
        vals = [0.55, 0.65, 0.72, 0.74]
        if i == 0 and drop_last is not None:
            vals[-1] = vals[-2] - drop_last
        series[pid] = [_stress_series({"at": d.isoformat(), "ndvi": v + 0.01 * i}, f"o{j}") for j, (d, v) in enumerate(zip(dates, vals))]
    return fields, series, dates[-1]


def test_stress_flags_a_field_that_drops_below_its_peers():
    from cropsakshi_ml import stress
    fields, series, cutoff = _stress_fields(5, drop_last=0.30)
    alerts = stress.detect(fields, series, "s", cutoff)
    assert [a["parcelId"] for a in alerts] == ["p0"]
    assert alerts[0]["zScore"] <= stress.Z_ALERT and "same" not in alerts[0]["comparisonBasis"]
    assert alerts[0]["observationId"] == "o3"


def test_stress_quiet_for_normal_growth_ripening_and_village_wide_dips():
    from cropsakshi_ml import stress
    fields, series, cutoff = _stress_fields(5, drop_last=None)
    assert stress.detect(fields, series, "s", cutoff) == []                       # normal growth
    for f in fields:                                                               # everyone dips together (haze)
        series[f.parcel_id][-1]["ndviMedian"] -= 0.3
    assert stress.detect(fields, series, "s", cutoff) == []
    fields, series, cutoff = _stress_fields(5, drop_last=0.30)
    import dataclasses
    from datetime import timedelta
    fields = [dataclasses.replace(f, harvest=cutoff + timedelta(days=10)) for f in fields]
    assert stress.detect(fields, series, "s", cutoff) == []                       # inside the ripening window


# ---------------------------------------------------------------- harvest date vs crop calendar
def _ph(points):
    pts = [phenology.Point(day=d, ndvi=v, lswi=None, water=None, evi=None) for d, v in points]
    return phenology.Phenology(start=date(2026, 6, 1), features={}, n_obs=len(pts), window_counts=(0, 0, 0),
                               valid_pixels=100, sufficient=True, points=pts)


def test_early_dip_is_not_a_cotton_harvest():
    # weed flush peaks in late June, drops in July (before cotton can be picked), crop greens up again
    ph = _ph([(10, 0.30), (25, 0.55), (55, 0.20), (90, 0.45), (130, 0.50), (150, 0.48)])
    harvest, observed = phenology.harvest_date(ph, "COTTON")
    assert harvest >= date(2026, 6, 1) + timedelta(days=phenology.EARLIEST_HARVEST_DAY["COTTON"])
    assert not observed


def test_real_paddy_harvest_is_still_observed():
    ph = _ph([(20, 0.25), (60, 0.55), (100, 0.75), (140, 0.70), (160, 0.25)])
    harvest, observed = phenology.harvest_date(ph, "PADDY")
    assert observed and harvest == date(2026, 6, 1) + timedelta(days=150)


def test_area_alert_when_the_whole_village_dips_together():
    from cropsakshi_ml import stress
    fields, series, cutoff = _stress_fields(5, drop_last=None)
    assert stress.detect_area(fields, series, "s", cutoff) == []                  # normal growth
    assert stress.detect(fields, series, "s", cutoff) == []
    for f in fields:
        series[f.parcel_id][-1]["ndviMedian"] -= 0.3
    area = stress.detect_area(fields, series, "s", cutoff)
    assert len(area) == 1 and area[0]["cropCode"] == "COTTON" and area[0]["fieldsDropped"] == 5
    assert area[0]["observedOn"] == cutoff.isoformat() and area[0]["medianNow"] < area[0]["medianBefore"]
    assert stress.detect(fields, series, "s", cutoff) == []                       # still no single-field alert


def test_no_area_alert_when_only_one_field_drops():
    from cropsakshi_ml import stress
    fields, series, cutoff = _stress_fields(5, drop_last=0.30)
    assert stress.detect_area(fields, series, "s", cutoff) == []


def test_stress_flags_a_drop_among_peers_with_very_different_greenness():
    # Same-crop fields at 0.30 .. 0.75 (sowing date, variety): the level alone never stands out, the drop does.
    from datetime import date, timedelta
    from cropsakshi_ml import stress
    start = date(2026, 6, 1)
    dates = [start + timedelta(days=d) for d in (60, 75, 90, 105)]
    levels = [0.30, 0.45, 0.60, 0.75, 0.40]
    fields, series = [], {}
    for i, lvl in enumerate(levels):
        pid = f"p{i}"
        fields.append(stress.FieldContext(pid, "v1", "COTTON", start + timedelta(days=30), start + timedelta(days=200), False))
        vals = [lvl - 0.05, lvl, lvl + 0.02, lvl + 0.01]
        if i == 4:
            vals[-1] = vals[-2] - 0.22
        series[pid] = [_stress_series({"at": d.isoformat(), "ndvi": v}, f"o{j}") for j, (d, v) in enumerate(zip(dates, vals))]
    alerts = stress.detect(fields, series, "s", dates[-1])
    assert [a["parcelId"] for a in alerts] == ["p4"]
    assert "other cotton fields" in alerts[0]["comparisonBasis"]


# ---------------------------------------------------------------- early-season backtest
def test_backtest_replays_weekly_and_never_publishes_before_the_gate():
    from cropsakshi_ml import backtest
    series = {k: curve(k) for k in ("paddy", "cotton", "maize", "fallow")}
    labels = {"paddy": ("PADDY", "FIELD_OFFICER"), "cotton": ("COTTON", "FARMER")}
    res = backtest.run(classify.RulesModel(), series, list(series), START, END, END, labels)
    weeks = res["weeks"]
    assert weeks[-1]["cutoff"] == END.isoformat() and weeks[0]["day"] == 7
    assert all(w["published"] == 0 for w in weeks if w["day"] < phenology.MIN_SEASON_DAYS)
    assert weeks[-1]["publishedPct"] == 100.0 and weeks[-1]["ungatedSameAsFinalPct"] == 100.0
    assert weeks[-1]["verified"]["n"] == 1 and weeks[-1]["otherLabels"]["n"] == 1   # farmer label kept apart
    assert res["perParcel"]["fallow"]["final"] == "FALLOW"
    s = res["perParcel"]["cotton"]["settledDay"]
    assert s is not None and all(a.startswith("(") or a == "-" for a in res["perParcel"]["cotton"]["weekly"][:10])
    assert "Answer settles" in backtest.table(res)


def test_backtest_labels_keep_the_strongest_source():
    from cropsakshi_ml import backtest
    rows = [{"parcelId": "a", "seasonId": "s", "cropCode": "PADDY", "source": "FARMER"},
            {"parcelId": "a", "seasonId": "s", "cropCode": "COTTON", "source": "SUPERVISOR"},
            {"parcelId": "b", "seasonId": "other", "cropCode": "MAIZE", "source": "SUPERVISOR"}]
    assert backtest.labels_by_parcel(rows, "s") == {"a": ("COTTON", "SUPERVISOR")}


def test_rules_do_not_call_a_still_green_field_maize_before_october():
    """Before any clear image after day 120, a field that is still green is cotton OR maize, never a confident maize."""
    ph = phenology.compute(curve("cotton"), START, END, cutoff=date(2026, 9, 10))
    assert ph.green_at_end and ph.window_counts[2] == 0
    probs = classify.RulesModel().predict_proba(ph)
    assert probs["COTTON"] == pytest.approx(probs["MAIZE"])
    rec = classify.decide(classify.RulesModel(), ph, parcel_id="p", season_id="s", cutoff=date(2026, 9, 10), is_illustrative=False)
    assert rec["statusCode"] == "NEEDS_REVIEW" and "top two classes too close (COTTON" in rec["statusReason"]
    # Once October is seen, the full-season rules decide again.
    late = phenology.compute(curve("cotton"), START, END, cutoff=date(2026, 10, 20))
    assert max(classify.RulesModel().predict_proba(late).items(), key=lambda kv: kv[1])[0] == "COTTON"


# ---------------------------------------------------------------- HLS Landsat
def test_fmask_translates_to_scl_classes():
    fm = np.array([0, 0b10, 0b100, 0b1000, 0b10000, 0b100000, 0b100010, 255, 0b11000000], dtype=np.uint8)
    assert indices.fmask_to_scl(fm).tolist() == [4, 9, 9, 3, 11, 6, 9, 0, 4]   # aerosol bits (6-7) alone stay clear


def test_sentinel2_wins_over_landsat_on_the_same_day_and_landsat_fills_gaps():
    s2 = curve("cotton", step=20)
    day = s2[3]["acquiredAt"]
    gap = (datetime.fromisoformat(day) + timedelta(days=9)).isoformat()
    landsat = [dict(s2[3], sourceCode="HLS_L30", ndviMedian=0.99), dict(s2[3], sourceCode="HLS_L30", acquiredAt=gap)]
    kept = phenology.clear_optical(s2 + landsat)
    assert sum(1 for s in kept if s["acquiredAt"] == day) == 1 and all(s["ndviMedian"] != 0.99 for s in kept)
    assert any(s["acquiredAt"] == gap for s in kept)
    assert phenology.compute(s2 + landsat, START, END).n_obs == phenology.compute(s2, START, END).n_obs + 1


# ---------------------------------------------------------------- days after sowing
def test_sowing_features_need_a_sowing_date_and_never_extrapolate():
    sown = START + timedelta(days=20)
    none = phenology.compute(curve("maize"), START, END)
    assert all(math.isnan(none.features[n]) for n in ("das_greenup", "ndvi_das45", "ndvi_rise_das15_60"))
    early = phenology.compute(curve("maize"), START, END, cutoff=sown + timedelta(days=40), sowing=sown)
    assert not math.isnan(early.features["ndvi_das30"]) and math.isnan(early.features["ndvi_das45"])  # day 45 not seen yet
    maize = phenology.compute(curve("maize"), START, END, sowing=sown).features
    cotton = phenology.compute(curve("cotton"), START, END, sowing=sown).features
    assert maize["ndvi_das45"] > cotton["ndvi_das45"] + 0.2          # maize closes its canopy weeks earlier
    assert maize["ndvi_rise_das15_60"] > cotton["ndvi_rise_das15_60"]
    assert maize["das_greenup"] < cotton["das_greenup"]


# ---------------------------------------------------------------- simulated training data
def test_simulated_model_is_experimental_and_never_used_for_real_predictions(tmp_path):
    from cropsakshi_ml import simtrain
    out = simtrain.run(tmp_path, n_fields=150, n_villages=4, seed=1)
    assert out["meta"].experimental and out["meta"].name == simtrain.MODEL_NAME
    assert "SIMULATED" in out["metrics"]["dataBasis"]
    assert out["path"].startswith(str(tmp_path / "simulated"))
    assert isinstance(classify.load_model(tmp_path), classify.RulesModel)   # the prediction run never picks it up
    assert classify.load_model(tmp_path / "simulated").meta.name == simtrain.MODEL_NAME


def test_simulated_fields_are_reproducible_and_paddy_floods():
    from cropsakshi_ml import simtrain
    a = simtrain.generate(40, 2, seed=5)
    b = simtrain.generate(40, 2, seed=5)
    assert a[0] == b[0]
    paddy = [l["parcelId"] for l in a[0] if l["cropCode"] == "PADDY"]
    series = a[1]["SIMULATED-SEASON"]
    assert paddy and any(p.get("extra", {}).get("waterFraction", 0) > 0.2 for pid in paddy for p in series[pid])


# ---------------------------------------------------------------- stopping a run
def test_stop_ends_a_job_as_stopped_with_a_resume_hint():
    from cropsakshi_ml import pipeline

    class Fake:
        finished = None
        def start_job(self, *_): return {"id": "j1"}
        def finish_job(self, job_id, ok, result=None, error=None): Fake.finished = (job_id, ok, error)

    def body():
        for n in range(1, 4):
            pipeline._check_stop(f"site {n} of 3")
            if n == 2:
                pipeline.STOP.set()          # the operator presses Stop while site 2 is being processed
        return {}

    pipeline.STOP.clear()
    try:
        with pytest.raises(pipeline.Stopped):
            pipeline._job(Fake(), "FEATURE_EXTRACTION", {}, body)
    finally:
        pipeline.STOP.clear()
    job_id, ok, error = Fake.finished
    assert job_id == "j1" and not ok and error.startswith("Stopped by the operator at site 3 of 3") and "again to continue" in error


def test_models_are_per_season_type_and_rules_are_kharif_only(tmp_path):
    import dataclasses, joblib
    labels, series = _labels_and_series()
    est, meta, metrics = train.train(train.build_training_set(labels, series, {"s": (START, END)}))
    assert isinstance(classify.load_model(tmp_path, season_type="KHARIF"), classify.RulesModel)
    none = classify.load_model(tmp_path, season_type="RABI")                       # no Rabi model, no Rabi rules
    assert isinstance(none, classify.NoModel)
    ph = phenology.compute(curve("paddy"), START, END)
    rec = classify.decide(none, ph, parcel_id="p", season_id="s", cutoff=END, is_illustrative=False)
    assert rec["statusCode"] == "INSUFFICIENT_DATA" and rec["cropCode"] is None and "Rabi" in rec["statusReason"]
    train.save(est, dataclasses.replace(meta, name="cropsakshi-rf-rabi", version="r1"), metrics, tmp_path, "RABI")
    assert classify.load_model(tmp_path, season_type="RABI").meta.version == "r1"
    assert isinstance(classify.load_model(tmp_path, season_type="KHARIF"), classify.RulesModel)   # never crosses over
    legacy = tmp_path / "cropsakshi-rf-old.joblib"                                 # saved before season types
    b = joblib.load(tmp_path / "cropsakshi-rf-rabi-r1.joblib"); b.pop("seasonType"); b["version"] = "old"
    joblib.dump(b, legacy)
    assert classify.load_model(tmp_path, season_type="KHARIF").meta.version == "old"
    assert isinstance(classify.load_model(tmp_path, season_type="SUMMER"), classify.NoModel)
