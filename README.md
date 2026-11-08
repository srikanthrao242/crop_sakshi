# Society Management System

Society Management System

## Documentation

- Raspberry Pi deploy and update guide: `docs/RASPBERRY_PI_DEPLOYMENT.md`

# Local Development

1. Install Docker https://www.docker.com
2. Install HomeBrew for
   OSX `/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"`
3. `brew install git sbt yarn`
4. Install SDKMan `curl -s "https://get.sdkman.io" | bash`
5. Install Java `sdk install java 17.0.7-zulu`
6. Install Scala `sdk install scala 2.13 `
7. Start environment `docker compose -f ./docker/docker-compose.yml up -d` in the root project
8. Confirm all services have started by running `docker ps`

## Memory

Modify based on your system ram

```
export SBT_OPTS="-Xms2048m -Xmx4096m -Xss4m -XX:+UseG1GC"
```

## Raspberry Pi Deployment

`water_measure` now supports the same two Raspberry Pi deployment styles used in `s_health`:

- native Pi deploy/update with Java, nginx, and systemd on the Pi
- Docker image publish from Mac to Pi for faster day-to-day updates

Recommended guide: [`docs/RASPBERRY_PI_DEPLOYMENT.md`](./docs/RASPBERRY_PI_DEPLOYMENT.md)

Low-level Pi docker details: [`docker/pi/README.md`](./docker/pi/README.md)

### Native Pi Setup And Update

Run this on the Raspberry Pi after the repo is present there:

```sh
./scripts/bootstrap_pi.sh --host raspberrypi.local
```

For later Pi-side updates:

```sh
git pull
./scripts/deploy_pi.sh --host raspberrypi.local
```

This path starts PostGIS and Consul from `docker/docker-compose.yml`, builds `SMSService.jar` locally on the Pi, updates the backend systemd service, rebuilds the web app from `SMSWeb`, and publishes it through nginx.
If `docker/pi/.env` exists, the native Pi deploy now imports safe backend runtime overrides from there automatically and passes all `REACT_APP_*` values through to the frontend build, while still keeping the native DB connection from `.backend.env`.

### Quick Start

1. Full deploy from your local machine:

```sh
./scripts/deploy_local_to_pi.sh --pi-host <PI_IP_OR_HOSTNAME> --pi-user <PI_USER> --pi-app-dir '~/apps/water_measure' --local-env-file docker/pi/.env
./scripts/deploy_local_to_pi.sh \
    --pi-host 192.168.1.8 \
    --pi-user srikanth \
    --pi-app-dir 'water_measure' \
    --env-file 'docker/pi/.env' \
    --local-env-file docker/pi/.env
    
   ./scripts/deploy_local_to_pi.sh \
    --pi-host 192.168.1.8 \
    --pi-user srikanth \
    --pi-app-dir 'water_measure' \
    --local-env-file docker/pi/.env \
    --skip-build \
    --skip-upload 
```

Run the deploy script as your normal user, not with local `sudo`, so SSH/rsync/scp keep using your user SSH keys.
`--env-file` is the Pi-side path; use `--local-env-file` when you want to upload your local dotenv file first.

2. Backend-only update:

```sh
./scripts/publish_pi_backend.sh --pi-host <PI_IP_OR_HOSTNAME> --pi-user <PI_USER>
```

3. Frontend-only update:

```sh
./scripts/publish_pi_frontend.sh --pi-host <PI_IP_OR_HOSTNAME> --pi-user <PI_USER>
```

4. If you are running manually on the Pi, copy the env template:

```sh
cp docker/pi/.env.example docker/pi/.env
```

5. Edit `docker/pi/.env`.

### Same Raspberry Pi as `s_health`

- `water_measure` defaults to `COMPOSE_PROJECT_NAME=water_measure`
- `water_measure` defaults to `WEB_PORT=8081`
- the backend is not exposed on the host
- the PostGIS database is not exposed on the host
- nginx proxies `/api` to the backend internally

This lets `water_measure` run beside `s_health` without colliding on container names, Docker networks, or the public web port.

### Required Environment Values

Reuse the same Gmail and Razorpay values you already use for `s_health` where appropriate.

Minimum values to set in `docker/pi/.env`:

```dotenv
SESSION_SECRET_KEY=...
SMS_EMAIL=...
SMS_EMAIL_PASSWORD=...
RAZOR_PAY_API_KEY=...
RAZOR_PAY_API_SECRET=...
REACT_APP_RAZOR_PAY_API_KEY=...
```

Important notes:

- `RAZOR_PAY_API_KEY` and `RAZOR_PAY_API_SECRET` are used by the backend.
- `REACT_APP_RAZOR_PAY_API_KEY` is the public Razorpay key used by the frontend checkout.
- In most cases `REACT_APP_RAZOR_PAY_API_KEY` should be the same Razorpay key id as `RAZOR_PAY_API_KEY`.
- If `REACT_APP_RAZOR_PAY_API_KEY` is not set explicitly, `deploy.pi.sh` falls back to `RAZOR_PAY_API_KEY` for the web build/runtime path.

### Environment Reference

Core runtime values:

