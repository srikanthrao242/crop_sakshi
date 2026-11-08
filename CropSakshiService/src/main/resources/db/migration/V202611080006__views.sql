-- Read models. Views are regenerated into Tables.scala by the generator, like water_measure's base views.

CREATE OR REPLACE VIEW v_land_parcel AS
SELECT p.id,
       p.village_id,
       v.name                AS village_name,
       v.name_te             AS village_name_te,
       m.id                  AS mandal_id,
       m.name                AS mandal_name,
       d.id                  AS district_id,
       d.name                AS district_name,
       p.survey_number,
       p.subdivision,
       p.area_ha,
       p.recorded_area_ha,
       src.code              AS source_code,
       gs.code               AS geometry_status_code,
       p.source_version,
       (src.code = 'DEMO_SYNTHETIC') AS is_demo,
       ST_AsGeoJSON(p.geom, 7)       AS geojson,
       ST_Y(ST_PointOnSurface(p.geom)) AS centroid_lat,
       ST_X(ST_PointOnSurface(p.geom)) AS centroid_lon
FROM land_parcel p
         JOIN village v ON v.id = p.village_id
         JOIN mandal m ON m.id = v.mandal_id
         JOIN district d ON d.id = m.district_id
         JOIN dict_parcel_source src ON src.id = p.dict_parcel_source_id
         JOIN dict_geometry_status gs ON gs.id = p.dict_geometry_status_id
WHERE p.active;

CREATE OR REPLACE VIEW v_latest_prediction AS
SELECT DISTINCT ON (cp.parcel_id, cp.season_id) cp.id,
                                                cp.parcel_id,
                                                cp.season_id,
                                                c.code   AS crop_code,
                                                c.display_name AS crop_name,
                                                c.display_name_te AS crop_name_te,
                                                cp.confidence,
                                                ps.code  AS status_code,
                                                cp.status_reason,
                                                cp.evidence_cutoff,
                                                cp.observation_count,
                                                cp.is_illustrative,
                                                mv.name  AS model_name,
                                                mv.version AS model_version,
                                                mv.is_experimental,
                                                cp.created_at
FROM crop_prediction cp
         JOIN dict_prediction_status ps ON ps.id = cp.dict_prediction_status_id
         JOIN model_version mv ON mv.id = cp.model_version_id
         LEFT JOIN dict_crop c ON c.id = cp.dict_crop_id
ORDER BY cp.parcel_id, cp.season_id, cp.created_at DESC;

CREATE OR REPLACE VIEW v_latest_booking AS
SELECT DISTINCT ON (b.parcel_id, b.season_id) b.id,
                                              b.parcel_id,
                                              b.season_id,
                                              b.farmer_id,
                                              b.sowing_date,
                                              b.created_at,
                                              (SELECT string_agg(c.code, ',' ORDER BY i.area_ha DESC)
                                               FROM crop_booking_item i
                                                        JOIN dict_crop c ON c.id = i.dict_crop_id
                                               WHERE i.crop_booking_id = b.id) AS crop_codes,
                                              (SELECT c.code
                                               FROM crop_booking_item i
                                                        JOIN dict_crop c ON c.id = i.dict_crop_id
                                               WHERE i.crop_booking_id = b.id
                                               ORDER BY i.area_ha DESC
                                               LIMIT 1)                                       AS main_crop_code,
                                              (SELECT sum(i.area_ha)
                                               FROM crop_booking_item i
                                               WHERE i.crop_booking_id = b.id)                AS total_area_ha
FROM crop_booking b
WHERE b.superseded_by IS NULL
ORDER BY b.parcel_id, b.season_id, b.created_at DESC;

CREATE OR REPLACE VIEW v_latest_verification AS
SELECT DISTINCT ON (cv.parcel_id, cv.season_id, es.code) cv.id,
                                                         cv.parcel_id,
                                                         cv.season_id,
                                                         es.code AS source_code,
                                                         dd.code AS decision_code,
                                                         c.code  AS crop_code,
                                                         cv.verified_by,
                                                         cv.created_at
