"""End-to-end jobs: scene ingest + parcel features, crop prediction, and training. Each run is recorded as a
processing_job in the backend so operators can see what ran, with which parameters, and what it produced."""
from __future__ import annotations

import logging
import traceback
from collections import defaultdict
from concurrent.futures import ThreadPoolExecutor, as_completed
from datetime import date, timedelta
from typing import Callable

from shapely.geometry import shape
from shapely.ops import unary_union

from . import classify, stac, train
from .client import CropSakshiClient
from .config import Settings
from .extract import ParcelGeom, extract_scene
from .phenology import compute

log = logging.getLogger("cropsakshi_ml")
PRE_SEASON_DAYS = 30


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
    except Exception as e:  # record the failure, then re-raise for the caller
        client.finish_job(job["id"], False, error=f"{type(e).__name__}: {e}\n{traceback.format_exc(limit=3)}")
        raise
    client.finish_job(job["id"], True, result=result)
    return result | {"jobId": job["id"]}


def ingest(settings: Settings, client: CropSakshiClient, season_id: str, village_ids: list[str] | None,
           until: date | None = None, reprocess: bool = False) -> dict:
    """Find Sentinel-2 scenes for the season, compute parcel statistics, store them.
    Already-stored scene/parcel pairs are skipped unless reprocess=True (e.g. after an extraction fix)."""
    season = _season(client, season_id)
    start = date.fromisoformat(season["startDate"]) - timedelta(days=PRE_SEASON_DAYS)
    end = min(date.fromisoformat(season["endDate"]), until or date.today())
    params = {"seasonId": season_id, "villageIds": village_ids, "from": start.isoformat(), "to": end.isoformat(),
              "reprocess": reprocess}

    def body() -> dict:
        parcels = client.parcels(village_ids)
        if not parcels:
            return {"parcels": 0, "scenes": 0, "features": 0}
        done = set() if reprocess else {(f["sceneId"], f["parcelId"]) for f in client.series(season_id, [p["id"] for p in parcels])}
        sites = clusters(parcels)
        found, processed, written, failed, failed_sites = 0, 0, 0, [], []
        observations: dict[str, str] = {}
        for n, site in enumerate(sites, 1):
            aoi = _aoi(site)
            geoms = [ParcelGeom(p["id"], p["geojson"]) for p in site]
            try:
                scenes = stac.search_scenes(settings.stac_url, settings.stac_collection, aoi, start, end, settings.max_scene_cloud_pct)
            except Exception as e:  # catalogue unreachable for this site: skip it, a re-run resumes
                log.warning("site %d search failed: %s", n, e)
                failed_sites.append(n)
                continue
            todo = [s for s in scenes if any((s.scene_id, p.parcel_id) not in done for p in geoms)]
            found += len(scenes)
            log.info("site %d/%d: %d parcels, %d scenes, %d to process", n, len(sites), len(site), len(scenes), len(todo))
            with ThreadPoolExecutor(max_workers=settings.workers) as pool:
                futures = {pool.submit(extract_scene, s, geoms, aoi): s for s in todo}
                for fut in as_completed(futures):
                    scene = futures[fut]
                    try:
                        rows = fut.result()
                    except Exception as e:  # one bad scene must not sink the season
                        log.warning("scene %s failed: %s", scene.scene_id, e)
                        failed.append(scene.scene_id)
                        continue
                    if scene.scene_id not in observations:
                        observations[scene.scene_id] = client.upsert_observation({
                            "sourceCode": "S2_L2A", "sceneId": scene.scene_id, "acquiredAt": scene.acquired_at.isoformat(),
                            "cloudCoverPct": None if scene.cloud_cover_pct is None else round(float(scene.cloud_cover_pct), 2),
                            "footprint": scene.footprint, "assetUri": scene.bands["nir"].href.rsplit("/", 1)[0],
                            "metadata": {"tile": scene.tile, "processingBaseline": scene.processing_baseline, "stac": settings.stac_url},
                        })
                    if rows:
                        written += client.write_features([r | {"observationId": observations[scene.scene_id]} for r in rows])
                    processed += 1
        return {"parcels": len(parcels), "sites": len(sites), "scenesFound": found, "scenesProcessed": processed,
                "scenesFailed": failed[:50], "sitesFailed": failed_sites, "features": written}

    return _job(client, "FEATURE_EXTRACTION", params, body)


