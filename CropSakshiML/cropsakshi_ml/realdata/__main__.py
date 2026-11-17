"""Real-data pilot loader.  python -m cropsakshi_ml.realdata <step> [...]

Steps (run in this order; each is idempotent):
  geography   Survey of India districts + mandals (all of Telangana) and the villages we need
  fields      research field boundaries -> land parcels (source RESEARCH_FIELD, never cadastral)
  stats       official mandal-wise crop areas (Telangana Open Data CSVs)
  pilot       wall-to-wall satellite area estimate for pilot mandals -> area_estimate
  insurance   SIMULATED insurance declarations for the research fields
  zindi-files real labelled Telangana fields (Zindi Telangana Crop Health Challenge, Kharif 2023) -> upload files for
              the web UI (parcels GeoJSON + past crop records CSV, full and STARTER) in data/demo_upload/; needs
              data/zindi_tchc/Train.csv and data/demo_upload/01_villages_telangana.geojson (see zindi.py)
  zindi-rabi-files  the same for Rabi 2023-24: a ~1,500-field sample of whole villages (files 10 and 11)

Default file locations are the repo's gitignored data/ folder (see docs/FLOWS.md for the download sources).
"""
from __future__ import annotations

import argparse
import json
import logging
import sys
from collections import defaultdict
from datetime import date
from pathlib import Path

import shapely
from shapely.geometry import mapping

from .. import classify
from ..client import CropSakshiClient
from ..config import Settings
from . import grid, simulate, sources, zindi

DATA = Path(__file__).resolve().parents[3] / "data"
VILLAGES = DATA / "telangana_villages/extracted/vb_soi_ts.shp"
FIELDS = DATA / "fields_india_10k/india_10k_fields.shp"
STATS = DATA / "telangana_crop_areas"
STATS_URL = "https://data.telangana.gov.in"
ZINDI = DATA / "zindi_tchc/Train.csv"
UPLOAD = DATA / "demo_upload"
PILOT_DISTRICT = "Peddapalli"
PILOT_MANDALS = ["Sulthanabad", "Manthani"]
log = logging.getLogger("cropsakshi_ml.realdata")


def _gj(g: shapely.Geometry, tolerance: float) -> dict:
    return mapping(shapely.simplify(g, tolerance, preserve_topology=True))


def _chunks(xs: list, n: int):
    for i in range(0, len(xs), n):
        yield xs[i:i + n]


def _pilot_mandal_codes(villages: list[sources.Village], names: list[str]) -> dict[str, str]:
    m = sources.match_mandals(set(names), villages, PILOT_DISTRICT)
    missing = [n for n, c in m.items() if c is None]
    if missing:
        raise SystemExit(f"Pilot mandals not found in Survey of India layer: {missing}")
    return m


def step_geography(client: CropSakshiClient, villages: list[sources.Village]) -> dict:
    fields = sources.read_fields(FIELDS)
    located = sources.locate(fields, villages)
    pilot = set(_pilot_mandal_codes(villages, PILOT_MANDALS).values())
    keep = {v.code: v for v in located.values()} | {v.code: v for v in villages if v.mandal_code in pilot}

    by_mandal, by_district = defaultdict(list), defaultdict(list)
    meta_m, meta_d = {}, {}
    for v in villages:
        by_mandal[v.mandal_code].append(v.geom)
        meta_m[v.mandal_code] = (v.mandal, v.district_code)
        meta_d[v.district_code] = v.district
    mandal_geom = {c: shapely.union_all(gs) for c, gs in by_mandal.items()}
    for c, (_, d) in meta_m.items():
        by_district[d].append(mandal_geom[c])
    districts = [{"code": c, "name": n, "nameTe": None, "geojson": _gj(shapely.union_all(by_district[c]), 0.002)} for c, n in meta_d.items()]
    mandals = [{"code": c, "districtCode": d, "name": n, "nameTe": None, "geojson": _gj(mandal_geom[c], 0.0005)} for c, (n, d) in meta_m.items()]
    vrows = [{"code": v.code, "mandalCode": v.mandal_code, "name": v.name, "nameTe": None, "geojson": _gj(v.geom, 0.00005)} for v in keep.values()]
    client.post("geography/import", {"districts": districts, "mandals": [], "villages": []})
    for part in _chunks(mandals, 100):
        client.post("geography/import", {"districts": [], "mandals": part, "villages": []})
    for part in _chunks(vrows, 300):
        client.post("geography/import", {"districts": [], "mandals": [], "villages": part})
    return {"districts": len(districts), "mandals": len(mandals), "villages": len(vrows),
            "fieldVillages": len({v.code for v in located.values()}), "pilotMandals": sorted(pilot)}


def step_fields(client: CropSakshiClient, villages: list[sources.Village]) -> dict:
    fields = sources.read_fields(FIELDS)
    located = sources.locate(fields, villages)
    rows = [{"villageCode": located[i].code, "surveyNumber": f"RF-{i}", "subdivision": None, "geojson": mapping(g),
             "sourceCode": "RESEARCH_FIELD", "sourceReference": f"zenodo:7315090#{i}", "sourceVersion": "zenodo-7315090",
             "recordedAreaHa": None} for i, g, _ in fields if i in located]
    total = {"inserted": 0, "updated": 0, "outsideVillage": 0, "repairedGeometry": 0}
    for part in _chunks(rows, 200):
        r = client.post("parcel/import", part)
        for k in total:
            total[k] += r[k]
    return {"fieldsInTelangana": len(rows)} | total


def step_stats(client: CropSakshiClient, villages: list[sources.Village]) -> dict:
    paths = sorted(STATS.glob("*.csv"))
    rows, report = sources.read_official(paths, villages, STATS_URL)
    for part in _chunks(rows, 2000):
        client.post("stats/official/import", part)
    return report | {"files": [p.name for p in paths]}


