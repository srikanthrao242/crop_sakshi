#!/bin/sh

set -eu

usage() {
  echo "Usage: $0 <ssh-target> <remote-project-path> [remote-env-file]" >&2
  echo "Example: $0 srikanth@192.168.1.8 /home/srikanth/water_measure" >&2
  echo "Example: SKIP_BUILD=1 $0 srikanth@192.168.1.8 /home/srikanth/water_measure /home/srikanth/water_measure/docker/pi/.env" >&2
}

shell_quote() {
  printf "'%s'" "$(printf "%s" "$1" | sed "s/'/'\\\\''/g")"
}

if [ "$#" -lt 2 ] || [ "$#" -gt 3 ]; then
  usage
  exit 1
fi

REMOTE_HOST=$1
REMOTE_PROJECT_PATH=$2
REMOTE_ENV_FILE=${3:-}
SCRIPT_DIR=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
ROOT_DIR=$(CDPATH= cd -- "$SCRIPT_DIR/../.." && pwd)
REMOTE_PROJECT_PARENT=$(dirname "$REMOTE_PROJECT_PATH")

echo "Syncing water_measure to $REMOTE_HOST:$REMOTE_PROJECT_PATH"
REMOTE_PROJECT_PARENT_Q=$(shell_quote "$REMOTE_PROJECT_PARENT")
ssh "$REMOTE_HOST" "mkdir -p $REMOTE_PROJECT_PARENT_Q"

rsync -az --delete \
  --exclude '.git' \
  --exclude 'node_modules' \
  --exclude 'target' \
  --exclude 'dist' \
  --exclude 'build' \
  --exclude '.idea' \
  --exclude '.bsp' \
  --exclude '.scala-build' \
  "$ROOT_DIR/" "$REMOTE_HOST:$REMOTE_PROJECT_PATH/"

if [ -n "$REMOTE_ENV_FILE" ]; then
  "$SCRIPT_DIR/deploy-remote.pi.sh" "$REMOTE_HOST" "$REMOTE_PROJECT_PATH" "$REMOTE_ENV_FILE"
else
  "$SCRIPT_DIR/deploy-remote.pi.sh" "$REMOTE_HOST" "$REMOTE_PROJECT_PATH"
fi
