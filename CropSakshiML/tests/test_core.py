from datetime import date, datetime, timezone

import httpx
import numpy as np
import pytest
from rasterio.transform import from_origin

from cropsakshi_ml import classify, indices, phenology, stac, train
from cropsakshi_ml.client import ApiError, CropSakshiClient
from cropsakshi_ml.extract import ParcelGeom, SceneStack, parcel_masks, parcel_stats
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


def test_parcel_stats_cloudy_is_not_quality_ok():
    st = _stack(scl_value=9)
    (mask, _), = parcel_masks([_square_parcel(st, 2, 2, 10)], st.crs, st.transform, st.scl.shape)
    s = parcel_stats(st, mask)
    assert s["validPixels"] == 0 and not s["qualityOk"] and s["ndviMedian"] is None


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