def _season(client: CropSakshiClient, agri_year: str, code: str = "KHARIF") -> dict:
    for s in client.seasons(active_only=False):
        if s["agriYear"] == agri_year and s["seasonCode"] == code:
            return s
    raise SystemExit(f"Season {code} {agri_year} not found")


def step_pilot(settings: Settings, client: CropSakshiClient, villages: list[sources.Village], agri_year: str,
               mandal_names: list[str], cell_m: int) -> dict:
    season = _season(client, agri_year)
    start, end = date.fromisoformat(season["startDate"]), date.fromisoformat(season["endDate"])
    model = classify.RulesModel()
    client.register_model({"name": model.meta.name, "version": model.meta.version, "algorithm": model.meta.algorithm,
                           "cropClasses": list(model.meta.classes), "isExperimental": True, "artifactUri": None,
                           "trainingData": "None: expert rules, not trained or validated", "metrics": None})
    codes = _pilot_mandal_codes(villages, mandal_names)
    out = {}
    for name, code in codes.items():
        geom = shapely.union_all([v.geom for v in villages if v.mandal_code == code])
        params = {"mandal": name, "mandalCode": code, "season": f"KHARIF {agri_year}", "cellM": cell_m, "cropland": "ESA WorldCover 2021",
                  "model": f"{model.meta.name}:{model.meta.version}"}
        job = client.start_job("PREDICTION", params)
        try:
            res = grid.estimate(settings, geom, start, end, model, cell_m)
            rows = [{"cropCode": c, "harvestWeek": None, "estimatedHa": round(ha, 2)} for c, ha in res.crop_ha.items()]
            rows += [{"cropCode": c, "harvestWeek": w.isoformat(), "estimatedHa": round(ha, 2)} for (c, w), ha in res.weekly_ha.items()]
            written = client.post("stats/area-estimate/write", {
                "seasonId": season["id"], "mandalCode": code, "method": f"S2+S1 grid {cell_m} m + WorldCover cropland + phenology rules",
                "modelName": model.meta.name, "modelVersion": model.meta.version, "cellsTotal": res.cells_total,
                "cellsInsufficient": res.cells_insufficient, "cellSizeM": cell_m, "jobId": job["id"], "rows": rows})
            summary = {"cropHa": {k: round(v) for k, v in sorted(res.crop_ha.items(), key=lambda kv: -kv[1])},
                       "cellsCropland": res.cells_total, "cellsNotCropland": res.cells_not_cropland,
                       "cellsInsufficient": res.cells_insufficient, "scenes": res.scenes_used, "radarScenes": res.radar_scenes, "tile": res.tile, "runId": written["runId"]}
            client.finish_job(job["id"], True, result=summary)
        except Exception as e:
            client.finish_job(job["id"], False, error=f"{type(e).__name__}: {e}")
            raise
        out[name] = summary
        log.info("%s: %s", name, summary)
    return out


def step_insurance(client: CropSakshiClient, agri_year: str) -> dict:
    season = _season(client, agri_year)
    parcels = [p for p in client.parcels(None) if p["surveyNumber"].startswith("RF-")]
    latest, offset = {}, 0
    while True:
        page = client.paged("parcel/search", {"seasonId": season["id"]}, {}, 500, offset)
        for s in page["payload"]:
            latest[s["id"]] = {"cropCode": s.get("predictedCropCode")}
        if not page["hasNextPage"]:
            break
        offset += 500
    rows, injected = simulate.declarations(parcels, latest, season["id"])
    for part in _chunks(rows, 1000):
        client.post("insurance/import", part)
    return {"declarations": len(rows), "injected": injected}


def main(argv: list[str] | None = None) -> int:
    ap = argparse.ArgumentParser(prog="cropsakshi_ml.realdata")
    ap.add_argument("step", choices=["geography", "fields", "stats", "pilot", "insurance", "zindi-files", "zindi-rabi-files"])
    ap.add_argument("--agri-year", default=None, help="pilot default 2018-19, insurance default 2026-27")
    ap.add_argument("--mandal", action="append", help=f"pilot mandal in {PILOT_DISTRICT} (repeatable)")
    ap.add_argument("--cell", type=int, default=100, help="grid cell size in metres (multiple of 10)")
    args = ap.parse_args(argv)
    logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")
    for noisy in ("httpx", "rasterio"):
        logging.getLogger(noisy).setLevel(logging.WARNING)

    if args.step == "zindi-rabi-files":  # offline: Rabi 2023-24 sample for the Rabi early-season models
        print(json.dumps(zindi.write_rabi_sample(ZINDI, UPLOAD / "01_villages_telangana.geojson", UPLOAD), indent=2))
        return 0
    if args.step == "zindi-files":  # offline: no backend needed
        print(json.dumps(zindi.write_upload_files(ZINDI, UPLOAD / "01_villages_telangana.geojson", UPLOAD), indent=2))
        return 0

    settings = Settings()
    client = CropSakshiClient(settings.api_url, settings.username, settings.require_password())
    try:
        villages = sources.read_villages(VILLAGES) if args.step in ("geography", "fields", "stats", "pilot") else []
        if args.step == "geography":
            out = step_geography(client, villages)
        elif args.step == "fields":
            out = step_fields(client, villages)
        elif args.step == "stats":
            out = step_stats(client, villages)
        elif args.step == "pilot":
            out = step_pilot(settings, client, villages, args.agri_year or "2018-19", args.mandal or PILOT_MANDALS, args.cell)
        else:
            out = step_insurance(client, args.agri_year or "2026-27")
    finally:
        client.close()
    print(json.dumps(out, indent=2, default=str))
    return 0


if __name__ == "__main__":
    sys.exit(main())
