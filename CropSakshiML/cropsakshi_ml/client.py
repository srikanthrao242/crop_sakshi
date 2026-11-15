"""Thin client for the CropSakshi backend. Every call is POST {"payload": ...} with an X-AUTH-TOKEN header,
the same contract the web and mobile apps use. The ML service never writes to the database directly."""
from __future__ import annotations

import threading
from typing import Any

import httpx


class ApiError(RuntimeError):
    def __init__(self, status: int, body: Any):
        self.status = status
        self.body = body
        message = body.get("message") if isinstance(body, dict) else str(body)
        super().__init__(f"HTTP {status}: {message}")


class CropSakshiClient:
    def __init__(self, base_url: str, username: str, password: str, *, transport: httpx.BaseTransport | None = None,
                 timeout: float = 120.0):
        self._http = httpx.Client(base_url=base_url.rstrip("/"), timeout=timeout, transport=transport)
        self._username = username
        self._password = password
        self._token: str | None = None
        self._refresh: str | None = None
        self._lock = threading.Lock()

    # ------------------------------------------------------------------ session
    def login(self) -> dict:
        info = self._raw("session/login", {"username": self._username, "password": self._password}, auth=False)
        self._token, self._refresh = info["sessionToken"], info["refreshToken"]
        return info

    def _renew(self) -> None:
        with self._lock:
            if self._refresh:
                try:
                    info = self._raw("session/refresh", {"refreshToken": self._refresh}, auth=False)
                    self._token, self._refresh = info["sessionToken"], info["refreshToken"]
                    return
                except ApiError:
                    pass
            self.login()

    def _raw(self, path: str, payload: Any, *, auth: bool = True, envelope: dict | None = None) -> Any:
        headers = {"X-AUTH-TOKEN": self._token} if auth and self._token else {}
        response = self._http.post(f"/{path}", json=envelope or {"payload": payload}, headers=headers)
        try:
            body = response.json()
        except ValueError:
            body = response.text
        if response.status_code >= 400:
            raise ApiError(response.status_code, body)
        return body if envelope else body["payload"]

    def post(self, path: str, payload: Any) -> Any:
        if self._token is None:
            self.login()
        try:
            return self._raw(path, payload)
        except ApiError as e:
            if e.status != 401:
                raise
            self._renew()
            return self._raw(path, payload)

    def paged(self, path: str, payload: Any, filter: Any, limit: int, offset: int) -> dict:
        """PaginatedFilteredRequest; returns the whole PaginatedResponse (payload, totalCount, hasNextPage)."""
        env = {"payload": payload, "limit": limit, "offset": offset, "sort": None, "filter": filter}
        if self._token is None:
            self.login()
        try:
            return self._raw(path, None, envelope=env)
        except ApiError as e:
            if e.status != 401:
                raise
            self._renew()
            return self._raw(path, None, envelope=env)

    def close(self) -> None:
        self._http.close()

    # ------------------------------------------------------------------ typed helpers
    def seasons(self, active_only: bool = True) -> list[dict]:
        return self.post("season/list", {"activeOnly": active_only})

    def parcels(self, village_ids: list[str] | None = None) -> list[dict]:
        return self.post("ml/parcels", {"villageIds": village_ids})

    def upsert_observation(self, obs: dict) -> str:
        return self.post("ml/observation/upsert", obs)

    def write_features(self, rows: list[dict], batch: int = 2000) -> int:
        written = 0
        for i in range(0, len(rows), batch):
            written += self.post("ml/features/write", rows[i:i + batch])["written"]
        return written

    def series(self, season_id: str, parcel_ids: list[str], batch: int = 1000, history_days: int | None = None) -> list[dict]:
        """Stored readings for the season, from history_days before its start (default HISTORY_DAYS: the field's
        previous season, which the early-season models use)."""
        from .phenology import HISTORY_DAYS
        back = HISTORY_DAYS if history_days is None else history_days
        out: list[dict] = []
        for i in range(0, len(parcel_ids), batch):
            out += self.post("ml/features/series", {"seasonId": season_id, "parcelIds": parcel_ids[i:i + batch], "historyDays": back})
        return out

    def labels(self, season_ids: list[str] | None = None, include_farmer_confirmed: bool = False,
               include_records: bool = False) -> list[dict]:
        return self.post("ml/labels", {"seasonIds": season_ids, "includeFarmerConfirmed": include_farmer_confirmed,
                                       "includeRecords": include_records})

    def sowing(self, season_ids: list[str], parcel_ids: list[str], batch: int = 1000) -> dict[tuple[str, str], "date"]:
        """(parcelId, seasonId) -> sowing date, from the current booking or a past crop record."""
        from datetime import date
        out = {}
        for i in range(0, len(parcel_ids), batch):
            for r in self.post("ml/sowing", {"seasonIds": season_ids, "parcelIds": parcel_ids[i:i + batch]}):
                out[(r["parcelId"], r["seasonId"])] = date.fromisoformat(r["sowingDate"])
        return out

    def register_model(self, model: dict) -> dict:
        return self.post("ml/model/register", model)

    def write_predictions(self, predictions: list[dict], batch: int = 2000) -> dict:
        total = {"written": 0, "reviewTasksCreated": 0}
        for i in range(0, len(predictions), batch):
            r = self.post("prediction/write", predictions[i:i + batch])
            total["written"] += r["written"]
            total["reviewTasksCreated"] += r["reviewTasksCreated"]
        return total

    def write_stress(self, alerts: list[dict]) -> int:
        """Returns how many alerts were new (the backend ignores repeats of the same field, image and metric)."""
        return self.post("ml/stress/write", alerts)["written"]

    def write_area_stress(self, alerts: list[dict]) -> int:
        """Area-wide drops (village + crop + image); returns how many were new."""
        return self.post("ml/stress/area/write", alerts)["written"]

    def start_job(self, type_code: str, params: dict, idempotency_key: str | None = None) -> dict:
        return self.post("ml/job/start", {"typeCode": type_code, "params": params, "idempotencyKey": idempotency_key})

    def finish_job(self, job_id: str, ok: bool, result: dict | None = None, error: str | None = None) -> dict:
        return self.post("ml/job/finish", {"jobId": job_id, "statusCode": "SUCCEEDED" if ok else "FAILED",
                                           "result": result, "error": error})
