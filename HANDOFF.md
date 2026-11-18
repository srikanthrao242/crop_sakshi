# CropSakshi — session handoff

Read this first when resuming work (with `README.md` for run instructions and design rules, `docs/FLOWS.md` for the
learning guide). Last updated: 2026-11-18.

## Resume here (TL;DR)

**18 Nov 2026, evening — TISC submission material final; application form filled, not yet submitted by Claude:**
- Final files (gitignored `data/`): `submission/CropSakshi_TISC2026_Challenge07.pdf` (2.7 MB, 29 slides; this is
  the one uploaded to the form's "Upload Pitch Deck", PDF/PPT max 10 MB) and `.pptx`; `submission_video/*_10MB.mp4`
  (9.6 MB each, en 7.8 min / te 7.4 min); full quality + `.srt` in `demo_video/`. Previous versions:
  `<scratchpad>/old_deliverables/`.
- Videos are shared through the user's Google Drive folder (public, view only; checked without sign-in):
  https://drive.google.com/drive/folders/17KTR-ZSlgxNwbv3Sy55OxwN0CqiQxRWd (subfolders "videos", "ppt&pdf"; the user
  uploaded the `submission_video` copies). The link is on deck slides 1 and 29 and at the end of the form text. Keep
  the folder unchanged until judging ends (Demo Day 1 Dec, T-Hub).
- Form (forms.zohopublic.com THub TISC2026ApplicationForm): Researcher; problem 07; description = 1,474-char text
  (max 1,500; saved at `<scratchpad>/form_desc.txt`); PDF attached (2.57 MB); confirmation ticked. Checked read-only;
  suggested capitalising the name and dropping `?usp=sharing` from the link. The user submits; never submit for them.
- Deck changes today: new slide 14 "How sure is an early estimate?" (accuracy dialog); slide 24 says area estimates
  are far off official figures today (Manthani paddy +143%), a reason to verify, not a planning figure; slide 28 adds
  "Why it stays affordable" (no cost figures; costs stay in `docs/RUNNING_COST.md`); theme link colour is light green
  (`hlink BFE3C8`) so links read on dark slides. Video opens with a 9 s "Recorded from the running system" card.
- Challenge fit (official page): all three asks met (satellite crop per parcel, farmer mobile verification, early
  stress). Weak points a judge may raise: stand-in survey numbers (no cadastral data yet), Kharif macro-F1 0.77 below
  the 0.80 release gate, area-vs-official gaps, synthetic farmers / SIMULATED insurance, single-person team.
- Build tools (all in the session scratchpad, which macOS may clean): deck `deck/build_deck.js`
  (`NODE_PATH=$PWD/node_modules node build_deck.js`, PDF via Keynote osascript — start Keynote first; pages via
  `swift render.swift <pdf> pages`); videos `video/v2/build2.py en|te`, then `video/enc10.sh <in> <out>` (two-pass
  x264, about 9.5 MB); frame grabs `video/grab.py`; clips `video/web_scenes.py`, `video/mobile_scenes.py`.
- Repo: commits ec4912a (web fixes) and a839847 (docs) pushed to `model-panel-insurance-seasons`, PR #6 open, not
  merged (the user merges). Background services from the recording (backend, ML, Metro, emulator) may still run.

