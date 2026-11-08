#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd -- "${SCRIPT_DIR}/.." && pwd)"
LOAD_ENV_SCRIPT="${ROOT_DIR}/docker/pi/load-env.sh"

ARCHIVE_PATH="${HOME}/water_measure-pi-images.tar.gz"
COMPOSE_FILE="${ROOT_DIR}/docker/pi/docker-compose.pi.yml"
ENV_FILE="${ROOT_DIR}/docker/pi/.env"
COMPOSE_ENV_FILE="${ENV_FILE}"
COMPOSE_OVERRIDE_FILE=""
SERVICE="all"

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

usage() {
  cat <<'EOF'
Load exported images on Raspberry Pi and run the selected docker compose services.

Usage:
  ./scripts/run_pi_images.sh [--service <all|backend|frontend>] [--archive <path-to-images.tar.gz>] [--env-file <path-to-env-file>]

Examples:
  ./scripts/run_pi_images.sh
  ./scripts/run_pi_images.sh --service backend --archive ~/water_measure-backend-pi-images.tar.gz
  ./scripts/run_pi_images.sh --service frontend --archive ~/water_measure-frontend-pi-images.tar.gz
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --service)
      SERVICE="${2:-}"
      shift 2
      ;;
    --archive)
      ARCHIVE_PATH="${2:-}"
      shift 2
      ;;
    --env-file)
      ENV_FILE="${2:-}"
      shift 2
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

require_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Missing required command: $1"
    exit 1
  fi
}

get_env_value() {
  local key="$1"
  local line=""
  local value=""
  local found=1
  local cr=$'\r'

  if [[ ! -f "${ENV_FILE}" ]]; then
    return 0
  fi

  while IFS= read -r line || [[ -n "${line}" ]]; do
    line="${line%"${cr}"}"

    case "${line}" in
      ""|\#*)
        continue
        ;;
      "${key}"=*)
        value="${line#*=}"
        found=0
        ;;
    esac
  done < "${ENV_FILE}"

  if [[ "${found}" -eq 0 ]]; then
    printf '%s\n' "${value}"
  fi
}

validate_backend_email_env() {
  local has_sms_email=1
  local has_sms_email_password=1
  local has_nestham_email=1
  local has_nestham_email_password=1

  if grep -q '^SMS_EMAIL=' "${ENV_FILE}"; then
    has_sms_email=0
  fi
  if grep -q '^SMS_EMAIL_PASSWORD=' "${ENV_FILE}"; then
    has_sms_email_password=0
  fi
  if grep -q '^NESTHAM_EMAIL=' "${ENV_FILE}"; then
    has_nestham_email=0
  fi
  if grep -q '^NESTHAM_EMAIL_PASSWORD=' "${ENV_FILE}"; then
    has_nestham_email_password=0
  fi

  if [[ "${has_nestham_email}" -eq 0 || "${has_nestham_email_password}" -eq 0 ]]; then
    if [[ "${has_sms_email}" -ne 0 || "${has_sms_email_password}" -ne 0 ]]; then
      cat <<EOF
The backend deploy env file contains NESTHAM_* email keys but water_measure expects SMS_* keys:
  SMS_EMAIL
  SMS_EMAIL_PASSWORD

Update ${ENV_FILE} and rerun the deploy.
EOF
      exit 1
    fi
  fi

  if [[ "${has_sms_email}" -ne 0 || "${has_sms_email_password}" -ne 0 ]]; then
    cat <<EOF
Missing SMS email settings in ${ENV_FILE}.

Backend deploys for water_measure expect:
  SMS_EMAIL=your_email@gmail.com
  SMS_EMAIL_PASSWORD=your_gmail_app_password

If you copied values from s_health, rename:
  NESTHAM_EMAIL -> SMS_EMAIL
  NESTHAM_EMAIL_PASSWORD -> SMS_EMAIL_PASSWORD
EOF
    exit 1
  fi
}

set_env_value() {
  local key="$1"
  local value="$2"
  if grep -q "^${key}=" "${ENV_FILE}"; then
    sed -i "s#^${key}=.*#${key}=${value}#" "${ENV_FILE}"
  else
    echo "${key}=${value}" >> "${ENV_FILE}"
  fi

  if [[ "${COMPOSE_ENV_FILE}" != "${ENV_FILE}" ]]; then
    if grep -q "^${key}=" "${COMPOSE_ENV_FILE}"; then
      sed -i "s#^${key}=.*#${key}=${value}#" "${COMPOSE_ENV_FILE}"
    else
      echo "${key}=${value}" >> "${COMPOSE_ENV_FILE}"
    fi
  fi
}

yaml_quote() {
  local value="$1"
  value="${value//\'/\'\'}"
  printf "'%s'" "${value}"
}

compose_cmd() {
  local compose_args=(
    docker compose
    --env-file "${COMPOSE_ENV_FILE}"
    -f "${COMPOSE_FILE}"
  )

  if [[ -n "${COMPOSE_OVERRIDE_FILE}" ]]; then
    compose_args+=(-f "${COMPOSE_OVERRIDE_FILE}")
  fi

  compose_args+=("$@")
  "${compose_args[@]}"
}

