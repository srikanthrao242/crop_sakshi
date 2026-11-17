"""End-to-end jobs: scene ingest + parcel features, crop prediction, and training. Each run is recorded as a
processing_job in the backend so operators can see what ran, with which parameters, and what it produced."""
from __future__ import annotations

import logging
import threading
import time
import traceback
from collections import Counter, defaultdict
from concurrent.futures import ThreadPoolExecutor, as_completed
from datetime import date, timedelta
from typing import Callable

from shapely.geometry import shape
from shapely.ops import unary_union

from . import classify, early, hls, s1, stac, stress, train
from .client import CropSakshiClient
from .config import Settings
from .extract import ParcelGeom, extract_scene
from .phenology import HISTORY_DAYS, MIN_SEASON_DAYS, compute, harvest_date

log = logging.getLogger("cropsakshi_ml")
# Imagery is fetched from HISTORY_DAYS before the season start: the field's previous season (last Rabi for Kharif, last
# Kharif for Rabi) feeds the early-season models. Scenes already stored for an earlier season are reused, not re-read.
PRE_SEASON_DAYS = HISTORY_DAYS

# Set by the service's "stop" request; long loops check it between scenes and sites. Scenes already being read finish,
# queued ones are dropped, and everything stored so far stays: running the same update again continues from there.
STOP = threading.Event()


class Stopped(RuntimeError):
    pass


# Progress of the running satellite update, read by the service's run-status endpoint (one job at a time).
PROGRESS: dict = {}
_progress_lock = threading.Lock()


def _bump(**inc: int) -> None:
    with _progress_lock:
        for k, v in inc.items():
            PROGRESS[k] = PROGRESS.get(k, 0) + v


def progress_snapshot() -> dict:
    """Copy of PROGRESS with an estimate of the minutes left (from the average time per finished site)."""
    with _progress_lock:
        p = dict(PROGRESS)
    if not p:
        return p
    done, total = p.get("sitesDone", 0), p.get("sitesTotal", 0)
    elapsed = time.time() - p.get("startedTs", time.time())
    p["elapsedMinutes"] = round(elapsed / 60, 1)
    if p.get("kind") == "area":
        # Reading the images is most of the work; the estimate is by images read so far.
        done, total = p.get("scenesRead", 0) + p.get("scenesFailed", 0), p.get("scenesTotal", 0)
        p["minutesLeft"] = round(elapsed / done * (total - done) / 60) if done and p.get("phase") == "optical" else None
    else:
        p["minutesLeft"] = round(elapsed / done * (total - done) / 60) if done else None
    p.pop("startedTs", None)
    return p


def _check_stop(where: str) -> None:
    if STOP.is_set():
        raise Stopped(f"Stopped by the operator at {where}; run the same update again to continue (stored scenes are skipped)")


def _season(client: CropSakshiClient, season_id: str) -> dict:
    for s in client.seasons(active_only=False):
        if s["id"] == season_id:
            return s
    raise ValueError(f"Season {season_id} not found")


def _aoi(parcels: list[dict]) -> tuple[float, float, float, float]:
    b = unary_union([shape(p["geojson"]) for p in parcels]).bounds
    return (round(b[0], 6), round(b[1], 6), round(b[2], 6), round(b[3], 6))


CLUSTER_DEG = 0.05  # ~5 km: parcels closer than this share one image window


