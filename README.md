# CropSakshi · పంటసాక్షి

Crop intelligence and verification for Telangana — TISC Challenge 07 *“Mapping Every Crop, Every Season”*.
Survey-number-level crop records built from three **separate** evidence streams — farmer report, satellite/ML
prediction, field-officer verification — with a supervisor resolving disagreements. Nothing overwrites anything;
every change is audited.

Built on the water_measure foundation (dictionaries, permission groups, route-registered permissions, Slick codegen,
tile layouts), ported to Scala 3 and a single geography-scoped database.

| Module | Stack | Port |
|---|---|---|
| `CropSakshiService` | Scala 3.3 · ZIO 2 · Tapir/http4s · Slick 3.6 + slick-pg · Flyway · PostGIS | 9100 (Swagger at `/docs`) |
| `CropSakshiGenerators` | Local Flyway runner, Slick `Tables.scala` codegen, TypeScript schema codegen | – |
| `CropSakshiWeb` | React 18 · TypeScript · MUI · react-grid-layout tiles · MapLibre GL | 3100 |
| `CropSakshiMobile` | React Native 0.74 (no Expo) · AsyncStorage offline queue · GPS | – |
| `CropSakshiML` | Python 3.11+ · rasterio · pystac-client · scikit-learn · FastAPI (Sentinel-2 ingest, parcel features, crop classification) | 9200 (optional) |
| `docker/` | PostGIS 16 | 5434 |

## Run locally

```sh
docker compose -f docker/docker-compose.yml up -d          # PostGIS on 5434
sbt "CropSakshiService/run"                                 # migrates (+ demo data in DEV) and serves :9100
# To use "Run satellite update" / "Train model" on Processing jobs, give the backend and the ML service the same token:
#   ./.env (gitignored): CS_ML_SERVICE_TOKEN=<random>  CS_ML_PASSWORD=<ml.operator password>
#   set -a; . ./.env; set +a; sbt "CropSakshiService/run"      # backend
#   scripts/dev-ml-service.sh                                   # ML service on :9200
cd CropSakshiWeb && yarn && yarn start                      # http://localhost:3100 (proxies /api -> :9100)
./scripts/smoke-test.sh                                     # 28 end-to-end API checks (fresh demo DB; set CS_LOG=<backend log> for OTP)
```

Mobile (Android emulator reaches the host at `10.0.2.2`; change the server URL on the login screen for a device):

```sh
cd CropSakshiMobile && npm install
npx react-native start --port 8088 && adb reverse tcp:8081 tcp:8088   # if 8081 is taken
cd android && ./gradlew installDebug
```

Geo/ML service (reads public Sentinel-2 L2A COGs from Element 84 Earth Search; no credentials needed):

```sh
cd CropSakshiML && python3 -m venv .venv && .venv/bin/pip install -e '.[dev]' && .venv/bin/pytest
export CS_ML_PASSWORD=CropSakshi@2026            # ml.operator (CS_SYS_OPERATOR); CS_API_URL defaults to :9100
.venv/bin/python -m cropsakshi_ml run --season d0000000-0000-4000-8000-000000000010   # ingest + predict, ~2 min
.venv/bin/python -m cropsakshi_ml train           # refuses until enough field-verified labels exist
CS_ML_SERVICE_TOKEN=... .venv/bin/python -m cropsakshi_ml serve   # HTTP trigger used by the web buttons (X-ML-TOKEN)
```

The ML service only talks to the backend API (`ml/*`, `prediction/write`), never the database. Each run is a
`processing_job` (web: Administration → Processing jobs). The bundled `cropsakshi-phenology-rules` model is expert
rules, registered as **experimental**, so it only ever writes `PROVISIONAL` predictions. A trained model may write
`PREDICTED` only if village-grouped cross-validation reaches macro-F1 ≥ 0.80 and every class recall ≥ 0.60.
Officers with `CS_VIEW_SATELLITE` see the parcel's NDVI series in the evidence panel.

After changing migrations: `sbt "CropSakshiGenerators/runMain Migration" "CropSakshiGenerators/runMain schema.SchemaGenerator"`
regenerates `Tables.scala`; `schema.TypescriptSchemaGenerator` regenerates `CropSakshiWeb/src/api/Schema.ts`.

Real-data pilot (open datasets in the gitignored `data/` folder; sources and licences in `docs/FLOWS.md` §15):

```sh
cd CropSakshiML && export CS_ML_PASSWORD=CropSakshi@2026
.venv/bin/python -m cropsakshi_ml.realdata geography   # Survey of India districts/mandals/villages
.venv/bin/python -m cropsakshi_ml.realdata fields      # 440 research field boundaries -> parcels (RESEARCH_FIELD, RF-<n>)
.venv/bin/python -m cropsakshi_ml.realdata stats       # official mandal crop areas (data.telangana.gov.in)
.venv/bin/python -m cropsakshi_ml.realdata pilot       # Kharif 2018 S2+S1 area estimate, Sulthanabad + Manthani (~15 min)
.venv/bin/python -m cropsakshi_ml.realdata insurance   # SIMULATED insurance declarations (after a Kharif 2026 run)
```

