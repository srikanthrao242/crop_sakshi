#!/usr/bin/env bash
# Start the geo/ML service (port 9200) so the web's "Run satellite update" / "Train model" buttons work.
# Reads CS_ML_SERVICE_TOKEN and CS_ML_PASSWORD from ./.env (gitignored); start the backend with the same .env:
#   set -a; . ./.env; set +a; sbt CropSakshiService/run
set -euo pipefail
cd "$(dirname "$0")/.."
set -a; . ./.env; set +a
cd CropSakshiML
exec .venv/bin/python -m cropsakshi_ml serve --port "${CS_ML_PORT:-9200}"
