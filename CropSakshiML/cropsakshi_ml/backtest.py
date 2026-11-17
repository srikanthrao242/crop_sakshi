"""Early-season backtest: "how many weeks into the season can we name the crop, and how often is that answer right?"

Replays one season week by week using the satellite evidence already stored. For each weekly cutoff it rebuilds every
parcel's phenology from the images taken up to that date only (exactly what a run on that day would have seen) and
asks the model, then compares the answer with

* the end-of-season answer of the same model (does the early answer hold, and from which week?), and
* field labels where they exist (officer / supervisor verifications; farmer-confirmed crops and past records only
  if asked for, and reported separately because they are weaker).

It is read-only: nothing is written to the backend, no model is registered, no tasks are opened.

Two answers are recorded per parcel and week:
* gated   - what the production run would publish (INSUFFICIENT_DATA before MIN_SEASON_DAYS or too few clear scenes);
* ungated - the model's top crop on whatever evidence exists (at least one clear scene). This is what tells us whether
  the MIN_SEASON_DAYS gate is set at the right place; it is never shown to farmers or officers.
"""
from __future__ import annotations

from collections import Counter, defaultdict
from dataclasses import dataclass
from datetime import date, timedelta

from . import classify
from .phenology import MIN_SEASON_DAYS, Phenology, compute

FIELD_SOURCES = ("SUPERVISOR", "FIELD_OFFICER")


@dataclass
class Answer:
    status: str
    crop: str | None          # published answer (None when INSUFFICIENT_DATA)
    ungated: str | None       # model's answer on any evidence (None when no clear scene at all)
    clear_scenes: int


def _call(probs: dict[str, float]) -> str:
    """Top crop, or "A/B" when the second is within PREDICT_MIN_MARGIN (the result then says "too close")."""
    ranked = sorted(probs.items(), key=lambda kv: kv[1], reverse=True)
    if len(ranked) > 1 and ranked[0][1] - ranked[1][1] < classify.PREDICT_MIN_MARGIN:
        return f"{ranked[0][0]}/{ranked[1][0]}"
    return ranked[0][0]


def fits(answer: str | None, crop: str | None) -> bool:
    """A close call "COTTON/MAIZE" is not wrong for either crop: it is the model saying it cannot tell yet."""
    return bool(answer and crop) and bool(set(answer.split("/")) & set(crop.split("/")))


def _answer(model, ph: Phenology) -> Answer:
    ungated = _call(model.predict_proba(ph)) if ph.n_obs > 0 else None
    if not ph.sufficient:
        return Answer("INSUFFICIENT_DATA", None, ungated, ph.n_obs)
    rec = classify.decide(model, ph, parcel_id="", season_id="", cutoff=date.today(), is_illustrative=False)
    return Answer(rec["statusCode"], _call(rec["probabilities"]), ungated, ph.n_obs)


def _pct(a: int, b: int) -> float | None:
    return round(100.0 * a / b, 1) if b else None


