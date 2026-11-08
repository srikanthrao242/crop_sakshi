#!/bin/sh

set -eu

SCRIPT_DIR=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
ENV_FILE=${ENV_FILE:-"$SCRIPT_DIR/.env"}
COMPOSE_FILE="$SCRIPT_DIR/docker-compose.pi.yml"
PROJECT_NAME=${COMPOSE_PROJECT_NAME:-water_measure}

. "$SCRIPT_DIR/load-env.sh"

if [ ! -f "$ENV_FILE" ]; then
  cp "$SCRIPT_DIR/.env.example" "$ENV_FILE"
  echo "Created $ENV_FILE from .env.example. Update the email, Razorpay, and secret values before production use."
fi

load_env_file "$ENV_FILE"
PROJECT_NAME=${COMPOSE_PROJECT_NAME:-$PROJECT_NAME}

REACT_APP_RAZOR_PAY_API_KEY=${REACT_APP_RAZOR_PAY_API_KEY:-${RAZOR_PAY_API_KEY:-}}
export REACT_APP_RAZOR_PAY_API_KEY

if [ "${SKIP_BUILD:-0}" != "1" ]; then
  "$SCRIPT_DIR/build-images.pi.sh"
fi

docker compose -p "$PROJECT_NAME" --env-file "$ENV_FILE" -f "$COMPOSE_FILE" up -d
