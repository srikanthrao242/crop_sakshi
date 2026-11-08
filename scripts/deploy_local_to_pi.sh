#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd -- "${SCRIPT_DIR}/.." && pwd)"

PI_HOST=""
PI_USER="pi"
PI_APP_DIR="~/apps/water_measure"
SSH_PORT=22
ARCHIVE_USER_SUFFIX="${USER:-$(id -un)}"

LOCAL_ARCHIVE=""
REMOTE_ARCHIVE=""
REMOTE_ENV_FILE=""
LOCAL_ENV_FILE=""
SERVICE="all"

SKIP_BUILD=0
SKIP_UPLOAD=0
SKIP_REMOTE_DEPLOY=0
SKIP_BACKEND_BUILD=0
SKIP_WEB_BUILD=0
SKIP_SYNC=0
LOCAL_ARCHIVE_EXPLICIT=0

normalize_service() {
  case "$1" in
    all)
      echo "all"
      ;;
    backend)
      echo "backend"
      ;;
    frontend|web)
      echo "frontend"
      ;;
    *)
      echo "Invalid --service value: $1"
      exit 1
      ;;
  esac
}

shell_quote() {
  printf "'%s'" "$(printf "%s" "$1" | sed "s/'/'\\\\''/g")"
}

remote_path_expr() {
  local path="$1"
  if [[ "${path}" == "~" ]]; then
    printf '"$HOME"'
  elif [[ "${path}" == "~/"* ]]; then
    local suffix="${path#~/}"
    printf '"$HOME"/%s' "$(shell_quote "${suffix}")"
  else
    shell_quote "${path}"
  fi
}

