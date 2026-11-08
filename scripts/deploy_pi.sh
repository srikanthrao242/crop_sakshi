#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd -- "${SCRIPT_DIR}/.." && pwd)"

APP_NAME="water-measure"
BACKEND_ENV_FILE="${ROOT_DIR}/.backend.env"
RUNTIME_OVERRIDE_ENV_FILE="${ROOT_DIR}/.backend.runtime.env"
WEB_ROOT="/var/www/water_measure_web"
TENANT_ID="${TENANT_ID:-52bbd98e-e03b-40a6-ba1a-0d44ca0f0597}"
HOST_INPUT="${HOST_INPUT:-}"
SOURCE_ENV_FILE="${ROOT_DIR}/docker/pi/.env"
JAVA_OPTS="${JAVA_OPTS:-}"
WEB_DIR="${ROOT_DIR}/SMSWeb"
INSTALL_SYSTEMD=1
CONFIGURE_NGINX=1

usage() {
  cat <<'EOF'
Usage:
  ./scripts/deploy_pi.sh [--host <pi-ip-or-hostname>] [--tenant-id <tenant-id>] [--env-file <path>] [--no-systemd] [--no-nginx]

Examples:
  ./scripts/deploy_pi.sh --host 192.168.1.45
  ./scripts/deploy_pi.sh --host raspberrypi.local --tenant-id 52bbd98e-e03b-40a6-ba1a-0d44ca0f0597
  ./scripts/deploy_pi.sh --env-file docker/pi/.env

Notes:
  - Run this script on the Raspberry Pi (not on Mac).
  - Frontend build uses yarn from SMSWeb/yarn.lock.
  - The script expects docker, docker compose, sbt, java, rsync, nginx, and yarn.
  - Native Pi deploy reads core runtime defaults from .backend.env and can import email/session/Razorpay overrides from docker/pi/.env.
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --host)
      HOST_INPUT="${2:-}"
      shift 2
      ;;
    --tenant-id)
      TENANT_ID="${2:-}"
      shift 2
      ;;
    --env-file)
      SOURCE_ENV_FILE="${2:-}"
      shift 2
      ;;
    --no-systemd)
      INSTALL_SYSTEMD=0
      shift
      ;;
    --no-nginx)
      CONFIGURE_NGINX=0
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

require_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Missing required command: $1"
    exit 1
  fi
}

if [[ -f "${ROOT_DIR}/docker/pi/load-env.sh" ]]; then
  # shellcheck disable=SC1091
  source "${ROOT_DIR}/docker/pi/load-env.sh"
fi

EXPLICIT_BACKEND_OVERRIDE_VARS=(
  PORT
  SYSTEM_ENV
  CONSUL_HOST
  CONSUL_PORT
  SESSION_SECRET_KEY
  SMS_EMAIL
  SMS_EMAIL_PASSWORD
  RAZOR_PAY_URL
  RAZOR_PAY_API_KEY
  RAZOR_PAY_API_SECRET
  JAVA_OPTS
)

quote_env_value() {
  local value="${1-}"
  printf "'%s'" "$(printf "%s" "$value" | sed "s/'/'\\\\''/g")"
}

SOURCE_ENV_KEYS=()
BACKEND_OVERRIDE_KEYS=()
FRONTEND_ENV_KEYS=()

collect_env_keys_from_file() {
  local env_file="$1"
  local line key
  local cr
  cr=$(printf '\r')
  SOURCE_ENV_KEYS=()

  while IFS= read -r line || [[ -n "$line" ]]; do
    line=${line%"$cr"}

    case "$line" in
      ""|\#*)
        continue
        ;;
      *=*)
        key=${line%%=*}
        ;;
      *)
        continue
        ;;
    esac

    if [[ "$key" =~ ^[A-Za-z_][A-Za-z0-9_]*$ ]]; then
      SOURCE_ENV_KEYS+=("$key")
    fi
  done < "$env_file"
}

array_contains() {
  local needle="$1"
  shift
  local item

  for item in "$@"; do
    if [[ "$item" == "$needle" ]]; then
      return 0
    fi
  done

  return 1
}

append_unique_key() {
  local key="$1"
  local array_name="$2"

  # shellcheck disable=SC2178,SC2128
  eval "local current_keys=(\"\${${array_name}[@]}\")"
  if ! array_contains "$key" "${current_keys[@]}"; then
    eval "${array_name}+=(\"\$key\")"
  fi
}

should_forward_backend_key() {
  case "$1" in
    DB_URL|DB_USER|DB_PASSWORD)
      return 1
      ;;
    POSTGRES_USER|POSTGRES_PASSWORD|POSTGRES_DB)
      return 1
      ;;
    POSTGRES_MEM_LIMIT|BACKEND_MEM_LIMIT)
      return 1
      ;;
    POSTGIS_IMAGE|BACKEND_IMAGE|WEB_IMAGE|COMPOSE_PROJECT_NAME|WEB_PORT)
      return 1
      ;;
    REACT_APP_*)
      return 1
      ;;
    *)
      return 0
      ;;
  esac
}