remove_service_container() {
  local compose_service="$1"
  compose_cmd stop "${compose_service}" >/dev/null 2>&1 || true
  compose_cmd rm -f "${compose_service}" >/dev/null 2>&1 || true
}

remove_service_image() {
  local image_name="$1"
  docker image rm -f "${image_name}" >/dev/null 2>&1 || true
}

run_compose_up() {
  local output
  if output="$(compose_cmd up -d "$@" 2>&1)"; then
    echo "${output}"
    return 0
  fi
  echo "${output}"
  return 1
}

start_with_web_port_fallback() {
  local original_port
  local output

  original_port="$(get_env_value WEB_PORT)"
  original_port="${original_port:-8081}"

  is_port_conflict() {
    echo "$1" | grep -Eqi "address already in use|port is already allocated|failed to set up container networking|bind for 0\\.0\\.0\\.0:"
  }

  if output="$(compose_cmd up -d "$@" 2>&1)"; then
    echo "${output}"
    return 0
  fi

  echo "${output}"
  if ! is_port_conflict "${output}"; then
    return 1
  fi

  echo "Port conflict detected while starting web container."
  for fallback_port in 8081 8082 8090 3000; do
    if [[ "${fallback_port}" == "${original_port}" ]]; then
      continue
    fi
    echo "Retrying with WEB_PORT=${fallback_port} ..."
    set_env_value "WEB_PORT" "${fallback_port}"
    if output="$(compose_cmd up -d "$@" 2>&1)"; then
      echo "${output}"
      return 0
    fi
    echo "${output}"
    if ! is_port_conflict "${output}"; then
      echo "Start failed for a reason other than port conflict."
      return 1
    fi
  done

  set_env_value "WEB_PORT" "${original_port}"
  echo "Unable to start stack after trying fallback ports."
  return 1
}

verify_image_present() {
  local image_name="$1"
  if ! docker image inspect "${image_name}" >/dev/null 2>&1; then
    echo "Expected image was not loaded: ${image_name}"
    exit 1
  fi
}

start_selected_services() {
  case "${SERVICE}" in
    backend)
      run_compose_up backend
      ;;
    frontend)
      start_with_web_port_fallback --no-deps web
      ;;
    all)
      run_compose_up backend
      start_with_web_port_fallback --no-deps web
      ;;
  esac
}

verify_backend_runtime_email_env() {
  local container_id
  local runtime_email=""
  local runtime_password_len="0"

  container_id="$(compose_cmd ps -q backend 2>/dev/null | tail -n 1 || true)"
  if [[ -z "${container_id}" ]]; then
    echo "Unable to determine backend container id for runtime email verification."
    exit 1
  fi

  runtime_email="$(docker inspect --format '{{range .Config.Env}}{{println .}}{{end}}' "${container_id}" | sed -n 's/^SMS_EMAIL=//p' | tail -n 1)"
  runtime_password_len="$(docker inspect --format '{{range .Config.Env}}{{println .}}{{end}}' "${container_id}" | sed -n 's/^SMS_EMAIL_PASSWORD=//p' | tail -n 1 | awk '{print length($0)}')"
  runtime_password_len="${runtime_password_len:-0}"

  echo "Backend runtime email env: SMS_EMAIL=${runtime_email:-<empty>}, SMS_EMAIL_PASSWORD length=${runtime_password_len}"

  if [[ "${runtime_password_len}" == "0" ]]; then
    cat <<EOF
Backend container started without SMS_EMAIL_PASSWORD.

Expected backend runtime env:
  SMS_EMAIL=${SMS_EMAIL:-<empty>}
  SMS_EMAIL_PASSWORD length>0

Check that the Pi is running the latest scripts from ${ROOT_DIR} and rerun the deploy.
EOF
    exit 1
  fi
}

require_cmd docker
require_cmd gzip

if ! docker compose version >/dev/null 2>&1; then
  echo "docker compose plugin is required."
  exit 1
fi

if [[ ! -f "${COMPOSE_FILE}" ]]; then
  echo "Missing compose file: ${COMPOSE_FILE}"
  exit 1
fi

if [[ ! -f "${ENV_FILE}" ]]; then
  echo "Creating default env file at ${ENV_FILE}"
  mkdir -p "$(dirname -- "${ENV_FILE}")"
  cp "${ROOT_DIR}/docker/pi/.env.example" "${ENV_FILE}"
  echo "Review and update secrets in ${ENV_FILE}."
fi

if [[ -f "${LOAD_ENV_SCRIPT}" ]]; then
  # shellcheck disable=SC1090
  . "${LOAD_ENV_SCRIPT}"
  load_env_file "${ENV_FILE}"
fi

if [[ -n "${SMS_EMAIL_PASSWORD:-}" ]]; then
  SMS_EMAIL_PASSWORD="${SMS_EMAIL_PASSWORD//[[:space:]]/}"
  export SMS_EMAIL_PASSWORD
