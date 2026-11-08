# Raspberry Pi Deployment (Water Measure)

This repo now supports two Raspberry Pi deployment styles, like `s_health`:

- native Pi deploy with Java/Nginx/systemd on the Pi
- Docker image publish from Mac to Pi for faster day-to-day updates

For regular backend/frontend updates, the Docker image publish flow is still the recommended path.

## Native Pi Deploy / Update

Run this on the Raspberry Pi after the repo is available locally:

```bash
cd ~/apps/water_measure
./scripts/bootstrap_pi.sh --host raspberrypi.local
```

What the native Pi path adds:

- installs Java, Node, Yarn, Docker, nginx, rsync, and sbt on the Pi
- starts PostGIS and Consul from `docker/docker-compose.yml`
- builds `SMSService.jar` directly on the Pi
- installs or updates a backend systemd service
- builds the React web app directly on the Pi
- publishes the web build to nginx

By default, native Pi deploy now imports email/session/Razorpay and other safe backend overrides from `docker/pi/.env` when that file exists, but it keeps the native backend DB host and DB credentials from `.backend.env`.
For the frontend native build, it now passes through all `REACT_APP_*` values from the Pi env file into `SMSWeb/.env.production`.

For later in-place updates on the Pi, use:

```bash
cd ~/apps/water_measure
git pull
./scripts/deploy_pi.sh --host raspberrypi.local
```

Useful native Pi update options:

```bash
./scripts/deploy_pi.sh --no-nginx
./scripts/deploy_pi.sh --no-systemd
./scripts/deploy_pi.sh --env-file docker/pi/.env
```

The lower-level `docker/pi` files are still available for manual Pi-side Docker operations.

## Initial Full Deploy From Mac

Run the full stack from your local machine:

```bash
cd /Users/srikanth/IdeaProjects/water_measure
./scripts/deploy_local_to_pi.sh \
  --pi-host <PI_IP_OR_HOSTNAME> \
  --pi-user <PI_USER>
```

Example:

```bash
./scripts/deploy_local_to_pi.sh \
  --pi-host 192.168.1.7 \
  --pi-user srikanth \
  --pi-app-dir '~/apps/water_measure' \
  --local-env-file docker/pi/.env
```

Quote remote paths that use `~`, otherwise your local shell expands them to your Mac path before SSH.
Do not prefix the local deploy script with `sudo`; that switches SSH/rsync/scp to root's SSH identity on your Mac and commonly breaks the Pi login.

What this full deploy does:

- builds the ARM64 `water_measure-postgis:pi` image on your local machine
- builds ARM64 backend and frontend Docker images on your local machine
- syncs the deployment repo to the Pi
- optionally uploads your local env file to the Pi when `--local-env-file` is used
- uploads the archive to the Pi
- starts or updates `postgis`, `backend`, and `web` from `docker/pi/docker-compose.pi.yml`

## Publish Only The Backend

```bash
cd /Users/srikanth/IdeaProjects/water_measure
./scripts/publish_pi_backend.sh --pi-host <PI_IP_OR_HOSTNAME> --pi-user <PI_USER> --env-file docker/pi/.env  --local-env-file docker/pi/.env
```

What it does:

- builds only the backend ARM64 image locally
- uploads only the backend image archive
- on the Pi, stops and removes only the `backend` container
- tries to remove the old backend image tag
- loads the new backend image and starts only the `backend` service
- keeps `postgis` and `web` running

## Publish Only The Frontend

```bash
cd /Users/srikanth/IdeaProjects/water_measure
./scripts/publish_pi_frontend.sh --pi-host <PI_IP_OR_HOSTNAME> --pi-user <PI_USER> --env-file docker/pi/.env  --local-env-file docker/pi/.env
```

What it does:

- builds only the frontend ARM64 image locally
- uploads only the frontend image archive
- on the Pi, stops and removes only the `web` container
- tries to remove the old frontend image tag
- loads the new frontend image and starts only the `web` service
- keeps `postgis` and `backend` running

## Advanced Service-Scoped Commands

Local machine:

```bash
./scripts/build_pi_images.sh --service backend
./scripts/build_pi_images.sh --service frontend
./scripts/build_pi_images.sh --service all
```

Raspberry Pi:

