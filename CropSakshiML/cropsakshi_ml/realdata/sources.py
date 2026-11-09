"""Readers for the open datasets used by the real-data pilot. Pure functions over local files; nothing is sent anywhere.

* Survey of India village boundaries for Telangana (National Water Data Portal), projected LCC -> WGS84
* "10,000 Crop Field Boundaries across India" (Zenodo 7315090, CC-BY-4.0), already WGS84
* Mandal-wise crop areas (data.telangana.gov.in), CSV per district / season / year
"""
from __future__ import annotations

import csv
import difflib
import re
from collections import defaultdict
from dataclasses import dataclass
from pathlib import Path

import numpy as np
import shapefile  # pyshp
import shapely
from pyproj import CRS, Transformer
from shapely.geometry import shape
from shapely.strtree import STRtree

FIELDS_SOURCE = "Zenodo 7315090 - 10,000 Crop Field Boundaries across India (CC-BY-4.0)"
VILLAGES_SOURCE = "Survey of India village boundaries via National Water Data Portal"
STATS_SOURCE = "Telangana Open Data - mandal-wise crop areas"


@dataclass
class Village:
    soi_id: str
    name: str
    mandal: str
    mandal_code: str
    district: str
    district_code: str
    geom: shapely.Geometry

    @property
    def code(self) -> str:
        return f"SOI-V-{self.soi_id}"


def district_code(dtcode: str) -> str:
    return f"SOI-D-{dtcode}"


def mandal_code(sdcode: str) -> str:
    return f"SOI-M-{sdcode}"


def read_villages(shp: Path) -> list[Village]:
    reader = shapefile.Reader(str(shp))
    to_wgs = Transformer.from_crs(CRS.from_wkt(shp.with_suffix(".prj").read_text()), "EPSG:4326", always_xy=True)
    fn = lambda xy: np.column_stack(to_wgs.transform(xy[:, 0], xy[:, 1]))
    out = []
    for sr in reader.iterShapeRecords():
        r = sr.record.as_dict()
        g = shapely.make_valid(shapely.transform(shape(sr.shape.__geo_interface__), fn))
        out.append(Village(str(r["id"]), (r["village"] or "").strip().title(), (r["subdistric"] or "").strip().title(),
                           mandal_code(str(r["sdcode"])), (r["district"] or "").strip().title(),
                           district_code(str(r["dtcode"])), g))
    return out


def read_fields(shp: Path) -> list[tuple[int, shapely.Geometry, float]]:
    """(field index, polygon in WGS84, published area attribute)."""
    reader = shapefile.Reader(str(shp))
    return [(i, shape(sr.shape.__geo_interface__), float(sr.record["area"])) for i, sr in enumerate(reader.iterShapeRecords())]


def locate(fields, villages: list[Village]) -> dict[int, Village]:
    """Field index -> village containing the field's representative point."""
    tree = STRtree([v.geom for v in villages])
    found = {}
    for i, g, _ in fields:
        c = g.representative_point()
        for j in tree.query(c):
            if villages[j].geom.contains(c):
                found[i] = villages[j]
                break
    return found


# ---------------------------------------------------------------- official statistics
CROP_MAP = {"paddy": "PADDY", "cotton": "COTTON", "maize": "MAIZE", "redgram": "REDGRAM", "red gram": "REDGRAM",
            "groundnut": "GROUNDNUT", "soyabean": "SOYBEAN", "soybean": "SOYBEAN", "chillies": "CHILLI", "chilli": "CHILLI"}
SEASON_MAP = {"kharif": "KHARIF", "rabi": "RABI"}


def _norm(name: str) -> str:
    """Spelling-tolerant key: transliterations of the same Telugu name vary (Sulthanabad / Sultanabad)."""
    n = re.sub(r"[^a-z]", "", name.lower())
    for a, b in (("th", "t"), ("dh", "d"), ("ee", "i"), ("oo", "u"), ("w", "v"), ("aa", "a"), ("pally", "palli"), ("pet", "peta")):
        n = n.replace(a, b)
    return n


def match_mandals(stat_names: set[str], villages: list[Village], district: str) -> dict[str, str | None]:
    """Official mandal name -> SOI mandal code within the same district (None if no confident match)."""
    soi = {v.mandal: v.mandal_code for v in villages if _norm(v.district) == _norm(district)}
    keys = {_norm(n): code for n, code in soi.items()}
    out = {}
    for name in stat_names:
        k = _norm(name)
        if k in keys:
            out[name] = keys[k]
            continue
        close = difflib.get_close_matches(k, list(keys), n=1, cutoff=0.82)
        out[name] = keys[close[0]] if close else None
    return out


def agri_year(year: str) -> str:
    """'2018-2019' -> '2018-19'."""
    a, _, b = year.strip().partition("-")
    return f"{a}-{b[-2:]}" if b else year.strip()


def read_official(csv_paths: list[Path], villages: list[Village], source_url: str | None = None) -> tuple[list[dict], dict]:
    rows, names = [], defaultdict(set)
    raw = []
    for path in csv_paths:
        with open(path, encoding="utf-8-sig") as f:
            for r in csv.DictReader(f):
                raw.append((path, r))
                names[r["districtName"].strip()].add(r["mandalName"].strip())
    matches = {d: match_mandals(ms, villages, d) for d, ms in names.items()}
    dcodes = {_norm(v.district): v.district_code for v in villages}
    negatives = 0

    def num(x: str | None) -> float | None:
        """Published residual rows ('Other pulses' etc.) sometimes carry tiny negative values; store them as missing."""
        nonlocal negatives
        x = (x or "").strip()
        if x in ("", "-", "NA"):
            return None
        v = float(x)
        if v < 0:
            negatives += 1
            return None
        return round(v, 2)

    for path, r in raw:
        d, m, crop = r["districtName"].strip(), r["mandalName"].strip(), r["crop"].strip()
        season = SEASON_MAP.get(r["season"].strip().lower())
        if not season:
            continue
        rows.append({
            "seasonTypeCode": season, "agriYear": agri_year(r["year"]), "districtName": d, "mandalName": m, "cropName": crop,
            "cropCode": CROP_MAP.get(crop.lower()), "districtCode": dcodes.get(_norm(d)), "mandalCode": matches[d].get(m),
            "normalAreaHa": num(r.get("normalAreaSown")), "actualAreaHa": num(r.get("actualAreaSown")),
            "source": f"{STATS_SOURCE} ({path.name})", "sourceUrl": source_url,
        })
    unmatched = sorted({(d, m) for d, ms in matches.items() for m, c in ms.items() if c is None})
    return rows, {"rows": len(rows), "unmatchedMandals": unmatched, "negativeValuesSetMissing": negatives}
