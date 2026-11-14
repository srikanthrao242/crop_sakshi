"""Fill Telugu names (name_te) for villages and mandals from the Local Government Directory (LGD).

Source: lgdirectory.gov.in, Government of India, via the daily Parquet mirror at
https://ramseraph.github.io/opendata/lgd/ (data/metadata.json lists each file with its sha256).
  * villages.parquet  -> "Village Name (In Local)", joined on our village.lgd_code (= LGD village code).
  * blocks.parquet    -> "Development Block Name (In Local)". LGD gives no local name for sub-districts, and our
    mandals are sub-districts, so a mandal is matched to the block of the same district with the same English name
    (exact, or a clear best fuzzy match; ambiguous ones are left empty and listed).
  * Districts: LGD publishes no local district names. Where a district has a block of exactly the same English
    name (its headquarters, e.g. Nalgonda), that block's Telugu name is used; other districts stay empty.

Output is a SQL file that only fills EMPTY name_te (never overwrites a name someone typed in the UI):
    python scripts/lgd_telugu_names.py <dir with villages.parquet, blocks.parquet> <villages.tsv> <mandals.tsv> <districts.tsv> > out.sql
where the TSVs are exports of our DB (see docs/FLOWS.md, "Telugu place names"). Needs pyarrow.
"""
from __future__ import annotations

import difflib
import re
import sys

import pyarrow.parquet as pq

TELANGANA = "36"
FUZZY_MIN, FUZZY_MARGIN = 0.8, 0.1
SKIP = {"Nirmal U"}  # could be Nirmal urban or rural; leave for a person to decide


def norm(s: str) -> str:
    s = re.sub(r"[^a-z]", "", s.lower())
    for a, b in (("oo", "u"), ("ee", "i"), ("w", "v"), ("z", "j"), ("th", "t"), ("gh", "g"), ("y", "i"), ("lle", "lli")):
        s = s.replace(a, b)
    return s


def sql(s: str) -> str:
    return "'" + s.replace("'", "''") + "'"


def main(lgd_dir: str, villages_tsv: str, mandals_tsv: str, districts_tsv: str) -> None:
    villages = {r["village_code"]: r for r in pq.read_table(f"{lgd_dir}/villages.parquet").to_pylist()
                if r["state_code"] == TELANGANA and (r["village_name_local"] or "").strip()}
    blocks = [r for r in pq.read_table(f"{lgd_dir}/blocks.parquet").to_pylist()
              if r["state_code"] == TELANGANA and (r["block_name_local"] or "").strip()]

    out = ["BEGIN;"]
    ours = [l.rstrip("\n").split("\t") for l in open(villages_tsv, encoding="utf-8")]
    hits = [(code, villages[code]["village_name_local"].strip()) for code, *_ in ours if code in villages]
    for code, te in hits:
        out.append(f"UPDATE village SET name_te = {sql(te)} WHERE lgd_code = {sql(code)} AND name_te IS NULL;")
    print(f"-- villages: {len(hits)} of {len(ours)} matched by LGD code", file=sys.stderr)

    matched, unmatched = 0, []
    for code, name, district, *_ in (l.rstrip("\n").split("\t") for l in open(mandals_tsv, encoding="utf-8")):
        if name in SKIP:
            unmatched.append(name); continue
        cands = [b for b in blocks if b["district_code"] == district]
        # one candidate per distinct local name (LGD sometimes lists the same block twice)
        scored = {}
        for b in cands:
            s = difflib.SequenceMatcher(None, norm(name), norm(b["block_name"])).ratio()
            te = b["block_name_local"].strip()
            scored[te] = max(scored.get(te, 0), s)
        ranked = sorted(scored.items(), key=lambda t: -t[1])
        if ranked and (ranked[0][1] == 1 or (ranked[0][1] >= FUZZY_MIN and ranked[0][1] - (ranked[1][1] if len(ranked) > 1 else 0) >= FUZZY_MARGIN)):
            out.append(f"UPDATE mandal SET name_te = {sql(re.sub(r'\s+', ' ', ranked[0][0]))} WHERE lgd_code = {sql(code)} AND name_te IS NULL;")
            matched += 1
        else:
            unmatched.append(name)
    print(f"-- mandals: {matched} matched to an LGD block; left empty: {', '.join(unmatched)}", file=sys.stderr)
    done, left = 0, []
    for code, name, *_ in (l.rstrip("\n").split("\t") for l in open(districts_tsv, encoding="utf-8")):
        te = {b["block_name_local"].strip() for b in blocks if b["district_code"] == code and norm(b["block_name"]) == norm(name)}
        if len(te) == 1:
            out.append(f"UPDATE district SET name_te = {sql(te.pop())} WHERE lgd_code = {sql(code)} AND name_te IS NULL;")
            done += 1
        else:
            left.append(name)
    print(f"-- districts: {done} named after their headquarters block; left empty: {', '.join(left)}", file=sys.stderr)
    out.append("COMMIT;")
    print("\n".join(out))


if __name__ == "__main__":
    main(*sys.argv[1:5])
