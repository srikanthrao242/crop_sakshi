# CropSakshi — session handoff

Read this first when resuming work (with `README.md` for run instructions and design rules).
Last updated: 2026-11-09.

## Goal

TISC Telangana Challenge 07 (https://tisc.telangana.gov.in/#challenge-07) — survey-number-level crop mapping and
verification. Original spec: `/Users/srikanth/Downloads/CropSakshi_Complete_Project_Documentation.docx` (stack in that
doc is outdated — the code below is the source of truth).

Reference project whose patterns we follow: `/Users/srikanth/IdeaProjects/water_measure` (dictionaries, permission
groups, route-registered permissions, Slick codegen, TileLayout web UI, React Native app).

## Decisions made with the user

- New repo `cropsakshi`, cloned from the water_measure skeleton (first commit `9f74304` is the raw import).
- **Scala 3** (3.3.6), not Scala 2. ZIO 2 · Tapir · http4s blaze · Slick 3.6 + slick-pg (`jts_lt`, org.locationtech) · Flyway · PostGIS 16.
- Web: CRA + React 18 + TypeScript + MUI + react-grid-layout tiles; **MapLibre** (not Leaflet).
- Mobile: React Native 0.74 CLI (no Expo); Telugu-first; offline queue in AsyncStorage.
- ML later as a separate **Python FastAPI** service that calls the backend's `prediction/write`.
- Auth: farmers = phone + OTP (mock SMS, OTP printed in backend log as `[DEV OTP]`); officers = username/password.
- **Single database**, access scoped by geography (`user_geo_scope` → `cs_user_village_ids(user_role_id)`).

## State (all committed, nothing pushed — no remote configured)

```
aeedf05 Mobile app + README
e0a8f0b Web tile dashboard
429de4e Domain APIs + smoke test
ea4d77d Scala 3 backend foundation
7fc7d4c Schema + demo seed
9f74304 Import from water_measure
```

**2026-11-09 session (uncommitted until the user asks):** Python geo/ML service `CropSakshiML/` + backend `ml/*`
endpoints (`MlRoutes` in DomainRoutes.scala, `MlRepository.scala`, `entity/Ml.scala`) + web NDVI chart in the parcel
evidence panel (`components/Common/NdviChart.tsx`) and Processing jobs page (`JobsTile`, path `admin/jobs`).
Ran for real on Kharif 2026 demo village: 27 Sentinel-2 scenes, 1080 parcel features, 40 PROVISIONAL predictions
(27 cotton / 11 maize / 2 paddy; experimental rules on synthetic boundaries — not real records). 21 pytest tests pass.
Bug found & fixed: Earth Search already applies the L2A BOA offset (`earthsearch:boa_offset_applied`), applying -0.1
again saturated NDVI at 1.0. The first (bad) prediction run stays in history (append-only) — superseded by the later one.

**Real-data pilot (same session, uncommitted):** `CropSakshiML/cropsakshi_ml/realdata/` (sources, grid, simulate, CLI
steps geography/fields/stats/pilot/insurance) + `s1.py` (Sentinel-1 RTC, Planetary Computer, hrefs signed at read time).
Backend: `InsightRoutes` (in DomainRoutes.scala), `InsightRepository.scala`, `entity/Insight.scala`, migration
`V202611090001__pilot_insurance_procurement.sql` (official_crop_area, area_estimate, insurance_declaration, crop_yield_norm,
views v_area_comparison / v_insurance_check, Kharif 2018-19 season, 4 new permissions). Web: `Tiles/InsightTiles.tsx`
(pages area-stats, insurance, procurement — verified in Chrome), "All villages in scope" option in the village selector.
Learning guide with diagrams: `docs/FLOWS.md`. Data in gitignored `data/` (sources in FLOWS §15).
Results: Kharif 2018 Sulthanabad total cropped +16% vs official, but paddy 2 ha vs 8,746 ha (called cotton) even with
radar — rules can't separate them; needs a trained model on verified labels (FLOWS §12.1). Not tuned to official numbers
on purpose. Kharif 2026 run on the 440 research fields was resumed in the background (first attempt died on a STAC
connection reset at site 11/89; now retried + failed sites skipped). A predict run before the ingest finished opened 392 low-priority
INSUFFICIENT_DATA inspection tasks (by design: no imagery → field visit); they are dev-DB noise from running out of order.
Insurance declarations are SIMULATED (440; re-run `realdata insurance` after the full Kharif 2026 predict — it upserts).

Verified earlier: `scripts/smoke-test.sh` 28/28; web screenshots (dashboard, map selection, verification queue);
Android emulator — farmer OTP login + confirm crop, officer GPS inspection, both reflected in DB.
Not verified: iOS (no Xcode on this Mac), mobile offline queue on a real device.

## Layout cheat-sheet

- Migrations: `CropSakshiService/src/main/resources/db/migration/V2026110800{01..06}__*.sql`
  (dictionaries, security, geography/parcels, seasons/satellite/predictions, verification/tasks/audit, views).
  Demo seed: `db/demo-data/V202611089001__demo_seed.sql` (loaded only when `load-demo-data`).
- Backend Scala: `CropSakshiService/src/main/scala/com/cropsakshi/` — `config/`, `http/` (Main, Server, AppEnv),
  `api/` (data/request|response|error|entity, table/Tables.scala [generated], services/repository/*, routes/*).
  Routes: `Secure.post[I,O](route, tag, perms*)` declares + self-registers permissions.
- Codegen: `CropSakshiGenerators` (Flyway runner, `schema.SchemaGenerator` → Tables.scala,
  `schema.TypescriptSchemaGenerator` → `CropSakshiWeb/src/api/Schema.ts`).
- Web: `CropSakshiWeb/src/` — `components/Window/*` (TileLayout), `components/WindowLibrary.tsx`,
  `components/Tiles/*`, `pages/Layouts.ts`, `api/actions/Actions.ts`, `i18n/strings.ts`.
- ML: `CropSakshiML/cropsakshi_ml/` — `client.py` (API), `stac.py` (scene search, one per day), `extract.py`
  (COG window read, 10 m inward buffer, SCL mask 4/5/6), `phenology.py` (season features), `classify.py` (rules model,
  trained model, `decide()` status rules), `train.py` (RF, GroupKFold by village), `pipeline.py` (jobs), `app.py` (FastAPI),
  `__main__.py` (CLI). venv at `CropSakshiML/.venv` (python3.14). Models saved to `CropSakshiML/models/` (gitignored).
- Mobile: `CropSakshiMobile/src/` — `api/`, `offline/queue.ts`, `context/SessionContext.tsx` (custom stack nav),
  `screens/farmer/*`, `screens/officer/*`, `components/UI.tsx`, `theme/theme.ts`.

## Environment gotchas

- Ports: backend **9100**, web **3100**, PostGIS **5434**, Metro **8088** (9000, 8081, 5432 are used by other apps on
  this machine — don't kill PID-owned processes we didn't start).
- Start: `docker compose -f docker/docker-compose.yml up -d`, `sbt CropSakshiService/run`, `cd CropSakshiWeb && yarn start`.
- Smoke test needs a **fresh** DB (it creates a dispute on parcel 105). Reset:
  `docker exec cropsakshi-postgis-1 psql -U postgres -c "DROP DATABASE cropsakshi WITH (FORCE)" -c "CREATE DATABASE cropsakshi"`
  (PostGIS extension is created by migration), restart the backend, then `CS_LOG=<backend log> ./scripts/smoke-test.sh`.
- Android: `adb reverse tcp:8081 tcp:8088` when Metro runs on 8088; emulator reaches host via `10.0.2.2`.
  The bundled JS in `android/app/src/main/assets/` is gitignored — never commit it.
- ML run: `cd CropSakshiML && CS_ML_PASSWORD=CropSakshi@2026 .venv/bin/python -m cropsakshi_ml run --season d0000000-0000-4000-8000-000000000010` (add `--reprocess` to recompute stored scenes).
- Map: no glyphs server, so **no MapLibre `text-field` layers** (they break click handling).
- Scala 3 codegen quirks already solved: PlainSqlMapper disabled, `-Xmax-inlines 64`, `type AppTask`, `tableNameX`.
- After schema changes run: `sbt "CropSakshiGenerators/runMain Migration" "CropSakshiGenerators/runMain schema.SchemaGenerator"`.

## Demo logins

Officers (password `CropSakshi@2026`): `admin`, `state.admin`, `dao.demo`, `mao.demo`, `aeo.demo` (mobile field officer),
`revenue.demo`, `ml.operator`. Farmers: `+919000000001..3` (OTP from backend log). All data synthetic, flagged DEMO.

## Next steps (pick in this order unless the user says otherwise)

1. ML follow-ups: trained model with VH/VV time series + NDVI once verified labels exist (rules fail on paddy, FLOWS §12.1),
   S1 in the parcel pipeline (needs `S1_RTC` satellite-source dictionary code + vv/vh in FeatureWrite), stress anomaly scan writing
   `crop_stress_alert`, scheduling runs, collecting field-verified labels so `train` can run (needs ≥15/crop, ≥3 villages).
2. Field photo upload with farmer consent (consent table already exists).
3. Authorised cadastral parcel import pipeline.
4. Real SMS gateway for OTP (replace `OtpSender` dev mode).
5. Self-hosted map glyphs → survey-number labels on the map.
6. Reports / exports.
7. Rename mobile native package `com.watermeasuremobile` → CropSakshi id.
8. Deployment (water_measure Pi/Docker scripts were removed).
9. Update the .docx to match the actual stack.

## Open security note

`/Users/srikanth/IdeaProjects/water_measure` `application.conf` has committed Gmail app password and Razorpay keys —
user was told to rotate them. CropSakshi does not use them.