build_backend_override_keys() {
  local key
  BACKEND_OVERRIDE_KEYS=()

  for key in "${EXPLICIT_BACKEND_OVERRIDE_VARS[@]}"; do
    if [[ "${!key+x}" == x ]]; then
      append_unique_key "$key" BACKEND_OVERRIDE_KEYS
    fi
  done

  for key in "${SOURCE_ENV_KEYS[@]}"; do
    if should_forward_backend_key "$key" && [[ "${!key+x}" == x ]]; then
      append_unique_key "$key" BACKEND_OVERRIDE_KEYS
    fi
  done
}

write_runtime_override_file() {
  : > "${RUNTIME_OVERRIDE_ENV_FILE}"
  build_backend_override_keys

  for var_name in "${BACKEND_OVERRIDE_KEYS[@]}"; do
    if [[ "${!var_name+x}" == x ]]; then
      printf "%s=%s\n" "$var_name" "$(quote_env_value "${!var_name}")" >> "${RUNTIME_OVERRIDE_ENV_FILE}"
    fi
  done

  chmod 600 "${RUNTIME_OVERRIDE_ENV_FILE}" || true
}

load_runtime_override_env() {
  if [[ -f "${RUNTIME_OVERRIDE_ENV_FILE}" ]]; then
    set -a
    # shellcheck disable=SC1090
    source "${RUNTIME_OVERRIDE_ENV_FILE}"
    set +a
  fi
}

build_frontend_env_keys() {
  local key
  FRONTEND_ENV_KEYS=(
    REACT_APP_LOCAL_URL
    REACT_APP_TENANT_ID
    REACT_APP_RAZOR_PAY_API_KEY
  )

  for key in "${SOURCE_ENV_KEYS[@]}"; do
    if [[ "$key" == REACT_APP_* ]]; then
      append_unique_key "$key" FRONTEND_ENV_KEYS
    fi
  done
}

write_frontend_env_file() {
  local env_file_path="$1"
  local key

  REACT_APP_LOCAL_URL="${REACT_APP_LOCAL_URL:-${API_BASE_PATH}}"
  REACT_APP_TENANT_ID="${REACT_APP_TENANT_ID:-${TENANT_ID}}"
  REACT_APP_RAZOR_PAY_API_KEY="${REACT_APP_RAZOR_PAY_API_KEY:-${RAZOR_PAY_API_KEY:-}}"

  build_frontend_env_keys
  : > "${env_file_path}"

  for key in "${FRONTEND_ENV_KEYS[@]}"; do
    if [[ "${!key+x}" == x ]]; then
      printf "%s=%s\n" "$key" "$(quote_env_value "${!key}")" >> "${env_file_path}"
    fi
  done
}

SUDO=""
if [[ "${EUID}" -ne 0 ]]; then
  if command -v sudo >/dev/null 2>&1; then
    SUDO="sudo"
  else
    echo "This script needs root for nginx/systemd/web root operations, but sudo is not installed."
    exit 1
  fi
fi

APP_USER="${SUDO_USER:-${USER}}"
JAVA_BIN="$(command -v java || true)"

detect_host() {
  if [[ -n "${HOST_INPUT}" ]]; then
    echo "${HOST_INPUT}"
    return
  fi
  local detected
  detected="$(hostname -I 2>/dev/null | awk '{print $1}')"
  if [[ -n "${detected}" ]]; then
    echo "${detected}"
    return
  fi
  echo "127.0.0.1"
}

HOST="$(detect_host)"
API_BASE_PATH="/api/"

echo "Root directory: ${ROOT_DIR}"
echo "Deploy host: ${HOST}"
echo "Frontend API URL: ${API_BASE_PATH} (relative)"

require_cmd docker
require_cmd sbt
require_cmd rsync
require_cmd java
require_cmd yarn

if ! docker compose version >/dev/null 2>&1; then
  echo "docker compose plugin is required but unavailable."
  exit 1
fi

echo "1/6 Starting PostGIS and Consul with docker compose..."
(
  cd "${ROOT_DIR}/docker"
  docker compose up -d
)

if [[ ! -f "${BACKEND_ENV_FILE}" ]]; then
  echo "2/6 Creating default ${BACKEND_ENV_FILE} (edit secrets for production)..."
  cat > "${BACKEND_ENV_FILE}" <<'EOF'
PORT=9000
SYSTEM_ENV=DEV
CONSUL_HOST=127.0.0.1
CONSUL_PORT=8500
DB_URL=jdbc:postgresql://127.0.0.1:5432
DB_USER=postgres
DB_PASSWORD=postgres
SESSION_SECRET_KEY=change_this_to_strong_secret
SMS_EMAIL=
SMS_EMAIL_PASSWORD=
RAZOR_PAY_URL=https://api.razorpay.com
RAZOR_PAY_API_KEY=
RAZOR_PAY_API_SECRET=
REACT_APP_RAZOR_PAY_API_KEY=
JAVA_OPTS=-Xms256m -Xmx768m
EOF
else
  echo "2/6 Using existing ${BACKEND_ENV_FILE}"
fi

