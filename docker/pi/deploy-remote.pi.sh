#!/bin/sh

set -eu

usage() {
  echo "Usage: $0 <ssh-target> <remote-project-path> [remote-env-file]" >&2
  echo "Example: $0 pi@192.168.1.50 /home/pi/water_measure" >&2
  echo "Example: SKIP_BUILD=1 $0 pi@192.168.1.50 /home/pi/water_measure /home/pi/water_measure/docker/pi/.env" >&2
}

shell_quote() {
  printf "'%s'" "$(printf "%s" "$1" | sed "s/'/'\\\\''/g")"
}

append_forward_env() {
  var_name=$1
  eval "var_is_set=\${$var_name+x}"
  if [ "${var_is_set:-}" = x ]; then
    eval "var_value=\${$var_name}"
    REMOTE_FORWARD_EXPORTS="${REMOTE_FORWARD_EXPORTS}export ${var_name}=$(shell_quote "$var_value")
"
  fi
}

if [ "$#" -lt 2 ] || [ "$#" -gt 3 ]; then
  usage
  exit 1
fi

REMOTE_HOST=$1
REMOTE_PROJECT_PATH=$2
REMOTE_ENV_FILE=${3:-}
REMOTE_SKIP_BUILD=${SKIP_BUILD:-0}
REMOTE_FORWARD_EXPORTS=""

FORWARDED_ENV_VARS="
POSTGRES_USER
POSTGRES_PASSWORD
POSTGRES_DB
PORT
SYSTEM_ENV
DB_URL
DB_USER
DB_PASSWORD
SESSION_SECRET_KEY
SMS_EMAIL
SMS_EMAIL_PASSWORD
RAZOR_PAY_URL
RAZOR_PAY_API_KEY
RAZOR_PAY_API_SECRET
JAVA_OPTS
POSTGRES_MEM_LIMIT
BACKEND_MEM_LIMIT
BACKEND_IMAGE
WEB_IMAGE
COMPOSE_PROJECT_NAME
WEB_PORT
REACT_APP_LOCAL_URL
REACT_APP_TENANT_ID
REACT_APP_RAZOR_PAY_API_KEY
SBT_OPTS
"

for env_var in $FORWARDED_ENV_VARS; do
  append_forward_env "$env_var"
done

echo "Deploying water_measure on $REMOTE_HOST from $REMOTE_PROJECT_PATH"

REMOTE_PROJECT_PATH_Q=$(shell_quote "$REMOTE_PROJECT_PATH")
REMOTE_ENV_FILE_Q=$(shell_quote "$REMOTE_ENV_FILE")
REMOTE_SKIP_BUILD_Q=$(shell_quote "$REMOTE_SKIP_BUILD")

ssh "$REMOTE_HOST" /bin/sh <<EOF
set -eu

REMOTE_PROJECT_PATH=$REMOTE_PROJECT_PATH_Q
REMOTE_ENV_FILE=$REMOTE_ENV_FILE_Q
REMOTE_SKIP_BUILD=$REMOTE_SKIP_BUILD_Q

$REMOTE_FORWARD_EXPORTS

REMOTE_PROJECT_PATH_TRIMMED="\${REMOTE_PROJECT_PATH%/}"
REMOTE_PROJECT_BASENAME=\$(basename "\$REMOTE_PROJECT_PATH_TRIMMED")

if [ -f "\$REMOTE_PROJECT_PATH_TRIMMED/deploy.pi.sh" ] && [ -f "\$REMOTE_PROJECT_PATH_TRIMMED/docker-compose.pi.yml" ]; then
  REMOTE_PI_DIR="\$REMOTE_PROJECT_PATH_TRIMMED"
elif [ -d "\$REMOTE_PROJECT_PATH_TRIMMED/docker/pi" ]; then
  REMOTE_PI_DIR="\$REMOTE_PROJECT_PATH_TRIMMED/docker/pi"
else
  REMOTE_PI_DIR="\$REMOTE_PROJECT_PATH_TRIMMED/docker/pi"
fi

if [ ! -d "\$REMOTE_PI_DIR" ]; then
  AUTO_MATCHES=\$(find "\$HOME" -maxdepth 6 -type f -path "*/\$REMOTE_PROJECT_BASENAME/docker/pi/deploy.pi.sh" 2>/dev/null | sed 's#/deploy.pi.sh\$##')
  MATCH_COUNT=\$(printf "%s\n" "\$AUTO_MATCHES" | sed '/^$/d' | wc -l | tr -d ' ')

  if [ "\$MATCH_COUNT" = "1" ]; then
    REMOTE_PI_DIR=\$(printf "%s\n" "\$AUTO_MATCHES" | sed '/^$/d')
    echo "Using discovered remote deployment directory: \$REMOTE_PI_DIR" >&2
  else
    echo "Remote deployment directory not found: \$REMOTE_PI_DIR" >&2
    if [ "\$MATCH_COUNT" -gt 1 ]; then
      echo "Multiple remote candidates were found under \$HOME. Use one of these paths:" >&2
      printf "%s\n" "\$AUTO_MATCHES" | sed '/^$/d' >&2
    else
      echo "No matching repo was found under \$HOME." >&2
    fi
    echo "Pass either the remote repo root or the remote docker/pi directory." >&2
    exit 1
  fi
fi

cd "\$REMOTE_PI_DIR"

if [ -n "\$REMOTE_ENV_FILE" ] && [ ! -f "\$REMOTE_ENV_FILE" ]; then
  echo "Remote env file not found: \$REMOTE_ENV_FILE" >&2
  exit 1
fi

if [ -n "\$REMOTE_ENV_FILE" ]; then
  ENV_FILE="\$REMOTE_ENV_FILE" SKIP_BUILD="\$REMOTE_SKIP_BUILD" ./deploy.pi.sh
else
  SKIP_BUILD="\$REMOTE_SKIP_BUILD" ./deploy.pi.sh
fi
EOF