resolve_local_path_if_present() {
  local path="$1"

  if [[ -z "${path}" ]]; then
    return 1
  fi

  if [[ "${path}" == /* && -f "${path}" ]]; then
    printf '%s\n' "${path}"
    return 0
  fi

  if [[ -f "${path}" ]]; then
    printf '%s\n' "$(cd -- "$(dirname -- "${path}")" && pwd)/$(basename -- "${path}")"
    return 0
  fi

  if [[ "${path}" != "~"* && -f "${ROOT_DIR}/${path}" ]]; then
    printf '%s\n' "${ROOT_DIR}/${path}"
    return 0
  fi

  return 1
}

usage() {
  cat <<'EOF'
Local -> Raspberry Pi deploy for water_measure.

Usage:
  ./scripts/deploy_local_to_pi.sh --pi-host <ip-or-hostname> [options]

Examples:
  ./scripts/deploy_local_to_pi.sh --pi-host 192.168.1.45
  ./scripts/deploy_local_to_pi.sh --pi-host raspberrypi.local --pi-user srikanth
  ./scripts/deploy_local_to_pi.sh --pi-host raspberrypi.local --service backend
  ./scripts/deploy_local_to_pi.sh --pi-host raspberrypi.local --service frontend

Options:
  --pi-host <host>               Raspberry Pi host/IP (required)
  --pi-user <user>               SSH user on Pi (default: pi)
  --pi-app-dir <path>            Repo path on Pi (default: ~/apps/water_measure)
  --ssh-port <port>              SSH port (default: 22)
  --service <mode>               all | backend | frontend (default: all)
  --archive <local-path>         Local image archive path (default depends on --service)
  --remote-archive <remote-path> Archive path on Pi (default: ~/basename(archive))
  --env-file <path>              Env file for run_pi_images.sh on Pi (default: <pi-app-dir>/docker/pi/.env)
  --local-env-file <local-path>  Copy a local dotenv file to the Pi before deploy
                                 If --env-file also points to an existing local file, that local file is uploaded automatically.
  --skip-build                   Skip local image build/export
  --skip-backend-build           Skip sbt assembly during image build
  --skip-web-build               Skip web build during image build
  --skip-sync                    Skip repo sync to Pi
  --skip-upload                  Skip archive copy to Pi
  --skip-remote-deploy           Skip run_pi_images.sh on Pi
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --pi-host)
      PI_HOST="${2:-}"
      shift 2
      ;;
    --pi-user)
      PI_USER="${2:-}"
      shift 2
      ;;
    --pi-app-dir)
      PI_APP_DIR="${2:-}"
      shift 2
      ;;
    --ssh-port)
      SSH_PORT="${2:-}"
      shift 2
      ;;
    --service)
      SERVICE="${2:-}"
      shift 2
      ;;
    --archive)
      LOCAL_ARCHIVE="${2:-}"
      LOCAL_ARCHIVE_EXPLICIT=1
      shift 2
      ;;
    --remote-archive)
      REMOTE_ARCHIVE="${2:-}"
      shift 2
      ;;
    --env-file)
      REMOTE_ENV_FILE="${2:-}"
      shift 2
      ;;
    --local-env-file)
      LOCAL_ENV_FILE="${2:-}"
      shift 2
      ;;
    --skip-build)
      SKIP_BUILD=1
      shift
      ;;
    --skip-backend-build)
      SKIP_BACKEND_BUILD=1
      shift
      ;;
    --skip-web-build)
      SKIP_WEB_BUILD=1
      shift
      ;;
    --skip-sync)
      SKIP_SYNC=1
      shift
      ;;
    --skip-upload)
      SKIP_UPLOAD=1
      shift
      ;;
    --skip-remote-deploy)
      SKIP_REMOTE_DEPLOY=1
      shift
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      echo "Unknown argument: $1"
      usage
      exit 1
      ;;
  esac
done

SERVICE="$(normalize_service "${SERVICE}")"

if [[ -n "${SUDO_USER:-}" ]]; then
  cat <<'EOF'
Do not run deploy_local_to_pi.sh with sudo.

This script uses ssh/scp/rsync, and local sudo switches those steps to root's SSH keys and agent.
Run it as your normal user instead, for example:

  ./scripts/deploy_local_to_pi.sh --pi-host 192.168.1.8 --pi-user srikanth --pi-app-dir '~/water_measure'
EOF
  exit 1
fi

if [[ "${LOCAL_ARCHIVE_EXPLICIT}" -eq 0 ]]; then
  case "${SERVICE}" in
    all)
      LOCAL_ARCHIVE="/tmp/water_measure-pi-images-${ARCHIVE_USER_SUFFIX}.tar.gz"
      ;;
    backend)
      LOCAL_ARCHIVE="/tmp/water_measure-backend-pi-images-${ARCHIVE_USER_SUFFIX}.tar.gz"
      ;;
    frontend)
      LOCAL_ARCHIVE="/tmp/water_measure-frontend-pi-images-${ARCHIVE_USER_SUFFIX}.tar.gz"
      ;;
  esac
fi

if [[ -z "${PI_HOST}" ]]; then
  echo "--pi-host is required."
  usage
  exit 1
fi

if [[ "${PI_APP_DIR}" == "${HOME}" ]]; then
  PI_APP_DIR="~"
  echo "Normalized --pi-app-dir to remote home: ${PI_APP_DIR}"
elif [[ "${PI_APP_DIR}" == "${HOME}/"* ]]; then
  PI_APP_DIR="~/${PI_APP_DIR#"${HOME}/"}"
  echo "Normalized --pi-app-dir to remote home-relative path: ${PI_APP_DIR}"
fi

if [[ -z "${REMOTE_ARCHIVE}" ]]; then
  REMOTE_ARCHIVE="~/$(basename -- "${LOCAL_ARCHIVE}")"
fi

DEFAULT_REMOTE_ENV_RELATIVE="docker/pi/.env"
DEFAULT_REMOTE_ENV_PATH="${PI_APP_DIR%/}/${DEFAULT_REMOTE_ENV_RELATIVE}"
REMOTE_ENV_UPLOAD_PATH=""
LOCAL_ENV_FILE_RESOLVED=""
if [[ -n "${LOCAL_ENV_FILE}" ]]; then
  if ! LOCAL_ENV_FILE_RESOLVED="$(resolve_local_path_if_present "${LOCAL_ENV_FILE}")"; then
    echo "Local env file not found: ${LOCAL_ENV_FILE}"
    exit 1
  fi

  if [[ -z "${REMOTE_ENV_FILE}" ]]; then
    REMOTE_ENV_UPLOAD_PATH="${PI_APP_DIR%/}/docker/pi/.env"
  elif [[ "${REMOTE_ENV_FILE}" == "~"* || "${REMOTE_ENV_FILE}" == /* ]]; then
    REMOTE_ENV_UPLOAD_PATH="${REMOTE_ENV_FILE}"
  else
    REMOTE_ENV_UPLOAD_PATH="${PI_APP_DIR%/}/${REMOTE_ENV_FILE}"
  fi
fi

if [[ -n "${REMOTE_ENV_FILE}" && -z "${LOCAL_ENV_FILE}" ]]; then
  LOCAL_ENV_FILE_GUESS=""
  if LOCAL_ENV_FILE_GUESS="$(resolve_local_path_if_present "${REMOTE_ENV_FILE}")"; then
    LOCAL_ENV_FILE="${REMOTE_ENV_FILE}"
    LOCAL_ENV_FILE_RESOLVED="${LOCAL_ENV_FILE_GUESS}"
    if [[ "${REMOTE_ENV_FILE}" == "~"* || "${REMOTE_ENV_FILE}" == /* ]]; then
      REMOTE_ENV_FILE="${DEFAULT_REMOTE_ENV_RELATIVE}"
      REMOTE_ENV_UPLOAD_PATH="${DEFAULT_REMOTE_ENV_PATH}"
    else
      REMOTE_ENV_UPLOAD_PATH="${PI_APP_DIR%/}/${REMOTE_ENV_FILE}"
    fi
    echo "Auto-uploading local env file ${LOCAL_ENV_FILE_RESOLVED} to Pi path ${REMOTE_ENV_UPLOAD_PATH}"
  elif [[ "${REMOTE_ENV_FILE}" == */docker/pi/.env ]] && LOCAL_ENV_FILE_GUESS="$(resolve_local_path_if_present "docker/pi/.env")"; then
    LOCAL_ENV_FILE="docker/pi/.env"
    LOCAL_ENV_FILE_RESOLVED="${LOCAL_ENV_FILE_GUESS}"
    REMOTE_ENV_UPLOAD_PATH="${REMOTE_ENV_FILE}"
    echo "Auto-uploading local env file ${LOCAL_ENV_FILE_RESOLVED} to Pi path ${REMOTE_ENV_UPLOAD_PATH}"
  fi
fi

require_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Missing required command: $1"
    exit 1
  fi
}