if [[ -n "${SOURCE_ENV_FILE}" && -f "${SOURCE_ENV_FILE}" ]]; then
  echo "2/6 Importing runtime overrides from ${SOURCE_ENV_FILE}"
  collect_env_keys_from_file "${SOURCE_ENV_FILE}"
  load_env_file "${SOURCE_ENV_FILE}"
elif [[ -n "${SOURCE_ENV_FILE}" && "${SOURCE_ENV_FILE}" != "${ROOT_DIR}/docker/pi/.env" ]]; then
  echo "Env file not found: ${SOURCE_ENV_FILE}"
  exit 1
else
  echo "2/6 No extra runtime env file found. Using ${BACKEND_ENV_FILE} only."
fi

write_runtime_override_file

set -a
# shellcheck disable=SC1090
source "${BACKEND_ENV_FILE}"
set +a
load_runtime_override_env
JAVA_OPTS="${JAVA_OPTS:--Xms256m -Xmx768m}"

echo "Backend JVM options: ${JAVA_OPTS}"

echo "3/6 Building backend jar (SMSService)..."
(
  cd "${ROOT_DIR}"
  sbt "project SMSService" assembly
)

JAR_PATH="$(find "${ROOT_DIR}" -name 'SMSService.jar' | head -n 1)"
if [[ -z "${JAR_PATH}" ]]; then
  echo "Could not find SMSService.jar after build."
  exit 1
fi

if [[ "${INSTALL_SYSTEMD}" -eq 1 ]]; then
  echo "4/6 Installing/updating systemd service for backend..."
  SERVICE_PATH="/etc/systemd/system/${APP_NAME}-backend.service"
  ${SUDO} tee "${SERVICE_PATH}" >/dev/null <<EOF
[Unit]
Description=Water Measure Backend Service
After=network.target docker.service
Requires=docker.service

[Service]
Type=simple
User=${APP_USER}
WorkingDirectory=${ROOT_DIR}
EnvironmentFile=${BACKEND_ENV_FILE}
EnvironmentFile=-${RUNTIME_OVERRIDE_ENV_FILE}
ExecStart=${JAVA_BIN} ${JAVA_OPTS} -Dconfig.override_with_env_vars=true -jar ${JAR_PATH}
Restart=always
RestartSec=5

[Install]
WantedBy=multi-user.target
EOF
  ${SUDO} systemctl daemon-reload
  ${SUDO} systemctl enable --now "${APP_NAME}-backend.service"
else
  echo "4/6 Starting backend in background (no systemd)..."
  pkill -f "SMSService.jar" >/dev/null 2>&1 || true
  (
    cd "${ROOT_DIR}"
    set -a
    # shellcheck disable=SC1090
    source "${BACKEND_ENV_FILE}"
    set +a
    load_runtime_override_env
    # shellcheck disable=SC2086
    nohup "${JAVA_BIN}" ${JAVA_OPTS} -Dconfig.override_with_env_vars=true -jar "${JAR_PATH}" > "${ROOT_DIR}/backend.log" 2>&1 &
  )
fi

echo "5/6 Building and publishing frontend..."
(
  cd "${WEB_DIR}"
  set -a
  # shellcheck disable=SC1090
  source "${BACKEND_ENV_FILE}"
  set +a
  load_runtime_override_env
  write_frontend_env_file ".env.production"
  yarn install --frozen-lockfile
  yarn build
  ${SUDO} mkdir -p "${WEB_ROOT}"
  ${SUDO} rsync -a --delete build/ "${WEB_ROOT}/"
)

if [[ "${CONFIGURE_NGINX}" -eq 1 ]]; then
  echo "6/6 Configuring nginx reverse proxy..."
  require_cmd nginx
  NGINX_SITE="/etc/nginx/sites-available/water_measure_web"
  ${SUDO} tee "${NGINX_SITE}" >/dev/null <<EOF
server {
    listen 80;
    server_name _;

    root ${WEB_ROOT};
    index index.html;

    location / {
        try_files \$uri /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:9000/;
        proxy_http_version 1.1;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
        proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto \$scheme;
    }

    location /api/ws/ {
        proxy_pass http://127.0.0.1:9000/ws/;
        proxy_http_version 1.1;
        proxy_set_header Upgrade \$http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host \$host;
    }
}
EOF
  ${SUDO} ln -sf /etc/nginx/sites-available/water_measure_web /etc/nginx/sites-enabled/water_measure_web
  ${SUDO} rm -f /etc/nginx/sites-enabled/default
  ${SUDO} nginx -t
  ${SUDO} systemctl enable --now nginx
  ${SUDO} systemctl restart nginx
fi

echo
echo "Deployment completed."
echo "Open: http://${HOST}/"
echo "API via proxy: http://${HOST}/api/"
if [[ "${INSTALL_SYSTEMD}" -eq 1 ]]; then
  echo "Backend status: sudo systemctl status ${APP_NAME}-backend.service --no-pager"
else
  echo "Backend log: ${ROOT_DIR}/backend.log"
fi
echo "DB status: docker compose -f ${ROOT_DIR}/docker/docker-compose.yml ps"
