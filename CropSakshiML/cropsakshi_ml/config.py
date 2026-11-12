"""Runtime settings, all from environment variables (12-factor; nothing secret in code)."""
from __future__ import annotations

import os
from dataclasses import dataclass, field
from pathlib import Path


def _env(name: str, default: str | None = None) -> str | None:
    value = os.environ.get(name)
    return value if value not in (None, "") else default


@dataclass(frozen=True)
class Settings:
    api_url: str = field(default_factory=lambda: _env("CS_API_URL", "http://localhost:9100"))
    username: str = field(default_factory=lambda: _env("CS_ML_USER", "ml.operator"))
    password: str | None = field(default_factory=lambda: _env("CS_ML_PASSWORD"))
    stac_url: str = field(default_factory=lambda: _env("CS_STAC_URL", "https://earth-search.aws.element84.com/v1"))
    stac_collection: str = field(default_factory=lambda: _env("CS_STAC_COLLECTION", "sentinel-2-l2a"))
    # Whole-tile cloud cover above which a scene is not even looked at. A 100 km tile can be 90 % cloudy with the fields
    # clear, and in the monsoon those are the only images there are, so this is loose: the per-field cloud mask decides
    # (extract.MAX_CLOUD_FRACTION). 70 % skipped four Kokkirala scenes inside the Jul-Aug 2026 gap.
    max_scene_cloud_pct: float = field(default_factory=lambda: float(_env("CS_MAX_SCENE_CLOUD", "98")))
    workers: int = field(default_factory=lambda: int(_env("CS_ML_WORKERS", "4")))
    hls: bool = field(default_factory=lambda: _env("CS_ML_HLS", "1") not in ("0", "false", "no"))  # Landsat 8/9 (HLS) in field ingest
    radar: bool = field(default_factory=lambda: _env("CS_ML_RADAR", "1") not in ("0", "false", "no"))  # Sentinel-1 in field ingest
    model_dir: Path = field(default_factory=lambda: Path(_env("CS_MODEL_DIR", str(Path(__file__).resolve().parent.parent / "models"))))
    # Token callers of the FastAPI service must send as X-ML-TOKEN. Unset = service refuses job requests.
    service_token: str | None = field(default_factory=lambda: _env("CS_ML_SERVICE_TOKEN"))

    def require_password(self) -> str:
        if not self.password:
            raise RuntimeError("Set CS_ML_PASSWORD for the ML operator account (CS_ML_USER).")
        return self.password
