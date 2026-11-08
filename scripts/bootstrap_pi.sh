#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd -- "${SCRIPT_DIR}/.." && pwd)"

HOST_INPUT="${HOST_INPUT:-}"
TENANT_ID="${TENANT_ID:-}"
SOURCE_ENV_FILE=""
SKIP_UPGRADE=0

usage() {
  cat <<'EOF'
Bootstrap Raspberry Pi and deploy Water Measure in one run.

Usage:
  ./scripts/bootstrap_pi.sh [--host <pi-ip-or-hostname>] [--tenant-id <tenant-id>] [--env-file <path>] [--skip-upgrade]

Examples:
  ./scripts/bootstrap_pi.sh --host raspberrypi.local
  ./scripts/bootstrap_pi.sh --host 192.168.1.45 --tenant-id 52bbd98e-e03b-40a6-ba1a-0d44ca0f0597
  ./scripts/bootstrap_pi.sh --env-file docker/pi/.env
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
    --skip-upgrade)
      SKIP_UPGRADE=1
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

if [[ ! -f "${ROOT_DIR}/scripts/deploy_pi.sh" ]]; then
  echo "deploy_pi.sh not found under ${ROOT_DIR}/scripts."
  echo "Run this from inside the water_measure repo."
  exit 1
fi

if [[ "$(uname -s)" != "Linux" ]]; then
  echo "This script must run on Raspberry Pi Linux."
  exit 1
fi

if ! command -v sudo >/dev/null 2>&1; then
  echo "sudo is required."
  exit 1
fi

echo "Installing OS packages..."
sudo apt update
if [[ "${SKIP_UPGRADE}" -eq 0 ]]; then
  sudo apt -y upgrade
fi
sudo apt install -y git curl ca-certificates gnupg nginx rsync

echo "Installing Java..."
NEED_JAVA=1
if command -v java >/dev/null 2>&1; then
  JAVA_MAJOR="$(java -version 2>&1 | awk -F '[\".]' '/version/ {if ($2=="1") print $3; else print $2; exit}')"
  if [[ -n "${JAVA_MAJOR}" && "${JAVA_MAJOR}" -ge 17 ]]; then
    NEED_JAVA=0
  fi
fi
if [[ "${NEED_JAVA}" -eq 1 ]]; then
  if apt-cache show openjdk-17-jdk >/dev/null 2>&1; then
    sudo apt install -y openjdk-17-jdk
  elif apt-cache show openjdk-21-jdk >/dev/null 2>&1; then
    sudo apt install -y openjdk-21-jdk
  elif apt-cache show default-jdk >/dev/null 2>&1; then
    sudo apt install -y default-jdk
  else
    echo "Unable to find a Java JDK package (openjdk-17-jdk/openjdk-21-jdk/default-jdk)."
    exit 1
  fi
fi

echo "Installing Node.js 20..."
NEED_NODE=1
if command -v node >/dev/null 2>&1; then
  NODE_MAJOR="$(node -v | sed -E 's/^v([0-9]+).*/\1/')"
  if [[ "${NODE_MAJOR}" -ge 20 ]]; then
    NEED_NODE=0
  fi
fi
if [[ "${NEED_NODE}" -eq 1 ]]; then
  curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
  sudo apt install -y nodejs
fi

echo "Installing Yarn..."
if ! command -v yarn >/dev/null 2>&1; then
  if command -v corepack >/dev/null 2>&1; then
    sudo corepack enable
    sudo corepack prepare yarn@stable --activate
  else
    sudo npm install -g yarn
  fi
fi

echo "Installing Docker..."
if ! command -v docker >/dev/null 2>&1; then
  curl -fsSL https://get.docker.com | sh
fi
sudo systemctl enable --now docker
if ! id -nG "${USER}" | grep -qw docker; then
  sudo usermod -aG docker "${USER}"
fi

echo "Installing sbt..."
if ! command -v sbt >/dev/null 2>&1; then
  INSTALL_SBT_OK=0
  echo "Trying sbt via apt repository..."
  echo "deb [signed-by=/usr/share/keyrings/sbt.gpg] https://repo.scala-sbt.org/scalasbt/debian all main" | sudo tee /etc/apt/sources.list.d/sbt.list >/dev/null
  if curl -fsSL "https://keyserver.ubuntu.com/pks/lookup?op=get&search=0x99e82a75642ac823" | gpg --dearmor | sudo tee /usr/share/keyrings/sbt.gpg >/dev/null; then
    if sudo apt update && sudo apt install -y sbt; then
      INSTALL_SBT_OK=1
    fi
  fi

  if [[ "${INSTALL_SBT_OK}" -ne 1 ]]; then
    echo "sbt apt install failed, cleaning apt source and using sbt-extras fallback..."
    sudo rm -f /etc/apt/sources.list.d/sbt.list /etc/apt/sources.list.d/sbt_old.list
    sudo apt update
    sudo curl -fsSL -o /usr/local/bin/sbt https://raw.githubusercontent.com/paulp/sbt-extras/master/sbt
    sudo chmod +x /usr/local/bin/sbt
  fi
fi

echo "Tool versions:"
java -version || true
node -v || true
npm -v || true
yarn -v || true
docker --version || true
docker compose version || true
sbt --version || true
nginx -v || true

DEPLOY_CMD=( "./scripts/deploy_pi.sh" )
if [[ -n "${HOST_INPUT}" ]]; then
  DEPLOY_CMD+=( "--host" "${HOST_INPUT}" )
fi
if [[ -n "${TENANT_ID}" ]]; then
  DEPLOY_CMD+=( "--tenant-id" "${TENANT_ID}" )
fi
if [[ -n "${SOURCE_ENV_FILE}" ]]; then
  DEPLOY_CMD+=( "--env-file" "${SOURCE_ENV_FILE}" )
fi

echo "Starting app deployment..."
cd "${ROOT_DIR}"
if docker info >/dev/null 2>&1; then
  "${DEPLOY_CMD[@]}"
else
  echo "Docker group is not active in this shell yet; running deploy with sudo once."
  sudo -E "${DEPLOY_CMD[@]}"
fi

echo "All done."