Training data for the demo (loaded through the web UI; step-by-step guide in the gitignored `data/demo_upload/README.md`):

```sh
.venv/bin/python -m cropsakshi_ml.realdata zindi-files  # real labelled Kharif 2023 fields (Zindi Telangana Crop Health
                                                       # Challenge, CC-BY-SA 4.0; download Train.csv to data/zindi_tchc/)
                                                       # -> parcel GeoJSON + past-crop-record CSV, full and STARTER
.venv/bin/python -m cropsakshi_ml simulate-train       # SIMULATED fields -> cropsakshi-rf-SIMULATED in models/simulated/
                                                       # (shows the training flow; never used for real predictions)
.venv/bin/python -m cropsakshi_ml backtest --season <id> --village <id> --model-dir models/simulated   # compare any model
```

Web pages: **Area vs official**, **Insurance integrity**, **Procurement forecast**. How every flow works, with
diagrams: [`docs/FLOWS.md`](docs/FLOWS.md). New to ML or satellite data? Start with
[`docs/ML_BASICS.md`](docs/ML_BASICS.md), then follow the code with [`docs/PYTHON_CODE_FLOW.md`](docs/PYTHON_CODE_FLOW.md).

## Demo accounts (DEV seed only — all synthetic)

| Login | Role | Scope |
|---|---|---|
| `admin` | System admin | State |
| `state.admin` | State admin | State |
| `dao.demo` / `mao.demo` | District / Mandal agriculture officer | District / Mandal |
| `aeo.demo` | Field officer (mobile) | Demo village |
| `revenue.demo`, `ml.operator` | Revenue officer, ML operator | Mandal, State |
| Farmers `+919000000001..3` | Farmer (mobile, OTP) | Linked parcels only |

Officer password: `CropSakshi@2026`. Farmer OTPs are printed in the backend log (`[DEV OTP]`) while `otp.dev-mode=true`.

The demo village is a synthetic 40-parcel grid on open land near 17.95 N, 79.30 E. Parcels carry source
`DEMO_SYNTHETIC`, predictions are `is_illustrative` from model `cropsakshi-demo 0.0.1` (no accuracy claimed), and both
the web and mobile UI show “DEMO” banners. Never present these as official records.

## Key design rules (enforced in code)

- **Evidence is append-only.** `crop_booking`, `crop_prediction`, `crop_verification` are separate tables; the register
  (`v_parcel_season_status`) derives `register_crop_code` as supervisor > field officer > farmer-confirmed. A model
  prediction alone never becomes the register crop.
- **No forced prediction.** `INSUFFICIENT_DATA` carries no crop; `NEEDS_REVIEW` / confidence < 0.60 opens a review task.
- **Disagreement opens a task.** A farmer correction creates a `DISPUTE` inspection; one open task per parcel/season/reason.
  Automatic tasks open unassigned; the MAO assigns them, and a field officer sees only tasks assigned to them.
- **An unsure satellite is not evidence.** The insurance check compares a declaration with the satellite only when the
  model was at least 60% sure and knows the declared crop; otherwise it says "Not checked: satellite unsure".
- **Server-side scope.** Officers see only villages from `user_geo_scope` (`cs_user_village_ids`); farmers only parcels
  linked through `farmer_land_link` (never inferred from phone number).
- **Permissions like water_measure.** Each route declares its permission codes and self-registers them in
  `route_has_permission`; roles are `dict_permission_group` rows.
- **Idempotent mobile writes.** Booking/verification/inspection carry an `idempotencyKey`; the offline queue retries safely.
- **Field inspections need GPS** within 100 m of the parcel (when accuracy ≤ 50 m); accuracy and capture time are stored
  separately from upload time.
- **Crop stress = anomaly flag for inspection**, never a disease diagnosis.
- Passwords: salted PBKDF2; session tokens stored only as SHA-256 hashes; OTPs hashed, rate-limited, attempt-capped.

## Not built yet

Sentinel-1 in the *parcel* pipeline (radar is used in the mandal area estimate only), authorised cadastral
survey-number boundaries (research fields stand in), real field-verified labels to train a release model, crop-stress anomaly scan, scheduled ML runs, field photo upload with consent, parcel import pipeline for authorised cadastral data, self-hosted map glyphs (survey labels on the map),
SMS gateway for OTP, deployment (Pi/Docker scripts from water_measure were removed), native project rename
(`com.watermeasuremobile` → CropSakshi bundle id), reports/exports.
