-- A prediction that cannot tell two crops apart (e.g. cotton vs maize before any clear image after mid-September) must
-- not count as the satellite contradicting either of them. Same rule as CropRepository.plausibleCrops (booking check)
-- and the ML service's PREDICT_MIN_MARGIN: a crop within 0.15 of the top probability is a close call.
CREATE OR REPLACE FUNCTION cs_prediction_close_call(prediction_id uuid, crop_code varchar) RETURNS boolean
    LANGUAGE sql STABLE AS
$$
SELECT coalesce((p.probabilities ->> crop_code)::numeric
                    >= (SELECT max(value::numeric) FROM jsonb_each_text(p.probabilities)) - 0.15, false)
FROM crop_prediction p
WHERE p.id = prediction_id
$$;

-- The insurance crop check: unchanged except that a close call is SATELLITE_CONSISTENT, not SATELLITE_MISMATCH.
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
           WHEN st.predicted_crop_code = 'FALLOW' THEN 'NO_CROP_SIGNAL'
           WHEN st.predicted_crop_code IS NOT NULL AND st.predicted_crop_code <> dc.code
                AND NOT cs_prediction_close_call(lp.id, dc.code) THEN 'SATELLITE_MISMATCH'
           WHEN st.predicted_crop_code IS NOT NULL THEN 'SATELLITE_CONSISTENT'
           ELSE 'UNVERIFIED'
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
         LEFT JOIN v_latest_prediction lp ON lp.parcel_id = i.parcel_id AND lp.season_id = i.season_id;