fi

loaded_sms_password_len=0
if [[ -n "${SMS_EMAIL_PASSWORD:-}" ]]; then
  loaded_sms_password_len="${#SMS_EMAIL_PASSWORD}"
fi
echo "Loaded Pi email env: SMS_EMAIL=${SMS_EMAIL:-srikanthrao242@gmail.com}, SMS_EMAIL_PASSWORD length=${loaded_sms_password_len}"

COMPOSE_ENV_FILE="$(mktemp "${TMPDIR:-/tmp}/water_measure-compose-env.XXXXXX")"
COMPOSE_OVERRIDE_FILE="$(mktemp "${TMPDIR:-/tmp}/water_measure-compose-override.XXXXXX.yml")"
trap 'rm -f "${COMPOSE_ENV_FILE}" "${COMPOSE_OVERRIDE_FILE}"' EXIT
cp "${ENV_FILE}" "${COMPOSE_ENV_FILE}"

if [[ -n "${SMS_EMAIL_PASSWORD:-}" ]]; then
  if grep -q '^SMS_EMAIL_PASSWORD=' "${COMPOSE_ENV_FILE}"; then
    sed -i "s#^SMS_EMAIL_PASSWORD=.*#SMS_EMAIL_PASSWORD=${SMS_EMAIL_PASSWORD}#" "${COMPOSE_ENV_FILE}"
  else
    echo "SMS_EMAIL_PASSWORD=${SMS_EMAIL_PASSWORD}" >> "${COMPOSE_ENV_FILE}"
  fi
fi

cat > "${COMPOSE_OVERRIDE_FILE}" <<EOF
services:
  backend:
    environment:
      SMS_EMAIL: $(yaml_quote "${SMS_EMAIL:-}")
      SMS_EMAIL_PASSWORD: $(yaml_quote "${SMS_EMAIL_PASSWORD:-}")
EOF

if [[ ! -f "${ARCHIVE_PATH}" ]]; then
  echo "Archive not found: ${ARCHIVE_PATH}"
  exit 1
fi

BACKEND_IMAGE_NAME="$(get_env_value BACKEND_IMAGE)"
BACKEND_IMAGE_NAME="${BACKEND_IMAGE_NAME:-water_measure-backend:pi}"
POSTGIS_IMAGE_NAME="$(get_env_value POSTGIS_IMAGE)"
POSTGIS_IMAGE_NAME="${POSTGIS_IMAGE_NAME:-water_measure-postgis:pi}"
WEB_IMAGE_NAME="$(get_env_value WEB_IMAGE)"
WEB_IMAGE_NAME="${WEB_IMAGE_NAME:-water_measure-web:pi}"

echo "Preparing ${SERVICE} deploy..."
case "${SERVICE}" in
  backend)
    remove_service_container backend
    remove_service_image "${BACKEND_IMAGE_NAME}"
    ;;
  frontend)
    remove_service_container web
    remove_service_image "${WEB_IMAGE_NAME}"
    ;;
  all)
    remove_service_container postgis
    remove_service_container web
    remove_service_container backend
    remove_service_image "${POSTGIS_IMAGE_NAME}"
    remove_service_image "${WEB_IMAGE_NAME}"
    remove_service_image "${BACKEND_IMAGE_NAME}"
    ;;
esac

echo "Loading images from ${ARCHIVE_PATH} ..."
case "${ARCHIVE_PATH}" in
  *.tar.gz|*.tgz)
    gzip -dc "${ARCHIVE_PATH}" | docker load
    ;;
  *.tar)
    docker load -i "${ARCHIVE_PATH}"
    ;;
  *)
    echo "Unsupported archive format. Use .tar or .tar.gz"
    exit 1
    ;;
esac

case "${SERVICE}" in
  backend)
    verify_image_present "${BACKEND_IMAGE_NAME}"
    ;;
  frontend)
    verify_image_present "${WEB_IMAGE_NAME}"
    ;;
  all)
    verify_image_present "${POSTGIS_IMAGE_NAME}"
    verify_image_present "${BACKEND_IMAGE_NAME}"
    verify_image_present "${WEB_IMAGE_NAME}"
    ;;
esac

echo "Starting selected docker compose services..."
start_selected_services

case "${SERVICE}" in
  backend|all)
    verify_backend_runtime_email_env
    ;;
esac

echo
echo "Compose status:"
compose_cmd ps

echo
echo "Stack status:"
compose_cmd ps

PI_IP="$(hostname -I | awk '{print $1}')"
WEB_PORT_VALUE="$(get_env_value WEB_PORT)"
WEB_PORT_VALUE="${WEB_PORT_VALUE:-8080}"
echo
case "${SERVICE}" in
  backend)
    echo "Backend updated inside Docker. Access it through the web proxy or compose network."
    ;;
  frontend|all)
    echo "Open app: http://${PI_IP}:${WEB_PORT_VALUE}/"
    echo "Open docs: http://${PI_IP}:${WEB_PORT_VALUE}/api/docs/index.html"
    ;;
esac
