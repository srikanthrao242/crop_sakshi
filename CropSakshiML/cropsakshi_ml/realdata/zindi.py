"""Real labelled Telangana fields for training: the Telangana Crop Health Challenge data (Zindi, 2024; licence
CC-BY-SA 4.0 as stated on the competition page; attribution: Zindi / GIZ / ADeX Telangana).

Train.csv has one row per farm: crop, sowing and harvest dates, season (Kharif / Rabi), district, mandal and the field
boundary (WKT, WGS84). The crop-health column (Healthy / Pests / ...) is NOT used.

The dates are messy (rows marked Kharif sown in January, harvests a year after sowing), so a row is used only when it
is consistent with the season it claims:
  * Kharif 2023-24: sown 15 May - 31 Aug 2023 and harvested 60-240 days later.
  * Rabi 2023-24:   sown 15 Sep 2023 - 31 Jan 2024 and harvested 60-240 days later. The Rabi season runs 1 Oct - 31 Mar
    (Telangana's Rabi calendar), so early-season models count days from 1 Oct like the farmers' sowing does.
  * Rabi rows labelled Cotton are left out: cotton is a Kharif crop in Telangana (sown Jun-Jul, picked Oct-Jan), and a
    Rabi "cotton" sown in Oct-Dec and harvested by March is not a cotton season; they are most likely mis-recorded.

The fields are imported as RESEARCH_FIELD parcels (survey number ZT-<FarmID>, not cadastral) in the Survey of India
village that contains them, and their crops as past crop records (source RECORD) for that season. Records are a
weaker label than an officer's visit: the trainer learns from them only with --include-records, and they never count
towards the release gate, so a model trained on them stays experimental.
"""
from __future__ import annotations

import csv
from collections import Counter
from dataclasses import dataclass
from datetime import date, datetime
from pathlib import Path

import shapely
import shapely.wkt
from shapely.geometry import mapping

SOURCE_REFERENCE = "Zindi Telangana Crop Health Challenge 2024, Train.csv (CC-BY-SA 4.0)"
SOURCE_VERSION = "zindi-tchc-2024"
CROPS = {"Paddy": "PADDY", "Cotton": "COTTON", "Maize": "MAIZE", "Red Gram": "REDGRAM", "Chillies": "CHILLI",
         "Groundnut": "GROUNDNUT", "Bengal Gram": "BENGALGRAM"}   # BENGALGRAM: add it in Administration -> Dictionaries (Crop)
NOT_IN_SEASON = {("RABI", "COTTON")}   # see the module note
SEASONS = {  # season code -> (agri year, season start, season end, sowing window)
    "KHARIF": ("2023-24", date(2023, 6, 1), date(2023, 11, 30), (date(2023, 5, 15), date(2023, 8, 31))),
    "RABI": ("2023-24", date(2023, 10, 1), date(2024, 3, 31), (date(2023, 9, 15), date(2024, 1, 31))),
}
MIN_DAYS, MAX_DAYS = 60, 240


@dataclass
class Farm:
    farm_id: str
    crop: str
    season: str
    sowing: date
    harvest: date
    district: str
    mandal: str
    geom: shapely.Geometry


def _d(s: str) -> date:
    return datetime.strptime(s.split()[0], "%Y-%m-%d").date()


def read(path: Path, seasons: tuple[str, ...] = ("KHARIF",)) -> tuple[list[Farm], dict]:
    farms, why = [], Counter()
    with open(path, newline="", encoding="utf-8") as fh:
        for r in csv.DictReader(fh):
            season = r["Season"].strip().upper()
            if season not in seasons:
                why["other season"] += 1
                continue
            crop = CROPS.get(r["Crop"].strip())
            if crop is None:
                why[f"crop not in dictionary ({r['Crop'].strip()})"] += 1
                continue
            if (season, crop) in NOT_IN_SEASON:
                why[f"{crop.lower()} is not a {season.lower()} crop"] += 1
                continue
            try:
                sow, har = _d(r["SDate"]), _d(r["HDate"])
            except ValueError:
                why["unreadable date"] += 1
                continue
            lo, hi = SEASONS[season][3]
            if not (lo <= sow <= hi):
                why["sowing date outside the season"] += 1
                continue
            if not (MIN_DAYS <= (har - sow).days <= MAX_DAYS):
                why["implausible sowing-to-harvest gap"] += 1
                continue
            g = shapely.make_valid(shapely.wkt.loads(r["geometry"]))
            if g.geom_type == "GeometryCollection":
                g = shapely.union_all([p for p in g.geoms if p.geom_type in ("Polygon", "MultiPolygon")])
            if g.is_empty or g.geom_type not in ("Polygon", "MultiPolygon"):
                why["bad geometry"] += 1
                continue
            farms.append(Farm(r["FarmID"].strip(), crop, season, sow, har, r["District"].strip(), r["Sub-District"].strip(), g))
    return farms, dict(why)


def survey_number(f: Farm) -> str:
    return f"ZT-{f.farm_id}"


