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
| `docker/` | PostGIS 16 | 5434 |

## Run locally

```sh
docker compose -f docker/docker-compose.yml up -d          # PostGIS on 5434
sbt "CropSakshiService/run"                                 # migrates (+ demo data in DEV) and serves :9100
cd CropSakshiWeb && yarn && yarn start                      # http://localhost:3100 (proxies /api -> :9100)
./scripts/smoke-test.sh                                     # 28 end-to-end API checks (fresh demo DB; set CS_LOG=<backend log> for OTP)
```

Mobile (Android emulator reaches the host at `10.0.2.2`; change the server URL on the login screen for a device):

```sh
cd CropSakshiMobile && npm install
npx react-native start --port 8088 && adb reverse tcp:8081 tcp:8088   # if 8081 is taken
cd android && ./gradlew installDebug
```

After changing migrations: `sbt "CropSakshiGenerators/runMain Migration" "CropSakshiGenerators/runMain schema.SchemaGenerator"`
regenerates `Tables.scala`; `schema.TypescriptSchemaGenerator` regenerates `CropSakshiWeb/src/api/Schema.ts`.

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

Python geo/ML service (Sentinel ingest, parcel features, inference → `prediction/write`), field photo upload with
consent, parcel import pipeline for authorised cadastral data, self-hosted map glyphs (survey labels on the map),
SMS gateway for OTP, deployment (Pi/Docker scripts from water_measure were removed), native project rename
(`com.watermeasuremobile` → CropSakshi bundle id), reports/exports.
