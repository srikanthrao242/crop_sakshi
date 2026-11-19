-- Reset a dev database to a "clean install": no geography, parcels, farmers, seasons, satellite data,
-- predictions, tasks, statistics or insurance. Keeps what a real install starts with:
--   * schema + Flyway history (so migrations are not re-applied)
--   * all dictionaries, permissions, permission groups, route permissions, crop yield norms
--   * three state-level accounts: admin, state.admin, ml.operator (password unchanged)
--
-- Usage (take a backup first):
--   docker exec cropsakshi-postgis-1 pg_dump -U postgres -Fc cropsakshi > before_reset.dump
--   docker exec -i cropsakshi-postgis-1 psql -U postgres -d cropsakshi -v ON_ERROR_STOP=1 < scripts/reset_to_clean.sql
-- Keep districts, mandals and villages (skip re-uploading 10,650 village boundaries):
--   ... psql ... -v ON_ERROR_STOP=1 -v keep_geography=1 < scripts/reset_to_clean.sql
-- Trained model files live in CropSakshiML/models/; move them aside too, or the ML service still has them on disk.
-- Restore:
--   docker exec -i cropsakshi-postgis-1 pg_restore -U postgres -d cropsakshi --clean < before_reset.dump

BEGIN;

-- Season activity (children first)
DELETE FROM field_photo;
DELETE FROM consent;
DELETE FROM crop_stress_alert;
DELETE FROM crop_area_alert;
UPDATE inspection_task SET trigger_verification_id = NULL WHERE trigger_verification_id IS NOT NULL;
DELETE FROM crop_verification;
DELETE FROM inspection_task;
DELETE FROM crop_booking_item;
UPDATE crop_booking SET superseded_by = NULL WHERE superseded_by IS NOT NULL;
DELETE FROM crop_booking;
DELETE FROM insurance_declaration;
DELETE FROM area_estimate;
DELETE FROM crop_prediction;
DELETE FROM parcel_feature;
DELETE FROM satellite_observation;
DELETE FROM official_crop_area;
DELETE FROM crop_record;

-- Farmers and land
DELETE FROM farmer_land_link;
DELETE FROM farmer;
DELETE FROM land_parcel;
DELETE FROM processing_job;
DELETE FROM model_version;
DELETE FROM crop_season;

-- Accounts: keep only the state-level bootstrap accounts
DELETE FROM user_role_session;
DELETE FROM user_otp;
DELETE FROM session_audit;
DELETE FROM audit_log;
DELETE FROM user_geo_scope WHERE user_role_id NOT IN (SELECT id FROM user_role WHERE username IN ('admin', 'state.admin', 'ml.operator'));
DELETE FROM user_role WHERE username NOT IN ('admin', 'state.admin', 'ml.operator');
DELETE FROM person WHERE id NOT IN (SELECT person_id FROM user_role);

-- Geography
\if :{?keep_geography}
\echo 'keeping districts, mandals and villages'
\else
DELETE FROM village;
DELETE FROM mandal;
DELETE FROM district;
\endif

COMMIT;