| Variable | Purpose | Default |
| --- | --- | --- |
| `POSTGRES_USER` | PostGIS username | `postgres` |
| `POSTGRES_PASSWORD` | PostGIS password | `postgres` |
| `POSTGRES_DB` | bootstrap database | `postgres` |
| `PORT` | backend HTTP port inside container | `9000` |
| `SYSTEM_ENV` | backend environment | `DEV` |
| `DB_URL` | JDBC base URL for backend | `jdbc:postgresql://postgis:5432` |
| `DB_USER` | backend DB user | `postgres` |
| `DB_PASSWORD` | backend DB password | `postgres` |
| `SESSION_SECRET_KEY` | backend session secret | required |
| `SMS_EMAIL` | Gmail sender address | empty |
| `SMS_EMAIL_PASSWORD` | Gmail app password | empty |
| `RAZOR_PAY_URL` | Razorpay API base URL | `https://api.razorpay.com` |
| `RAZOR_PAY_API_KEY` | backend Razorpay key id | empty |
| `RAZOR_PAY_API_SECRET` | backend Razorpay secret | empty |

Resource and image values:

| Variable | Purpose | Default |
| --- | --- | --- |
| `JAVA_OPTS` | backend JVM heap/options | `-Xms256m -Xmx768m` |
| `POSTGRES_MEM_LIMIT` | PostGIS container memory limit | `512m` |
| `BACKEND_MEM_LIMIT` | backend container memory limit | `1024m` |
| `POSTGIS_IMAGE` | PostGIS Docker image tag | `water_measure-postgis:pi` |
| `BACKEND_IMAGE` | backend Docker image tag | `water_measure-backend:pi` |
| `WEB_IMAGE` | web Docker image tag | `water_measure-web:pi` |
| `COMPOSE_PROJECT_NAME` | Docker Compose isolation name | `water_measure` |
| `WEB_PORT` | public web port | `8081` |

Frontend runtime values:

| Variable | Purpose | Default |
| --- | --- | --- |
| `REACT_APP_LOCAL_URL` | frontend API base | `/api/` |
| `REACT_APP_TENANT_ID` | default tenant id | `52bbd98e-e03b-40a6-ba1a-0d44ca0f0597` |
| `REACT_APP_RAZOR_PAY_API_KEY` | frontend Razorpay public key | empty |

### Build and Operations

Preferred script-based flow from your local machine:

```sh
./scripts/deploy_local_to_pi.sh --pi-host <PI_IP_OR_HOSTNAME> --pi-user <PI_USER>
```

If the Raspberry Pi user needs `sudo` for Docker, the script now retries the Pi-side `run_pi_images.sh` with non-interactive `sudo`.

Backend-only update:

```sh
./scripts/publish_pi_backend.sh --pi-host <PI_IP_OR_HOSTNAME> --pi-user <PI_USER>
```

Frontend-only update:

```sh
./scripts/publish_pi_frontend.sh --pi-host <PI_IP_OR_HOSTNAME> --pi-user <PI_USER>
```

Build the ARM64 image archive only:

```sh
./scripts/build_pi_images.sh --service all
```

Load a prebuilt archive directly on the Raspberry Pi:

```sh
./scripts/run_pi_images.sh --service all --archive ~/water_measure-pi-images.tar.gz
```

Low-level manual Pi helpers are still available under `docker/pi/`, but the `scripts/` flow above is the recommended path and matches the `s_health` style.

Native Pi update helpers are also available:

```sh
./scripts/deploy_pi.sh --no-nginx
./scripts/deploy_pi.sh --no-systemd
```

Low-level manual deploy on the Pi:

```sh
./docker/pi/deploy.pi.sh
```

Show running containers:

```sh
docker compose -p water_measure --env-file docker/pi/.env -f docker/pi/docker-compose.pi.yml ps
```

Show logs:

```sh
docker compose -p water_measure --env-file docker/pi/.env -f docker/pi/docker-compose.pi.yml logs -f
```

Stop the stack:

```sh
docker compose -p water_measure --env-file docker/pi/.env -f docker/pi/docker-compose.pi.yml down
```

### Verification

After deployment:

1. Open `http://<pi-ip>:8081`
2. Open `http://<pi-ip>:8081/api/docs/index.html`
3. Confirm the stack is up with `docker compose ... ps`

### Notes

- The database service uses a local `water_measure-postgis:pi` image built from `postgres:14` with PostGIS packages, because the upstream `postgis/postgis` image is not reliable on Raspberry Pi.
- The backend points to `jdbc:postgresql://postgis:5432`.
- Only the web container publishes a host port by default.
- The CRA dev server also proxies `/api` to `http://127.0.0.1:9000`.
- Runtime web env injection works through `REACT_APP_LOCAL_URL`, `REACT_APP_TENANT_ID`, and `REACT_APP_RAZOR_PAY_API_KEY`.

to override environment variables in config use below options

# vm option
-Dconfig.override_with_env_vars=true

# env variable
CONFIG_OVERRIDE_WITH_ENV_VARS=true

# javaoptions for loading env variables in application config
javaOptions in run += "-Dconfig.override_with_env_vars=true"

# To convert web app to mobile app use below website
https://www.webtonative.com/?utm_source=google_ad&utm_medium=cpc&utm_campaign=old-india&utm_term=convert%20website%20to%20app&gad_source=1&gclid=Cj0KCQiA4-y8BhC3ARIsAHmjC_GEYfwIXF0qDJHRgrVIN_VOMwQObiGJGm8CKPaMsSfSbz4AD0Dd-XkaAkpVEALw_wcB

# To export docker containers from local to remote use below comands
```
chmod +x docker_transfer.sh
./docker_transfer.sh mywebapp user1 192.168.1.100
./docker_transfer.sh mywebapp user1 192.168.1.100
```
