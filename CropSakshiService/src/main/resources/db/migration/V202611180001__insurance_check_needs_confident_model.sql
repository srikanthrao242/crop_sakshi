-- Insurance crop check: the satellite only counts as evidence when the model was confident and knows the declared crop.
-- Before, a declaration was compared with the model's top crop however unsure it was (e.g. 0.36 paddy in a soybean
-- village) and a crop the model cannot name (soybean) could never match, so in Shapur 42 of 45 "differs from satellite"
-- flags were against guesses. Such declarations are now SATELLITE_UNSURE ("not checked: satellite unsure"): a reason
-- to rely on the register or an inspection, not a flag. Confident = PREDICTED / PROVISIONAL / EARLY_ESTIMATE, i.e. top
-- probability >= 0.6 (classify.PREDICT_MIN_CONFIDENCE); everything else (NEEDS_REVIEW, TOO_EARLY, ...) is unsure.
CREATE OR REPLACE VIEW v_insurance_check AS
SELECT i.id,
       i.season_id,
       i.parcel_id,
       i.scheme,
       i.external_ref,
       i.insured_name,
       dc.code                               AS declared_crop_code,
       i.insured_area_ha,
       i.sum_insured,
       i.declared_on,
       i.source,
       i.is_simulated,
       p.village_id,
       p.village_name,
       p.mandal_id,
       p.mandal_name,
       p.district_id,
       p.survey_number,
       p.area_ha                             AS parcel_area_ha,
       st.register_crop_code,
       st.register_status,
       st.predicted_crop_code,
       st.prediction_status_code,
       st.predicted_confidence,
       st.open_task_count,
       CASE
           WHEN st.register_crop_code IS NOT NULL AND st.register_crop_code <> dc.code THEN 'VERIFIED_MISMATCH'
           WHEN st.register_crop_code IS NOT NULL THEN 'CONSISTENT'
           WHEN st.predicted_crop_code IS NULL THEN 'UNVERIFIED'
           -- The satellite can only speak when the model was sure (its own bar for showing an estimate) ...
           WHEN coalesce(lp.status_code, '') NOT IN ('PREDICTED', 'PROVISIONAL', 'EARLY_ESTIMATE') THEN 'SATELLITE_UNSURE'
           WHEN st.predicted_crop_code = 'FALLOW' THEN 'NO_CROP_SIGNAL'
           -- ... and only about a crop it can name: a soybean declaration can never match a model that has no soybean.
           WHEN NOT (dc.code = ANY (coalesce(mv.crop_classes, ARRAY []::varchar[]))) THEN 'SATELLITE_UNSURE'
           WHEN st.predicted_crop_code <> dc.code AND NOT cs_prediction_close_call(lp.id, dc.code) THEN 'SATELLITE_MISMATCH'
           ELSE 'SATELLITE_CONSISTENT'
           END                               AS crop_check,
       CASE
           WHEN p.area_ha IS NULL THEN 'NO_GEOMETRY'
           WHEN i.insured_area_ha > p.area_ha * 1.10 THEN 'EXCEEDS_PARCEL'
           ELSE 'OK'
           END                               AS area_check
FROM insurance_declaration i
         JOIN dict_crop dc ON dc.id = i.dict_crop_id
         JOIN v_land_parcel p ON p.id = i.parcel_id
         LEFT JOIN v_parcel_season_status st ON st.parcel_id = i.parcel_id AND st.season_id = i.season_id
         LEFT JOIN v_latest_prediction lp ON lp.parcel_id = i.parcel_id AND lp.season_id = i.season_id
         LEFT JOIN crop_prediction cp ON cp.id = lp.id
         LEFT JOIN model_version mv ON mv.id = cp.model_version_id;
