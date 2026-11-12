"""FastAPI wrapper so jobs can be triggered by a scheduler or an operator. Jobs run in a background thread; their
durable record lives in the backend (processing_job), this service only keeps in-memory progress."""
from __future__ import annotations

import hmac
import logging
import threading
import uuid
from datetime import date, datetime, timezone

from fastapi import Depends, FastAPI, Header, HTTPException
from pydantic import BaseModel

from . import pipeline
from .client import CropSakshiClient
from .config import Settings

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s %(message)s")
settings = Settings()
app = FastAPI(title="CropSakshi geo/ML service", version="0.1.0")
_runs: dict[str, dict] = {}
_busy = threading.Lock()


def require_token(x_ml_token: str | None = Header(default=None)) -> None:
    if not settings.service_token:
        raise HTTPException(503, "CS_ML_SERVICE_TOKEN is not configured")
    if not x_ml_token or not hmac.compare_digest(x_ml_token, settings.service_token):
        raise HTTPException(401, "Invalid X-ML-TOKEN")


class RunRequest(BaseModel):
    seasonId: str
    villageIds: list[str] | None = None
    cutoff: date | None = None
    ingest: bool = True
    predict: bool = True
    reprocess: bool = False


class TrainRequest(BaseModel):
    seasonIds: list[str] | None = None
    includeFarmerConfirmed: bool = False
    includeRecords: bool = False


def _client() -> CropSakshiClient:
    return CropSakshiClient(settings.api_url, settings.username, settings.require_password())


def _launch(kind: str, work) -> dict:
    if not _busy.acquire(blocking=False):
        raise HTTPException(409, "Another job is running")
    run_id = str(uuid.uuid4())
    _runs[run_id] = {"id": run_id, "kind": kind, "state": "RUNNING", "startedAt": datetime.now(timezone.utc).isoformat()}

    def target():
        client = _client()
        try:
            _runs[run_id] |= {"state": "SUCCEEDED", "result": work(client)}
        except Exception as e:
            logging.exception("run %s failed", run_id)
            _runs[run_id] |= {"state": "FAILED", "error": f"{type(e).__name__}: {e}"}
        finally:
            _runs[run_id]["finishedAt"] = datetime.now(timezone.utc).isoformat()
            client.close()
            _busy.release()

    threading.Thread(target=target, daemon=True, name=f"cs-{kind}-{run_id[:8]}").start()
    return _runs[run_id]


@app.get("/health")
def health() -> dict:
    return {"status": "ok", "busy": _busy.locked(), "stac": settings.stac_url, "api": settings.api_url}


@app.post("/runs/season", dependencies=[Depends(require_token)])
def run_season(req: RunRequest) -> dict:
    def work(client: CropSakshiClient) -> dict:
        out = {}
        if req.ingest:
            out["ingest"] = pipeline.ingest(settings, client, req.seasonId, req.villageIds, req.cutoff, req.reprocess)
        if req.predict:
            out["predict"] = pipeline.predict(settings, client, req.seasonId, req.villageIds, req.cutoff)
        return out
    return _launch("season", work)


@app.post("/runs/train", dependencies=[Depends(require_token)])
def run_train(req: TrainRequest) -> dict:
    return _launch("train", lambda c: pipeline.train_model(settings, c, req.seasonIds, req.includeFarmerConfirmed,
                                                                         req.includeRecords))


@app.get("/runs/{run_id}", dependencies=[Depends(require_token)])
def run_status(run_id: str) -> dict:
    if run_id not in _runs:
        raise HTTPException(404, "Unknown run")
    return _runs[run_id]