def clusters(parcels: list[dict]) -> list[list[dict]]:
    """Group parcels into compact sites so each scene read covers a small window, not the bounding box of the state."""
    groups: dict[tuple[int, int], list[dict]] = defaultdict(list)
    for p in parcels:
        c = shape(p["geojson"]).representative_point()
        groups[(int(c.x // CLUSTER_DEG), int(c.y // CLUSTER_DEG))].append(p)
    return list(groups.values())


def _job(client: CropSakshiClient, type_code: str, params: dict, body: Callable[[], dict]) -> dict:
    job = client.start_job(type_code, params)
    try:
        result = body()
    except Stopped as e:
        client.finish_job(job["id"], False, error=str(e))
        raise
    except Exception as e:  # record the failure, then re-raise for the caller
        client.finish_job(job["id"], False, error=f"{type(e).__name__}: {e}\n{traceback.format_exc(limit=3)}")
        raise
    client.finish_job(job["id"], True, result=result)
    return result | {"jobId": job["id"]}


def _radar_site(client: CropSakshiClient, n: int, n_sites: int, site: list[dict], geoms: list[ParcelGeom],
                aoi: tuple[float, float, float, float], start: date, end: date, done: set, observations: dict[str, str],
                workers: int) -> dict:
    """Sentinel-1 for one site: one relative orbit (same viewing geometry every date), VV/VH per parcel in dB.
    A failing catalogue or scene is logged and skipped - optical results for the site are already stored."""
    res = {"found": 0, "processed": 0, "features": 0, "failed": [], "sitesFailed": []}
    try:
        scenes = s1.search(aoi, start, end)
    except Exception as e:  # noqa: BLE001
        log.warning("site %d radar search failed: %s", n, e)
        res["sitesFailed"].append(n)
        return res
    todo = [r for r in scenes if any((r.scene_id, p.parcel_id) not in done for p in geoms)]
    res["found"] = len(scenes)
    log.info("site %d/%d: %d radar dates (orbit %s), %d to process", n, n_sites, len(scenes),
             scenes[0].relative_orbit if scenes else "-", len(todo))
    with ThreadPoolExecutor(max_workers=workers) as pool:
        futures = {pool.submit(s1.extract_scene, r, geoms, aoi): r for r in todo}
        for fut in as_completed(futures):
            if STOP.is_set():
                pool.shutdown(wait=False, cancel_futures=True)
                _check_stop(f"site {n} of {n_sites} (radar)")
            r = futures[fut]
            try:
                rows = fut.result()
            except Exception as e:  # noqa: BLE001 - one bad scene must not sink the season
                log.warning("radar scene %s failed: %s", r.scene_id, e)
                res["failed"].append(r.scene_id)
                _bump(radarFailed=1)
                continue
            if r.scene_id not in observations:
                observations[r.scene_id] = client.upsert_observation({
                    "sourceCode": "S1_RTC", "sceneId": r.scene_id, "acquiredAt": r.acquired_at.isoformat(),
                    "cloudCoverPct": None, "footprint": r.footprint, "assetUri": r.vv_href.rsplit("/", 1)[0],
                    "metadata": {"relativeOrbit": r.relative_orbit, "stac": s1.PC_STAC, "collection": s1.COLLECTION},
                })
            if rows:
                res["features"] += client.write_features([x | {"observationId": observations[r.scene_id]} for x in rows])
            res["processed"] += 1
            _bump(radarRead=1)
    return res


def ingest(settings: Settings, client: CropSakshiClient, season_id: str, village_ids: list[str] | None,
           until: date | None = None, reprocess: bool = False) -> dict:
    """Find Sentinel-2 and HLS Landsat (optical; HLS off with CS_ML_HLS=0) and, unless CS_ML_RADAR=0, Sentinel-1 (radar)
    scenes for the season, compute parcel
    statistics, store them. Radar sees through monsoon cloud, when paddy transplanting floods happen.
    Already-stored scene/parcel pairs are skipped unless reprocess=True (e.g. after an extraction fix)."""
    season = _season(client, season_id)
    start = date.fromisoformat(season["startDate"]) - timedelta(days=PRE_SEASON_DAYS)
    end = min(date.fromisoformat(season["endDate"]), until or date.today())
    params = {"seasonId": season_id, "villageIds": village_ids, "from": start.isoformat(), "to": end.isoformat(),
              "reprocess": reprocess, "radar": settings.radar, "hls": settings.hls,
              "maxSceneCloudPct": settings.max_scene_cloud_pct}

    def body() -> dict:
        parcels = client.parcels(village_ids)
        if not parcels:
            return {"parcels": 0, "scenes": 0, "features": 0}
        done = set() if reprocess else {(f["sceneId"], f["parcelId"]) for f in client.series(season_id, [p["id"] for p in parcels])}
        sites = clusters(parcels)
        with _progress_lock:
            PROGRESS.clear()
            PROGRESS.update(kind="ingest", sitesTotal=len(sites), sitesDone=0, site=0, phase="starting",
                            parcelsTotal=len(parcels), parcelsDone=0, scenesRead=0, scenesFailed=0, radarRead=0,
                            radarFailed=0, startedTs=time.time())
        found, processed, written, failed, failed_sites = 0, 0, 0, [], []
        observations: dict[str, str] = {}
        radar: dict = {}
        for n, site in enumerate(sites, 1):
            _check_stop(f"site {n} of {len(sites)}")
            PROGRESS.update(site=n, phase="optical")
            aoi = _aoi(site)
            geoms = [ParcelGeom(p["id"], p["geojson"]) for p in site]
            try:
                scenes = stac.search_scenes(settings.stac_url, settings.stac_collection, aoi, start, end, settings.max_scene_cloud_pct)
            except Exception as e:  # catalogue unreachable for this site: skip it, a re-run resumes
                log.warning("site %d search failed: %s", n, e)
                failed_sites.append(n)
                _bump(sitesDone=1, parcelsDone=len(site))
                continue
            if settings.hls:  # Landsat fills monsoon gaps; a failing catalogue only costs the extra dates
                try:
                    scenes += hls.search(aoi, start, end, settings.max_scene_cloud_pct)
                except Exception as e:  # noqa: BLE001
                    log.warning("site %d HLS search failed: %s", n, e)
            todo = [s for s in scenes if any((s.scene_id, p.parcel_id) not in done for p in geoms)]
            found += len(scenes)
            log.info("site %d/%d: %d parcels, %d scenes, %d to process", n, len(sites), len(site), len(scenes), len(todo))
            with ThreadPoolExecutor(max_workers=settings.workers) as pool:
                futures = {pool.submit(extract_scene, s, geoms, aoi): s for s in todo}
                for fut in as_completed(futures):
                    if STOP.is_set():
                        pool.shutdown(wait=False, cancel_futures=True)
                        _check_stop(f"site {n} of {len(sites)}")
                    scene = futures[fut]
                    try:
                        rows = fut.result()
                    except Exception as e:  # one bad scene must not sink the season
                        log.warning("scene %s failed: %s", scene.scene_id, e)
                        failed.append(scene.scene_id)
                        _bump(scenesFailed=1)
                        continue
                    if scene.scene_id not in observations:
                        observations[scene.scene_id] = client.upsert_observation({
                            "sourceCode": scene.source, "sceneId": scene.scene_id, "acquiredAt": scene.acquired_at.isoformat(),
                            "cloudCoverPct": None if scene.cloud_cover_pct is None else round(float(scene.cloud_cover_pct), 2),
                            "footprint": scene.footprint, "assetUri": scene.bands["nir"].href.rsplit("/", 1)[0],
                            "metadata": {"tile": scene.tile, "processingBaseline": scene.processing_baseline,
                                         "stac": hls.PC_STAC if scene.source == hls.SOURCE else settings.stac_url,
                                         **({"collection": hls.COLLECTION} if scene.source == hls.SOURCE else {})},
                        })
                    if rows:
                        written += client.write_features([r | {"observationId": observations[scene.scene_id]} for r in rows])
                    processed += 1
                    _bump(scenesRead=1)
            if settings.radar:
                PROGRESS["phase"] = "radar"
                r = _radar_site(client, n, len(sites), site, geoms, aoi, start, end, done, observations, settings.workers)
                for k, v in r.items():
                    radar[k] = radar.get(k, 0) + v if isinstance(v, int) else radar.get(k, []) + v
                written += r["features"]
            _bump(sitesDone=1, parcelsDone=len(site))
        out = {"parcels": len(parcels), "sites": len(sites), "scenesFound": found, "scenesProcessed": processed,
               "scenesFailed": failed[:50], "sitesFailed": failed_sites, "features": written}
        if settings.radar:
            out |= {"radarScenesFound": radar.get("found", 0), "radarScenesProcessed": radar.get("processed", 0),
                    "radarFeatures": radar.get("features", 0), "radarScenesFailed": radar.get("failed", [])[:50],
                    "radarSitesFailed": radar.get("sitesFailed", [])}
        return out

    return _job(client, "FEATURE_EXTRACTION", params, body)


def predict(settings: Settings, client: CropSakshiClient, season_id: str, village_ids: list[str] | None,
            cutoff: date | None = None, model=None) -> dict:
    season = _season(client, season_id)
    start, end = date.fromisoformat(season["startDate"]), date.fromisoformat(season["endDate"])
    cutoff = min(cutoff or date.today(), end)
    season_type = season.get("seasonCode", "KHARIF")
    model = model or classify.load_model(settings.model_dir, season_type=season_type)
    client.register_model({
        "name": model.meta.name, "version": model.meta.version, "algorithm": model.meta.algorithm,
        "cropClasses": list(model.meta.classes), "isExperimental": model.meta.experimental, "artifactUri": None,
        "trainingData": None if isinstance(model, classify.TrainedModel) else
                        ("None: expert rules, not trained or validated" if isinstance(model, classify.RulesModel) else "None"),
        "metrics": None,
    })
    # Before the full-season model can answer, the early-season model set for this season type does (if trained).
    season_day = (cutoff - start).days
    em = early.load(settings.model_dir, season_type) if season_day < MIN_SEASON_DAYS else None
    if em:
        _register_early(client, em)
    params = {"seasonId": season_id, "villageIds": village_ids, "cutoff": cutoff.isoformat(),
              "model": f"{em.name}:{em.version}" if em else f"{model.meta.name}:{model.meta.version}"}

    def body() -> dict:
        parcels = client.parcels(village_ids)
        by_parcel: dict[str, list[dict]] = defaultdict(list)
        for f in client.series(season_id, [p["id"] for p in parcels]):
            by_parcel[f["parcelId"]].append(f)
        sown = client.sowing([season_id], [p["id"] for p in parcels])
        phs = {p["id"]: compute(by_parcel.get(p["id"], []), start, end, cutoff, sown.get((p["id"], season_id))) for p in parcels}
        records = []
        for p in parcels:
            ph = phs[p["id"]]
            if em and not ph.sufficient:
                res = em.predict(by_parcel.get(p["id"], []), start, end, season_day)
                if res:
                    cd, proba = res
                    records.append(classify.decide_early(em, cd, proba, ph, parcel_id=p["id"], season_id=season_id,
                                                         cutoff=cutoff, is_illustrative=bool(p["isDemo"])))
                    continue
            records.append(classify.decide(model, ph, parcel_id=p["id"], season_id=season_id, cutoff=cutoff,
                                           is_illustrative=bool(p["isDemo"])))
        if not records:
            return {"parcels": 0}
        res = client.write_predictions(records)
        # Stress alerts on the same evidence: growing fields that dropped abnormally on a recent image.
        contexts = []
        for p, r in zip(parcels, records):
            # An early estimate is an unconfirmed guess with no harvest date, and early in a season a greenness drop is
            # usually the previous season's crop being harvested: no stress alert from it (Rabi 2026 Shapur, day 46).
            ph = phs[p["id"]]
            crop = None if r.get("statusCode") in ("EARLY_ESTIMATE", "TOO_EARLY") else r.get("cropCode")
            g = ph.features.get("greenup_day")
            greenup = start + timedelta(days=int(g)) if g == g and g is not None and g < (end - start).days else None
            harvest, observed = harvest_date(ph, crop) if ph.sufficient else (None, False)
            contexts.append(stress.FieldContext(p["id"], p["villageId"], crop, greenup, harvest, observed))
        alerts = stress.detect(contexts, by_parcel, season_id, cutoff)
        stress_written = client.write_stress(alerts) if alerts else 0
        # Area-wide drops: most same-crop fields of a village falling together on one image.
        area_alerts = stress.detect_area(contexts, by_parcel, season_id, cutoff)
        area_written = client.write_area_stress(area_alerts) if area_alerts else 0
        by_status: dict[str, int] = defaultdict(int)
        by_crop: dict[str, int] = defaultdict(int)
        for r in records:
            by_status[r["statusCode"]] += 1
            if r["cropCode"]:
                by_crop[r["cropCode"]] += 1
        return {"parcels": len(parcels), "written": res["written"], "reviewTasksCreated": res["reviewTasksCreated"],
                "byStatus": dict(by_status), "byCrop": dict(by_crop), "stressAlerts": len(alerts),
                "stressAlertsNew": stress_written, "areaAlerts": len(area_alerts), "areaAlertsNew": area_written}

    return _job(client, "PREDICTION", params, body)


def _register_early(client: CropSakshiClient, em) -> dict:
    return client.register_model({
        "name": em.name, "version": em.version,
        "algorithm": f"RandomForest per two-week cutoff ({em.season_type} early season; satellite only, incl. previous season)",
        "cropClasses": list(em.classes), "isExperimental": True, "artifactUri": None,
        "metrics": em.metrics, "trainingData": em.metrics.get("validation"),
    })


def train_early(settings: Settings, client: CropSakshiClient, season_ids: list[str] | None = None,
                include_farmer_confirmed: bool = False, include_records: bool = True) -> dict:
    """Train an early-season model set per season type that has enough labels (FLOWS 12.3)."""
    seasons = {s["id"]: s for s in client.seasons(active_only=False)}
    labels = client.labels(season_ids, include_farmer_confirmed, include_records)
    by_season: dict[str, set[str]] = defaultdict(set)
    for lab in labels:
        if lab["seasonId"] in seasons:
            by_season[lab["seasonId"]].add(lab["parcelId"])
    series: dict[tuple[str, str], list[dict]] = defaultdict(list)
    for sid, ids in by_season.items():
        for f in client.series(sid, sorted(ids)):
            series[(sid, f["parcelId"])].append(f)
    samples: dict[str, list[early.Sample]] = defaultdict(list)
    for lab in labels:
        s = seasons.get(lab["seasonId"])
        if not s:
            continue
        samples[s["seasonCode"]].append(early.Sample(lab["parcelId"], lab["villageId"], lab["cropCode"],
                                                     series.get((lab["seasonId"], lab["parcelId"]), []),
                                                     date.fromisoformat(s["startDate"]), date.fromisoformat(s["endDate"]),
                                                     lab.get("mandalId")))
    out = {}
    for stype, ss in samples.items():
        bundle = early.train_set(ss, stype)
        if bundle is None:
            out[stype] = {"trained": False, "labels": dict(Counter(x.crop for x in ss))}
            continue
        path = early.save(bundle, settings.model_dir)
        em = early.EarlyModel(path)
        out[stype] = {"trained": True, "path": str(path), "model": _register_early(client, em),
                      "byDay": bundle["metrics"]["byDay"]}
    return out


def _describe(ts) -> str:
    counts = Counter(ts.sources.tolist()) if ts.sources is not None else Counter({"FIELD_OFFICER": len(ts.y)})
    names = {"SUPERVISOR": "supervisor", "FIELD_OFFICER": "officer", "RECORD": "past record", "FARMER": "farmer-confirmed"}
    return f"{len(ts.y)} parcels: " + ", ".join(f"{n} {names.get(k, k)}" for k, n in counts.most_common())


def train_model(settings: Settings, client: CropSakshiClient, season_ids: list[str] | None = None,
                include_farmer_confirmed: bool = False, include_records: bool = False) -> dict:
    """Full-season model per season type (Kharif, Rabi, Summer) that has enough labels, plus the early-season sets.
    Raises NotEnoughLabels only when no season type could be trained at all."""
    all_seasons = {s["id"]: s for s in client.seasons(active_only=False)}
    seasons = {sid: (date.fromisoformat(s["startDate"]), date.fromisoformat(s["endDate"])) for sid, s in all_seasons.items()}
    labels = client.labels(season_ids, include_farmer_confirmed, include_records)
    series_by_season: dict[str, dict[str, list[dict]]] = defaultdict(lambda: defaultdict(list))
    by_season: dict[str, set[str]] = defaultdict(set)
    for lab in labels:
        by_season[lab["seasonId"]].add(lab["parcelId"])
    for sid, ids in by_season.items():
        for f in client.series(sid, sorted(ids)):
            series_by_season[sid][f["parcelId"]].append(f)
    sown: dict = {}
    for sid, ids in by_season.items():
        sown |= client.sowing([sid], sorted(ids))
    # Early-season model sets first: they need fewer conditions than the full-season model and must not be skipped
    # when that one cannot be trained yet.
    early_out = train_early(settings, client, season_ids, include_farmer_confirmed, include_records)
    log.info("early-season models: %s", {k: v.get("trained") for k, v in early_out.items()})
    by_type: dict[str, list[dict]] = defaultdict(list)
    for lab in labels:
        if lab["seasonId"] in all_seasons:
            by_type[all_seasons[lab["seasonId"]]["seasonCode"]].append(lab)
    out: dict = {"early": early_out, "bySeasonType": {}}
    problems = []
    for stype, labs in sorted(by_type.items()):
        ts = train.build_training_set(labs, series_by_season, seasons, sown)
        try:
            est, meta, metrics = train.train(ts, name=f"cropsakshi-rf-{stype.lower()}")
        except train.NotEnoughLabels as e:
            out["bySeasonType"][stype] = {"trained": False, "why": str(e)}
            problems.append(f"{stype}: {e}")
            continue
        path = train.save(est, meta, metrics, settings.model_dir, stype)
        model = client.register_model({
            "name": meta.name, "version": meta.version, "algorithm": f"{meta.algorithm} ({stype.title()})",
            "cropClasses": list(meta.classes), "isExperimental": meta.experimental, "artifactUri": path.name,
            "metrics": metrics, "trainingData": _describe(ts),
        })
        out["bySeasonType"][stype] = {"trained": True, "model": model, "path": str(path), "metrics": metrics}
        out.setdefault("model", model)          # first trained model, for callers that show one
        out.setdefault("metrics", metrics)
    if not any(v.get("trained") for v in out["bySeasonType"].values()) and not any(v.get("trained") for v in early_out.values()):
        raise train.NotEnoughLabels("; ".join(problems) or "no labels")
    return out


def area_estimate(settings: Settings, client: CropSakshiClient, season_id: str, mandal_id: str, mandal_code: str,
                  mandal_name: str, cell_m: int = 100) -> dict:
    """Wall-to-wall crop area for one mandal, written as an area estimate (Area vs official). Uses the same model as
    the field predictions; cells are an analysis unit only and never become land parcels."""
    from .realdata import grid
    season = _season(client, season_id)
    start, end = date.fromisoformat(season["startDate"]), date.fromisoformat(season["endDate"])
    outline = [f for f in client.post("geography/map", {"mandalId": mandal_id}).get("features", [])
               if f["properties"].get("kind") == "mandal" and f.get("geometry")]
    if not outline:
        raise RuntimeError(f"No boundary for mandal {mandal_name}: load the villages (Geography) first")
    geom = shape(outline[0]["geometry"])
    model = classify.load_model(settings.model_dir, season_type=season.get("seasonCode", "KHARIF"))
    if isinstance(model, classify.NoModel):
        raise RuntimeError(model.reason())
    client.register_model({
        "name": model.meta.name, "version": model.meta.version, "algorithm": model.meta.algorithm,
        "cropClasses": list(model.meta.classes), "isExperimental": model.meta.experimental, "artifactUri": None,
        "trainingData": None if isinstance(model, classify.TrainedModel) else "None: expert rules, not trained or validated",
        "metrics": None,
    })
    params = {"mandal": mandal_name, "mandalCode": mandal_code, "seasonId": season_id, "cellM": cell_m,
              "cropland": "ESA WorldCover 2021", "model": f"{model.meta.name}:{model.meta.version}"}
    job = client.start_job("PREDICTION", params)
    try:
        res = grid.estimate(settings, geom, start, end, model, cell_m)
        rows = [{"cropCode": c, "harvestWeek": None, "estimatedHa": round(ha, 2)} for c, ha in res.crop_ha.items()]
        rows += [{"cropCode": c, "harvestWeek": w.isoformat(), "estimatedHa": round(ha, 2)} for (c, w), ha in res.weekly_ha.items()]
        written = client.post("stats/area-estimate/write", {
            "seasonId": season_id, "mandalCode": mandal_code,
            "method": f"S2+S1 grid {cell_m} m + WorldCover cropland + {model.meta.name} {model.meta.version}",
            "modelName": model.meta.name, "modelVersion": model.meta.version, "cellsTotal": res.cells_total,
            "cellsInsufficient": res.cells_insufficient, "cellSizeM": cell_m, "jobId": job["id"], "rows": rows})
        summary = {"mandal": mandal_name, "cropHa": {k: round(v) for k, v in sorted(res.crop_ha.items(), key=lambda kv: -kv[1])},
                   "cellsCropland": res.cells_total, "cellsNotCropland": res.cells_not_cropland,
                   "cellsInsufficient": res.cells_insufficient, "scenes": res.scenes_used, "radarScenes": res.radar_scenes,
                   "tile": res.tile, "runId": written["runId"]}
    except Stopped as e:
        client.finish_job(job["id"], False, error=str(e))
        raise
    except Exception as e:
        client.finish_job(job["id"], False, error=f"{type(e).__name__}: {e}\n{traceback.format_exc(limit=3)}")
        raise
    client.finish_job(job["id"], True, result=summary)
    return summary | {"jobId": job["id"]}