require_cmd ssh
require_cmd scp
if [[ "${SKIP_SYNC}" -eq 0 ]]; then
  require_cmd rsync
fi

SSH_TARGET="${PI_USER}@${PI_HOST}"

if [[ "${SKIP_BUILD}" -eq 0 ]]; then
  echo "1/4 Building ${SERVICE} ARM64 images archive on local machine..."
  BUILD_ARGS=(
    --service "${SERVICE}"
    --output "${LOCAL_ARCHIVE}"
  )
  if [[ "${SKIP_BACKEND_BUILD}" -eq 1 ]]; then
    BUILD_ARGS+=(--skip-backend-build)
  fi
  if [[ "${SKIP_WEB_BUILD}" -eq 1 ]]; then
    BUILD_ARGS+=(--skip-web-build)
  fi
  "${SCRIPT_DIR}/build_pi_images.sh" "${BUILD_ARGS[@]}"
else
  echo "1/4 Skipping local build."
fi

if [[ "${SKIP_SYNC}" -eq 0 ]]; then
  echo "2/4 Syncing deployment repo to Pi (${SSH_TARGET}:${PI_APP_DIR}) ..."
  PI_APP_PARENT="$(dirname -- "${PI_APP_DIR}")"
  PI_APP_PARENT_REMOTE_EXPR="$(remote_path_expr "${PI_APP_PARENT}")"
  ssh -p "${SSH_PORT}" "${SSH_TARGET}" "mkdir -p ${PI_APP_PARENT_REMOTE_EXPR}"
  rsync -az --delete -e "ssh -p ${SSH_PORT}" \
    --exclude '.git' \
    --exclude '.idea' \
    --exclude '.bsp' \
    --exclude '.scala-build' \
    --exclude 'node_modules' \
    --exclude 'target' \
    --exclude 'build' \
    --exclude 'dist' \
    --exclude 'SMSWeb/node_modules' \
    --exclude 'SMSWeb/build' \
    --exclude 'SMSService/target' \
    --exclude 'SMSGenerators/target' \
    --exclude 'docker/pi/.env' \
    "${ROOT_DIR}/" "${SSH_TARGET}:${PI_APP_DIR}/"
