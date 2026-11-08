#!/bin/sh

set -eu

SCRIPT_DIR=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
ROOT_DIR=$(CDPATH= cd -- "$SCRIPT_DIR/../.." && pwd)
ENV_FILE=${ENV_FILE:-"$SCRIPT_DIR/.env"}

. "$SCRIPT_DIR/load-env.sh"
load_env_file "$ENV_FILE"

BACKEND_IMAGE=${BACKEND_IMAGE:-water_measure-backend:pi}
POSTGIS_IMAGE=${POSTGIS_IMAGE:-water_measure-postgis:pi}
WEB_IMAGE=${WEB_IMAGE:-water_measure-web:pi}
SBT_OPTS_VALUE=${SBT_OPTS:--Xms256m -Xmx1024m -XX:+UseG1GC}
REACT_APP_RAZOR_PAY_API_KEY=${REACT_APP_RAZOR_PAY_API_KEY:-${RAZOR_PAY_API_KEY:-}}

echo "Building SMSService assembly..."
(
  cd "$ROOT_DIR"
  SBT_OPTS="$SBT_OPTS_VALUE" sbt "project SMSService" assembly
)

echo "Installing SMSWeb dependencies..."
(
  cd "$ROOT_DIR/SMSWeb"
  yarn install --frozen-lockfile
)

echo "Building SMSWeb bundle..."
(
  cd "$ROOT_DIR/SMSWeb"
  REACT_APP_LOCAL_URL=REACT_APP_LOCAL_URL \
    REACT_APP_TENANT_ID=REACT_APP_TENANT_ID \
    REACT_APP_RAZOR_PAY_API_KEY=REACT_APP_RAZOR_PAY_API_KEY \
    yarn build
)

echo "Building PostGIS image $POSTGIS_IMAGE..."
docker build -t "$POSTGIS_IMAGE" "$ROOT_DIR/docker/pi/postgis"

echo "Building backend image $BACKEND_IMAGE..."
docker build -f "$ROOT_DIR/docker/pi/backend/Dockerfile" -t "$BACKEND_IMAGE" "$ROOT_DIR"

echo "Building web image $WEB_IMAGE..."
docker build -f "$ROOT_DIR/docker/pi/web/Dockerfile" -t "$WEB_IMAGE" "$ROOT_DIR"