**18 Nov 2026 — clean-database demo run end to end (branch `model-panel-insurance-seasons`, PR after #5):**
- DB reset with `scripts/reset_to_clean.sql -v keep_geography=1`, then everything loaded from the web (FLOWS §20 has
  the 16 steps with results and times). Training imagery: Kharif 2023-24 13 h, Rabi 2023-24 10 h (8 workers).
  Retrained 18 Nov: `cropsakshi-early-kharif 20261118.041447`, `-early-rabi 20261118.041531`, `-rf-kharif
  20261118.041534` (F1 0.77), `-rf-rabi 20261118.041535` (F1 0.84), all experimental; figures within 1–2 points of
  16 Nov (FLOWS §12.4 updated).
- Processing jobs right panel rewritten (`Tiles/ModelPanel.tsx`): one card per season type, three accuracy figures,
  "How accurate, week by week" dialog (chart, new village / new mandal, worked "100 fields" example), readiness with
  counters, model history folded. FLOWS §12.6.
- Insurance check: satellite counts only when the model is sure and knows the declared crop (migration
  `V202611180001`, new code `SATELLITE_UNSURE`, "Not checked" tile). Shapur: 45 satellite flags → 3; 6 area flags; 60
  not checked. FLOWS §13.
- Seasons overlap in Oct–Nov: web keeps the chosen season across reloads; mobile defaults to the season with booking
  open and has a season picker. FLOWS §17.3.
- Workflow facts confirmed: automatic tasks open unassigned; AEO sees only assigned tasks; MAO assigns (FLOWS §7).
  Live loop on S127: farmer maize vs satellite cotton → dispute → assigned → AEO GPS inspection → MAO resolved.
- Soybean: no usable public labels (Zindi only has it in generated-looking last/next-crop columns); FLOWS §12.5.
- Demo re-recorded on this database (FLOWS §20 steps 16–22): S91 verified cotton, S89 verified soybean, S54/S66 booked;
  insurance 2 / 3 / 6 / 58; Kharif 2018-19 official areas + Sulthanabad/Manthani estimates. Backup before it:
  `data/backups/before_rerecord_20261118.dump`. Recorder notes: the scratchpad venv lost its sources to macOS temp
  cleanup, so `video/cdp.py` now uses a stdlib websocket (`video/miniws.py`); `mobile_scenes.hide_keyboard` matches
  `mIsInputViewShown`. Fixes found while recording: web default season prefers booking open; training controls wrap;
  insurance Upload disabled after success.
- Deck gains slide "How sure is an early estimate?" (accuracy dialog); deck, PDF, videos and the project document are
  rebuilt from this database.

**16 Nov 2026 — early-season work finished (draft PR #5, branch `early-season-models`):**
- Downloads done; backend compiled and restarted (migrations V202611150001/2 applied); `WeeklyRunnerSpec` (4 tests).
- Trained: early sets Kharif + Rabi, full-season `cropsakshi-rf-kharif` (F1 0.76) and `cropsakshi-rf-rabi` (F1 0.84),
  all experimental. Numbers: FLOWS §12.4.
- **Key finding:** labelled fields cluster by place (89% of a village's fields share a crop); location alone scores
  70% (Kharif) / 77% (Rabi) on new mandals. New measure "odd one out" (fields unlike their village) is stored with
  every early model, quoted in the field reason and shown in the Models table. Kharif early 55–60% there (real
  signal); Rabi early ~40% (mostly place) until ~day 84. **Do not quote Rabi 77–88% early figures as satellite skill**
  in the deck/video.
- Fixes: no stress alert from early estimates; "Experimental model" note (was "rules model"); Telugu for early reasons.
- Live: Shapur Rabi 2026-27 day 46 → 3 early estimates, 170 too early; Kharif 2026 replayed 15 Jun–10 Aug (history).
- Submission material updated 16 Nov evening: deck (28 slides; new "A crop estimate from the first weeks" and "Every
  season, updated every week"; Rabi data, yields, statuses, current model numbers) → `data/submission/*.pptx|pdf`;
  videos with a new section "3 · Early-season estimates" (slides s10/s11, clips `page_early_field`, `page_early_models`,
  recorder scene `early`) → `data/demo_video/` (en 6.9 min, te 6.7 min, + .srt); project document
  `docs/submission/CropSakshi_Project_Documentation.docx` gains "Status at 16 November 2026". Build scripts live in the
  session scratchpad (`deck/build_deck.js`, `video/v2/build2.py`, `video/web_scenes.py`, `specwork/edit_spec16.py`).
- UI fixes found while recording: stale "No model yet for RABI" placeholder hidden once a Rabi model exists; accuracy
  table headers wrap (Telugu column was cut off); early model versions now UTC like full-season ones.
- 17 Nov plan item done early (16 Nov evening): "crop list grows with verified labels". Processing jobs → "Crops the
  model knows" (per season type: known crops, crops learned next with progress to 15 fields / 3 villages, Summer "no
  model yet"); field page note "<crop> is not in this model yet" (Shapur S89, Kharif 2026, verified soybean). Backend:
  `SeasonTypeReadiness.crops`. FLOWS 12.5. Deck slide 16 (29 slides), video slide s12 + clips `page_croplist_field`,
  `page_croplist_models` (recorder scene `croplist`; en 7.4 min, te 7.1 min), project document subsection.
  Note: after changing a case class used by a derived circe encoder, sbt's incremental compile kept the old encoder
  (IndexOutOfBoundsException at runtime); `CropSakshiService/clean` fixed it.
- Running-cost estimate kept OUT of the submission material (user's choice): separate document
  `data/cost_estimate/CropSakshi_Running_Cost_Estimate.docx|pdf` (from cost.html) and docs/RUNNING_COST.md. Pilot
  mandal ≈ ₹30,000/month, all Telangana ≈ ₹6.2 lakh/month. Deck (29 slides), PDF, project document and video say
  "ready for a one-mandal pilot" with no cost figures.
- Upload limit 10 MB per file: `data/submission_video/CropSakshi_demo_{en,te}UI_10MB.mp4` (two-pass x264, ~9.7 MB,
  1080p, text checked readable); deck 2.3 MB, PDF 2.9 MB, project document 1.0 MB.
- Field page now orders predictions by evidence date (matches the parcel list).
- Next: user reviews deck/video/doc, merges PR #5, submits by 19 Nov.

**15 Nov 2026 — early-season models, Rabi, previous-season history (branch `early-season-models`):**
- Why: the challenge wants the satellite to propose the crop "within weeks of sowing"; the full-season model waits 75
  days. Design and measured results: FLOWS §12.3.
- ML: `early.py` (one model per 2 weeks of the season, per season type; GroupKFold by village AND by mandal, both
  stored), `classify.decide_early` (EARLY_ESTIMATE if top ≥ 0.60 else TOO_EARLY), `pipeline.predict` uses the early set
  before day 75, `pipeline.train_early` (also run by `train`), CLI `train-early`. History: `phenology.HISTORY_DAYS`=180,
  ingest fetches from start−180 (`PRE_SEASON_DAYS`), `client.series(historyDays=180)`. Tests: `tests/test_early.py`.
- Backend: migration `V202611150001__early_season_estimates.sql` (statuses EARLY_ESTIMATE, TOO_EARLY; register view
  treats TOO_EARLY like INSUFFICIENT_DATA); `writePredictions` opens no task for either; `FeatureSeriesReq.historyDays`
  (default 30, max 180); `TrainingLabel.mandalId`; procurement basis `EARLY_MODEL`. **Not compiled yet** (backend was
  left running for the downloads) → `sbt CropSakshiService/compile`, then restart the backend.
- Web: Models panel week-by-week table (new village / new mandal); procurement basis label. Mobile: TOO_EARLY text,
  "early estimate" note.
- Data: crop BENGALGRAM (dictionary), season Rabi 2023-24 (2023-10-01..2024-03-31, id 6be749c0-…), 1,506 Rabi Zindi
  fields + records loaded (files 10/11). Downloads started 15 Nov ~18:40: Kharif 2023 history (Dec 2022–May 2023, 283
  villages) and Rabi 2023-24 (Apr 2023–Mar 2024, 138 villages); logs in the session scratchpad `early/`.
- Every season type (later the same day): full-season models per season type (`cropsakshi-rf-<type>`, bundle
  `seasonType`, old bundles = Kharif), rules model Kharif-only, `classify.NoModel` for a season type without a model
  (INSUFFICIENT_DATA → officers), readiness per season type, Rabi yields `V202611150002`, model registry accepts a
  0-crop experimental placeholder. FLOWS §12.3 table.
- Weekly scheduler: backend `WeeklyRunner` (FLOWS §10.2), config `ml.weekly` (off unless `CS_ML_WEEKLY_RUN=true`),
  `ml/service/weekly`, line in the web run panel. Season **Rabi 2026-27** (2026-10-01..2027-03-31, id c9313c37-…)
  created for the live early-season demo; its Shapur imagery is fetched after the backend restart.
- Next: compile + restart backend → `python -m cropsakshi_ml train-early` → fill FLOWS §12.4 with the numbers → run
  Shapur Kharif 2026 at an early cutoff (`run --cutoff 2026-07-27`) for screenshots → deck + video.
- Honest finding: holding out whole mandals lowers early accuracy (day 56: 72% → 59% overall, 83% → 77% when sure).
  The field reason quotes the new-mandal figure.


**12 Nov 2026 later — early-season backtest, rules 0.3.0, HLS Landsat, days after sowing (uncommitted):**
- `python -m cropsakshi_ml backtest` (new `backtest.py`, read-only) replays a season week by week (FLOWS §12.2).
- Rules 0.3.0: a still-green field (or one that lost greenness before day 85 = not a maize harvest) with no image after
  day 120 → cotton = maize score, reason "top two classes too close". Close calls (within 0.15) don't open
  BOOKING_MISMATCH (`CropRepository.plausibleCrops`) or SATELLITE_MISMATCH (`cs_prediction_close_call`, V202611120003).
- Optical gap fill: `CS_MAX_SCENE_CLOUD` default 70 → 98 (per-field mask decides); HLS Landsat 8/9 (`hls.py`, source
  `HLS_L30`, migration V202611120004, `CS_ML_HLS=0` to disable); same-day S2 wins (`phenology.clear_optical`).
  Kokkirala longest gap 43 → 11 days; ingested (39 new scenes).
- Days after sowing: backend `ml/sowing` (booking, else record); 5 new FEATURE_NAMES (das_*) for the trained model
  only (old .joblib models are skipped automatically).
- Kokkirala result: every field answered from 17 Aug (was 7 Sep), 9/10 fit the final answer, 2/3 verified right; one
  firm cotton/maize answer still only in Oct → needs labels + trained model. Predictions re-run; R10 mismatch OPEN.
- 41 ML tests pass; backend compiles; backend + ML service restarted on this code.
- Known: with more images some cotton fields show "harvest observed" in Oct (dips) — procurement dates for cotton may be
  early; not changed.

**12 Nov 2026 (committed on `stress-procurement-telugu-polish`, pushed to PR #3):**
- Booking vs satellite: a booking that names no crop the latest PREDICTED/PROVISIONAL result shows opens a
  `BOOKING_MISMATCH` inspection task (priority 1), checked on booking and on every prediction write; it is cancelled
  automatically when they agree again, skipped once an officer/supervisor verified the field
  (`CropRepository.bookingMismatchTask`, migration `V202611120001`). Demo: R10 (Sample Farmer 09, PADDY) has one open.
- All database access is now typed Slick on the generated `Tables.scala` (regenerated today; covers crop_record,
  crop_area_alert, tenure). `PlainSql.scala` is gone. The one exception is `InsightRepository.rebuildBoundaries`
  (UPDATE … FROM an ST_Union aggregate + `SET LOCAL`), which Slick cannot express. Verified by running the old and new
  code side by side on two copies of the DB: 32 read endpoints and a ~60-step write sequence gave the same results
  (only generated ids/timestamps and unordered ties differ).

We are doing a **"real deployment from the web UI" walkthrough**: the dev DB was wiped of all cooked/demo data and
the user fills it step by step through the UI, as each real role would.

| Step | Who | Status |
|---|---|---|
| 1. Geography (districts → mandals → villages) | State Admin | ✅ done — 33 districts, 439 mandals, 10,650 villages |
| 2. Land parcels (survey numbers + boundaries) | State Admin | ✅ done — 430 research parcels (RESEARCH_FIELD / UNVERIFIED) |
| 3. Officer accounts + jurisdictions | State Admin | ✅ done — verified by the user 2026-11-11 (views + transfer) |
| 4. Farmers linked to survey numbers | State Admin / Revenue | ✅ done — verified by the user 2026-11-11: import 9 farmers / 12 holdings (error file 6 skipped), add + end holding in the dialog, officer views |
| 5. Season create + open crop booking | State Admin | ✅ done — user created Kharif, Rabi, Summer 2026-27 and opened Kharif booking (2026-11-11) |
| 6. Farmer booking → satellite run → verification → reports | all | ✅ done 2026-11-11 (see "Step 6 result") |

Step 3 verification (2026-11-11): DAO sees only Nalgonda; MAO and AEO open at Chinthapally (22 / 4 villages).
Transfer test: state.admin removed Kurmedu from `aeo.kokkirala` → 3 villages, audit `USER_SCOPE_SET` written.
Bug fixed during it: `UserRepository.scopesOf` returned village scopes without district/mandal ids, so the edit dialog
showed an empty area — it now derives parents (village → mandal → district).

Step 6 started (2026-11-11): officer-assisted booking. `CreateBookingReq.farmerId` (optional) — officers must name a
current holder when the parcel has several (422 otherwise); farmers always book for themselves. `ParcelFarmer.tenureCode`,
`BookingDto.farmerId/farmerName` added. Web: `Tiles/BookingDialog.tsx`, "Book crop"
button in parcel detail when the season's booking is open (defaults to the tenant). API-tested (4 cases) and test bookings
deleted; 0 bookings in DB. Uncommitted. Deferred: cultivator rule (owner can't supersede tenant) — not in the brief.

Step 6b satellite run (2026-11-11): first run on Kokkirala Gouraram (S2 only): 26 scenes, 6 PROVISIONAL (5 cotton,
1 fallow), 4 INSUFFICIENT_DATA. Fixed: small-field sliver bug (`extract.parcel_masks` falls back to full outline when
< MIN_VALID_PIXELS), radar added to field ingest (`pipeline._radar_site`, `s1.site_grid/parcel_backscatter/extract_scene`,
migration `V202611110003__sentinel1_rtc.sql`, `FeatureWrite/FeaturePoint.vvMeanDb/vhMeanDb`), auto-cancel of stale
INSUFFICIENT_DATA tasks in `writePredictions`. 26 ML tests pass. User to re-run with `--reprocess`.

Training readiness (2026-11-11): `ml/training/readiness` (MlRepository.readiness, thresholds mirrored from train.py)
+ card on Processing jobs. 0 verified fields today. Crops are a dictionary: user adds BANANA, SWEET_ORANGE, MANGO,
SUGARCANE, VEGETABLES from Administration → Dictionaries (no code change). Rules model unchanged by decision.
Later: `DAYS_PEAK_TO_HARVEST` for new crops; plantation grouping in train.py.

Challenge outcomes (2026-11-11, uncommitted): procurement tonnes < 10 shown with one decimal; insurance upload
(`InsuranceUploadRepository`, `insurance/upload`, web `Tiles/InsuranceUpload.tsx` with SIMULATED Kokkirala sample;
State Admin gets CS_IMPORT_DATA in `V202611110007__stress_and_insurance_upload.sql`); stress alerts from every
prediction run (`stress.py`, `ml/stress/write`, unique field+image+metric). API-tested: upload 4 added / 3 skipped /
2 warnings; check flags R2 VERIFIED_MISMATCH, R4 SATELLITE_MISMATCH, R6+R4 EXCEEDS_PARCEL (test rows deleted). Stress:
0 alerts on Kokkirala all season (village-wide dip ~4 Sep held back by peer rule); 30 ML tests pass. FLOWS §13.1, §14.1.

Step 6 result (2026-11-11, Kokkirala Gouraram, Kharif 2026-27): farmers answered on the phone (R1 cotton confirmed,
R2 corrected to paddy, R5 cotton confirmed by tenant, R6 corrected to maize; satellite said fallow) → DISPUTE tasks R2, R6
+ RANDOM_AUDIT R9 → AEO inspected on the emulator (GPS set with `adb emu geo fix <lon> <lat>`): R6 maize, R2 cotton,
R9 cotton → MAO resolved all three. Register: 3 RESOLVED, 2 FARMER_CONFIRMED, 5 AWAITING_FARMER. 0 bookings (the
area/insurance/procurement reports use bookings, so they are nearly empty). 3 officer-verified labels (cotton 2, maize 1).
Fixes found: mobile card showed farmer's answer over the officer decision (now "Final crop (after field check)");
dashboard "Farmer reported" counted bookings only (now booking OR phone answer, also in crop area by source).
Mobile dev: emulator `Medium_Phone_API_36.1`, Metro :8088, `adb reverse tcp:8081 tcp:8088`, `./gradlew installDebug`.

Runs from the web (2026-11-11): Processing jobs has "Run satellite update" (CS_RUN_SATELLITE: SYS/State
Admin/DAO) and "Train model" (CS_TRAIN_MODEL: SYS/State Admin) — migration `V202611110006__ml_runs_from_ui.sql`.
Backend `MlServiceRepository.scala` + `MlServiceRoutes` (`ml/service/status|run-season|train|run`) forwards to the ML
service (`AppConfig.ml`: `CS_ML_SERVICE_URL` default :9200, `CS_ML_SERVICE_TOKEN`); audit `ML_RUN_STARTED`. Web
`Tiles/MlRunPanel.tsx` (polls every 5 s). Dev: `.env` (gitignored, token + ml.operator password), backend started with
`set -a; . ./.env`, ML service via `scripts/dev-ml-service.sh` (both currently running in this session). Tested: busy
409, train → NotEnoughLabels, season run on Kokkirala (10 PROVISIONAL: 9 cotton, 1 fallow). Guide FLOWS §10.1.

Past crop records import (2026-11-11): migration `V202611110005__crop_record_import.sql` (table
`crop_record`, unique parcel+season+crop, batch_id; permission CS_IMPORT_CROP_RECORD → SYS/State Admin). Backend
`CropRecordRepository.scala` + `CropRecordRoutes` (`ml/records/import|batches|withdraw`), entity `CropRecord.scala`.
`ml/labels` gains `includeRecords` (priority supervisor > AEO > RECORD > farmer; mixed fields < 75% main crop excluded);
readiness has three tiers (fields `fromRecords`, `*WithRecords`). ML: `train --include-records`, `TrainRequest.includeRecords`,
release graded on officer-verified CV rows only (`MIN_RELEASE_SUPPORT`=5, `metrics.release`, `metrics.bySource`);
28 ML tests pass. Web `Tiles/CropRecordTiles.tsx` (Administration → Past crop records). API-tested (season-not-ended,
unmapped Sy., unknown crop, sowing outside season, duplicate row, over-area + mixed warnings, Telugu crop name, re-import
updates, withdraw); test rows withdrawn. **Kharif 2025-26 season created** (1 Jun – 30 Nov 2025) for past records.
Guide: FLOWS §9.1.

Evidence panel for the demo (2026-11-11): parcel panel now shows NDVI chart + **radar VV chart** (same date axis,
grey "standing water < -18 dB" band; `Common/RadarChart.tsx`) + **"Why the model chose this crop"** (probability bars,
reason, provisional note), with plain-language hints (en/te). Migration `V202611110004__field_officer_satellite.sql`
grants CS_VIEW_SATELLITE to field officers (AEO). Cancelled tasks hidden in parcel panel and queue actions.
Re-run with radar + small-field fix: all 10 parcels PROVISIONAL (9 cotton, R6 fallow), radar min VV -10..-14 dB (no
flooding), 4 INSUFFICIENT_DATA tasks auto-cancelled.

ML model selection (2026-11-11): `classify.load_model` now picks the newest **released** (non-experimental) trained
model, else the newest trained, else the rules model; skips unreadable/outdated files; `name` filter fixed to match
`<name>-<version>.joblib`. Test `test_load_model_prefers_newest_released_over_newer_experimental`; 22 ML tests pass.
Training is manual (CLI `train` / `POST /runs/train`); no scheduler yet.

Village picker fixes (2026-11-11): app bar opened on the alphabetically-first village (no parcels) → `GeoUnit.parcels`
(villages endpoint) and default = first village with parcels; stale season/village dropped on user switch; picker is now a
searchable Autocomplete (`CSAppBar.tsx` `VillagePicker`, parcels-first, ≤100 matches) — admin has 10,650 villages.

Step 4 follow-ups found during the user's check (2026-11-11):
- Holding with no "area held" counted as 0 ha in the totals, which looked like an unsaved row → web now estimates it as
  mapped area × share, shown with "≈" (`FarmerTiles.tsx` `heldHa`/`sumHa`; uncommitted).
- Ending a holding linked today sets `valid_to = current_date - 1`, i.e. before `valid_from` (no CHECK stops it).
  Harmless (never current) but untidy; consider deleting a same-day link instead, or CHECK valid_to >= valid_from - 1.

Step 4 (built 2026-11-11, Administration → Farmers, `admin/farmers`):
- User's next action: sign out/in (new permissions), Farmers → Import → `data/import-samples/farmers_sample_kokkirala.csv`
  (expect 9 new farmers, 12 holdings), then `farmers_sample_with_errors.csv` (expect 6 skipped, each with a reason), then
  open a farmer, add/end a holding, and check officer views (MAO/AEO see them with phones partly hidden).
- API test done and cleaned up: import 9/12, re-import → 9 updated / 12 updated, 6 error rows skipped with reasons,
  over-area warning, farmer OTP login works (`farmer.9000000101`).
- Phones `+9190000001xx` are made up; India has no reserved fictional range, so they must not be used once a real SMS
  gateway replaces the dev OTP sender (OTP is only printed in the backend log today).

Step 5 (built 2026-11-11, Administration → Seasons, `admin/seasons`): migration `V202611110002__season_admin.sql`
(booking_open default false, booking_opened_at/closed_at, updated_at, CHECK end > start, CHECK agri_year `YYYY-YY`);
backend `SeasonRepository.scala` + `SeasonRoutes` (`season/admin/list|create|update|booking`); web `Tiles/SeasonTiles.tsx`;
`AppContext.reloadSeasons()` refreshes the app-bar season picker. Rules: start inside the agri year (1 Apr – 31 Mar),
≤ 300 days, no duplicate type+year, dates can't exclude existing sowing dates, close booking before retiring, can't open an
ended/retired season. Recommended for the walkthrough: **Kharif 2026-27 (1 Jun – 30 Nov 2026)** — the whole season's
imagery exists, so step 6 (satellite run) gives real results. Then step 6: farmer booking (mobile/web) on this data.

## Goal

TISC Telangana Challenge 07 (https://tisc.telangana.gov.in/#challenge-07) — "Satellite- and app-based crop mapping at
survey-number level, ready within weeks of sowing"; Agriculture + Revenue departments. Original spec:
`/Users/srikanth/Downloads/CropSakshi_Complete_Project_Documentation.docx` (its stack is outdated — code is the truth).

Reference project whose patterns we follow: `/Users/srikanth/IdeaProjects/water_measure` (dictionaries, permission
groups, route-registered permissions, Slick codegen, TileLayout web UI, React Native app).

## Decisions made with the user

- New repo `cropsakshi`, cloned from the water_measure skeleton (first commit `9f74304` is the raw import).
- **Scala 3** (3.3.6). ZIO 2 · Tapir · http4s blaze · Slick 3.6 + slick-pg (`jts_lt`) · Flyway · PostGIS 16.
- Web: CRA + React 18 + TypeScript + MUI + react-grid-layout tiles; **MapLibre** (not Leaflet).
- Mobile: React Native 0.74 CLI (no Expo); Telugu-first; offline queue in AsyncStorage.
- ML: separate **Python** service `CropSakshiML/` that calls the backend's `ml/*` / `prediction/write`.
- Auth: farmers = phone + OTP (mock SMS); officers = username/password.
- **Single database**, access scoped by geography (`user_geo_scope` → `cs_user_village_ids(user_role_id)`).
- Everything configurable lives in **dictionaries** (labels EN/TE), not hard-coded enums — user prefers this.
- Never fabricate "real" data: sample/insurance data is labelled SIMULATED / RESEARCH; parcels from the Zenodo
  research dataset use stand-in survey numbers `R1, R2…`. For a TISC demo, get one real village cadastral map.
- User wants flows **documented so they can learn** (`docs/FLOWS.md`) and explanations in plain terms.

## Code state

Remote: `origin` = https://github.com/srikanthrao242/crop_sakshi (default branch `main`).
- PR #1 `python-ml` (ML service + real-data pilot, commit ad263da) — merged into `main`.
- Branch `ui-walkthrough-setup` — steps 1–5 of the UI walkthrough (2026-11-10/11), PR into `main`.
Sample files under `data/` are gitignored (not in the repo); regenerate or copy them locally.

### 2026-11-09 — ML + real-data pilot (PR #1, merged)
- `CropSakshiML/` (STAC scene search, COG extraction, phenology, rules classifier, RF trainer, FastAPI, CLI, 21 pytest
  tests) + backend `ml/*` (`MlRoutes` in DomainRoutes.scala, `MlRepository.scala`, `entity/Ml.scala`); web NDVI chart
  (`Common/NdviChart.tsx`) and Processing jobs page (`JobsTile`, `admin/jobs`).
- Real-data pilot: `CropSakshiML/cropsakshi_ml/realdata/` (geography/fields/stats/pilot/insurance steps) + `s1.py`
  (Sentinel-1 RTC). Backend `InsightRoutes`, `InsightRepository.scala`, `entity/Insight.scala`, migration
  `V202611090001__pilot_insurance_procurement.sql`. Web `Tiles/InsightTiles.tsx` (area-stats, insurance, procurement).
- Findings: Earth Search already applies the L2A BOA offset (don't subtract 0.1 again). Rules can't separate paddy
  from cotton even with radar → needs a trained model on verified labels (FLOWS §12.1).
- **Those pilot results were deleted by the reset** (still in the backup dump, see below).

### 2026-11-10/11 — "real data from the UI" walkthrough (branch `ui-walkthrough-setup`)
- **Reset:** `CropSakshiService/scripts/reset_to_clean.sql` deletes geography, parcels, farmers, seasons, satellite,
  predictions, tasks, stats, insurance, audit, sessions; keeps dictionaries, permissions, crop_yield_norm, Flyway
  history and `admin`, `state.admin`, `ml.operator`. Handles circular FKs (inspection_task ↔ crop_verification,
  crop_booking.superseded_by). Backup of the pre-reset DB:
  `/private/tmp/claude-501/-Users-srikanth-IdeaProjects/6c153c52-f5cd-4c5c-9cd9-0c38af8ebf4f/scratchpad/cropsakshi_before_reset.dump`
  (scratchpad — copy it somewhere permanent if it matters; restore command is in the script header).
- **Migrations:** `V202611100001__state_admin_imports.sql` (State Admin: CS_EDIT_GEOGRAPHY, CS_IMPORT_PARCEL,
  CS_IMPORT_DATA), `V202611100002__geography_boundary_source.sql` (district/mandal `boundary_source`
  UPLOADED/DERIVED as a CHECK column, `updated_at`, lower(name) indexes), `V202611100003__state_admin_parcels.sql`
  (State Admin: CS_EDIT_PARCEL).
- **Step 1 Geography:** web `Tiles/GeographyTiles.tsx` (Administration → Geography, `admin/geography`):
  - Browse: breadcrumb Telangana → district → mandal → village, search, summary, tables with parcel counts, `GeoMap`
    (click to drill), "Build N missing outlines from villages", village level lists parcels (Sy.No, map vs record area,
    diff %, source, geometry status, "In village?").
  - Import (CS_EDIT_GEOGRAPHY): levels district/mandal/village/parcel, CSV or GeoJSON, templates, per-level validation,
    preview map + table, batches (villages 300, parcels 200), outlines rebuilt per district, parcel source chosen
    explicitly (OFFICIAL / FIELD_SURVEY / RESEARCH_FIELD), each file logged.
  - Import history: audit_log action `GEOGRAPHY_FILE_IMPORTED`.
  - APIs (InsightRoutes): `geography/browse|map|search|boundaries/rebuild|import/log|import/history`.
    Officers without CS_EDIT_GEOGRAPHY only see districts/mandals containing an in-scope village.
  - `boundaries/rebuild` runs **one district per statement** with `SET LOCAL enable_hashagg = off` (one statement over
    all districts ran for minutes → 503 timeout). Only fills NULL outlines unless `replaceExisting`.
- **Step 2 Parcels:** `parcel/import` skips unknown/out-of-scope village rows with a reason
  (`ParcelImportResult.skipped`), accepts rows without geometry (status MISSING, counted in `withoutBoundary`), keeps
  existing geometry/area on re-import; only OFFICIAL source → VALID, others → UNVERIFIED. Match key:
  (village_id, survey_number, subdivision, source_version).
- **Step 4 Farmers:** migration `V202611110001__farmer_registry.sql` (dictionary CS_TENURE OWNER/JOINT_OWNER/TENANT;
  farmer.passbook_number (unique, case-insensitive), aadhaar_last4, source_reference; farmer_land_link.dict_tenure_id,
  area_held_ha, source_reference, unique current link per (farmer, parcel); permissions CS_VIEW_FARMER, CS_EDIT_FARMER).
  Backend `FarmerRepository.scala` + `FarmerRoutes` (`farmer/list|get|import|save|land/save|land/end|import/log|import/history`),
  typed Slick (Tables.scala regenerated 12 Nov). Web `Tiles/FarmerTiles.tsx` (list with place filter, farmer dialog with holdings, CSV import, history);
  shared CSV helpers are exported from `GeographyTiles.tsx`. Guide: `docs/FLOWS.md` §17.
- **Step 3 Officers:** web `Tiles/UserTiles.tsx` (moved out of AdminTiles): users table with area + last sign-in,
  `AreaPicker` (role-guided level, multi-select villages with parcel counts), CreateUserDialog, EditUserDialog
  (details / "Save area (transfer)" / reset password). Backend `UserRepository`: `RoleLevels`
  (DISTRICT_OFFICER→DISTRICT, MANDAL_OFFICER→MANDAL, FIELD_OFFICER→VILLAGE, REVENUE→MANDAL|VILLAGE, FARMER→VILLAGE),
  `MaxVillagesPerUser`=200, one `user_geo_scope` row per village, `user/scope/set` (blocked for farmers; privileged
  users only by CS_SYS_ADMIN), `CreateUserReq.villageIds`.

### Current DB contents (dev, port 5434)
- 33 districts (Peddapalli UPLOADED, rest DERIVED from villages), 439 mandals, 10,650 villages (Survey of India;
  68 rows skipped for 7 non-unique village codes: 248084, 248105, 251648, 251653, 251664, 251691, 999999).
- `land_parcel`: 430 active RESEARCH_FIELD / UNVERIFIED (Zenodo 7315090, CC-BY-4.0, ~5 fields per site, so most
  villages have none); 5 inactive OFFICIAL/VALID misfiled under village 999999 "Reserved Forest".
  Nalgonda has 45 parcels (Kokkirala Gouraram, Chinthapally = 10).
- Users: `admin`, `state.admin`, `ml.operator` (password `CropSakshi@2026`); `dao.nalgonda` (Nalgonda, 566 villages),
  `mao.chinthapally` (22 villages), `aeo.kokkirala` (3 villages after the transfer test) — passwords set by the user, not known here.
- 9 sample farmers / 12 holdings in Kokkirala Gouraram (imported by the user from the UI), 0 seasons, no satellite data, predictions, tasks, stats or insurance.

### Sample import files — `data/import-samples/` (gitignored `data/`)
- `peddapalli_{districts,mandals,villages}.{csv,geojson}` — small single-district example.
- `telangana_villages.geojson` (18 MB, 10,718 villages, 33 districts).
- `telangana_parcels_research.{geojson,csv}` (430 parcels; survey_number `R1…`, source_reference `zenodo-7315090:<id>`).
- `farmers_sample_kokkirala.csv` (9 synthetic farmers / 12 holdings on Kokkirala Gouraram R1–R10, incl. a tenant and joint owners),
  `farmers_sample_with_errors.csv` (6 rows, one per rejection reason).
Sources and licences: `docs/FLOWS.md` §15.

## Open offers to the user (unanswered)
- Convert `boundary_source` into a `CS_BOUNDARY_SOURCE` dictionary (FK) — fits the dictionary preference.
- Serve the role → level rule from the backend only (today duplicated: `RoleLevels` in Scala, `ROLE_LEVELS` in TS;
  likewise PrivilegedGroups).
- Earlier: farmer web OTP login, early-season accuracy test, pilot plan document, S1 in parcel pipeline, weekly runs,
  real labels.

## Layout cheat-sheet

- Migrations: `CropSakshiService/src/main/resources/db/migration/` (`V2026110800{01..06}` base schema, `V202611090001`
  pilot, `V20261110000{1..3}` this session). Demo seed `db/demo-data/V202611089001__demo_seed.sql` (already applied in
  Flyway history — won't re-run even though `load-demo-data = true`).
- Backend Scala: `CropSakshiService/src/main/scala/com/cropsakshi/` — `config/`, `http/` (Main, Server, AppEnv),
  `api/` (data/request|response|error|entity, table/Tables.scala [generated], services/repository/*, routes/*).
  Routes: `Secure.post[I,O](route, tag, perms*)` declares + self-registers permissions. Most new routes are in
  `routes/DomainRoutes.scala`; geography/insight logic in `InsightRepository.scala`; users in `UserRepository.scala`.
- Codegen: `CropSakshiGenerators` (Flyway runner, `schema.SchemaGenerator` → Tables.scala,
  `schema.TypescriptSchemaGenerator` → `CropSakshiWeb/src/api/Schema.ts`).
- Web: `CropSakshiWeb/src/` — `components/Window/*` (TileLayout), `components/WindowLibrary.tsx` (tile registry/nav),
  `components/Tiles/*` (Admin, User, Geography, Insight…), `pages/Layouts.ts`, `api/actions/Actions.ts`,
  `api/Types.ts`, `context/AppContext.tsx` (preloaded dictionaries, `label()`), `i18n/strings.ts`.
- ML: `CropSakshiML/cropsakshi_ml/` — `client.py`, `stac.py`, `extract.py`, `phenology.py`, `classify.py`, `train.py`,
  `pipeline.py`, `app.py`, `__main__.py`, `realdata/`. venv `CropSakshiML/.venv` (python3.14).
- Mobile: `CropSakshiMobile/src/` — `api/`, `offline/queue.ts`, `context/SessionContext.tsx`, `screens/farmer/*`,
  `screens/officer/*`.

## Environment gotchas

- Ports: backend **9100**, web **3100**, PostGIS **5434** (container `cropsakshi-postgis-1`, DB `cropsakshi`),
  Metro **8088**. 9000, 8081, 5432 belong to other apps — never kill processes we didn't start
  (a broad `pkill -f` was blocked; stop the backend only via its own background task).
- Start: `docker compose -f docker/docker-compose.yml up -d`, `sbt CropSakshiService/run`, `cd CropSakshiWeb && yarn start`.
  After backend code changes: stop it, `sbt -batch CropSakshiService/compile`, run again. Web hot-reloads.
- API: header `X-AUTH-TOKEN`; login `POST /session/login` with `{"payload":{"username":..,"password":..}}`, token in
  `payload.token`.
- After schema changes: `sbt "CropSakshiGenerators/runMain Migration" "CropSakshiGenerators/runMain schema.SchemaGenerator"`.
- `scripts/smoke-test.sh` assumes the **demo seed** (fresh DB: drop/create DB, restart backend) — it will NOT pass on the
  current walkthrough DB; don't run it against this DB unless the user agrees to lose the walkthrough data.
- Big PostGIS aggregates: do per-district statements; ST_Area on `geography` for hectares.
- Map: no glyphs server, so **no MapLibre `text-field` layers** (they break click handling).
- Android: `adb reverse tcp:8081 tcp:8088`; emulator reaches host via `10.0.2.2`; never commit bundled JS in
  `android/app/src/main/assets/`.
- ML run: `cd CropSakshiML && CS_ML_PASSWORD=CropSakshi@2026 .venv/bin/python -m cropsakshi_ml run --season <season-id>`
  (needs a season — none exists after the reset).
- Scala 3 codegen quirks already solved: PlainSqlMapper disabled, `-Xmax-inlines 64`, `type AppTask`, `tableNameX`.
- **Database code = typed Slick only.** After a migration, regenerate `Tables.scala` (command above) and use it; no
  `sql"…"` strings. Helpers: `Dict.table(name)` / `Dict.id` (any `dict_*` child table), `ScopeRepository.villageIdsOf`
  (the caller's villages as a subquery, same rule as SQL `cs_user_village_ids`), `ParcelRepository.matchKeys` /
  `cropIdsByName` (file uploads), `AuditRepository.fileImports`, `PostGis` (`ST_MakeValid`, `cs_area_ha` = hectares on
  the spheroid, GeoJSON → MultiPolygon). slick-pg supplies the other PostGIS functions (`within`, `pointOnSurface`,
  `distanceSphere`, `asGeoJSON`, `simplifyPreserveTopology`, …).
- Postgres allows 32,767 bind parameters per statement: `inSet` over a state-wide village list (~10,650) is fine once
  per statement; when a statement needs the caller's villages more than once, use the `villageIdsOf` subquery.

## Next steps (as of 12 Nov 2026; submission 20 Nov, Demo Day 1 Dec)

1. Merge PR #3 (stress peer-drop rule, procurement view, Telugu place names + server/ML text).
2. Check the web screens in Telugu at phone width (Procurement, Crop stress, import screens) — not yet looked at in a browser.
3. Before 20 Nov: update the spec .docx to the built system (stack, stress rule, procurement view, Telugu flow).
4. Clean end-to-end demo run on Kokkirala: farmer booking → satellite/ML run → officer inspection → area,
   insurance and procurement reports (replay since this week's changes).
5. Rename the mobile package `com.watermeasuremobile`.
6. Before any real pilot: replace the 9 synthetic farmers (+919000000101–109) and take farmer-to-parcel links from an
   approved Revenue process; plug in a real SMS gateway; rotate water_measure's committed Gmail/Razorpay secrets.
7. Later: trained model once officer-verified labels exist; scheduled weekly satellite runs; field photos with consent;
   self-hosted glyphs (Sy.No labels on map); reports/exports; `CS_BOUNDARY_SOURCE` dictionary; role → level rule
   served only from the backend; fill the 8 mandals / 20 districts without a Telugu name by hand in Geography.

## Open security note

`/Users/srikanth/IdeaProjects/water_measure` `application.conf` has committed Gmail app password and Razorpay keys —
user was told to rotate them. CropSakshi does not use them.

### 2026-11-11 later (uncommitted)
- **Procurement harvest weeks:** V202611110008 adds harvest_earliest/typical/latest_day to crop_yield_norm (Kharif planning
  assumptions). The forecast replaces a missing or impossible satellite harvest date with the crop's typical week; new
  ProcurementRow.calendarAreaHa and a "Week from" column. ML phenology.harvest_date ignores dips before EARLIEST_HARVEST_DAY.
- **Area-wide stress:** V202611110009 table crop_area_alert; stress.detect_area (>=3 growing same-crop fields, >=60% dropped
  >=0.15, median drop >=0.15, whole season scanned); routes ml/stress/area/write, stress/area/list, stress/area/action
  (NOTED/DISMISSED + note, audited). Crop stress page shows "Area-wide drops" cards; dismiss uses a note dialog, not prompt().
  Kokkirala replay: 0 area alerts (only R2/R5 dropped on 4 Sep). Single-field rule misses them because peer NDVI spread is
  wide (0.26-0.77); comparing a field's *drop* with peers' drops would be the next improvement.
- **UI / Telugu:** theme moved to src/theme.ts (themeFor(lang): Telugu base 15px + line height, Telugu DataGrid labels in
  i18n/gridLocale.ts). Inline pairs via useApp().tx(en, te); short admin labels via i18n/tr.ts phrase table (tr("English")).
  Distinct nav icons, flat tile headers, phone app bar (icon-only language, no edit/name). Village choice persists in localStorage.
  Still English: long help paragraphs on admin import screens, model statusReason text, village names without name_te.
- **Emulator gotcha:** host port 8081 belongs to another project, so the debug app fell back to the APK's packed bundle.
  The app's dev settings now point to 10.0.2.2:8088 (shared_prefs debug_http_host). Metro must run on 8088.

### 2026-11-12 (uncommitted)
- **Stress rule:** a field alerts when its NDVI *drop* stands out from the drops of same-crop fields on the same image
  (z <= -2 and >= 0.10 above their median), not its level. Kokkirala weekly replay: R5 flagged on the 4 Sep image (fell 0.20,
  peers 0.05); written via scratchpad replay with the real detector. Fixed writeStress (read is_demo from v_land_parcel).
- **Procurement:** one combined forecast; each week split into verified (register) and not-yet-verified tonnes, with
  "% verified" headline. Basis shown per table row.
- **Telugu:** login page language toggle; remaining admin/dialog paragraphs via tr(); stress table columns readable.
  Telugu place names DONE (12 Nov, user approved the LGD download): `scripts/lgd_telugu_names.py` + docs/FLOWS.md §18.
  Dev DB now has name_te for 10,607/10,650 villages, 431/439 mandals, 13/33 districts (LGD has no district local names).
  API: villageNameTe on ParcelSummary/TaskDto/StressAlertDto; web AppContext.place(), mobile SessionContext.vname().
  Telugu for server/ML text: i18n/serverText.ts (web master, mobile copy) via srv(); remaining English UI on admin screens
  (farmers, geography, seasons, users, crop records, insurance upload, satellite panel) moved to tr()/bi(). docs/FLOWS.md §18.1.
- **Mobile:** emoji tab icons replaced by drawn line icons (src/components/Icons.tsx) with an active pill; "ha" -> "హె." in Telugu.
- **Phone-width web** checked by rendering pages in 390 px iframes (window could not be resized); Insurance header now stacks.