def run(model, series_by_parcel: dict[str, list[dict]], parcel_ids: list[str], start: date, end: date,
        last: date, labels: dict[str, tuple[str, str]] | None = None, step_days: int = 7,
        sowing: dict[str, date] | None = None) -> dict:
    """labels: parcelId -> (cropCode, source). last: the latest cutoff to replay (usually min(today, season end))."""
    labels = labels or {}
    cutoffs: list[date] = []
    d = start + timedelta(days=step_days)
    while d < last:
        cutoffs.append(d)
        d += timedelta(days=step_days)
    cutoffs.append(last)

    answers: dict[str, list[Answer]] = {
        pid: [_answer(model, compute(series_by_parcel.get(pid, []), start, end, c, (sowing or {}).get(pid))) for c in cutoffs]
        for pid in parcel_ids
    }
    final = {pid: a[-1].crop or a[-1].ungated for pid, a in answers.items()}

    weeks = []
    for i, c in enumerate(cutoffs):
        row: dict = {"cutoff": c.isoformat(), "day": (c - start).days, "week": round((c - start).days / 7, 1)}
        now = [answers[pid][i] for pid in parcel_ids]
        published = [a for a in now if a.crop is not None]
        row["parcels"] = len(now)
        row["published"] = len(published)
        row["publishedPct"] = _pct(len(published), len(now))
        row["medianClearScenes"] = sorted(a.clear_scenes for a in now)[len(now) // 2] if now else 0
        row["byStatus"] = dict(Counter(a.status for a in now))
        with_any = [(pid, answers[pid][i]) for pid in parcel_ids if answers[pid][i].ungated and final[pid]]
        row["ungatedSameAsFinalPct"] = _pct(sum(fits(a.ungated, final[pid]) for pid, a in with_any), len(with_any))
        row["closeCalls"] = sum("/" in (a.crop or "") for a in now)
        for name, keep in (("verified", lambda s: s in FIELD_SOURCES), ("otherLabels", lambda s: s not in FIELD_SOURCES)):
            lab = [(pid, answers[pid][i]) for pid in parcel_ids if pid in labels and keep(labels[pid][1])]
            pub = [(pid, a) for pid, a in lab if a.crop]
            row[name] = {
                "n": len(lab),
                "publishedCorrect": sum(fits(a.crop, labels[pid][0]) for pid, a in pub),
                "published": len(pub),
                "ungatedCorrect": sum(fits(a.ungated, labels[pid][0]) for pid, a in lab),
            }
        weeks.append(row)

    # First cutoff from which the ungated answer never changes again ("settled"), per parcel.
    settled: dict[str, int | None] = {}
    for pid, a in answers.items():
        day = None
        for i in range(len(cutoffs) - 1, -1, -1):
            if final[pid] is None or a[i].ungated != final[pid]:   # settled = the single final crop, not a close call
                break
            day = (cutoffs[i] - start).days
        settled[pid] = day
    days = sorted(v for v in settled.values() if v is not None)
    return {
        "season": {"start": start.isoformat(), "end": end.isoformat(), "replayedTo": last.isoformat(),
                   "stepDays": step_days, "minSeasonDays": MIN_SEASON_DAYS},
        "model": f"{model.meta.name}:{model.meta.version}" + (" (experimental)" if model.meta.experimental else ""),
        "parcels": len(parcel_ids),
        "labels": dict(Counter(src for _, src in labels.values())),
        "finalCrops": dict(Counter(v for v in final.values() if v)),
        "settledDay": {"median": days[len(days) // 2] if days else None, "max": days[-1] if days else None,
                       "neverSettled": sum(v is None for v in settled.values())},
        "weeks": weeks,
        "perParcel": {pid: {"final": final[pid], "settledDay": settled[pid], "label": labels.get(pid),
                            "weekly": [a.crop or (f"({a.ungated})" if a.ungated else "-") for a in ans]}
                      for pid, ans in answers.items()},
        "cutoffs": [c.isoformat() for c in cutoffs],
    }


def table(result: dict, names: dict[str, str] | None = None) -> str:
    """Plain-text summary for the terminal and for docs."""
    names = names or {}
    out = [f"Model {result['model']}; {result['parcels']} parcels; season from {result['season']['start']}, "
           f"replayed to {result['season']['replayedTo']}; publish gate = day {result['season']['minSeasonDays']}",
           f"Labels: {result['labels'] or 'none'}",
           "",
           "cutoff      day  wk  clear  published  close  fits-final  verified ok/published  verified ok (any evidence)"]
    for w in result["weeks"]:
        v = w["verified"]
        out.append(f"{w['cutoff']}  {w['day']:>3} {w['week']:>4}  {w['medianClearScenes']:>4}  "
                   f"{w['published']:>3}/{w['parcels']:<3} {str(w['publishedPct']) + '%':>6}  {w['closeCalls']:>3}  "
                   f"{(str(w['ungatedSameAsFinalPct']) + '%') if w['ungatedSameAsFinalPct'] is not None else '-':>8}       "
                   f"{v['publishedCorrect']}/{v['published']} of {v['n']:<3}             {v['ungatedCorrect']}/{v['n']}")
    s = result["settledDay"]
    out += ["", f"Answer settles (stops changing) by day: median {s['median']}, latest {s['max']}; never settled: {s['neverSettled']}",
            "", "Per parcel (weekly answer; '(X)' = model's guess before it is allowed to publish, '-' = no clear scene yet,",
            "  'A/B' = too close to call between A and B; counts as fitting either):"]
    for pid, p in sorted(result["perParcel"].items(), key=lambda kv: names.get(kv[0], kv[0])):
        lab = f" label {p['label'][0]} ({p['label'][1]})" if p["label"] else ""
        out.append(f"  {names.get(pid, pid[:8]):>6}: final {p['final']}, settled day {p['settledDay']}{lab}")
        out.append("          " + " ".join(p["weekly"]))
    return "\n".join(out)


def labels_by_parcel(rows: list[dict], season_id: str) -> dict[str, tuple[str, str]]:
    """Strongest label per parcel: supervisor > field officer > record > farmer."""
    rank = {"SUPERVISOR": 0, "FIELD_OFFICER": 1, "RECORD": 2, "FARMER": 3}
    best: dict[str, tuple[str, str]] = {}
    for r in rows:
        if r["seasonId"] != season_id:
            continue
        cur = best.get(r["parcelId"])
        if cur is None or rank.get(r["source"], 9) < rank.get(cur[1], 9):
            best[r["parcelId"]] = (r["cropCode"], r["source"])
    return best


def backtest(client, model_dir, season_id: str, village_ids: list[str] | None, step_days: int = 7,
             include_farmer_confirmed: bool = False, include_records: bool = False, until: date | None = None) -> dict:
    season = next(s for s in client.seasons(active_only=False) if s["id"] == season_id)
    start, end = date.fromisoformat(season["startDate"]), date.fromisoformat(season["endDate"])
    last = min(until or date.today(), end)
    parcels = client.parcels(village_ids)
    series: dict[str, list[dict]] = defaultdict(list)
    for f in client.series(season_id, [p["id"] for p in parcels]):
        series[f["parcelId"]].append(f)
    with_data = [p for p in parcels if series.get(p["id"])]
    labels = labels_by_parcel(client.labels([season_id], include_farmer_confirmed, include_records), season_id)
    model = classify.load_model(model_dir, season_type=season.get("seasonCode", "KHARIF"))
    sown = {pid: d for (pid, _), d in client.sowing([season_id], [p["id"] for p in with_data]).items()}
    result = run(model, series, [p["id"] for p in with_data], start, end, last, labels, step_days, sown)
    result["parcelsWithSowingDate"] = len(sown)
    result["parcelsWithoutImagery"] = len(parcels) - len(with_data)
    result["names"] = {p["id"]: p.get("surveyNumber") or p["id"][:8] for p in with_data}
    return result