else
  echo "2/4 Skipping repo sync."
fi

if [[ -n "${LOCAL_ENV_FILE}" ]]; then
  echo "Uploading env file to Pi (${REMOTE_ENV_UPLOAD_PATH}) from ${LOCAL_ENV_FILE_RESOLVED} ..."
  REMOTE_ENV_DIR_REMOTE_EXPR="$(remote_path_expr "$(dirname -- "${REMOTE_ENV_UPLOAD_PATH}")")"
  REMOTE_ENV_FILE_REMOTE_EXPR="$(remote_path_expr "${REMOTE_ENV_UPLOAD_PATH}")"
  REMOTE_ENV_TMP_PATH="/tmp/.water_measure_env_upload.$$"
  REMOTE_ENV_TMP_REMOTE_EXPR="$(remote_path_expr "${REMOTE_ENV_TMP_PATH}")"
  scp -P "${SSH_PORT}" "${LOCAL_ENV_FILE_RESOLVED}" "${SSH_TARGET}:${REMOTE_ENV_TMP_PATH}"
  ssh -p "${SSH_PORT}" "${SSH_TARGET}" \
    "umask 077 && mkdir -p ${REMOTE_ENV_DIR_REMOTE_EXPR} && rm -f ${REMOTE_ENV_FILE_REMOTE_EXPR} && mv ${REMOTE_ENV_TMP_REMOTE_EXPR} ${REMOTE_ENV_FILE_REMOTE_EXPR} && chmod 600 ${REMOTE_ENV_FILE_REMOTE_EXPR}"

  echo "Verifying uploaded env file matches local file ..."
  if ssh -p "${SSH_PORT}" "${SSH_TARGET}" "cat ${REMOTE_ENV_FILE_REMOTE_EXPR}" | cmp -s - "${LOCAL_ENV_FILE_RESOLVED}"; then
    echo "Verified uploaded Pi env file matches local file."
  else
    echo "Uploaded Pi env file does not match the local file."
    echo "Local SMS env preview:"
    sed -n '/^SMS_EMAIL=/p;/^SMS_EMAIL_PASSWORD=/p' "${LOCAL_ENV_FILE_RESOLVED}"
    echo "Remote SMS env preview:"
    ssh -p "${SSH_PORT}" "${SSH_TARGET}" "sed -n '/^SMS_EMAIL=/p;/^SMS_EMAIL_PASSWORD=/p' ${REMOTE_ENV_FILE_REMOTE_EXPR}"
    exit 1
  fi
fi

if [[ "${SKIP_UPLOAD}" -eq 0 ]]; then
  if [[ ! -f "${LOCAL_ARCHIVE}" ]]; then
    echo "Local archive not found: ${LOCAL_ARCHIVE}"
    exit 1
  fi
  echo "3/4 Uploading archive to Pi (${REMOTE_ARCHIVE}) ..."
  scp -P "${SSH_PORT}" "${LOCAL_ARCHIVE}" "${SSH_TARGET}:${REMOTE_ARCHIVE}"
else
  echo "3/4 Skipping archive upload."
fi

