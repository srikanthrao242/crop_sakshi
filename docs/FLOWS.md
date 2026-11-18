# CropSakshi — how every flow works

A learning guide. Each section answers three questions: **what problem it solves**, **what happens step by step**
(with a diagram), and **where the code is**. Read it top to bottom once; later, jump to the flow you are changing.

> Diagrams use Mermaid. GitHub, IntelliJ (Mermaid plugin) and VS Code (Markdown Preview Mermaid) render them.

Contents
1. [The big picture](#1-the-big-picture)
2. [Request contract, sessions and permissions](#2-request-contract-sessions-and-permissions)
3. [Officer login and farmer OTP login](#3-officer-login-and-farmer-otp-login)
4. [Farmer crop booking](#4-farmer-crop-booking)
5. [The crop register: how three evidence streams become one answer](#5-the-crop-register)
6. [Farmer verification and disputes](#6-farmer-verification-and-disputes)
7. [Field inspection (tasks)](#7-field-inspection-tasks)
8. [Satellite prediction pipeline (Sentinel-2 + Sentinel-1)](#8-satellite-prediction-pipeline)
9. [Training a real model](#9-training-a-real-model)
10. [Processing jobs](#10-processing-jobs)
11. [Importing real geography and parcels](#11-importing-real-geography-and-parcels)
12. [Mandal accuracy check against official statistics](#12-mandal-accuracy-check)
13. [Insurance integrity check](#13-insurance-integrity-check)
14. [Procurement forecast](#14-procurement-forecast)
15. [Datasets, licences and honesty labels](#15-datasets-licences-and-honesty-labels)
16. [Glossary](#16-glossary)
17. [Setting up a district from the web UI (steps 1–5)](#17-setting-up-a-district-from-the-web-ui)

---

## 1. The big picture

The challenge asks for **crop records at survey-number level, ready within weeks of sowing**, that improve
**crop records, procurement planning, insurance integrity and agricultural decision-making**.

The core idea: never trust one source. Keep three separate kinds of evidence for each parcel and season, and derive the
register from them.

| Evidence | Who | Table | Strength |
|---|---|---|---|
| Farmer report ("booking") | farmer app / officer on behalf | `crop_booking` | knows the crop, may be wrong or gamed |
| Satellite prediction | `CropSakshiML` | `crop_prediction` | covers everything, no field visit, can be uncertain |
| Field verification | farmer confirm / field officer / supervisor | `crop_verification` | ground truth, expensive |

```mermaid
flowchart LR
    F[Farmer app<br/>React Native] -->|booking, confirm| API
    O[Officer app<br/>mobile + web] -->|inspection, resolve| API
    ML[CropSakshiML<br/>Python] -->|features, predictions, jobs| API
    API[CropSakshiService<br/>Scala 3 · ZIO · Tapir] --> DB[(PostGIS)]
    W[Web dashboard<br/>React · MUI · MapLibre] --> API
    ML -->|reads public imagery| S2[(Sentinel-2 COGs<br/>Earth Search)]
    ML -->|reads public radar| S1[(Sentinel-1 RTC<br/>Planetary Computer)]
```

**Rule:** only the backend talks to the database. The ML service is just another API client with its own login
(`ml.operator`), so permissions, scope and audit apply to it too.

## 2. Request contract, sessions and permissions

Every endpoint is `POST /<route>` with a JSON envelope:

```json
{ "payload": { ... } }                         // SimpleRequest
{ "payload": {...}, "limit": 50, "offset": 0, "sort": null, "filter": {...} }   // PaginatedFilteredRequest
```

and returns `{ "payload": ..., "message": "..." }`. The session token goes in the `X-AUTH-TOKEN` header.

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Secure.post (Tapir)
    participant P as Permission check
    participant R as Repository
    C->>S: POST task/create + X-AUTH-TOKEN
    S->>S: SHA-256(token) → session row (not expired?)
    S->>P: user's permission group has CS_ASSIGN_TASK?
    P-->>S: yes
    S->>R: createTask(session, payload)
    R->>R: scope.villageIds(session) — parcel inside my villages?
    R-->>C: { payload: taskId, message }
```

- **Route-registered permissions** (copied from water_measure): `Secure.post[In, Out]("task/create", "Tasks", CS_ASSIGN_TASK)`
  declares the permission *and* registers it in `route_has_permission` at startup, so the admin UI can show which
  route needs what. Code: `CropSakshiService/.../http/routes/*.scala`, `Permissions.scala`.
- **Roles** are rows in `dict_permission_group`; grants are in migrations (`cs_grant(...)`).
- **Geography scope** is server-side: `user_geo_scope` → `cs_user_village_ids()`. An officer of mandal X can never
  read a parcel in mandal Y, even by guessing its id. Farmers see only parcels linked in `farmer_land_link`.

## 3. Officer login and farmer OTP login

```mermaid
sequenceDiagram
    participant U as Officer
    participant A as API
    U->>A: session/login {username, password}
    A->>A: PBKDF2(salt, password) == stored hash?
    A-->>U: sessionToken + refreshToken (only SHA-256 hashes stored)
    Note over U,A: later: 401 → session/refresh {refreshToken}
```

```mermaid
sequenceDiagram
    participant F as Farmer (mobile)
    participant A as API
    participant L as OtpSender (dev: backend log)
    F->>A: session/otp/request {phone}
    A->>A: rate limit per phone, hash OTP, expiry
    A->>L: "[DEV OTP] +9190… 123456"
    F->>A: session/otp/verify {phone, otp}
    A->>A: attempts < max? hash matches? not expired?
    A-->>F: session tokens (farmer role)
```

Code: `SessionRoutes`, `SessionRepository`, `OtpSender` (replace with an SMS gateway for production).

## 4. Farmer crop booking

The farmer says "on survey 105 this Kharif I sowed cotton on 12 June".

```mermaid
flowchart TD
    A[Farmer opens parcel/mine] --> B[Choose crop + sowing date]
    B --> C{online?}
    C -- no --> Q[AsyncStorage offline queue<br/>with idempotencyKey]
    Q -->|when online| D
    C -- yes --> D[POST booking/create]
    D --> E{same idempotencyKey seen?}
    E -- yes --> F[return the earlier result<br/>no duplicate]
    E -- no --> G[insert crop_booking row<br/>append-only + audit]
```

Why the **idempotencyKey**: a phone on a weak network can send the same request twice. The server remembers the key
and returns the first result, so retries are safe. Code: `CropSakshiMobile/src/offline/queue.ts`, `CropRepository`.

## 5. The crop register

The register is not a table someone edits; it is a **view** (`v_parcel_season_status`) recomputed from evidence.

```mermaid
flowchart TD
    S{Supervisor resolution?} -- yes --> R1[register = supervisor crop<br/>status RESOLVED]
    S -- no --> O{Field officer verification?}
    O -- yes --> R2[register = officer crop<br/>OFFICER_VERIFIED]
    O -- no --> FC{Farmer confirmed prediction?}
    FC -- yes --> R3[register = confirmed crop<br/>FARMER_CONFIRMED]
    FC -- no --> D{Farmer disputed?}
    D -- yes --> R4[no register crop<br/>DISPUTED → task opened]
    D -- no --> P{Usable prediction?}
    P -- yes --> R5[no register crop yet<br/>AWAITING_FARMER]
    P -- no --> R6[no register crop<br/>NO_DATA]
```

Key rule: **a model prediction alone never becomes the register crop.** It only asks a human to confirm.

## 6. Farmer verification and disputes

```mermaid
sequenceDiagram
    participant F as Farmer
    participant A as API
    participant T as Task queue
    A-->>F: "Satellite suggests COTTON on survey 105 — correct?"
    alt Farmer confirms
        F->>A: verification/farmer {decision: CONFIRMED}
        A->>A: register = COTTON (FARMER_CONFIRMED)
    else Farmer corrects
        F->>A: verification/farmer {decision: CORRECTED, crop: MAIZE}
        A->>T: open DISPUTE inspection (one per parcel/season/reason)
    end
```

## 7. Field inspection (tasks)

Tasks are the work queue for field officers. They are opened by: a dispute, a low-confidence prediction
(`NEEDS_REVIEW`), a random audit, a stress alert, or **an insurance flag** (`INSURANCE_CHECK`, section 13).

```mermaid
stateDiagram-v2
    [*] --> OPEN: task/create (or automatic)
    OPEN --> ASSIGNED: task/assign (supervisor)
    ASSIGNED --> INSPECTED: verification/inspect (officer on site)
    INSPECTED --> RESOLVED: task/resolve (supervisor decides)
    ASSIGNED --> RESOLVED: task/resolve
    OPEN --> CANCELLED
```

`verification/inspect` requires a GPS fix **within 100 m of the parcel** when accuracy ≤ 50 m; GPS accuracy and the
capture time are stored separately from upload time, so an inspection done offline is still honest.

**Who sees a task.** Automatic tasks (dispute, low confidence, booking mismatch, insufficient data) open **unassigned**
(`OPEN`). They appear in the web Verification queue for anyone with `CS_ASSIGN_TASK` (MAO, DAO, admin) in that area,
disputes first (priority 1). A field officer (AEO) sees **only tasks assigned to them** (`TaskRepository.list`:
`onlyMine` unless the user can assign), so the AEO app is empty until the MAO presses **Assign** and picks the AEO (and
optionally a due date). One open task per parcel, season and reason (`unq_open_task`); resolving one task does not
close another reason's task on the same field. Training uses one label per field and season (the most senior source:
supervisor, then field officer, then record), so two MAO decisions on one field count once (`MlRepository.labels`).

Tested end to end on 18 Nov 2026 (Shapur, Kharif 2026-27): the farmer of S127 corrected the satellite's cotton (41%) to
maize on the phone → `DISPUTE` task, priority 1, unassigned → MAO `mao.raikode` assigned it to `aeo.shapur` → the AEO
inspected with GPS inside the field (0.2 m from its centre, accuracy 5 m) and recorded maize → register
`OFFICER_VERIFIED` → the MAO resolved it as maize → register `RESOLVED`, and the field's older low-confidence task was
resolved too. Training readiness then showed 1 officer-verified field.

## 8. Satellite prediction pipeline

This is where "ready within weeks of sowing" comes from: no field visit needed to get a first answer for every parcel.

### 8.1 Two satellites, two physics

| | Sentinel-2 (optical) | Sentinel-1 (radar) |
|---|---|---|
| Sees | reflected sunlight (red, NIR, SWIR) | microwave echo it sends itself |
| Clouds | blocked | passes through |
| Revisit | ~5 days | ~12 days on one orbit |
| What we compute | NDVI (greenness), LSWI (water in leaves/soil), water fraction | VV backscatter in dB |
| Best for | crop growth curve, peak, harvest | **paddy flooding** in Jun–Aug monsoon |

**Why radar was needed (learned from real data):** for Kharif 2018 over Sulthanabad there was *no* usable optical
scene between 18 June and 6 September. Transplanted paddy fields are flooded exactly then, so an optical-only model
never saw the flooding and called almost all paddy "cotton" (11,114 ha cotton vs 1 ha paddy, while the official figure
was 8,746 ha paddy). Open water reflects radar away from the satellite, so a flooded field goes very dark
(VV below about −18 dB) and then brightens by 5 dB or more as rice grows. Dry crops never get that dark.

### 8.2 Steps

```mermaid
flowchart TD
    J[ml/job/start PREDICTION] --> P[ml/parcels: parcels in my scope]
    P --> C[cluster parcels into sites<br/>0.05° grid]
    C --> S[STAC search per site<br/>Sentinel-2 L2A, cloud ≤ limit<br/>one scene per day]
    S --> X[read only the window<br/>covering the site from COGs]
    X --> M[mask: SCL classes 4,5,6 only<br/>10 m inward buffer per parcel]
    M --> F[per parcel per scene:<br/>NDVI median, LSWI, water fraction]
    F --> W[ml/observation/upsert + ml/features/write]
    W --> SER[ml/features/series → season time series]
    SER --> PH[phenology: start, peak, length,<br/>flooding (optical OR radar), harvest]
    PH --> CL[classifier → probabilities per crop]
    CL --> DEC[decide → status]
    DEC --> PW[prediction/write<br/>+ review tasks for NEEDS_REVIEW]
    PW --> JF[ml/job/finish]
```

`decide()` (in `classify.py`) is the honesty layer:

| Condition | Status | Crop stored? |
|---|---|---|
| too few clear observations | `INSUFFICIENT_DATA` | **no** |
| model is experimental (the rules model) | `PROVISIONAL` | yes, labelled provisional |
| confidence ≥ 0.60 and margin over 2nd ≥ 0.15 | `PREDICTED` | yes |
| otherwise | `NEEDS_REVIEW` | yes + inspection task |

Each prediction also carries `expectedHarvestDate` (observed NDVI drop, else peak + 35 d paddy / 40 d maize /
60 d cotton), which feeds procurement.

Two bugs worth remembering:
- **Double offset.** Earth Search already subtracts the L2A "BOA offset" (`earthsearch:boa_offset_applied`).
  Subtracting it again pushed NDVI to 1.0 everywhere. `stac._offset_not_needed()` now checks the flag.
- **Mixed viewing geometry.** Radar brightness depends on the look angle, so `s1.search()` keeps only the most frequent
  relative orbit; otherwise date-to-date changes would be geometry, not crops.

Code: `CropSakshiML/cropsakshi_ml/` — `stac.py`, `extract.py`, `indices.py`, `s1.py`, `phenology.py`, `classify.py`, `pipeline.py`.

### 8.3 Radar in the field-level run, and small fields (2026-11-11)

- **Radar per field.** `ingest` now also searches Sentinel-1 RTC (Planetary Computer) for every site, keeps one relative
  orbit, resamples VV/VH onto a 10 m UTM grid (`s1.site_grid`), and stores the parcel mean — averaged in linear power,
  then converted to dB — as `parcel_feature.vv_mean_db / vh_mean_db` on an `S1_RTC` observation. `phenology` turns
  that into `s1_min_vv_db` (darkest date in days 0–110 = flooding) and `s1_vv_rise_db` (canopy growth after it).
  Kokkirala Gouraram, Kharif 2026: 14 radar dates every 12 days, two of them inside the 43-day monsoon gap where
  Sentinel-2 had no clear image. `CS_ML_RADAR=0` turns it off. Radar rows never appear in the NDVI chart.
- **Small fields.** A field is shrunk one pixel inwards so neighbours don't leak in. If that leaves fewer than 4 pixels
  (an empty interior *or* a 1–3 pixel sliver), the whole outline is used and the row is marked `edgeBufferSkipped`.
  Before, only an empty interior fell back, so R3/R7/R8/R9 (0.10–0.18 ha) kept 1–3 pixels and never had a clear date.
- **Stale tasks.** When a field that had `INSUFFICIENT_DATA` gets a real prediction, its OPEN/ASSIGNED
  "insufficient data" inspection task is cancelled automatically (with a note); an inspected one is left alone.

## 9. Training a real model

The bundled rules model is a starting point, not a measured model. A real model needs **field-verified labels**.

```mermaid
flowchart LR
    L[ml/labels<br/>officer + supervisor verified crops] --> FE[same phenology features]
    FE --> G{≥15 per crop and ≥3 villages?}
    G -- no --> N[NotEnoughLabels — refuse]
    G -- yes --> CV[RandomForest<br/>GroupKFold by village]
    CV --> T{macro-F1 ≥ 0.80 and every recall ≥ 0.60?}
    T -- no --> E[register as experimental<br/>→ only PROVISIONAL]
    T -- yes --> R[register as release model<br/>→ may write PREDICTED]
```

**Why group by village:** neighbouring fields look alike. If the same village is in both train and test folds, the
score is inflated. Holding whole villages out measures how the model does in a village it has never seen — which is
the real deployment situation.

**Who is experimental.** The flag lives on each model, not in one place. `RulesModel` hard-codes `experimental=True`
(it is never measured). A `TrainedModel` reads the flag from its own `.joblib` file, where `train.py` wrote it from the
score. Models are never edited: each training run is a new file and a new `model_version` row.

**Which model a prediction run uses** (`classify.load_model`):

| Files in `CropSakshiML/models/` | Model used | Results |
|---|---|---|
| none | rules model | PROVISIONAL |
| only experimental trained models | newest of them | PROVISIONAL |
| at least one released model | **newest released**, even if a newer experimental one exists | PREDICTED / NEEDS_REVIEW |

The last row matters: a weaker retrain must not silently replace a model that passed its check. Unreadable files or
files trained on a different feature set are skipped with a warning.

**Where labels come from — and they never grow by themselves.** A label is the latest, most trusted human decision for
a parcel and season: supervisor resolution > AEO inspection (GPS ≤ 100 m) > farmer CONFIRMED (only with
`--include-farmer-confirmed`). Satellite runs add **zero** labels; only fieldwork does (dispute / low-confidence /
insurance tasks, plus MAO random audits so confident fields get checked too). The **Training readiness** card on
Processing jobs (`ml/training/readiness`, same counting as `ml/labels`) shows verified fields per crop and village
against the thresholds. A realistic first model: 200–300 verified fields across 5+ villages.

### 9.1 Past crop records as extra labels

Fieldwork grows labels slowly. The department already knows what grew on many survey numbers in **earlier** seasons
(its crop booking / pahani crop entries). Administration → **Past crop records** (`admin/crop-records`,
permission `CS_IMPORT_CROP_RECORD`: SYS / State Admin) imports them into their own table, `crop_record`.

**File format** (CSV, one row per survey number × season × crop; template on the page):

| column | required | example | notes |
|---|---|---|---|
| `season` | yes | KHARIF | CS_SEASON_TYPE code |
| `agri_year` | yes | 2025-26 | season must exist under Seasons **and have ended** |
| `village_code` | yes | 577184 | LGD code, village loaded under Geography |
| `survey_number` / `subdivision` | yes / no | R3 | must be a mapped parcel in the importer's area |
| `crop` | yes | COTTON / Cotton / పత్తి | code, English or Telugu name from CS_CROP |
| `area_ha` | no | 0.30 | needed when a field has 2+ crops |
| `sowing_date` | no | 2025-06-18 | inside the season (−30 days allowed) |
| `recorded_by` | no | AEO | who made the original entry |

Plus a required "where these records come from" text (letter / file reference), kept on every row.

**What happens on upload** (`ml/records/import`, `CropRecordRepository`):

```mermaid
flowchart LR
    F[CSV] --> B[browser checks<br/>columns, formats]
    B --> S[server checks<br/>season ended? parcel mapped & in area?<br/>crop known? sowing in season?]
    S -- bad row --> K[skipped, with reason]
    S --> U[upsert crop_record<br/>key: parcel + season + crop<br/>one batch_id per file]
    U --> W[warnings: crops > mapped area,<br/>mixed field (no crop ≥ 75%)]
```

Why each rule:
- **Season must have ended** — this season's crops come from booking and inspections. Importing them as labels
  would let the model be trained and graded on the same thing.
- **Re-import updates, never duplicates** (key parcel + season + crop) — the same file can be imported again safely.
- **Mixed fields are stored but not used** — if no crop covers ≥ 75% of the recorded area the satellite signal is a
  blend; it would teach the model nonsense.
- **Withdraw** removes a whole upload (`ml/records/withdraw`, by `batch_id`) when a file turns out wrong. Models
  already trained are not changed; the next training won't see those records.
- Nothing here creates bookings, verifications or predictions; the register and accuracy numbers are untouched.

**How records become labels** (`ml/labels` with `includeRecords`): one label per parcel and season, by trust —
supervisor > AEO > **record** > farmer-confirmed. So an AEO inspection of the same field and season always wins.

**"Do we just train and leave?" — no. The lifecycle:**

1. **Import** the records and fix skipped rows.
2. **Get imagery for that past season:** `python -m cropsakshi_ml ingest --season <past season id> --village <id>`
   (or `run`). Training needs each labelled field's NDVI/radar curve; a record with no imagery is dropped
   ("insufficient imagery").
3. **Train:** `python -m cropsakshi_ml train --include-records` (add `--season` to pick seasons). The readiness card
   shows three tiers: verified only → + records → + farmer confirmations.
4. **Release is judged on verified fields only.** Cross-validation (grouped by village) predicts every labelled field,
   but `train.py` grades the release thresholds only on the officer/supervisor-verified ones, and needs ≥ 5 of them per
   crop. Records-only models stay *experimental* (PROVISIONAL results) however good they look — they could simply
   have learned the record-keeping's mistakes. `metrics.bySource` shows accuracy per label source;
   `metrics.release.blockedBecause` says why a model was not released.
5. **Use:** weekly prediction runs pick the newest released model (§9 table).
6. **Keep checking:** AEO inspections of doubtful fields + MAO random audits every season. These are the fresh,
   independent test set.
7. **Monitor** live accuracy = predictions vs. later inspections (not built yet).
8. **Retrain at season end** with the new inspections (and that season's records once it has ended); each run is a
   new versioned model, and a weaker retrain never replaces a released model.

**Plantations later (plan, not built):** the season features separate *plantation vs seasonal crop* well
(high `ndvi_early`/`ndvi_min`, `greenup_day` 0, small amplitude) but not banana vs mango vs sweet orange. If the trained
model confuses them it fails the per-crop recall check and stays provisional; then train on one grouped
"plantation" class (crop → group mapping in `train.py`) while the register keeps the exact crop from the AEO.

**When training runs:** only when someone starts it — `python -m cropsakshi_ml train` or `POST /runs/train` on the ML
service. Nothing schedules it yet; the natural moment is season end, after inspections, before the next season's runs.

## 10. Processing jobs

Every ingest/predict/train/pilot run is a row in `processing_job` (`ml/job/start` → `ml/job/finish` with a result
or error). The web page **Administration → Processing jobs** shows them with the registered model versions. Failed runs
stay visible; nothing is deleted (append-only), a later run simply supersedes an earlier one.

### 10.1 Starting runs from the web

Day-to-day, nobody needs the command line. **Administration → Processing jobs** has two buttons:

| Button | Permission | Who has it | What it does |
|---|---|---|---|
| Run satellite update | `CS_RUN_SATELLITE` | SYS / State Admin, DAO | new optical + radar images for the season → field readings → predictions (+ inspection tasks). For an **ended** season it stops after the readings (training data only). |
| Train model | `CS_TRAIN_MODEL` | SYS / State Admin | `train` with the ticked label sources (past records, farmer-confirmed) |

```mermaid
sequenceDiagram
    participant W as Browser
    participant B as Backend :9100
    participant M as ML service :9200
    W->>B: ml/service/run-season (session token)
    B->>B: permission + area check, audit ML_RUN_STARTED
    B->>M: POST /runs/season (X-ML-TOKEN)
    M-->>B: run id, RUNNING
    M->>B: works as ml.operator: scenes, features, predictions, processing_job
    loop every 5 s
      W->>B: ml/service/run (id)
      B->>M: GET /runs/{id}
    end
    M-->>W: SUCCEEDED / FAILED + summary
```

- The **token never reaches the browser**: only the backend and the ML service share `CS_ML_SERVICE_TOKEN`.
- **Where** = the village selected in the app bar, or every village in the officer's area that has mapped fields (max 200).
- **One job at a time**: a second press while a job runs gets "Another … job is still running".
- Leaving the page is fine; the job continues and appears in the list (that list is the durable record — the ML
  service's own progress is in memory and lost if it restarts).
- If the service is down or the token is missing, the page says so instead of failing silently.
- The CLI still works and is what a scheduler (cron) would call; the weekly schedule is not built yet.

### 10.2 Weekly satellite update (2026-11-15)

`WeeklyRunner` (backend) makes "a crop estimate every week of the season" happen without anyone pressing a button.
Every `ml.weekly.day` at `ml.weekly.hour` (default Monday 06:00, Asia/Kolkata) it takes each **active season whose
dates include today** and starts a satellite update of every village with mapped fields (new imagery, then fresh
estimates), one season after another because the ML service runs one job at a time.

It never names a season: on 15 Nov 2026 Kharif 2026-27 (day 167) gets full-season estimates and Rabi 2026-27 (day 45)
gets early-season ones; from February Summer joins; next June Kharif 2027 starts with early estimates again. Each run is
audited `ML_RUN_STARTED` with `"trigger": "weekly schedule"` and no user, and shows on Processing jobs. The run panel
shows the schedule, next run and last result (`ml/service/weekly`).

Off by default (`CS_ML_WEEKLY_RUN=true` turns it on; `CS_ML_WEEKLY_DAY`, `CS_ML_WEEKLY_HOUR`), so a development machine
never starts a long run in the middle of a demo; a pilot turns it on.

## 11. Importing real geography and parcels

`python -m cropsakshi_ml.realdata geography | fields | stats | pilot | insurance` (each step is idempotent).

```mermaid
flowchart TD
    V[Survey of India village shapefile<br/>LCC projection] -->|pyproj → WGS84| VV[10,718 villages]
    VV -->|union by sdcode| MM[458 mandals] -->|union| DD[33 districts]
    DD & MM --> GI[geography/import<br/>ST_MakeValid → MultiPolygon]
    FB[Zenodo 10k field boundaries] -->|point-in-village STRtree| LOC[440 fields in 91 Telangana villages]
    LOC --> GI2[geography/import those villages]
    LOC --> PI[parcel/import<br/>survey no. RF-i · source RESEARCH_FIELD]
```

Honesty points:
- These are **research field boundaries, not cadastral survey numbers**. They are stored with source
  `RESEARCH_FIELD` and survey numbers `RF-<index>` so nobody mistakes them for revenue records. Real use needs the
  Revenue department's authorised cadastral (Bhu Bharati/Dharani) parcel layer through the same `parcel/import`.
- SOI boundaries are 2011-era; Telangana reorganised districts and mandals in 2016, so some official mandal names have
  no SOI polygon (10 of 24 Peddapalli names did not match).

## 12. Mandal accuracy check

The question a department actually asks: *"does your satellite number agree with what we published?"*

```mermaid
flowchart TD
    CSV[data.telangana.gov.in<br/>mandal-wise crop area CSVs] -->|name matching<br/>Sulthanabad ≈ Sultanabad| OI[stats/official/import → official_crop_area]
    MG[mandal polygon] --> GR[grid of 100 m cells = 1 ha<br/>aligned to Sentinel-2 pixels]
    WC[ESA WorldCover 2021<br/>cropland class 40] -->|keep cells ≥ 50% cropland| GR
    GR --> S2[S2 per scene: cell NDVI median,<br/>LSWI, water fraction]
    GR --> S1R[S1 per date: cell mean VV → dB]
    S2 & S1R --> PH[phenology + rules per cell]
    PH --> SUM[sum ha per crop and per harvest week]
    SUM --> AE[stats/area-estimate/write → area_estimate]
    AE & OI --> VW[v_area_comparison<br/>estimate vs official, diff %]
    VW --> UI[web: Area vs official page]
```

Why cells and not parcels: a mandal has tens of thousands of fields and we have boundaries for none of them. Cells
give a wall-to-wall area estimate, the same thing the official statistic measures. Cells are **never** stored as
parcels.

Why the cropland mask: without it, forest and scrub (long green season) were counted as cotton.

### 12.1 What actually happened (Kharif 2018-19, Peddapalli)

| Mandal | Crop | Satellite (rules 0.2.0, S2+S1) | Official | |
|---|---|---|---|---|
| Sulthanabad | Paddy | 2 ha | 8,746 ha | −100% |
| | Cotton | 11,114 ha | 2,647 ha | +320% |
| | Maize | 1,932 ha | 55 ha | |
| | **Total cropped** | 13,271 ha | 11,448 ha | +16% |
| Manthani | Paddy | 96 ha | 4,352 ha | −98% |
| | Cotton | 13,502 ha | 4,342 ha | +211% |
| | **Total cropped** | 14,766 ha | 8,694 ha | +70% |

**Reading it honestly**

- The *total* cropped area is in the right range for Sulthanabad (+16%). The WorldCover mask and the grid work. Manthani
  is over by 70%: it is a forest-fringe mandal and its 2011 boundary is larger than the post-2016 mandal.
- The *crop split* is wrong: almost all paddy is called cotton. Both crops are green for a long time in Aug–Nov, so
  the rules separate them only by the flooding at transplanting.
- Optical could not see that flooding (no clear scene 18 Jun – 6 Sep). Radar was added for exactly this reason, and it
  did not help. Across Sulthanabad, on every one of 10 radar dates, fewer than 2% of 1 ha cells look like open water
  (VV < −15 dB). Even counting any cell whose VH ever drops below −20 dB, only 12% qualify, while the official figure
  implies about 76% of cropped area was paddy. The likely causes:
  - puddled fields are flooded only briefly, so a 12-day revisit misses it;
  - small fields and bunds blur together inside 1 ha;
  - after transplanting, seedlings and water together reflect more radar back, so the field doesn't look like open water.

**Lesson:** hand-set thresholds don't transfer from textbooks to a real mandal. We did **not** tune the thresholds until
they matched the official figure. That would be fitting to the answer, and the next mandal would be wrong again. The
fix is a model trained on field-verified labels (section 9), using the whole radar time series (VH rise from
transplanting to heading) together with NDVI. Collecting those labels is what the verification flow is for. Until then,
the rules model stays **experimental**. Its area estimates carry that label, and the procurement page warns when its
basis is not the verified register.

Re-run: `python -m cropsakshi_ml.realdata pilot` (≈15–35 min; radar hrefs are signed just before each read because
Planetary Computer tokens expire during long runs).

### 12.2 Early-season backtest: how soon is the crop known? (Kharif 2026-27, Kokkirala)

The challenge says crop maps should be "ready within weeks of sowing". `backtest` measures that instead of claiming it.
It replays a season one week at a time. Each week it rebuilds every parcel's evidence from the images taken **up to
that date only**, which is exactly what a run on that day would have seen, and asks the model again. It then compares
the answer with the end-of-season answer and with field labels. It writes nothing to the backend.

```
cd CropSakshiML && set -a && . ../.env && set +a
.venv/bin/python -m cropsakshi_ml backtest --season <season-id> --village <village-id> [--include-farmer-confirmed] [--json out.json]
```

```mermaid
flowchart LR
    S[stored parcel series<br/>S2 + S1, whole season] --> C{for each weekly cutoff}
    C --> PH[phenology from images ≤ cutoff]
    PH --> G[gated answer<br/>= what a run would publish]
    PH --> U[ungated answer<br/>= model's guess on any evidence]
    G & U --> M[compare with end-of-season answer<br/>and with field labels]
    M --> T[table: % published, % same as final,<br/>verified correct, day the answer settles]
```

Two answers are kept per parcel and week. The *gated* answer is what would be published: nothing before day 75
(`MIN_SEASON_DAYS`) or with fewer than 3 clear scenes. The *ungated* answer is the model's guess on whatever evidence
exists. It shows whether the day-75 gate is in the right place, and it is never shown to farmers or officers.

**Result on Kokkirala (10 parcels, rules model 0.2.0, replayed 1 Jun → 12 Nov 2026):**

| Weeks after 1 Jun | Clear optical scenes (median) | Published | Same as the final answer |
|---|---|---|---|
| 1–4 (June) | 3–6 | 0 / 10 | 1 / 10 |
| 5–10 (July – 10 Aug) | **6, no new clear scene** | 0 / 10 | 1 / 10 |
| 11–13 (from 17 Aug) | 6–7 | 6 / 10 | 1 / 10 |
| 14–17 (Sep) | 8–11 | 10 / 10 | 1–4 / 10 |
| 18+ (from 5 Oct) | 13–15 | 10 / 10 | 10 / 10 |

- **Monsoon blackout.** The last clear Sentinel-2 image before the gap was 28 Jun and the next was 10 Aug: **6 weeks with
  no usable optical image**, right in the weeks after sowing. Sentinel-1 radar kept coming every 12 days (17 Jul,
  29 Jul, 10 Aug), but the rules use radar only for the paddy flooding signal.
- **The rules can't name cotton early, even with clear skies.** On ideal cloud-free test curves, cotton settles only
  on day 126 (early October), while paddy settles on day 70 and maize on day 63. The rules separate cotton from maize by
  "still green in October" (`ndvi_late`, after day 120). Before October that evidence is missing, so a cotton field
  looks like a short-season crop and is called **MAIZE**.
- **So the published answer is wrong for about 7 weeks.** From 17 Aug to late September, 9 of the 10 fields (whose
  final answer is cotton) were published as MAIZE, OTHER or FALLOW. Everything is PROVISIONAL, so nothing became a
  verified record, but a farmer booking cotton in August would have been flagged as a mismatch for no good reason.
- **Settles on day 112–126 (early to mid October),** about 15–17 weeks after a late-June sowing. That is not "within weeks of
  sowing".
- **Accuracy can't be measured honestly here yet.** Kokkirala has only 3 officer-verified fields (2 cotton, which are
  right from October, and 1 maize, R6, called FALLOW all season). Those 3 labels come from our own demo walkthrough. A
  real accuracy curve needs a few hundred field-verified parcels across several villages.

**What we changed (rules 0.3.0) and what it did.** The design flaw was that missing evidence counted as evidence.
In August a field that is still green has had a "short green season *so far*", and the rules read that as a
short-season crop. Now:

- **Phenology knows when the season end hasn't been seen** (`Phenology.green_at_end`). It is set when the field is
  still green on its last clear image and no clear image after day 120 exists yet.
- **In that case the rules give cotton and maize the same score.** The result is still published (PROVISIONAL, with
  the leading crop), but its reason says *"top two classes too close (COTTON 0.40 vs MAIZE 0.40)"*, which the web and
  mobile apps already translate into Telugu.
- **Close calls are not disagreements.** A crop within 0.15 of the top probability has not been ruled out by the
  satellite. The booking check (`CropRepository.plausibleCrops`) does not open a `BOOKING_MISMATCH` visit for it, and
  the insurance check (`cs_prediction_close_call`, migration `V202611120003`) marks it SATELLITE_CONSISTENT, not
  SATELLITE_MISMATCH. Tested on R1 (booked cotton): a cotton/maize close call opened nothing, a clear "maize" opened a
  visit, and the real prediction cancelled it again.

| Kokkirala, weeks after 1 Jun | 0.2.0: fits the final answer | 0.3.0: fits the final answer | 0.3.0: close calls among published |
|---|---|---|---|
| 11–13 (17 Aug – 31 Aug) | 1 / 10 | 8–9 / 10 | 5 of 6 |
| 14–17 (Sep) | 1–4 / 10 | 6 / 10 | 8 of 10 |
| 18+ (from 5 Oct) | 10 / 10 | 10 / 10 | 1–2 of 10 |

"Fits" counts a close call such as COTTON/MAIZE as not wrong for either crop. The answer still **settles** (one crop,
no longer changing) only in October (day 126; ideal test curves: cotton day 126, maize day 105, paddy day 70). The
change removes confident *wrong* answers; it does not make the answer come earlier. The September misses that remain
(R2, R9, R10 called MAIZE/OTHER) come from hazy images on 4–19 Sep. NDVI drops to about 0.3 and recovers in October,
which on the day itself looks the same as an early harvest.

**Why radar was not added to the crop decision.** These research fields are 0.05–0.3 ha, only a handful of Sentinel-1
pixels each. Their VH backscatter jumps ±2–3 dB between dates with no growth trend, so a "canopy growth" feature would
be fitting noise. Radar is worth revisiting on real survey-number parcels (typically larger) and with a trained model.

**More images in the monsoon: HLS Landsat + a looser scene filter.** Two changes to `ingest`:

1. **Scene filter 70 % → 98 % tile cloud** (`CS_MAX_SCENE_CLOUD`). Cloud cover is reported for a whole 100 km tile;
   in the monsoon a tile is almost always "mostly cloudy" even when the village is clear. The per-field cloud mask
   (`extract.MAX_CLOUD_FRACTION`, 30 % of the field) still decides which images count. This alone recovered a clear
   Sentinel-2 image on 26 Jul (tile 82 % cloudy).
2. **Landsat 8/9 through HLS** (`hls.py`, source `HLS_L30`, off with `CS_ML_HLS=0`). NASA's Harmonized Landsat
   Sentinel-2 product is already corrected to match Sentinel-2, so its NDVI joins the same series. Its Fmask cloud
   flags are translated to Sentinel-2 cloud classes (`indices.fmask_to_scl`). Landsat pixels are 30 m, so rows carry
   `sensorResM: 30`. When both satellites pass on the same day, Sentinel-2 wins (`phenology.clear_optical`). On
   28 Jun both passed: Landsat read about 0.06 NDVI higher on these small fields.

```mermaid
flowchart LR
    S2[Sentinel-2 L2A<br/>Earth Search, 10 m, SCL] --> X[extract: per-field stats<br/>on a 10 m grid]
    L[Landsat 8/9 HLS<br/>Planetary Computer, 30 m, Fmask→SCL] --> X
    X --> F[parcel_feature<br/>S2_L2A / HLS_L30]
    F --> C[clear_optical:<br/>one image per day, S2 first]
    C --> PH[phenology + rules]
```

Kokkirala, 28 Jun – 10 Aug 2026: the longest stretch with no clear image fell from **43 days to 11 days**, with new
clear images on 14 Jul and 15 Jul (Landsat, 12 % cloud), 23 Jul (Landsat) and 26 Jul (Sentinel-2). Clear images per
field over the season went from about 15 to about 29.

More images also exposed a rule gap. R2 lost its greenness on 17 Aug (four clear images at NDVI ≈ 0.37), and the
rules read that as a short-season crop, so they said MAIZE. A fall before **day 85** cannot be a maize harvest
(`EARLIEST_HARVEST_DAY`, the same rule the harvest date already uses). It is weeding or a weed flush being ploughed
in, so the rules now keep cotton and maize tied in that case (`Phenology.green_end_day`).

| Kokkirala, published answers | 0.2.0 (start of day) | 0.3.0 | 0.3.0 + HLS + day-85 rule |
|---|---|---|---|
| First week every field has an answer | 7 Sep (day 98) | 7 Sep | **17 Aug (day 77)** |
| 17 Aug – 28 Sep: fits the final answer | 1–4 / 10 | 6–9 / 10 | **9 / 10** |
| 17 Aug – 28 Sep: officer-verified fields right | 0 / 3 | 0–1 / 3 | **2 / 3** (R6 maize is never seen as green) |
| One firm crop (not a close call) | October | October | October |

**Days after sowing** (`ml/sowing`, `phenology._sowing_features`). The backend now returns each parcel's sowing date
from its current booking, or from a past crop record. Phenology adds five features measured from that date, not
from 1 June: NDVI at 30, 45 and 60 days after sowing, the rise from day 15 to day 60, and the green-up day. Images from
before sowing (weeds that get ploughed in) are ignored. On ideal test curves, maize is about 0.4 NDVI ahead of cotton
45 days after sowing, which is the early difference a trained model needs. The **rules do not use these features**:
choosing thresholds for them without labels would be guessing. They are there for the trained model (§9), and
`train` and `backtest` pass sowing dates through. 8 of the 10 Kokkirala parcels have a booked sowing date.

**Where "within weeks of sowing" stands:**
1. With Landsat and the looser filter, every field has a published answer from mid-August (about 8 weeks after a
   late-June sowing). Most of those answers are the honest "cotton or maize", and none contradicts a booking. Paddy
   (flooding signal, ideal curves) settles about 10 weeks into the season.
2. One firm crop for cotton and maize still needs October. Getting it earlier is now a matter of labels: the inspection
   flow collects them, a trained model uses the days-after-sowing features, and `backtest` reports accuracy by week.
   The day-75 gate should move to wherever that curve is good enough.

We did **not** tune any threshold on these 10 fields. They are nearly all cotton, so tuning would only teach the rules
to say "cotton".

### 12.3 Early-season models: a crop estimate from the first weeks (2026-11-15)

**Why.** The challenge asks for crop mapping "ready within weeks of sowing", with the satellite proposing and the
farmer verifying. The full-season model (§9) waits for `MIN_SEASON_DAYS` = 75 days, because before that a whole-season
model sees numbers it was never trained on. The backtest (§12.2) showed answers before day 75 are unstable.

**What.** `CropSakshiML/cropsakshi_ml/early.py` trains **one model per two weeks of the season** (day 0, 14, 28, …),
**per season type** (Kharif, Rabi, …: crops and calendars differ). Each model is trained only on what would have been
visible on that day, so its measured accuracy is the accuracy a real run on that day would have.

| Input | Detail |
|---|---|
| Previous season | `HISTORY_DAYS` = 180 days before the start, in 30-day bins: greenness (NDVI mean/max), moisture (LSWI), radar VV/VH. Irrigated Rabi paddy tends to be Kharif paddy again; this is what lets the day-0 model say anything before sowing. |
| This season so far | 15-day bins from 30 days before the start to the cutoff: radar VV, VH, VH−VV (through cloud), NDVI, LSWI; plus the §8 phenology summary on images up to the cutoff. |
| Not used | Sowing date and booking: they come from the farmer, and a farmer who booked has already told us the crop. |

Validation is the same as §9: random forest, **GroupKFold by village** (test fields come from villages the model never
saw). Stored with every model set and shown in **Processing jobs → Models** as a week-by-week table: accuracy, macro-F1,
per-crop recall, and the share of fields the model is **sure** about (top probability ≥ 0.60, the system-wide
threshold, not tuned here) with the accuracy on those.

**How a result is used** (`classify.decide_early`, `CropRepository.writePredictions`):

| Day of season | Model | Sure (≥ 0.60) | Not sure |
|---|---|---|---|
| 0 – 74 | early set for the season type | `EARLY_ESTIMATE`: crop shown to farmer and officers to confirm; the reason says the day, the measured new-mandal accuracy and the odd-one-out accuracy (§12.4) | `TOO_EARLY`: no crop; the farmer app asks the farmer to book |
| 75 + | full-season model (§8/§9) | `PROVISIONAL` / `PREDICTED` as before | `NEEDS_REVIEW` → low-confidence inspection |

Early results never enter the register (only verified crops do), never open an inspection task (most fields cannot be
told apart in week 2, which is not a reason to send an officer), and never count as "the satellite says" in the
booking check. They do count in the procurement forecast, as their own basis **Early-season estimate**, so planners see
how much of the forecast rests on them. Each weekly run re-estimates every field; the answer usually firms up and
sometimes changes (field history on the parcel page).

**Data.** Kharif: the 1,074 Zindi Kharif 2023 fields (§9.1). Rabi: a 1,506-field sample of Zindi Rabi 2023-24 (138
whole villages; `python -m cropsakshi_ml.realdata zindi-rabi-files` → `data/demo_upload/10_…`, `11_…`), season
**Rabi 2023-24 = 1 Oct 2023 – 31 Mar 2024**. Rabi rows labelled cotton (1,199) are left out: cotton is a Kharif crop
in Telangana and an Oct–Dec "cotton" harvested by March is most likely mis-recorded. Bengal gram was added to the crop
dictionary (Administration → Dictionaries). Summer has no public labels: its early models train once officers have
verified 15 fields per crop in 3 villages, like any other model.

**Every season type, not just Kharif** (2026-11-15). Crops and calendars differ by season, so every model is per
season type, and nothing falls back to another season's model:

| | Kharif | Rabi | Summer |
|---|---|---|---|
| Early-season sets (`cropsakshi-early-<type>`) | trained from labels | trained from labels | trained once labels exist |
| Full-season model (`cropsakshi-rf-<type>`, bundle field `seasonType`; older bundles = Kharif) | trained from labels | trained from labels | trained once labels exist |
| No trained model yet | rules model (Kharif crops only) | **no model**: fields are INSUFFICIENT_DATA with "No crop model for Rabi yet…" and go to officers | same as Rabi |
| Procurement yields + harvest windows (`crop_yield_norm`) | V202611140001 | V202611150002 (paddy, maize, groundnut, bengal gram, chilli; sources in the file) | add when Summer crops are known |
| Labels today | 1,074 Zindi Kharif 2023 | 1,506 Zindi Rabi 2023-24 sample | none public: the Zindi rows sown Jan–Jun 2023 have harvests 10–16 months later (year mis-typed) and are not used |

`pipeline.train_model` (web **Train model**) trains every season type that has enough labels and reports each one; the
readiness card shows labels per season type. Summer needs no code: once officers verify 15 fields per crop in 3
villages in a Summer season, the next training run builds its models.

**Run it.** Imagery is now fetched from `HISTORY_DAYS` before the season (`pipeline.PRE_SEASON_DAYS`; already stored
scenes are reused). The backend returns that history only when asked (`ml/features/series` `historyDays`, max 180;
charts keep 30). Training: **Train model** in the web (trains the early sets too) or
`python -m cropsakshi_ml train-early [--season <id> ...]`.

**First measurement** (Kharif 2023, 963 fields, 5 crops, satellite only, *before* the previous-season history was
downloaded; `scratchpad` experiment, same features minus history):

| Day after 1 June | Right (all fields) | Sure fields | Right when sure |
|---|---|---|---|
| 28 | 61% | 33% | 79% |
| 42 | 64% | 31% | 81% |
| 56 | 69% | 39% | 83% |
| 70 | 73% | 43% | 86% |
| 84 | 76% | 47% | 89% |
| 98 | 82% | 53% | 92% |

**Stricter test, whole mandals held out** (production `early.train_set`, 1,074 fields, 42 mandals, no history yet):

| Day | Right — new village | Right — **new mandal** | Right when sure — new village | Right when sure — **new mandal** |
|---|---|---|---|---|
| 0 | 59% | 51% | 70% | 63% |
| 28 | 62% | 52% | 78% | 71% |
| 56 | 72% | 59% | 83% | 77% |
| 84 | 76% | 66% | 86% | 77% |
| 112 | 82% | 74% | 90% | 86% |

Fields in one mandal look alike (soils, canals, sowing habits), so the village test is optimistic for a mandal the model
has never seen. Both are stored; the reason text on a field quotes the **new-mandal** figure. The gap is why the
system keeps asking officers to verify fields in every new mandal: their labels move a mandal from the second column
towards the first. Holding out whole districts is not a fair test with this data (chilli comes from one district only,
so some test districts contain crops the model never saw); it is not used.

For comparison, the whole-season summary features alone gave 57% / 57% / 60% / 61% / 66% / 73% at days 28–98;
picking at random among 5 crops is 20%. Red gram is the hardest early (38–53% recall before day 56).

### 12.4 Final early-season measurements, and what they really show (2026-11-16)

Trained with the previous season downloaded (Kharif: 172 sites, 68,813 optical + 14,789 radar readings back to Dec 2022;
Rabi: 159 sites, 243,034 + 42,829 readings back to Apr 2023). Satellite only, no sowing date, no booking. Models in use:
`cropsakshi-early-kharif 20261118.041447` and `cropsakshi-early-rabi 20261118.041531`, retrained on 18 Nov 2026 after
the clean-database demo (all imagery re-read from the web, then **Train** with "Past crop records"). The 16 Nov run on
the same labels gave figures within 1–2 points; a retrain always moves them that much.

**Kharif** (1,074 fields, 283 villages, 42 mandals; paddy, cotton, maize, red gram, chilli)

| Day after 1 June | New village | New mandal | Right when sure — new mandal (share sure) | **Odd one out** — new mandal |
|---|---|---|---|---|
| 0 | 68% | 63% | 74% (47%) | 55% |
| 28 | 71% | 62% | 76% (49%) | 53% |
| 56 | 75% | 65% | 81% (47%) | 54% |
| 84 | 77% | 67% | 81% (52%) | 59% |
| 98 | 81% | 73% | 84% (54%) | 63% |
| 126 | 83% | 75% | 84% (61%) | 59% |

**Rabi** (1,506 fields, 138 villages, 43 mandals; groundnut, paddy, maize, bengal gram, chilli, red gram)

| Day after 1 October | New village | New mandal | Right when sure — new mandal (share sure) | **Odd one out** — new mandal |
|---|---|---|---|---|
| 0 | 79% | 77% | 88% (59%) | 40% |
| 28 | 81% | 76% | 90% (65%) | 38% |
| 56 | 81% | 77% | 92% (59%) | 41% |
| 84 | 85% | 83% | 89% (76%) | 44% |
| 98 | 86% | 84% | 91% (79%) | 46% |
| 126 | 86% | 84% | 91% (80%) | 46% |

**The labelled fields cluster by place.** In the Zindi data, 89% of a village's labelled fields grow the same crop
(both seasons). So a model can score well by recognising *where* a field is (soil colour, canal command, the village's
usual crop) rather than *what* is growing. Checked three ways (`scratchpad` experiment, same forest):

| Test (new mandal unless stated) | Kharif day 0 / 56 / 98 | Rabi day 0 / 56 / 98 |
|---|---|---|
| Field location only (latitude, longitude; no satellite) | 70% (all days) | 77% (all days) |
| Early model (18 Nov retrain) | 63 / 65 / 73% | 77 / 77 / 84% |
| Early model, whole 55 km squares held out | 52 / 57 / 62% | 63 / 62 / 74% |
| **Odd one out**: fields growing a different crop from the rest of their village — location only | 33% | 21% |
| **Odd one out** — early model (18 Nov retrain) | 55 / 54 / 63% | 40 / 41 / 46% |

What this means:
* **Kharif:** the satellite sees the crop, not just the place: on odd-one-out fields it is right 53–63% against 33%
  from location. But headline accuracy for a new area is closer to 55–65% than to 75–82% before day 98.
* **Rabi:** before about day 84 the early model mostly recognises the place (it gains little over location, and only
  40% on odd-one-out fields). From day 84–98 it clearly adds information (74% on held-out 55 km squares vs 62% from
  location). The high Rabi day-0 figure is the place, not a crop seen from space.
* **Consequence for the product** (no threshold changed): early estimates stay what they were designed to be — a
  suggestion for the farmer and officer to confirm, never a register entry and never a task. The reason text on each
  field now quotes the odd-one-out accuracy next to the new-mandal figure, and the Models panel shows it as a column
  ("Odd one out"), so nobody reads 88% as "the satellite knows the crop by week 2". Farmer booking and officer
  verification remain the source of truth; every verified field in a new mandal is a label the next model learns from.
* **Not fair to compare with ground truth everywhere:** the Zindi sample is not a random sample of fields; a real
  district will need its own validation from officer-verified fields (Processing jobs → Models updates as they come in).

Stored with each model: `metrics.byDay[day].oddOneOut` and `metrics.byDayNewMandal[day].oddOneOut`
(`early.odd_one_out`).

**Full-season models per season type** (Processing jobs → Train with "Past crop records", 18 Nov 2026; same as
`python -m cropsakshi_ml train --include-records`; GroupKFold by village; both experimental because release needs
officer-verified fields): Kharif `cropsakshi-rf-kharif` 942 fields, macro-F1 0.77, lowest recall 72% (maize); Rabi
`cropsakshi-rf-rabi` 1,477 fields, macro-F1 0.84, lowest recall 61% (red gram). The place-clustering above applies to these too, less strongly (a whole season shows the crop's own curve).

**Live check, Shapur (Sangareddy; not in any training mandal).** Rabi 2026-27 on 16 Nov (day 46, day-42 model): 3 of
173 fields sure (2 paddy, 1 groundnut), 170 "too early to tell". Kharif 2026 replayed at 15 Jun – 10 Aug: 6–27 sure
fields per date, all cotton (and one paddy). Shapur has two verified Kharif fields, so these cannot be scored here;
the low "sure" share is the expected behaviour for a mandal unlike the training data. One stress alert raised on an
early-estimate field (a Kharif harvest seen as a drop) led to the rule that early estimates never feed stress alerts.

**18 Nov re-run with the trained models** (Processing jobs, Shapur, "Re-read images already done" off: 18–21 s per
season, because every image was already read). Kharif 2026-27 with `cropsakshi-rf-kharif`: 173 estimates, 8
PROVISIONAL and 165 NEEDS_REVIEW (99 paddy, 51 red gram, 23 cotton as top crop; 59 fields below 40% confidence, 82 at
40–50%, 24 at 50–60%, 8 at 60% or more), 146 new low-confidence tasks. The rules model had said 155 cotton with 25 to
review. The trained model is unsure in Shapur because Raikode grows soybean, which no training label contains, and the
mandal is outside the training area; sending those fields to officers is the intended behaviour. Rabi 2026-27 (day 48):
170 "too early to tell", 3 early estimates (2 paddy, 1 groundnut).

### 12.5 The crop list grows with verified labels (2026-11-17)

A model can only name crops it was trained on: Kharif knows paddy, cotton, maize, red gram and chilli; Rabi also knows
groundnut and bengal gram; Summer has no model yet. Telangana grows more (soybean, jowar, sunflower, vegetables). The rule
that adds a crop already exists in `train.py` (`MIN_PER_CLASS = 15`, `MIN_VILLAGES = 3`); it is now visible in the app.

```mermaid
flowchart LR
    F[Field grows soybean] --> M{Model knows soybean?}
    M -- no --> W[Estimate shows another crop or 'too early'<br/>+ note: 'Soybean is not in this model yet']
    W --> O[Farmer books / AEO verifies soybean]
    O --> C[Label counted per season type<br/>Processing jobs → 'Crops the model knows']
    C --> R{15 fields in 3 villages?}
    R -- not yet --> W
    R -- yes --> T[Next training: soybean joins the model]
    M -- yes --> E[Normal estimate]
```

* **Processing jobs → Crop models** (right panel), one card per season type: the model's state (Released,
  Experimental, Expert rules or No model yet), the crops it can name (green chips), its early-estimate accuracy in three
  figures, the crops it learns next with progress towards 15 fields and 3 villages (officer-verified plus past records,
  the same tiers the `train` command can use), and "Cannot name yet (goes to officers)" for crops with no labelled
  field in that season type. Summer says "No model yet". See 12.6 for reading the accuracy figures.
  Data: `ml/training/readiness` → `bySeasonType[].crops`, model crops from `ml/models`. Code: web
  `Tiles/ModelPanel.tsx`.
* **Field page:** when the officer-verified (else farmer-reported) crop is not among the model's crops, a note says
  "Soybean is not in this model yet", names the crops it knows, and says whether this field's verification counts
  towards adding it. Example from the 17 Nov demo data: Shapur S89 (Kharif 2026, soybean, verified by AEO and MAO)
  showed soybean 1/15 fields, 1/3 villages. After the clean-database reset on 17 Nov no soybean field is verified, so
  the Kharif card lists soybean under "Cannot name yet".
* **Can we feed soybean labels from public data?** Checked 18 Nov: the Zindi file (7,888 fields) never has soybean as
  the observed crop. It appears only in the farmer-reported "last crop" / "next crop" columns, which look generated
  (lentil, wheat and pea are the most common crops before Rabi; every one of the 503 fields with last crop soybean grows
  maize now; a field's current crop never equals its last crop), so they are not used as labels. Real soybean labels
  must come from department crop-booking records (Past crop records) or officer verifications.
* Nothing changes in prediction: no threshold, no model. Until a crop is learned its fields keep going to officers when
  the model is unsure, and a disagreement with a verified crop still opens an inspection.

### 12.6 Reading the model panel and the accuracy dialog (2026-11-18)

Each season card shows three figures from the early-season model's stored validation (villages it never saw):
**right at sowing** (day 0), **right by week N** (the first two-week step at or above 80%), and **right when sure**
(the range over the season). **How accurate, week by week →** opens a dialog: a line chart of *Right* (all fields),
*Right when sure* and *Odd one out*, the *Sure* share as a grey band, a switch between **New village** and the stricter
**New mandal**, a chart/table switch, and a worked example built from the real numbers of the week you click.

| Column | Meaning |
|---|---|
| Day | Days after the season start (0, 14, 28 … 182). |
| Right | Of all fields, how many the model's top crop got right. |
| Sure | Fields where the top crop is at least 60% likely: only these show an early estimate; the rest say "too early to tell". |
| Right when sure | Of the estimates people actually see, how many are right. The number that matters most. |
| Odd one out | Fields growing a different crop from most of their village: shows whether the model reads the crop or the place. |

**Worked example** (Rabi, new village, day 42 = week 6: Right 82%, Sure 69%, Right when sure 92%, Odd one out 44%).
Take 100 Rabi fields in villages the model never saw, six weeks into the season: its top crop is right for 82; it is
sure about 69, so only those 69 show an estimate and 31 say "too early to tell"; of the 69, about 64 are right and 5
wrong; on a field unlike its village it is right only 44% of the time, so much of Rabi's score is the place. Kharif's
odd-one-out figure (53–67%) shows it reads the crop itself better.

**Experimental vs released.** A trained model predicts either way; *experimental* only limits what its results may be
called (`classify.py`). Experimental: ≥ 60% → PROVISIONAL, else NEEDS_REVIEW. Released: ≥ 60% and a lead of 0.15 →
PREDICTED, else NEEDS_REVIEW. Release is judged only on officer-verified fields in villages the model did not train on
(≥ 5 per crop, macro-F1 ≥ 0.80, every crop's recall ≥ 0.60; `train.py`). Past records teach the model but never release
it: a model graded on records could look good by repeating the records' mistakes.

## 13. Insurance integrity check

PMFBY insurance pays by crop and area. Two common problems: the insured crop is not what was grown, and the insured
area is bigger than the land. CropSakshi compares each declaration with the register and the satellite.

```mermaid
flowchart TD
    D[insurance_declaration<br/>crop, insured ha] --> V{register crop exists?}
    V -- yes, differs --> VM[VERIFIED_MISMATCH 🔴]
    V -- yes, same --> OK1[CONSISTENT 🟢]
    V -- no --> P{prediction?}
    P -- none --> UV[UNVERIFIED ⚪]
    P -- yes --> Q{model sure: PREDICTED / PROVISIONAL /<br/>EARLY_ESTIMATE, and knows the declared crop?}
    Q -- no --> SU[SATELLITE_UNSURE ⚪<br/>Not checked: satellite unsure]
    Q -- yes, FALLOW --> NC[NO_CROP_SIGNAL 🔴]
    Q -- yes, differs, not a close call --> SM[SATELLITE_MISMATCH 🟠]
    Q -- yes, same or close call --> OK2[SATELLITE_CONSISTENT 🟢]
    D --> A{insured ha > 110% of parcel ha?}
    A -- yes --> EX[EXCEEDS_PARCEL 🟠]
    A -- no --> OK3[OK]
    VM & NC & SM & EX --> BTN[Request inspection<br/>task reason INSURANCE_CHECK]
```

A satellite-only mismatch is **a reason to inspect, never proof** — the officer's visit decides.

**The satellite only counts when it is sure** (migration `V202611180001`, 18 Nov 2026). Before, a declaration was
compared with the model's top crop however unsure it was, and a declared crop the model cannot name (soybean) could
never match. In Shapur, Kharif 2026-27, that gave 45 "differs from satellite" flags, 42 of them against estimates below
60% (15 declared soybean). Now such a declaration is **SATELLITE_UNSURE** ("Not checked: satellite unsure", with its
own count on the page). Shapur result with the 63 SIMULATED declarations, 18 Nov after the demo recording (S89, S91
and S127 verified): **2 differ from the register** (S89 declared red gram, verified soybean; S91 declared soybean,
verified cotton), **3 differ from the satellite** (S13 maize, S61 and S62 cotton, where the model is 74–84% sure of red
gram), **6 insured area > mapped field** (S6, S51, S52, S93, S107, S159), 58 not checked. Before the S89 and S91
verifications the same file gave 0 / 3 / 6 / 60. The demo uses
**SIMULATED** declarations (`realdata insurance`) generated from the parcels' own predictions with known injected
errors (12% wrong crop, 8% inflated area, every FALLOW parcel declared as a crop), stored with `is_simulated = true`;
the page shows a SIMULATED banner. Code: view `v_insurance_check`, `InsightRepository.insuranceCheck`, `InsuranceTile`.

### 13.1 Uploading declarations (web)

Insurance page → **Upload declarations** (`insurance/upload`, `CS_IMPORT_DATA`: SYS / State Admin). CSV, one row per
policy: `village_code, survey_number, [subdivision], scheme, policy_ref, [insured_name], crop, insured_area_ha,
[sum_insured], declared_on`, for the season chosen in the app bar. The policy reference is the key (a re-upload updates).
Rows are skipped with a reason (unmapped survey number, unknown crop, repeated policy, date far outside the season);
warnings point at insured area > mapped field +10% and several policies on one survey number. Tick "Simulated" for test
files: they keep the SIMULATED banner. The dialog offers a SIMULATED Kokkirala sample with deliberate mismatches
(R2 insured as paddy but verified cotton, R6 insured at 0.45 ha on a 0.20 ha field, R4 paddy vs satellite cotton).
A flagged row is a reason to send an AEO (button on the row), never proof of fraud.

## 14. Procurement forecast

Civil Supplies / CCI / markets need to know **how much produce arrives, where and which week**.

```mermaid
flowchart LR
    A[area_estimate per harvest week<br/>basis AREA_ESTIMATE] --> T
    R[register crop × parcel area<br/>basis REGISTER] --> T
    M[predicted crop × parcel area<br/>basis MODEL] --> T
    H[expected harvest date<br/>from phenology] --> R & M
    Y[crop_yield_norm t/ha<br/>PLANNING ASSUMPTION] --> T[tonnes = area × yield<br/>by mandal · crop · week]
    T --> UI[web: Procurement page]
```

The yields (paddy 5.0, maize 4.5, cotton 1.3 t/ha kapas) are **assumptions** flagged `is_assumption`; replace them with
official crop-cutting-experiment yields per district before real planning. The basis is always shown, so a planner
knows whether a number rests on verified records or on a model.

## 14.1 Crop stress alerts (decision support)

Every prediction run also looks for **growing fields whose greenness fell abnormally** on a recent image
(`CropSakshiML/cropsakshi_ml/stress.py`, written via `ml/stress/write`, shown on **Crop stress**):

1. Only fields with a crop, from 20 days after green-up until 30 days before the expected harvest (ripening looks like
   a drop) and never after an observed harvest; only clear images of the last 21 days.
2. NDVI must have fallen ≥ 0.15 below the field's own best value in the previous 35 days, **and**
3. if ≥ 3 same-crop fields in the village were seen on that image, the field must sit ≥ 2 standard deviations below
   them, so a village-wide dip (haze, cloud edge, weather affecting everyone) does not alert every field;
   with fewer peers the drop must be ≥ 0.25.

The alert says what it compared (`comparison_basis`). The officer assigns an AEO inspection or dismisses it; the
system never names a cause. Repeated runs don't duplicate an alert (unique field + image + metric).

Kokkirala Kharif 2026 replay (every 2 weeks, Jul–Nov): **no field-specific alert**. The biggest drops (R5 0.51→0.31,
R2 0.55→0.37 around 4 Sep) happened in all fields at once, so the peer rule held them back. A village-wide dip is
itself a signal for decision makers; reporting it as an area alert is a possible next step.

## 15. Datasets, licences and honesty labels

| Dataset | Use | Licence / terms | Where |
|---|---|---|---|
| Sentinel-2 L2A (ESA Copernicus) via Element 84 Earth Search | optical features | Copernicus open licence; attribute "Contains modified Copernicus Sentinel data" | streamed, not stored |
| Sentinel-1 RTC via Microsoft Planetary Computer | radar features | Copernicus open licence (RTC processed by Microsoft/Catalyst) | streamed |
| ESA WorldCover 2021 v200 | cropland mask | CC-BY-4.0, © ESA WorldCover project | streamed |
| 10,000 Crop Field Boundaries across India (Zenodo 7315090) | research parcels | **CC-BY-4.0** — cite the Zenodo record | `data/fields_india_10k/` |
| Survey of India village boundaries (National Water Data Portal) | geography | Government open data | `data/telangana_villages/` |
| Telangana Open Data mandal-wise crop areas | official statistics | Government Open Data Licence – India | `data/telangana_crop_areas/` |
| Local Government Directory (lgdirectory.gov.in) via ramseraph.github.io/opendata/lgd Parquet mirror | Telugu village / mandal names (§18) | Government of India public data | used once, not stored |

`data/` is gitignored; re-download from the sources above.

Labels used across the system so nothing is mistaken for an official record:
`DEMO_SYNTHETIC` (demo village), `RESEARCH_FIELD` (Zenodo parcels), `is_illustrative` / experimental model →
`PROVISIONAL`, `is_simulated` (insurance), `is_assumption` (yields).

## 16. Glossary

- **NDVI** — (NIR − Red)/(NIR + Red). Bare soil ≈ 0.1–0.2, healthy crop 0.6–0.9.
- **LSWI** — (NIR − SWIR)/(NIR + SWIR). High when soil or leaves hold water; flooded paddy shows LSWI > NDVI early.
- **SCL** — Sentinel-2 scene classification layer; we keep 4 (vegetation), 5 (bare soil), 6 (water).
- **VV, dB** — radar backscatter (vertical send/receive) on a log scale; water ≈ −20 dB, crops −15 to −8 dB.
- **COG / STAC** — Cloud-Optimised GeoTIFF (read just a window over HTTP) / SpatioTemporal Asset Catalog (search API).
- **Phenology** — the crop's season curve: emergence, green-up, peak, senescence, harvest.
- **GroupKFold** — cross-validation where whole groups (villages) are held out together.
- **Kharif / Rabi** — monsoon season (Jun–Nov) / winter season (Nov–Apr).
- **PMFBY** — Pradhan Mantri Fasal Bima Yojana, the national crop-insurance scheme.

---

## 17. Setting up a district from the web UI

What a real deployment does on day one, all from **Administration** in the web app, in this order (each step needs the
one before it):

| Step | Page | Who | What it creates |
|---|---|---|---|
| 1 | Geography → Import (levels 1–3) | State Admin | `district`, `mandal`, `village` (keyed by LGD code) |
| 2 | Geography → Import (level 4) | State Admin / Revenue | `land_parcel` (survey number + boundary) |
| 3 | Users | State Admin | officer accounts + their area (`user_geo_scope`) |
| 4 | Farmers → Import | State Admin / Revenue | farmers + who holds which survey number |
| 5 | Seasons | State Admin | a season (e.g. Kharif 2026-27); booking opened / closed |

### 17.1 Officer areas (step 3)

A role works at one level (`RoleLevels` in `UserRepository.scala`): district officer → a district, mandal officer → a
mandal, field officer (AEO) → a cluster of villages. Every list in the app is filtered by
`cs_user_village_ids(user)`, the villages inside that area. "Save area (transfer)" replaces the area and is audited
(`USER_SCOPE_SET`).

### 17.2 Farmer registry (step 4)

**Problem it solves:** a crop booking, a satellite prediction and an insurance claim are all about a *survey number*.
To ask the right farmer to confirm their crop, and to let them sign in, we need to know who holds each survey number,
and how (owner, joint owner, tenant).

**Where it comes from:** the Revenue land record (RoR-1B / pattadar passbook extract). One CSV row = one farmer holding
one survey number. The phone number identifies the farmer and is their OTP login.

```mermaid
flowchart TD
    CSV[Revenue CSV<br/>village_code, survey_number, name, phone, tenure, area] --> B[Browser checks<br/>columns, phone, tenure, Aadhaar last 4]
    B -->|rows grouped by phone,<br/>batches of 200| API[farmer/import]
    API --> C1{village loaded and<br/>in my area?}
    C1 -->|no| SK[skipped, with reason]
    C1 -->|yes| C2{survey number<br/>exists in village?}
    C2 -->|no| SK
    C2 -->|yes| C3{phone of an officer?<br/>passbook of another farmer?}
    C3 -->|yes| SK
    C3 -->|no| W[(one transaction)]
    W --> P[person + user_role CS_FARMER<br/>farmer.&lt;phone&gt;, no password]
    W --> L[farmer_land_link<br/>tenure, area held, share,<br/>source REVENUE_RECORD]
    L --> CHK[warnings: owners hold more than the<br/>mapped field, shares above 100%]
```

Rules worth knowing:
- **Matching:** a farmer is matched by phone; a holding by (farmer, survey number). Importing the same file again
  updates instead of duplicating, and never blanks a value already recorded.
- **Tenants:** a tenant cultivates the owner's land, so the owner and the tenant both get a row for the same survey
  number. Only owners' areas and shares are added up in the integrity check.
- **History:** "End" on a holding sets `valid_to`; the row is kept. A link added by hand is marked "Verified by officer".
- **Privacy:** only the last 4 digits of Aadhaar are stored. Officers without `CS_EDIT_FARMER` see phone numbers partly hidden.
- **Visibility:** an officer sees a farmer whose home village or any current holding is inside their area, and only
  the holdings inside it.

### 17.3 Seasons and the booking window (step 5)

A season is created with booking **closed**. While booking is open, a farmer (or an officer on their behalf) can report
the crop on each survey number; `CropRepository.book` refuses when it is closed, and the sowing date must fall inside
the season's dates. Satellite runs, the crop register, verification and reports are all per season.

```mermaid
stateDiagram-v2
    [*] --> Closed: season/create
    Closed --> Open: Open booking (season active, not ended)
    Open --> Closed: Close booking
    Closed --> Retired: Change dates → not active
    Retired --> Closed: make active again
```

**Which season the apps show.** Seasons overlap: Kharif runs to 30 Nov and Rabi starts on 1 Oct, so in October and
November two seasons are "in progress".
* Web: the app-bar Season box. The choice is kept in the browser (`cropsakshi.season`, like the village) and survives
  a reload; with nothing stored, it opens the in-progress season whose booking is open (as the mobile app does). If a
  page looks empty (no estimates, no declarations), check the season first.
* Mobile (farmer and officer): the default is the in-progress season whose **booking is open**, else the first in
  progress. A tap on the green "Season: … ▾" line switches it (current seasons and those ended within a year; the
  training seasons such as 2023-24 are not listed). The choice is remembered on the phone. Code:
  `SessionContext.tsx`, `SeasonPicker` in `components/UI.tsx`.

Code (seasons): `SeasonRepository.scala`, `SeasonRoutes`, migration `V202611110002__season_admin.sql`, web `Tiles/SeasonTiles.tsx`.

Code (farmers): `CropSakshiService/.../repository/FarmerRepository.scala`, routes `FarmerRoutes` (in `DomainRoutes.scala`),
migration `V202611110001__farmer_registry.sql`, web `components/Tiles/FarmerTiles.tsx`. Sample files:
`data/import-samples/farmers_sample_kokkirala.csv` (9 synthetic farmers, 12 holdings) and
`farmers_sample_with_errors.csv` (one example of each rejection).


### 17.4 Farmer crop booking on the new data (step 6)

Two ways in, one endpoint (`booking/create`, `CropRepository.createBooking`):

| Who | Where | Whose crop it is |
|---|---|---|
| Farmer | mobile app → My lands → Report crop (OTP login) | always the signed-in farmer (`session.farmerId`) |
| AEO / MAO | web → Parcels → select survey number → **Book crop** (`Tiles/BookingDialog.tsx`) | the holder the officer picks |

```mermaid
flowchart TD
    A[booking/create] --> K{idempotencyKey seen?}
    K -- yes --> R[return earlier booking]
    K -- no --> S{farmer login?}
    S -- yes --> F1[farmer = session.farmerId<br/>must currently hold the parcel]
    S -- no --> H[current holders of the parcel]
    H --> C{farmerId given?}
    C -- yes, a holder --> OK
    C -- yes, not a holder --> E1[422 does not hold the survey number]
    C -- no, 0 holders --> N[booking with no farmer]
    C -- no, 1 holder --> OK[that holder]
    C -- no, several --> E2[422 choose who is reporting]
    F1 --> V
    OK --> V
    N --> V[season active + booking open, crops valid,<br/>total ≤ 110% of mapped area, sowing date window]
    V --> W[insert crop_booking + items<br/>mark previous booking superseded · audit BOOKING_CREATE]
```

Why: the first version credited "the first linked farmer", which is wrong on survey numbers with a tenant and an owner
(R5) or joint owners (R6). The web dialog defaults to the **tenant** — the person actually cultivating.

Not done (future work, not in the challenge brief): a "cultivator rule" so an owner's booking can't replace a tenant's —
today a new booking for the same parcel and season replaces the previous one whoever made it; history keeps both.

## 18. Telugu place names (from the Local Government Directory)

**Why:** in Telugu mode, the app should show village, mandal and district names in Telugu. Our geography came from
Survey of India boundaries, which have English names only.

**Source:** the Local Government Directory (lgdirectory.gov.in, Government of India). Its own CSV download sits behind a
captcha, so we use the daily Parquet mirror at https://ramseraph.github.io/opendata/lgd/. The mirror's
`data/metadata.json` lists every file with its sha256, and we check that checksum after each download.

| Our table | LGD file / column | How it is joined | Result (12 Nov 2026) |
|---|---|---|---|
| village | `villages.parquet` → "Village Name (In Local)" | `village.lgd_code` = LGD village code (exact) | 10,607 of 10,650 (the rest are towns / reserved forest with no LGD village code) |
| mandal | `blocks.parquet` → "Development Block Name (In Local)" | LGD has no local name for sub-districts, so: same district + same English name (exact, or a clear best fuzzy match ≥ 0.8 that beats the next by ≥ 0.1) | 431 of 439; 8 ambiguous ones left empty and listed |
| district | none in LGD | only where a block in the district has exactly the district's name (its headquarters) | 13 of 33 |

**Flow:**
```
LGD Parquet ──(sha256 check)──► scripts/lgd_telugu_names.py ◄── TSV export of our village / mandal / district
                                         │
                                         ▼
                 SQL file:  UPDATE … SET name_te = … WHERE lgd_code = … AND name_te IS NULL
                                         │  (never overwrites a name someone typed in the UI)
                                         ▼
       PostGIS ─► v_land_parcel.village_name_te ─► API villageNameTe (parcels, tasks, stress alerts)
                                                   ├─► web: AppContext.place(villageId, name, nameTe)
                                                   └─► mobile: SessionContext.vname(row)
```
Web tables that only carry a `villageId` get the Telugu name from the village list loaded at start-up (`GeoUnit.nameTe`).

**Re-run** (for example after importing more villages):
```
docker exec cropsakshi-postgis-1 psql -U postgres -d cropsakshi -AtF$'\t' -c "select lgd_code,name,name_te from village" > villages.tsv
docker exec cropsakshi-postgis-1 psql -U postgres -d cropsakshi -AtF$'\t' -c "select m.lgd_code,m.name,d.lgd_code,m.name_te from mandal m join district d on d.id=m.district_id" > mandals.tsv
docker exec cropsakshi-postgis-1 psql -U postgres -d cropsakshi -AtF$'\t' -c "select lgd_code,name from district" > districts.tsv
python scripts/lgd_telugu_names.py <dir with villages.parquet, blocks.parquet> villages.tsv mandals.tsv districts.tsv > names_te.sql
docker exec -i cropsakshi-postgis-1 psql -U postgres -d cropsakshi -v ON_ERROR_STOP=1 < names_te.sql
```
(`pip install pyarrow` in a throw-away venv.) LGD spellings are used as published: e.g. Kokkirala Gouraram is
"కౌక్కిరాయల గౌరారం" in LGD. If the Revenue department prefers another spelling, an admin can edit it in Geography,
and re-running the script will not undo that change.

### 18.1 Server and satellite text in Telugu

The backend and the ML service write English only, so the database, audit log and server logs stay in one language.
The apps translate what they display:

| Text | Where it comes from | Translated by |
|---|---|---|
| Labels, buttons, help text | the app itself | `strings.ts` keys (`t()`), `tr("…")` phrase table, `tx()` / `bi(en, te)` for sentences with numbers |
| Toasts, errors, OTP notice | API `message` | `serverText()` — exact sentences, then patterns with numbers/names |
| Import problems ("Line 7: …") | the browser's file check and the API | same `serverText()` (Problem columns call `srv()`) |
| Prediction reason, stress "why flagged" | ML service (`classify.py`, `stress.py`) | `serverText()` splits on "; " and translates each part |
| Crop, status and other codes | dictionaries | `display_name_te` (`label()`) |
| Place names | LGD (§18) | `name_te` (`place()` / `vname()`) |

`CropSakshiWeb/src/i18n/serverText.ts` is the master copy; `CropSakshiMobile/src/serverText.ts` is an identical copy.
Unknown text falls back to English. **When you add or reword a server message or an ML explanation, add its Telugu
there too** — e.g. a new `stress.py` basis needs a matching pattern, or it will show in English.

## 19. How the backend talks to the database (typed Slick)

Every query is written in Scala against the generated table classes in `api/table/Tables.scala`, never as an SQL
string. The compiler then checks column names and types: rename a column in a migration, regenerate, and every query
that used it fails to compile instead of failing at run time.

```
migration (SQL, Flyway)  →  sbt "CropSakshiGenerators/runMain schema.SchemaGenerator"  →  Tables.scala
                                                                                          ↓
                                            repository code: Tables.CropBooking.filter(_.parcelId === id).result
                                                                                          ↓
                                                     Slick writes the SQL, binds the values, maps rows to case classes
```

Patterns used across the repositories:

| Need | How it is written | Example |
|---|---|---|
| Rows by a condition | `filter`, `map`, `result` | `SeasonRepository.load` |
| Join / outer join | `join … on`, `joinLeft … on` | `TaskRepository.areaStressList` |
| Counts / sums per group | `groupBy(…).map { case (k, g) => (k, g.length, g.map(_.x).sum) }` | `DashboardRepository.summary` |
| Optional filter | `filterOpt(maybeValue)(_.column === _)` | `FarmerRepository.query` |
| "The caller's villages" | `ScopeRepository.villageIdsOf(userRoleId)` as a subquery (`in`) | `InsightRepository.geographyBrowse` |
| Dictionary code → id | `Dict.id(Dict.TaskStatus, "OPEN")` | everywhere |
| Insert or update by a business key | look the key up, then `update` or `+=` in one transaction | `InsuranceUploadRepository`, `CropRecordRepository` |
| PostGIS | slick-pg methods (`geom.pointOnSurface.within(v.geom)`) and `PostGis` (`areaHa`, `polygons`) | `InsightRepository.importParcels` |
| Ranking that SQL did with window functions | fetch the candidate rows, choose in Scala | `MlRepository.labels` |

The one place still on SQL is `InsightRepository.rebuildBoundaries`: it updates mandal/district outlines from a
spatial union (`ST_Union` aggregate inside `UPDATE … FROM`) with a per-transaction planner setting — neither can be
expressed in Slick's typed API.

## 20. End-to-end demo from a clean database (run 17–18 Nov 2026)

Everything below was done from the web and mobile apps, except the reset itself. Files: `data/demo_upload/` (its
README lists them, 01–11). Farmers and insurance rows are SYNTHETIC / SIMULATED and labelled so.

| # | Step (where) | Result | Time |
|---|---|---|---|
| 0 | Reset (`scripts/reset_to_clean.sql`, `-v keep_geography=1`; trained model files moved aside) | Only admin, state.admin, ml.operator; villages kept | 1 min |
| 1 | Seasons: Kharif 2026-27 (booking open), Rabi 2026-27, Kharif 2023-24, Rabi 2023-24 (training, active) | 4 seasons | 5 min |
| 2 | Geography → Land parcels: 07 Shapur (Research field), 03 Zindi Kharif, 10 Zindi Rabi | 173 + 1,074 + 1,506 fields | 10 min |
| 3 | Users: dao.sangareddy, mao.raikode, aeo.shapur (scoped) | 3 officers | 5 min |
| 4 | Farmers → Import 08 | 118 SYNTHETIC farmers, 170 holdings, 5 joint-holding area warnings | 1 min |
| 5 | Past crop records: 04 (Kharif 2023), 11 (Rabi 2023) | 1,074 + 1,506 records | 2 min |
| 6 | Processing jobs → Shapur, Kharif 2026-27 (rules model before training) | 173 estimates: 148 provisional, 25 review | 7 min |
| 7 | Processing jobs → Kharif 2023-24, "Every village with crop records" (imagery from 6 months before the season) | 178 sites, 1,218 fields, 163,195 optical + 35,823 radar readings; 1 of 19,535 images failed | 13 h |
| 8 | Processing jobs → Rabi 2023-24, same | 159 sites, 1,659 fields, 222,958 + 38,498 readings; 6 of 18,439 images failed | 10 h |
| 9 | Training readiness → Train with "Past crop records" | 4 experimental models (early + full season, Kharif and Rabi) | 2 min |
| 10 | Processing jobs → Shapur, Kharif then Rabi 2026-27, "Re-read" off | Kharif: 8 provisional, 165 review, 146 tasks; Rabi: 170 too early, 3 early estimates | 20 s each |
| 11 | Insurance integrity → upload 09 for Kharif 2026-27, Simulated | 63 declarations: 3 satellite flags, 6 area flags, 60 not checked | 1 min |
| 12 | Mobile, farmer +91 90000 02021 (OTP in the backend log as `[DEV OTP]`): S127 "Is this right?" → No → maize | DISPUTE task, priority 1 | 1 min |
| 13 | Web, Verification queue (MAO): Assign S127 to aeo.shapur | Task ASSIGNED | 30 s |
| 14 | Mobile, aeo.shapur (emulator GPS set to the field): Inspect → maize | Register OFFICER_VERIFIED; GPS inside the field | 2 min |
| 15 | Web, MAO: Resolve S127 as maize (and its low-confidence task) | Register RESOLVED; readiness: 1 officer-verified field | 1 min |

**Demo recording on the same database (18 Nov, 11:20–12:40), all on camera except setup:**

| # | Step | Result |
|---|---|---|
| 16 | Users: aeo.raikode (EN take), ao.raikode (TE take) | 2 officers for the Raikode cluster |
| 17 | Seasons: Kharif 2026-27 booking closed off camera, opened on camera | booking open |
| 18 | Farmer app, +91 90000 02001 (EN): S54 booked soybean; S91 "No, it is different" → cotton | 1 booking, DISPUTE task |
| 19 | Farmer app, +91 90000 02004 (TE): S66 booked cotton; S89 → soybean | 1 booking (opens BOOKING_MISMATCH: red gram 74%), DISPUTE task |
| 20 | Web, ao.raikode assigns S91 and S89 to aeo.raikode; AEO inspects both with GPS; ao.raikode resolves | S91 verified cotton, S89 verified soybean |
| 21 | Insurance: re-upload of file 09 (63 updated) | 2 differ from register (S89, S91), 3 from satellite, 6 area, 58 not checked |
| 22 | Off camera: Kharif 2018-19 season, official areas `peddapalli_kharif_2018-19.csv` (238 rows, 10 mandals matched), estimates for Sulthanabad (11 min) and Manthani | Area vs official has data again |

Database backup before the recording: `data/backups/before_rerecord_20261118.dump`.

Things learnt on the way, each now handled or documented:
* An empty page usually means the wrong season (Kharif and Rabi overlap in Oct–Nov): see 17.3.
* The AEO's app is empty until the MAO assigns tasks: see 7.
* In a soybean village the model is unsure on most fields; the insurance check no longer flags against those guesses:
  see 13. Soybean joins the model only through real labels: see 12.5.
* Training from records gives experimental models; only officer-verified fields can release one: see 12.6.
* At 1,600 px wide the training controls overflowed into the model panel: the control rows now wrap.
* After a successful insurance import the Upload button stayed active; it is now disabled until another file is chosen.
* Steps 7–8 are the slow part (about a day for both training seasons on one Mac with 8 workers); keep the machine awake.
  An already-read scene and field pair is never read again unless "Re-read images already done" is ticked.
