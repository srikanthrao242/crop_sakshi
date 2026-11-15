-- Early-season crop estimates (CropSakshiML early.py, FLOWS 12.3).
--  * EARLY_ESTIMATE: an early-season model was sure enough to name a crop. Shown to the farmer to confirm like any
--    estimate, but never opens a task, never counts as "the satellite says" for booking checks, and never enters the
--    register (the register only takes verified crops).
--  * TOO_EARLY: the early model was not sure yet. No crop, no task (unlike INSUFFICIENT_DATA, which asks for a visit).
SELECT cs_add_dictionary('CS_PREDICTION_STATUS', 'EARLY_ESTIMATE', 'Early estimate', 'ముందస్తు అంచనా', 5);
SELECT cs_add_dictionary('CS_PREDICTION_STATUS', 'TOO_EARLY', 'Too early to tell', 'ఇంకా చెప్పలేం (తొలి వారాలు)', 6);

-- A field the satellite cannot call yet is not "awaiting the farmer".
CREATE OR REPLACE VIEW v_parcel_season_status AS
 SELECT p.id AS parcel_id,
    s.id AS season_id,
    p.village_id,
    p.mandal_id,
    p.district_id,
    p.survey_number,
    p.subdivision,
    p.area_ha,
    p.is_demo,
    b.main_crop_code AS farmer_crop_code,
    b.crop_codes AS farmer_crop_codes,
    b.sowing_date,
    lp.crop_code AS predicted_crop_code,
    lp.confidence AS predicted_confidence,
    lp.status_code AS prediction_status_code,
    lp.is_illustrative AS prediction_is_illustrative,
    fv.crop_code AS farmer_verified_crop_code,
    fv.decision_code AS farmer_decision_code,
    ov.crop_code AS officer_crop_code,
    sv.crop_code AS supervisor_crop_code,
    COALESCE(sv.crop_code, ov.crop_code,
        CASE
            WHEN fv.decision_code::text = 'CONFIRMED'::text THEN fv.crop_code
            ELSE NULL::character varying
        END) AS register_crop_code,
        CASE
            WHEN sv.crop_code IS NOT NULL THEN 'RESOLVED'::text
            WHEN ov.crop_code IS NOT NULL THEN 'OFFICER_VERIFIED'::text
            WHEN fv.decision_code::text = 'CONFIRMED'::text THEN 'FARMER_CONFIRMED'::text
            WHEN fv.decision_code::text = 'CORRECTED'::text THEN 'DISPUTED'::text
            WHEN lp.status_code IS NOT NULL AND (lp.status_code::text <> ALL (ARRAY['INSUFFICIENT_DATA'::text, 'TOO_EARLY'::text])) THEN 'AWAITING_FARMER'::text
            WHEN b.id IS NOT NULL THEN 'REPORTED_ONLY'::text
            ELSE 'NO_DATA'::text
        END AS register_status,
    ( SELECT count(*) AS count
           FROM inspection_task t
          WHERE t.parcel_id = p.id AND t.season_id = s.id AND t.resolved_at IS NULL) AS open_task_count
   FROM v_land_parcel p
     CROSS JOIN crop_season s
     LEFT JOIN v_latest_booking b ON b.parcel_id = p.id AND b.season_id = s.id
     LEFT JOIN v_latest_prediction lp ON lp.parcel_id = p.id AND lp.season_id = s.id
     LEFT JOIN v_latest_verification fv ON fv.parcel_id = p.id AND fv.season_id = s.id AND fv.source_code::text = 'FARMER'::text
     LEFT JOIN v_latest_verification ov ON ov.parcel_id = p.id AND ov.season_id = s.id AND ov.source_code::text = 'FIELD_OFFICER'::text
     LEFT JOIN v_latest_verification sv ON sv.parcel_id = p.id AND sv.season_id = s.id AND sv.source_code::text = 'SUPERVISOR'::text
  WHERE s.active;

-- "Latest" = the newest evidence, then the newest run. Replaying an earlier date (the early-season demo, a backtest
-- written to the database) adds to the field's history without replacing what a later date already showed.
CREATE OR REPLACE VIEW v_latest_prediction AS
 SELECT DISTINCT ON (cp.parcel_id, cp.season_id) cp.id,
    cp.parcel_id,
    cp.season_id,
    c.code AS crop_code,
    c.display_name AS crop_name,
    c.display_name_te AS crop_name_te,
    cp.confidence,
    ps.code AS status_code,
    cp.status_reason,
    cp.evidence_cutoff,
    cp.observation_count,
    cp.is_illustrative,
    mv.name AS model_name,
    mv.version AS model_version,
    mv.is_experimental,
    cp.created_at,
    cp.expected_harvest_date
   FROM crop_prediction cp
     JOIN dict_prediction_status ps ON ps.id = cp.dict_prediction_status_id
     JOIN model_version mv ON mv.id = cp.model_version_id
     LEFT JOIN dict_crop c ON c.id = cp.dict_crop_id
  ORDER BY cp.parcel_id, cp.season_id, cp.evidence_cutoff DESC, cp.created_at DESC;