if [[ "${SKIP_REMOTE_DEPLOY}" -eq 0 ]]; then
  echo "4/4 Running remote docker image load + compose update ..."
  if [[ -n "${LOCAL_ENV_FILE_RESOLVED}" ]]; then
    echo "Remote deploy will use Pi env file ${REMOTE_ENV_UPLOAD_PATH}, uploaded from ${LOCAL_ENV_FILE_RESOLVED}"
  fi
  REMOTE_ENV_FILE_ARG="${REMOTE_ENV_FILE:-__USE_DEFAULT_ENV_FILE__}"
  ssh -p "${SSH_PORT}" "${SSH_TARGET}" bash -s -- "${PI_APP_DIR}" "${REMOTE_ARCHIVE}" "${REMOTE_ENV_FILE_ARG}" "${SERVICE}" <<'EOF'
set -euo pipefail

expand_home_path() {
  local path="$1"
  if [[ "${path}" == "~" ]]; then
    printf '%s\n' "${HOME}"
  elif [[ "${path}" == "~/"* ]]; then
    printf '%s/%s\n' "${HOME}" "${path#~/}"
  else
    printf '%s\n' "${path}"
  fi
}

resolve_remote_path() {
  local path="$1"
  local base_dir="$2"
  if [[ -z "${path}" ]]; then
    printf '\n'
  elif [[ "${path}" == "~"* ]]; then
    expand_home_path "${path}"
  elif [[ "${path}" == /* ]]; then
    printf '%s\n' "${path}"
  else
    printf '%s/%s\n' "${base_dir}" "${path}"
  fi
}

DEFAULT_ENV_FILE_SENTINEL="__USE_DEFAULT_ENV_FILE__"

PI_APP_DIR_RAW="${1:?missing remote app dir}"
REMOTE_ARCHIVE_RAW="${2:?missing remote archive path}"
REMOTE_ENV_FILE_RAW="${3-${DEFAULT_ENV_FILE_SENTINEL}}"
SERVICE_RAW="${4-all}"

if [[ "${REMOTE_ENV_FILE_RAW}" == "${DEFAULT_ENV_FILE_SENTINEL}" ]]; then
  REMOTE_ENV_FILE_RAW=""
fi

PI_APP_DIR_EXPANDED="$(expand_home_path "${PI_APP_DIR_RAW}")"

echo "Remote app dir: ${PI_APP_DIR_EXPANDED}"
cd "${PI_APP_DIR_EXPANDED}"
PI_APP_DIR_REAL="$(pwd -P)"
REMOTE_ARCHIVE_EXPANDED="$(resolve_remote_path "${REMOTE_ARCHIVE_RAW}" "${HOME}")"
REMOTE_ENV_FILE_EXPANDED="$(resolve_remote_path "${REMOTE_ENV_FILE_RAW}" "${PI_APP_DIR_REAL}")"

RUN_ARGS=(
  --service "${SERVICE_RAW}"
  --archive "${REMOTE_ARCHIVE_EXPANDED}"
)

if [[ -n "${REMOTE_ENV_FILE_EXPANDED}" ]]; then
  RUN_ARGS+=(--env-file "${REMOTE_ENV_FILE_EXPANDED}")
fi

echo "Running on Pi: ./scripts/run_pi_images.sh ${RUN_ARGS[*]}"
if docker info >/dev/null 2>&1; then
  ./scripts/run_pi_images.sh "${RUN_ARGS[@]}"
elif sudo -n docker info >/dev/null 2>&1; then
  echo "Docker requires sudo on Pi; rerunning run_pi_images.sh via sudo."
  sudo -n -E ./scripts/run_pi_images.sh "${RUN_ARGS[@]}"
else
  cat <<'INNER_EOF'
Docker is not accessible for the remote user.

Fix one of these on the Raspberry Pi, then rerun:
  1. Add the user to the docker group and start a new login shell.
  2. Allow passwordless sudo for docker/script execution.
INNER_EOF
  exit 1
fi
echo "Remote deploy finished."
EOF
else
  echo "4/4 Skipping remote deploy."
fi

echo
echo "Done."