def predict(settings: Settings, client: CropSakshiClient, season_id: str, village_ids: list[str] | None,
            cutoff: date | None = None, model=None) -> dict:
    season = _season(client, season_id)
    start, end = date.fromisoformat(season["startDate"]), date.fromisoformat(season["endDate"])
    cutoff = min(cutoff or date.today(), end)
    model = model or classify.load_model(settings.model_dir)
    client.register_model({
        "name": model.meta.name, "version": model.meta.version, "algorithm": model.meta.algorithm,
        "cropClasses": list(model.meta.classes), "isExperimental": model.meta.experimental, "artifactUri": None,
        "trainingData": None if isinstance(model, classify.TrainedModel) else "None: expert rules, not trained or validated",
        "metrics": None,
    })
    params = {"seasonId": season_id, "villageIds": village_ids, "cutoff": cutoff.isoformat(),
              "model": f"{model.meta.name}:{model.meta.version}"}

    def body() -> dict:
        parcels = client.parcels(village_ids)
        by_parcel: dict[str, list[dict]] = defaultdict(list)
        for f in client.series(season_id, [p["id"] for p in parcels]):
            by_parcel[f["parcelId"]].append(f)
        records = [classify.decide(model, compute(by_parcel.get(p["id"], []), start, end, cutoff), parcel_id=p["id"],
                                   season_id=season_id, cutoff=cutoff, is_illustrative=bool(p["isDemo"]))
                   for p in parcels]
        if not records:
            return {"parcels": 0}
        res = client.write_predictions(records)
        by_status: dict[str, int] = defaultdict(int)
        by_crop: dict[str, int] = defaultdict(int)
        for r in records:
            by_status[r["statusCode"]] += 1
            if r["cropCode"]:
                by_crop[r["cropCode"]] += 1
        return {"parcels": len(parcels), "written": res["written"], "reviewTasksCreated": res["reviewTasksCreated"],
                "byStatus": dict(by_status), "byCrop": dict(by_crop)}

    return _job(client, "PREDICTION", params, body)


def train_model(settings: Settings, client: CropSakshiClient, season_ids: list[str] | None = None,
                include_farmer_confirmed: bool = False) -> dict:
    seasons = {s["id"]: (date.fromisoformat(s["startDate"]), date.fromisoformat(s["endDate"]))
               for s in client.seasons(active_only=False)}
    labels = client.labels(season_ids, include_farmer_confirmed)
    series_by_season: dict[str, dict[str, list[dict]]] = defaultdict(lambda: defaultdict(list))
    by_season: dict[str, set[str]] = defaultdict(set)
    for lab in labels:
        by_season[lab["seasonId"]].add(lab["parcelId"])
    for sid, ids in by_season.items():
        for f in client.series(sid, sorted(ids)):
            series_by_season[sid][f["parcelId"]].append(f)
    ts = train.build_training_set(labels, series_by_season, seasons)
    est, meta, metrics = train.train(ts)  # raises NotEnoughLabels with an explanation
    path = train.save(est, meta, metrics, settings.model_dir)
    model = client.register_model({
        "name": meta.name, "version": meta.version, "algorithm": meta.algorithm, "cropClasses": list(meta.classes),
        "isExperimental": meta.experimental, "artifactUri": path.name, "metrics": metrics,
        "trainingData": f"{len(ts.y)} field-verified parcels" + (" incl. farmer-confirmed" if include_farmer_confirmed else ""),
    })
    return {"model": model, "path": str(path), "metrics": metrics}
