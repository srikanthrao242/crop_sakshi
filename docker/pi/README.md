# Water Measure Raspberry Pi Deployment

This folder contains the Raspberry Pi deployment flow for `water_measure`.

For the recommended `s_health`-style local-build/upload/deploy workflow, use:

- `scripts/deploy_local_to_pi.sh`
- `scripts/publish_pi_backend.sh`
- `scripts/publish_pi_frontend.sh`

This `docker/pi` folder is the lower-level manual deployment layer used by those scripts.

It is designed to run on the same Raspberry Pi as `s_health` without colliding on:

- public web ports
- Docker Compose project names
- container names and networks

## What This Deploys

- `postgis`: internal PostGIS database for `water_measure`, using a local Pi-compatible image built from `postgres:14`
- `backend`: `SMSService.jar` on port `9000` inside Docker only
- `web`: nginx serving the built React app and proxying `/api` to the backend

Default public access:

- `water_measure`: `http://<pi-ip>:8081`
- backend docs through proxy are still under the same host, for example `http://<pi-ip>:8081/api/docs/index.html`

## Default Isolation From `s_health`

These defaults are intentional so both apps can run on the same Pi:

- `COMPOSE_PROJECT_NAME=water_measure`
- `WEB_PORT=8081`
- backend is not published to the host
- PostGIS is not published to the host

If `s_health` is already using `8080`, keep `water_measure` on `8081` or another free port.

## Prerequisites

- Docker with Compose plugin available as `docker compose`
- Java/SBT available on the Pi if you want the Pi itself to build the backend jar
- Node/Yarn available on the Pi if you want the Pi itself to build the web bundle

If you prefer, you can build the images elsewhere and load/push them to the Pi, then run deploy with `SKIP_BUILD=1`.

## One-Time Setup

From the project root:

```sh
cp docker/pi/.env.example docker/pi/.env
```

Edit `docker/pi/.env` and set the real values:

```dotenv
SESSION_SECRET_KEY=...
SMS_EMAIL=...
SMS_EMAIL_PASSWORD=...
RAZOR_PAY_API_KEY=...
RAZOR_PAY_API_SECRET=...
REACT_APP_RAZOR_PAY_API_KEY=...
```

You can reuse the same Gmail and Razorpay values already used in `s_health`.
For the web app, `REACT_APP_RAZOR_PAY_API_KEY` should be the public Razorpay key id. In most cases it matches `RAZOR_PAY_API_KEY`.
The Pi scripts parse `.env` in dotenv format, so values like `JAVA_OPTS=-Xms256m -Xmx768m` work without extra quoting.

Important values in `.env`:

- `WEB_PORT`: public port for `water_measure`, default `8081`
- `COMPOSE_PROJECT_NAME`: keep this as `water_measure` unless you know you need a different project name
- `DB_URL`: defaults to `jdbc:postgresql://postgis:5432`
- `REACT_APP_LOCAL_URL`: defaults to `/api/` and should normally stay that way
- `REACT_APP_RAZOR_PAY_API_KEY`: frontend Razorpay key used by the browser checkout

## Full Environment Reference

### Database and Backend

| Variable | Purpose | Default |
| --- | --- | --- |
| `POSTGRES_USER` | PostGIS username | `postgres` |
| `POSTGRES_PASSWORD` | PostGIS password | `postgres` |
| `POSTGRES_DB` | bootstrap database name | `postgres` |
| `PORT` | backend HTTP port inside the container | `9000` |
| `SYSTEM_ENV` | backend environment | `DEV` |
| `DB_URL` | JDBC base URL used by the backend | `jdbc:postgresql://postgis:5432` |
| `DB_USER` | backend DB user | `postgres` |
| `DB_PASSWORD` | backend DB password | `postgres` |
| `SESSION_SECRET_KEY` | backend session secret | required |
| `SMS_EMAIL` | Gmail sender address | empty |
| `SMS_EMAIL_PASSWORD` | Gmail app password | empty |
| `RAZOR_PAY_URL` | Razorpay API base URL | `https://api.razorpay.com` |
| `RAZOR_PAY_API_KEY` | backend Razorpay key id | empty |
| `RAZOR_PAY_API_SECRET` | backend Razorpay secret | empty |