```bash
./scripts/run_pi_images.sh --service backend --archive ~/water_measure-backend-pi-images.tar.gz
./scripts/run_pi_images.sh --service frontend --archive ~/water_measure-frontend-pi-images.tar.gz
./scripts/run_pi_images.sh --service all --archive ~/water_measure-pi-images.tar.gz
```

Archive defaults:

- local deploy wrapper: `/tmp/water_measure-pi-images-<local-user>.tar.gz`
- backend-only deploy wrapper: `/tmp/water_measure-backend-pi-images-<local-user>.tar.gz`
- frontend-only deploy wrapper: `/tmp/water_measure-frontend-pi-images-<local-user>.tar.gz`
- direct `build_pi_images.sh` without `--output`: writes to the repo root

`run_pi_images.sh` behavior:

- creates `docker/pi/.env` from `docker/pi/.env.example` on first run
- removes the selected container before loading the replacement image
- attempts to remove the old selected image tag before loading the new one
- starts only the selected compose service after the new image is loaded
- auto-retries the frontend on fallback ports (`8081`, `8082`, `8090`, `3000`) if `WEB_PORT` is busy
- full-stack archives include `water_measure-postgis:pi`, `water_measure-backend:pi`, and `water_measure-web:pi`
- when Docker on the Pi is only available through `sudo`, the local deploy wrapper will retry the Pi-side run with non-interactive `sudo`

Env file options:

- `--env-file` is the path on the Raspberry Pi
- `--local-env-file` is the dotenv file on your Mac that should be copied to the Pi before deploy
- if you use `--local-env-file` without `--env-file`, it uploads to `<pi-app-dir>/docker/pi/.env`

## Same Raspberry Pi As `s_health`

This `water_measure` deployment is configured to coexist with `s_health` on the same Pi:

- `COMPOSE_PROJECT_NAME=water_measure`
- `WEB_PORT=8081`
- backend is internal to Docker and reached through `/api`
- PostGIS is internal to Docker
- `POSTGIS_IMAGE=water_measure-postgis:pi`

If `s_health` is already using `8080`, keep `water_measure` on `8081` or another free port in `docker/pi/.env`.

## Required Environment Values

Before the first start, review:

```bash
~/apps/water_measure/docker/pi/.env
```

Minimum values to set:

```dotenv
SESSION_SECRET_KEY=...
SMS_EMAIL=...
SMS_EMAIL_PASSWORD=...
RAZOR_PAY_API_KEY=...
RAZOR_PAY_API_SECRET=...
REACT_APP_RAZOR_PAY_API_KEY=...
```

Notes:

- `RAZOR_PAY_API_SECRET` is backend-only
- `REACT_APP_RAZOR_PAY_API_KEY` is the frontend public Razorpay key
- in most cases `REACT_APP_RAZOR_PAY_API_KEY` is the same key id as `RAZOR_PAY_API_KEY`

If the Pi has low RAM, tune memory in `docker/pi/.env` before starting:

```bash
JAVA_OPTS=-Xms256m -Xmx512m
POSTGRES_MEM_LIMIT=384m
BACKEND_MEM_LIMIT=768m
```

## Verify The Docker Deployment

On the Raspberry Pi:

```bash
cd ~/apps/water_measure
docker compose --env-file docker/pi/.env -f docker/pi/docker-compose.pi.yml ps
docker compose --env-file docker/pi/.env -f docker/pi/docker-compose.pi.yml logs -f --tail=150
dmesg -T | grep -i -E "killed process|out of memory|oom" | tail -n 20
```

Frontend URL:

```bash
http://<PI_IP>:<WEB_PORT>/
```

API docs through the web proxy:

```bash
http://<PI_IP>:<WEB_PORT>/api/docs/index.html
```

## Files In This Workflow

- `scripts/build_pi_images.sh`
- `scripts/run_pi_images.sh`
- `scripts/deploy_local_to_pi.sh`
- `scripts/publish_pi_backend.sh`
- `scripts/publish_pi_frontend.sh`
- `docker/pi/backend/Dockerfile`
- `docker/pi/web/Dockerfile`
- `docker/pi/web/nginx.conf`
- `docker/pi/docker-compose.pi.yml`
- `docker/pi/.env.example`
