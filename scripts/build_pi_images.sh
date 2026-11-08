#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd -- "${SCRIPT_DIR}/.." && pwd)"

PLATFORM="${PLATFORM:-linux/arm64}"
POSTGIS_IMAGE="${POSTGIS_IMAGE:-water_measure-postgis:pi}"
BACKEND_IMAGE="${BACKEND_IMAGE:-water_measure-backend:pi}"
WEB_IMAGE="${WEB_IMAGE:-water_measure-web:pi}"
OUTPUT_ARCHIVE=""
SERVICE="all"
SKIP_BACKEND_BUILD=0
SKIP_WEB_BUILD=0
OUTPUT_ARCHIVE_EXPLICIT=0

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
Build ARM64 Docker images for Raspberry Pi and export them as a tar.gz archive.

Usage:
  ./scripts/build_pi_images.sh [--service <all|backend|frontend>] [--output <archive-path>] [--backend-image <name:tag>] [--web-image <name:tag>] [--skip-backend-build] [--skip-web-build]

Examples:
  ./scripts/build_pi_images.sh
  ./scripts/build_pi_images.sh --service backend
  ./scripts/build_pi_images.sh --service frontend --output /tmp/water_measure-frontend-pi-images.tar.gz
  ./scripts/build_pi_images.sh --output /tmp/water_measure-pi-images.tar.gz
EOF
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --service)
      SERVICE="${2:-}"
      shift 2
      ;;
    --output)
      OUTPUT_ARCHIVE="${2:-}"
      OUTPUT_ARCHIVE_EXPLICIT=1
      shift 2
      ;;
    --backend-image)
      BACKEND_IMAGE="${2:-}"
      shift 2
      ;;
    --web-image)
      WEB_IMAGE="${2:-}"
      shift 2
      ;;
    --skip-backend-build)
      SKIP_BACKEND_BUILD=1
      shift
      ;;
    --skip-web-build)
      SKIP_WEB_BUILD=1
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

if [[ "${OUTPUT_ARCHIVE_EXPLICIT}" -eq 0 ]]; then
  case "${SERVICE}" in
    all)
      OUTPUT_ARCHIVE="${ROOT_DIR}/water_measure-pi-images.tar.gz"
      ;;
    backend)
      OUTPUT_ARCHIVE="${ROOT_DIR}/water_measure-backend-pi-images.tar.gz"
      ;;
    frontend)
      OUTPUT_ARCHIVE="${ROOT_DIR}/water_measure-frontend-pi-images.tar.gz"
      ;;
  esac
fi

BUILD_POSTGIS_IMAGE=0
BUILD_BACKEND_IMAGE=0
BUILD_WEB_IMAGE=0
case "${SERVICE}" in
  all)
    BUILD_POSTGIS_IMAGE=1
    BUILD_BACKEND_IMAGE=1
    BUILD_WEB_IMAGE=1
    ;;
  backend)
    BUILD_BACKEND_IMAGE=1
    ;;
  frontend)
    BUILD_WEB_IMAGE=1
    ;;
esac

require_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Missing required command: $1"
    exit 1
  fi
}

ensure_output_archive_writable() {
  local output_dir
  output_dir="$(dirname -- "${OUTPUT_ARCHIVE}")"

  mkdir -p "${output_dir}"

  if [[ -e "${OUTPUT_ARCHIVE}" && ! -w "${OUTPUT_ARCHIVE}" ]]; then
    cat <<EOF
Output archive is not writable: ${OUTPUT_ARCHIVE}

This usually means the file was created by a previous sudo run.
Fix it by removing or chowning that file, or choose a different path with --output.
EOF
    exit 1
  fi

  if [[ ! -w "${output_dir}" ]]; then
    cat <<EOF
Output directory is not writable: ${output_dir}

Choose a different --output path or fix directory permissions.
EOF
    exit 1
  fi
}

require_cmd docker
require_cmd gzip
if [[ "${BUILD_BACKEND_IMAGE}" -eq 1 ]]; then
  require_cmd sbt
  require_cmd find
fi
if [[ "${BUILD_WEB_IMAGE}" -eq 1 && "${SKIP_WEB_BUILD}" -eq 0 ]]; then
  require_cmd yarn
fi

if ! docker info >/dev/null 2>&1; then
  cat <<'EOF'
Docker daemon is not reachable.
On macOS, start Docker Desktop and wait until it shows "Engine running".
Then rerun this script.
EOF
  exit 1
fi

if ! docker buildx version >/dev/null 2>&1; then
  echo "docker buildx is required."
  exit 1
fi

echo "Using root: ${ROOT_DIR}"
echo "Service selection: ${SERVICE}"
echo "PostGIS image: ${POSTGIS_IMAGE}"
echo "Backend image: ${BACKEND_IMAGE}"
echo "Web image: ${WEB_IMAGE}"
echo "Output archive: ${OUTPUT_ARCHIVE}"

