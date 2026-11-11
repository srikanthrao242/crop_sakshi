"""Synthetic NDVI/LSWI season curves for tests (shapes, not real data)."""
from __future__ import annotations

import math
from datetime import date, datetime, timedelta, timezone

START, END = date(2026, 6, 1), date(2026, 11, 30)


def bell(day: int, peak_day: int, peak: float, width: float, base: float = 0.18) -> float:
    return base + (peak - base) * math.exp(-((day - peak_day) / width) ** 2)


def curve(kind: str, step: int = 10, start_day: int = -20, end_day: int = 175) -> list[dict]:
    pts = []
    for day in range(start_day, end_day + 1, step):
        if kind == "paddy":
            ndvi = bell(day, 95, 0.80, 35, base=0.12)
            lswi = ndvi + 0.15 if 15 <= day <= 50 else ndvi - 0.25
            water = 0.4 if 15 <= day <= 45 else 0.0
        elif kind == "cotton":
            ndvi = bell(day, 125, 0.72, 55)
            lswi, water = ndvi - 0.3, 0.0
        elif kind == "maize":
            ndvi = bell(day, 75, 0.78, 25)
            lswi, water = ndvi - 0.3, 0.0
        elif kind == "fallow":
            ndvi = 0.20 + 0.04 * math.sin(day / 20)
            lswi, water = -0.1, 0.0
        else:
            raise ValueError(kind)
        pts.append({
            "acquiredAt": datetime.combine(START + timedelta(days=day), datetime.min.time(), timezone.utc).isoformat(),
            "sourceCode": "S2_L2A", "qualityOk": True, "validPixels": 80, "ndviMedian": round(ndvi, 4),
            "eviMean": round(ndvi * 0.8, 4), "extra": {"lswiMean": round(lswi, 4), "waterFraction": water},
            "sceneId": f"S2_{day}", "parcelId": "p",
        })
    return pts
