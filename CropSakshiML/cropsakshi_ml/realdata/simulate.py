"""SIMULATED insurance declarations for demonstrating the insurance-integrity flow.

No real insurance data is used. Declarations are generated from the parcels' own predictions with deliberate,
known errors injected, so the check can be shown catching them. Every row is stored with is_simulated = true and
source 'SIMULATED'. Never present these as real claims.
"""
from __future__ import annotations

import random
from datetime import date

COMMON = ["PADDY", "COTTON", "MAIZE", "REDGRAM"]


def declarations(parcels: list[dict], latest: dict[str, dict], season_id: str, *, seed: int = 7,
                 wrong_crop_rate: float = 0.12, inflated_area_rate: float = 0.08, declared_on: date = date(2026, 7, 31)) -> tuple[list[dict], dict]:
    """parcels: ml/parcels rows; latest: parcelId -> {cropCode, ...} (latest prediction). Returns rows + what was injected."""
    rng = random.Random(seed)
    rows, injected = [], {"wrongCrop": [], "inflatedArea": [], "declaredOnFallow": [], "noPredictionYet": []}
    for n, p in enumerate(sorted(parcels, key=lambda x: x["id"]), 1):
        area = float(p.get("areaHa") or 0)
        if area <= 0:
            continue
        predicted = (latest.get(p["id"]) or {}).get("cropCode")
        ref = f"SIM-K2026-{n:05d}"
        if predicted is None:
            crop = rng.choice(COMMON)  # nothing to compare against yet: the check will say UNVERIFIED
            injected["noPredictionYet"].append(ref)
        elif predicted == "FALLOW":
            crop = rng.choice(["PADDY", "COTTON"])  # a claim on land that never turned green
            injected["declaredOnFallow"].append(ref)
        elif rng.random() >= wrong_crop_rate:
            crop = predicted if predicted in COMMON else "PADDY"
        else:
            crop = rng.choice([c for c in COMMON if c != predicted])
            injected["wrongCrop"].append(ref)
        insured = area
        if rng.random() < inflated_area_rate:
            insured = round(area * rng.uniform(1.3, 2.0), 4)
            injected["inflatedArea"].append(ref)
        rows.append({
            "seasonId": season_id, "parcelId": p["id"], "scheme": "PMFBY (simulated)", "externalRef": ref,
            "insuredName": f"Simulated farmer {n}", "cropCode": crop, "insuredAreaHa": round(insured, 4),
            "sumInsured": None, "declaredOn": declared_on.isoformat(), "source": "SIMULATED", "isSimulated": True,
        })
    return rows, {k: len(v) for k, v in injected.items()}