### Resource and Image Controls

| Variable | Purpose | Default |
| --- | --- | --- |
| `JAVA_OPTS` | backend JVM options | `-Xms256m -Xmx768m` |
| `POSTGRES_MEM_LIMIT` | PostGIS memory limit | `512m` |
| `BACKEND_MEM_LIMIT` | backend memory limit | `1024m` |
| `POSTGIS_IMAGE` | PostGIS image tag | `water_measure-postgis:pi` |
| `BACKEND_IMAGE` | backend image tag | `water_measure-backend:pi` |
| `WEB_IMAGE` | web image tag | `water_measure-web:pi` |
| `COMPOSE_PROJECT_NAME` | Compose project name used for Docker isolation | `water_measure` |
| `WEB_PORT` | public web port | `8081` |

### Frontend Runtime

| Variable | Purpose | Default |
| --- | --- | --- |
| `REACT_APP_LOCAL_URL` | frontend API base URL | `/api/` |
| `REACT_APP_TENANT_ID` | default tenant id in the web app | `52bbd98e-e03b-40a6-ba1a-0d44ca0f0597` |
| `REACT_APP_RAZOR_PAY_API_KEY` | frontend Razorpay public key | empty |

### Razorpay Note

- `RAZOR_PAY_API_SECRET` must remain backend-only.
- `REACT_APP_RAZOR_PAY_API_KEY` is safe for the frontend because it is the public key id, not the secret.
- If `REACT_APP_RAZOR_PAY_API_KEY` is not set explicitly, `deploy.pi.sh` falls back to `RAZOR_PAY_API_KEY` so the frontend still gets the same key id by default.

## Build Images

This builds:

- `water_measure-postgis:pi`
- `SMSService/target/scala-2.13/SMSService.jar`
- the React production bundle
- `water_measure-backend:pi`
- `water_measure-web:pi`

```sh
./docker/pi/build-images.pi.sh
```

If you want to use a different env file:

```sh
ENV_FILE=/path/to/custom.env ./docker/pi/build-images.pi.sh
```

## Deploy

Build and start everything:

```sh
./docker/pi/deploy.pi.sh
```

Start using already-built images only:

```sh
SKIP_BUILD=1 ./docker/pi/deploy.pi.sh
```

Use a different env file:

```sh
ENV_FILE=/path/to/custom.env ./docker/pi/deploy.pi.sh
```

Important:

- `deploy.pi.sh` always deploys to the Docker daemon of the machine where you run it.
- If you run it on your laptop, the containers are created on your laptop.
- If you want the deployment to happen on the Raspberry Pi from your laptop, use `deploy-remote.pi.sh`.

## Remote Deploy From Your Laptop

Use this when the `water_measure` repo already exists on the Raspberry Pi and you want to trigger deployment remotely over SSH.

Run on your local machine:

```sh
./docker/pi/deploy-remote.pi.sh pi@<pi-ip> /path/to/water_measure
```

Use a custom remote env file:

```sh
./docker/pi/deploy-remote.pi.sh pi@<pi-ip> /path/to/water_measure /path/to/water_measure/docker/pi/.env
```

Skip rebuilding on the Raspberry Pi:

```sh
SKIP_BUILD=1 ./docker/pi/deploy-remote.pi.sh pi@<pi-ip> /path/to/water_measure
```

Forward exported deployment vars from your local shell to the Raspberry Pi deploy:

```sh
export WEB_PORT=8081
export JAVA_OPTS="-Xms256m -Xmx768m"

export SMS_EMAIL=srikanthrao242@gmail.com
export SMS_EMAIL_PASSWORD=odrarhqycwwldbxo
export RAZOR_PAY_URL=https://api.razorpay.com
export RAZOR_PAY_API_KEY=rzp_test_SMLxndQvElIIxg
export REACT_APP_RAZOR_PAY_API_KEY=xUVLVc9v1Xs32MXHZwKLspeO
export RAZOR_PAY_API_SECRET=xUVLVc9v1Xs32MXHZwKLspeO
./docker/pi/deploy-remote.pi.sh pi@<pi-ip> /path/to/water_measure
```

Notes:

- The second argument must be the remote repo root, not the `docker/pi` folder.
- `deploy-remote.pi.sh` does not copy your local files to the Raspberry Pi.
- `deploy-remote.pi.sh` forwards exported deployment vars from the same env surface as `.env.example`, plus `SBT_OPTS` and `SKIP_BUILD`.
- If the code on the Raspberry Pi is stale, update the repo there before running the remote deploy wrapper.

## Sync Then Deploy From Your Laptop

Use this when the repo does not exist on the Raspberry Pi yet, or when you want to push your current local workspace before deploying.

```sh
./docker/pi/sync-deploy.pi.sh pi@<pi-ip> /path/to/water_measure
```

Use a custom remote env file:

```sh
./docker/pi/sync-deploy.pi.sh pi@<pi-ip> /path/to/water_measure /path/to/water_measure/docker/pi/.env
```

Skip rebuilding on the Raspberry Pi after sync:

```sh
SKIP_BUILD=1 ./docker/pi/sync-deploy.pi.sh pi@<pi-ip> /path/to/water_measure
```

Notes:

- This uses `rsync` from your current local `water_measure` workspace to the remote path.
- It excludes `.git`, `node_modules`, `target`, and local build artifacts.
- After sync, it calls `deploy-remote.pi.sh` automatically.

## Day-2 Operations

Show running containers:

```sh
docker compose -p water_measure --env-file docker/pi/.env -f docker/pi/docker-compose.pi.yml ps
```

View logs:

```sh
docker compose -p water_measure --env-file docker/pi/.env -f docker/pi/docker-compose.pi.yml logs -f
```

Restart only the web container:

```sh
docker compose -p water_measure --env-file docker/pi/.env -f docker/pi/docker-compose.pi.yml restart web
```

Restart only the backend container:

```sh
docker compose -p water_measure --env-file docker/pi/.env -f docker/pi/docker-compose.pi.yml restart backend
```

Stop the stack:

```sh
docker compose -p water_measure --env-file docker/pi/.env -f docker/pi/docker-compose.pi.yml down
```

Stop and remove volumes too:

```sh
docker compose -p water_measure --env-file docker/pi/.env -f docker/pi/docker-compose.pi.yml down -v
```

## Verification

After deploy:

1. Open `http://<pi-ip>:8081`
2. Open `http://<pi-ip>:8081/api/docs/index.html`
3. Check containers are healthy with `docker compose ... ps`

If the web loads but API calls fail:

- check `backend` logs
- confirm `REACT_APP_LOCAL_URL=/api/`
- confirm nginx proxy is active in `docker/pi/web/nginx.conf`

If the backend fails to connect to the database:

- check `postgis` logs
- confirm `DB_URL=jdbc:postgresql://postgis:5432`
- confirm the backend started inside the same compose project

## Notes

- `water_measure` uses PostGIS, not plain Postgres.
- On Raspberry Pi, the stack uses the repo's local `water_measure-postgis:pi` image instead of pulling `postgis/postgis` directly.
- The frontend talks to the backend through nginx `/api` proxy so frontend and backend do not need separate public ports.
- This setup avoids conflicts with `s_health`, but both apps still compete for Pi CPU and RAM. If both are heavy, tune `JAVA_OPTS`, `POSTGRES_MEM_LIMIT`, and `BACKEND_MEM_LIMIT`.