def write_upload_files(train_csv: Path, villages_geojson: Path, out_dir: Path, starter_min_per_crop: int = 30,
                       starter_min_villages: int = 8) -> dict:
    """Upload files for the web UI (Geography -> Land parcels, Past crop records), full and STARTER versions.

    Fields are placed in the village (from the Geography -> Villages upload file, LGD codes) that contains them. The
    starter set takes the villages with most fields until every crop has >= starter_min_per_crop fields, so the
    satellite update for training finishes in a reasonable time."""
    import json
    from collections import defaultdict
    from shapely.geometry import shape
    from shapely.strtree import STRtree

    farms, skipped = read(train_csv)
    vf = json.loads(villages_geojson.read_text())["features"]
    geoms = [shape(f["geometry"]) for f in vf]
    tree = STRtree(geoms)
    village: dict[str, dict] = {}
    for f in farms:
        c = f.geom.representative_point()
        for j in tree.query(c):
            if geoms[j].contains(c):
                village[f.farm_id] = vf[j]["properties"]
                break
    located = [f for f in farms if f.farm_id in village]

    by_village: dict[str, list[Farm]] = defaultdict(list)
    for f in located:
        by_village[village[f.farm_id]["village_code"]].append(f)
    crops = sorted({f.crop for f in located})
    keep, counts = set(), Counter()
    for code in sorted(by_village, key=lambda c: -len(by_village[c])):
        keep.add(code)
        counts.update(f.crop for f in by_village[code])
        if len(keep) >= starter_min_villages and all(counts[c] >= starter_min_per_crop for c in crops):
            break

    out_dir.mkdir(parents=True, exist_ok=True)

    def write(fs: list[Farm], parcels: str, records: str) -> None:
        feats = [{"type": "Feature", "geometry": mapping(f.geom), "properties": {
            "village_code": village[f.farm_id]["village_code"], "village_name": village[f.farm_id]["village_name"],
            "survey_number": survey_number(f), "subdivision": "", "recorded_area_ha": None,
            "source_reference": f"zindi:tchc#{f.farm_id}"}} for f in fs]
        (out_dir / parcels).write_text(json.dumps({"type": "FeatureCollection", "features": feats}))
        with open(out_dir / records, "w", newline="") as fh:
            w = csv.writer(fh)
            w.writerow(["season", "agri_year", "village_code", "survey_number", "subdivision", "crop", "area_ha", "sowing_date", "recorded_by"])
            for f in fs:
                w.writerow([f.season, SEASONS[f.season][0], village[f.farm_id]["village_code"], survey_number(f), "", f.crop, "",
                            f.sowing.isoformat(), "Survey"])

    starter = [f for f in located if village[f.farm_id]["village_code"] in keep]
    write(located, "03_parcels_zindi_kharif2023.geojson", "04_crop_records_zindi_kharif2023.csv")
    write(starter, "03b_parcels_zindi_kharif2023_STARTER.geojson", "04b_crop_records_zindi_kharif2023_STARTER.csv")
    return {"usableRows": len(farms), "rowsNotUsed": skipped, "located": len(located),
            "villages": len(by_village), "crops": dict(Counter(f.crop for f in located)),
            "starter": {"fields": len(starter), "villages": len(keep), "crops": dict(Counter(f.crop for f in starter))}}


def write_rabi_sample(train_csv: Path, villages_geojson: Path, out_dir: Path, target: int = 1500, per_crop: int = 200) -> dict:
    """Rabi 2023-24 upload files for the web UI: a sample of whole villages (densest first, then the ones that add the
    scarcest crop) until every Rabi crop has >= per_crop fields or the sample reaches `target` fields. Whole villages
    keep the satellite update fast (nearby fields share images) and keep village-grouped validation honest."""
    import json
    from collections import defaultdict
    from shapely.geometry import shape
    from shapely.strtree import STRtree

    farms, skipped = read(train_csv, ("RABI",))
    vf = json.loads(villages_geojson.read_text())["features"]
    geoms = [shape(f["geometry"]) for f in vf]
    tree = STRtree(geoms)
    village: dict[str, dict] = {}
    for f in farms:
        c = f.geom.representative_point()
        for j in tree.query(c):
            if geoms[j].contains(c):
                village[f.farm_id] = vf[j]["properties"]
                break
    located = [f for f in farms if f.farm_id in village]
    by_village: dict[str, list[Farm]] = defaultdict(list)
    for f in located:
        by_village[village[f.farm_id]["village_code"]].append(f)
    crops = sorted({f.crop for f in located})
    keep: list[str] = []
    counts: Counter = Counter()
    left = set(by_village)
    while left and sum(counts.values()) < target and not all(counts[c] >= per_crop for c in crops):
        short = [c for c in crops if counts[c] < per_crop]
        best = max(left, key=lambda v: (sum(1 for f in by_village[v] if f.crop in short), len(by_village[v]), v))
        left.remove(best)
        keep.append(best)
        counts.update(f.crop for f in by_village[best])
    sample = [f for f in located if village[f.farm_id]["village_code"] in set(keep)]

    out_dir.mkdir(parents=True, exist_ok=True)
    feats = [{"type": "Feature", "geometry": mapping(f.geom), "properties": {
        "village_code": village[f.farm_id]["village_code"], "village_name": village[f.farm_id]["village_name"],
        "survey_number": survey_number(f), "subdivision": "", "recorded_area_ha": None,
        "source_reference": f"zindi:tchc#{f.farm_id}"}} for f in sample]
    (out_dir / "10_parcels_zindi_rabi2023_SAMPLE.geojson").write_text(json.dumps({"type": "FeatureCollection", "features": feats}))
    with open(out_dir / "11_crop_records_zindi_rabi2023_SAMPLE.csv", "w", newline="") as fh:
        w = csv.writer(fh)
        w.writerow(["season", "agri_year", "village_code", "survey_number", "subdivision", "crop", "area_ha", "sowing_date", "recorded_by"])
        for f in sample:
            w.writerow([f.season, SEASONS[f.season][0], village[f.farm_id]["village_code"], survey_number(f), "", f.crop, "",
                        f.sowing.isoformat(), "Survey"])
    return {"usableRows": len(farms), "rowsNotUsed": skipped, "located": len(located), "villagesAll": len(by_village),
            "sample": {"fields": len(sample), "villages": len(keep), "districts": dict(Counter(f.district for f in sample)),
                       "crops": dict(Counter(f.crop for f in sample))}}
