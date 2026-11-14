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
_current: str | None = None   # id of the running job, so a page opened later can still stop it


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


class AreaRequest(BaseModel):
    seasonId: str
    mandalId: str
    mandalCode: str
    mandalName: str
    cellM: int = 100


class TrainRequest(BaseModel):
    seasonIds: list[str] | None = None
    includeFarmerConfirmed: bool = False
    includeRecords: bool = False


def _client() -> CropSakshiClient:
    return CropSakshiClient(settings.api_url, settings.username, settings.require_password())


def _launch(kind: str, work) -> dict:
    if not _busy.acquire(blocking=False):
        raise HTTPException(409, "Another job is running")
    global _current
    pipeline.STOP.clear()
    pipeline.PROGRESS.clear()
    run_id = str(uuid.uuid4())
    _current = run_id
    _runs[run_id] = {"id": run_id, "kind": kind, "state": "RUNNING", "startedAt": datetime.now(timezone.utc).isoformat()}

    def target():
        client = _client()
        try:
            _runs[run_id] |= {"state": "SUCCEEDED", "result": work(client)}
        except pipeline.Stopped as e:
            logging.info("run %s stopped: %s", run_id, e)
            _runs[run_id] |= {"state": "STOPPED", "error": str(e)}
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
    busy = _busy.locked()
    return {"status": "ok", "busy": busy, "runId": _current if busy else None, "stac": settings.stac_url, "api": settings.api_url}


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


@app.post("/runs/area", dependencies=[Depends(require_token)])
def run_area(req: AreaRequest) -> dict:
    """Wall-to-wall crop area for one mandal (cells on the Sentinel-2 grid, cropland only), for Area vs official."""
    if req.cellM not in (50, 100, 200):
        raise HTTPException(422, "cellM must be 50, 100 or 200")
    return _launch("area", lambda c: pipeline.area_estimate(settings, c, req.seasonId, req.mandalId, req.mandalCode,
                                                            req.mandalName, req.cellM))


@app.post("/runs/{run_id}/stop", dependencies=[Depends(require_token)])
def run_stop(run_id: str) -> dict:
    """Ask a running job to stop. It stops between scenes (a few seconds to a minute) and keeps what it stored."""
    run = _runs.get(run_id)
    if run is None:
        raise HTTPException(404, "Unknown run")
    if run["state"] in ("RUNNING", "STOPPING"):
        pipeline.STOP.set()
        run["state"] = "STOPPING"
    return run


@app.get("/runs/{run_id}", dependencies=[Depends(require_token)])
def run_status(run_id: str) -> dict:
    if run_id not in _runs:
        raise HTTPException(404, "Unknown run")
    run = _runs[run_id]
    if run["state"] in ("RUNNING", "STOPPING") and run_id == _current:
        return run | {"progress": pipeline.progress_snapshot()}
    return run