ensure_output_archive_writable

JAR_PATH=""
if [[ "${BUILD_BACKEND_IMAGE}" -eq 1 && "${SKIP_BACKEND_BUILD}" -eq 0 ]]; then
  echo "Building backend jar (SMSService)..."
  (
    cd "${ROOT_DIR}"
    sbt "project SMSService" assembly
  )
fi

if [[ "${BUILD_BACKEND_IMAGE}" -eq 1 ]]; then
  JAR_PATH="$(find "${ROOT_DIR}/SMSService/target" -name 'SMSService.jar' | head -n 1)"
  if [[ -z "${JAR_PATH}" ]]; then
    echo "Could not find SMSService.jar. Run sbt assembly first."
    exit 1
  fi
  echo "Backend jar: ${JAR_PATH}"
fi

if [[ "${BUILD_WEB_IMAGE}" -eq 1 && "${SKIP_WEB_BUILD}" -eq 0 ]]; then
  echo "Building frontend with runtime placeholders..."
  (
    cd "${ROOT_DIR}/SMSWeb"
    yarn install --frozen-lockfile
    REACT_APP_LOCAL_URL="REACT_APP_LOCAL_URL" \
      REACT_APP_TENANT_ID="REACT_APP_TENANT_ID" \
      REACT_APP_RAZOR_PAY_API_KEY="REACT_APP_RAZOR_PAY_API_KEY" \
      yarn build
  )
fi

if [[ "${BUILD_WEB_IMAGE}" -eq 1 && ! -d "${ROOT_DIR}/SMSWeb/build" ]]; then
  echo "Missing SMSWeb/build directory. Run web build first."
  exit 1
fi

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "${TMP_DIR}"' EXIT

IMAGES_TO_SAVE=()

if [[ "${BUILD_POSTGIS_IMAGE}" -eq 1 ]]; then
  mkdir -p "${TMP_DIR}/postgis"
  cp "${ROOT_DIR}/docker/pi/postgis/Dockerfile" "${TMP_DIR}/postgis/Dockerfile"
  cp "${ROOT_DIR}/docker/pi/postgis/init-postgis.sql" "${TMP_DIR}/postgis/init-postgis.sql"
  echo "Building ARM64 PostGIS image..."
  docker buildx build --platform "${PLATFORM}" -t "${POSTGIS_IMAGE}" "${TMP_DIR}/postgis" --load
  IMAGES_TO_SAVE+=("${POSTGIS_IMAGE}")
fi

if [[ "${BUILD_BACKEND_IMAGE}" -eq 1 ]]; then
  mkdir -p "${TMP_DIR}/backend/SMSService/target/scala-2.13"
  cp "${ROOT_DIR}/docker/pi/backend/Dockerfile" "${TMP_DIR}/backend/Dockerfile"
  cp "${JAR_PATH}" "${TMP_DIR}/backend/SMSService/target/scala-2.13/SMSService.jar"
  echo "Building ARM64 backend image..."
  docker buildx build --platform "${PLATFORM}" -t "${BACKEND_IMAGE}" "${TMP_DIR}/backend" --load
  IMAGES_TO_SAVE+=("${BACKEND_IMAGE}")
fi

if [[ "${BUILD_WEB_IMAGE}" -eq 1 ]]; then
  mkdir -p "${TMP_DIR}/web/SMSWeb" "${TMP_DIR}/web/docker/pi/web"
  cp "${ROOT_DIR}/docker/pi/web/Dockerfile" "${TMP_DIR}/web/Dockerfile"
  cp "${ROOT_DIR}/docker/pi/web/nginx.conf" "${TMP_DIR}/web/docker/pi/web/nginx.conf"
  cp "${ROOT_DIR}/SMSWeb/set-env.sh" "${TMP_DIR}/web/SMSWeb/set-env.sh"
  cp -R "${ROOT_DIR}/SMSWeb/build" "${TMP_DIR}/web/SMSWeb/build"
  echo "Building ARM64 web image..."
  docker buildx build --platform "${PLATFORM}" -t "${WEB_IMAGE}" "${TMP_DIR}/web" --load
  IMAGES_TO_SAVE+=("${WEB_IMAGE}")
fi

mkdir -p "$(dirname -- "${OUTPUT_ARCHIVE}")"
echo "Exporting images to ${OUTPUT_ARCHIVE} ..."
docker save "${IMAGES_TO_SAVE[@]}" | gzip > "${OUTPUT_ARCHIVE}"

echo
echo "Done."
echo "Copy archive to Pi:"
echo "  scp ${OUTPUT_ARCHIVE} <pi_user>@<pi_ip>:~/"
echo "On Pi run:"
echo "  cd ~/apps/water_measure"
echo "  ./scripts/run_pi_images.sh --service ${SERVICE} --archive ~/$(basename "${OUTPUT_ARCHIVE}")"