FROM crop_verification cv
         JOIN dict_evidence_source es ON es.id = cv.dict_evidence_source_id
         JOIN dict_verification_decision dd ON dd.id = cv.dict_verification_decision_id
         JOIN dict_crop c ON c.id = cv.dict_crop_id
ORDER BY cv.parcel_id, cv.season_id, es.code, cv.created_at DESC;

-- Seasonal crop register: the three evidence streams side by side plus a derived "register crop".
-- Register crop precedence: supervisor resolution > field officer > farmer-confirmed prediction > none.
-- A model prediction on its own never becomes the register crop.
CREATE OR REPLACE VIEW v_parcel_season_status AS
SELECT p.id                                   AS parcel_id,
       s.id                                   AS season_id,
       p.village_id,
       p.mandal_id,
       p.district_id,
       p.survey_number,
       p.subdivision,
       p.area_ha,
       p.is_demo,
       b.main_crop_code                       AS farmer_crop_code,
       b.crop_codes                           AS farmer_crop_codes,
       b.sowing_date,
       lp.crop_code                           AS predicted_crop_code,
       lp.confidence                          AS predicted_confidence,
       lp.status_code                         AS prediction_status_code,
       lp.is_illustrative                     AS prediction_is_illustrative,
       fv.crop_code                           AS farmer_verified_crop_code,
       fv.decision_code                       AS farmer_decision_code,
       ov.crop_code                           AS officer_crop_code,
       sv.crop_code                           AS supervisor_crop_code,
       coalesce(sv.crop_code, ov.crop_code,
                CASE WHEN fv.decision_code = 'CONFIRMED' THEN fv.crop_code END) AS register_crop_code,
       CASE
           WHEN sv.crop_code IS NOT NULL THEN 'RESOLVED'
           WHEN ov.crop_code IS NOT NULL THEN 'OFFICER_VERIFIED'
           WHEN fv.decision_code = 'CONFIRMED' THEN 'FARMER_CONFIRMED'
           WHEN fv.decision_code = 'CORRECTED' THEN 'DISPUTED'
           WHEN lp.status_code IS NOT NULL AND lp.status_code <> 'INSUFFICIENT_DATA' THEN 'AWAITING_FARMER'
           WHEN b.id IS NOT NULL THEN 'REPORTED_ONLY'
           ELSE 'NO_DATA'
           END                                AS register_status,
       (SELECT count(*)
        FROM inspection_task t
        WHERE t.parcel_id = p.id
          AND t.season_id = s.id
          AND t.resolved_at IS NULL)          AS open_task_count
FROM v_land_parcel p
         CROSS JOIN crop_season s
         LEFT JOIN v_latest_booking b ON b.parcel_id = p.id AND b.season_id = s.id
         LEFT JOIN v_latest_prediction lp ON lp.parcel_id = p.id AND lp.season_id = s.id
         LEFT JOIN v_latest_verification fv
                   ON fv.parcel_id = p.id AND fv.season_id = s.id AND fv.source_code = 'FARMER'
         LEFT JOIN v_latest_verification ov
                   ON ov.parcel_id = p.id AND ov.season_id = s.id AND ov.source_code = 'FIELD_OFFICER'
         LEFT JOIN v_latest_verification sv
                   ON sv.parcel_id = p.id AND sv.season_id = s.id AND sv.source_code = 'SUPERVISOR'
WHERE s.active;

CREATE OR REPLACE VIEW v_user AS
SELECT u.id,
       u.username,
       u.active,
       u.last_login_at,
       g.id           AS permission_group_id,
       g.code         AS permission_group_code,
       g.display_name AS permission_group_name,
       pr.id          AS person_id,
       pr.full_name,
       pr.full_name_te,
       pr.phone,
       pr.email,
       pr.preferred_language,
       f.id           AS farmer_id
FROM user_role u
         JOIN dict_permission_group g ON g.id = u.dict_permission_group_id
         JOIN person pr ON pr.id = u.person_id
         LEFT JOIN farmer f ON f.user_role_id = u.id;
