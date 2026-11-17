"""Command line:  python -m cropsakshi_ml {ingest|predict|run|train|serve} ...

  python -m cropsakshi_ml run --season <uuid> [--village <uuid> ...] [--cutoff 2026-10-31]
  python -m cropsakshi_ml train [--season <uuid> ...] [--include-farmer-confirmed]   (also trains the early-season sets)
  python -m cropsakshi_ml train-early [--season <uuid> ...] [--no-records]            (early-season sets only)
  python -m cropsakshi_ml backtest --season <uuid> [--village <uuid> ...] [--step-days 7] [--json out.json]
  python -m cropsakshi_ml simulate-train [--fields 600] [--villages 6] [--seed 2026] [--register]
  python -m cropsakshi_ml serve [--port 9200]
"""
from __future__ import annotations

import argparse
import json
import logging
import sys
from datetime import date
from pathlib import Path

from . import pipeline
from .client import CropSakshiClient
from .config import Settings
from .train import NotEnoughLabels


def main(argv: list[str] | None = None) -> int:
    ap = argparse.ArgumentParser(prog="cropsakshi_ml")
    sub = ap.add_subparsers(dest="cmd", required=True)
    for name in ("ingest", "predict", "run"):
        p = sub.add_parser(name)
        p.add_argument("--season", required=True)
        p.add_argument("--village", action="append", help="repeatable; default = every village in the operator's scope")
        p.add_argument("--cutoff", type=date.fromisoformat, help="ignore imagery after this date (default today)")
        p.add_argument("--reprocess", action="store_true", help="recompute features for scenes already stored")
    t = sub.add_parser("train")
    t.add_argument("--season", action="append")
    t.add_argument("--include-farmer-confirmed", action="store_true")
    t.add_argument("--include-records", action="store_true", help="also learn from imported past-season crop records")
    te = sub.add_parser("train-early", help="early-season model sets only (one per season type), validated on unseen villages")
    te.add_argument("--season", action="append")
    te.add_argument("--include-farmer-confirmed", action="store_true")
    te.add_argument("--no-records", action="store_true", help="do not learn from imported past crop records")
    b = sub.add_parser("backtest", help="replay a season week by week: when is the crop known, and is it right?")
    b.add_argument("--season", required=True)
    b.add_argument("--village", action="append")
    b.add_argument("--step-days", type=int, default=7)
    b.add_argument("--until", type=date.fromisoformat, help="last cutoff (default today or season end)")
    b.add_argument("--include-farmer-confirmed", action="store_true")
    b.add_argument("--include-records", action="store_true")
    b.add_argument("--json", help="also write the full result to this file")
    b.add_argument("--model-dir", help="replay with the model in this folder instead of the production one "
                                       "(e.g. <model_dir>/simulated)")
    st = sub.add_parser("simulate-train", help="train on SIMULATED fields to demonstrate training (never used for real predictions)")
    st.add_argument("--fields", type=int, default=600)
    st.add_argument("--villages", type=int, default=6)
    st.add_argument("--seed", type=int, default=2026)
    st.add_argument("--register", action="store_true", help="also list it in the backend's model registry")
    s = sub.add_parser("serve")
    s.add_argument("--host", default="127.0.0.1")
    s.add_argument("--port", type=int, default=9200)
    args = ap.parse_args(argv)

    logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")
    for noisy in ("httpx", "rasterio", "urllib3"):
        logging.getLogger(noisy).setLevel(logging.WARNING)
    settings = Settings()

    if args.cmd == "serve":
        import uvicorn
        uvicorn.run("cropsakshi_ml.app:app", host=args.host, port=args.port)
        return 0

    if args.cmd == "simulate-train" and not args.register:
        from . import simtrain
        out = simtrain.run(settings.model_dir, args.fields, args.villages, args.seed)
        print(json.dumps({k: v for k, v in out.items() if k != "meta"}, indent=2, default=str))
        return 0

    client = CropSakshiClient(settings.api_url, settings.username, settings.require_password())
    try:
        if args.cmd == "backtest":
            from . import backtest
            res = backtest.backtest(client, Path(args.model_dir) if args.model_dir else settings.model_dir, args.season, args.village, args.step_days,
                                    args.include_farmer_confirmed, args.include_records, args.until)
            if args.json:
                with open(args.json, "w") as fh:
                    json.dump(res, fh, indent=2, default=str)
            print(backtest.table(res, res["names"]))
            return 0
        if args.cmd == "simulate-train":
            from . import simtrain
            out = simtrain.run(settings.model_dir, args.fields, args.villages, args.seed)
            meta = out.pop("meta")
            out["model"] = client.register_model({
                "name": meta.name, "version": meta.version, "algorithm": meta.algorithm + " (SIMULATED training data)",
                "cropClasses": list(meta.classes), "isExperimental": True, "artifactUri": "simulated/" + Path(out["path"]).name,
                "metrics": out["metrics"], "trainingData": f"SIMULATED: {out['rows']} generated fields, not real labels"})
        elif args.cmd == "train-early":
            out = pipeline.train_early(settings, client, args.season, args.include_farmer_confirmed, not args.no_records)
        elif args.cmd == "train":
            out = pipeline.train_model(settings, client, args.season, args.include_farmer_confirmed,
                                       args.include_records)
        else:
            out = {}
            if args.cmd in ("ingest", "run"):
                out["ingest"] = pipeline.ingest(settings, client, args.season, args.village, args.cutoff, args.reprocess)
            if args.cmd in ("predict", "run"):
                out["predict"] = pipeline.predict(settings, client, args.season, args.village, args.cutoff)
    except NotEnoughLabels as e:
        print(f"Not enough verified labels to train: {e}", file=sys.stderr)
        return 2
    finally:
        client.close()
    print(json.dumps(out, indent=2, default=str))
    return 0


if __name__ == "__main__":
    sys.exit(main())
