-- Real-data pilot, insurance integrity and procurement planning.
--   * research field boundaries as a parcel source (clearly NOT cadastral)
--   * official (published) crop-area statistics and satellite area estimates side by side
--   * insurance declarations checked against the crop register and satellite evidence
--   * yield norms + harvest timing -> procurement arrivals forecast
-- Simulated rows always carry is_simulated = true and are labelled in the UI.

-- ---------------------------------------------------------------- dictionaries & permissions
SELECT cs_add_dictionary('CS_PARCEL_SOURCE', 'RESEARCH_FIELD', 'Research field boundary (not cadastral)', 'పరిశోధన పొలం సరిహద్దు (అధికారికం కాదు)', 3);
SELECT cs_add_dictionary('CS_TASK_REASON', 'INSURANCE_CHECK', 'Insurance declaration check', 'బీమా ప్రకటన తనిఖీ', 6);

SELECT cs_add_dictionary('CS_PERMISSION', code, name, NULL, ord::int)
FROM (VALUES ('CS_IMPORT_DATA', 'Import statistics / insurance declarations', 33),
             ('CS_VIEW_AREA_STATS', 'View area estimates vs official statistics', 34),
             ('CS_VIEW_INSURANCE', 'View insurance integrity checks', 35),
             ('CS_VIEW_PROCUREMENT', 'View procurement forecast', 36)) AS t(code, name, ord);

SELECT cs_grant('CS_SYS_ADMIN', ARRAY ['CS_IMPORT_DATA','CS_VIEW_AREA_STATS','CS_VIEW_INSURANCE','CS_VIEW_PROCUREMENT']);
SELECT cs_grant('CS_STATE_ADMIN', ARRAY ['CS_VIEW_AREA_STATS','CS_VIEW_INSURANCE','CS_VIEW_PROCUREMENT']);
SELECT cs_grant('CS_DISTRICT_OFFICER', ARRAY ['CS_VIEW_AREA_STATS','CS_VIEW_INSURANCE','CS_VIEW_PROCUREMENT']);
SELECT cs_grant('CS_MANDAL_OFFICER', ARRAY ['CS_VIEW_AREA_STATS','CS_VIEW_INSURANCE','CS_VIEW_PROCUREMENT']);
SELECT cs_grant('CS_REVENUE_OFFICER', ARRAY ['CS_VIEW_INSURANCE']);
SELECT cs_grant('CS_SYS_OPERATOR', ARRAY ['CS_IMPORT_DATA','CS_VIEW_AREA_STATS','CS_VIEW_INSURANCE','CS_VIEW_PROCUREMENT',
    'CS_EDIT_GEOGRAPHY']);

-- ---------------------------------------------------------------- pilot season (historical, read-only)
INSERT INTO crop_season (dict_season_type_id, agri_year, start_date, end_date, booking_open, active)
SELECT id, '2018-19', '2018-06-01', '2018-11-30', false, true FROM dict_season_type WHERE code = 'KHARIF'
ON CONFLICT (dict_season_type_id, agri_year) DO NOTHING;

-- ---------------------------------------------------------------- harvest timing on predictions
ALTER TABLE crop_prediction ADD COLUMN expected_harvest_date DATE;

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
                                                cp.created_at,
                                                cp.expected_harvest_date
FROM crop_prediction cp
         JOIN dict_prediction_status ps ON ps.id = cp.dict_prediction_status_id
         JOIN model_version mv ON mv.id = cp.model_version_id
         LEFT JOIN dict_crop c ON c.id = cp.dict_crop_id
ORDER BY cp.parcel_id, cp.season_id, cp.created_at DESC;

-- ---------------------------------------------------------------- official statistics
-- Published mandal-wise crop areas (e.g. data.telangana.gov.in). Source names are kept verbatim; ids are the
-- importer's best match and may be NULL when a name could not be matched.
CREATE TABLE official_crop_area
(
    id                  UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    dict_season_type_id UUID                                   NOT NULL REFERENCES dict_season_type (id),
    agri_year           VARCHAR                                NOT NULL,
    district_id         UUID REFERENCES district (id),
    mandal_id           UUID REFERENCES mandal (id),
    district_name       VARCHAR                                NOT NULL,
    mandal_name         VARCHAR                                NOT NULL,
    crop_name           VARCHAR                                NOT NULL,
    dict_crop_id        UUID REFERENCES dict_crop (id),
    normal_area_ha      NUMERIC(14, 2),
    actual_area_ha      NUMERIC(14, 2),
    source              VARCHAR                                NOT NULL,
    source_url          VARCHAR,
    imported_at         TIMESTAMPTZ DEFAULT now()              NOT NULL,
    CONSTRAINT unq_official_crop_area UNIQUE (dict_season_type_id, agri_year, district_name, mandal_name, crop_name)
);
CREATE INDEX idx_official_crop_area_mandal ON official_crop_area (mandal_id);

-- Wall-to-wall satellite area estimate for a mandal (grid cells classified, then summed).
-- harvest_week NULL = season total; otherwise the hectares expected to be harvested in that ISO week.
CREATE TABLE area_estimate
(
    id                 UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    season_id          UUID                                   NOT NULL REFERENCES crop_season (id),
    mandal_id          UUID                                   NOT NULL REFERENCES mandal (id),
    dict_crop_id       UUID                                   NOT NULL REFERENCES dict_crop (id),
    harvest_week       DATE,
    estimated_ha       NUMERIC(14, 2)                         NOT NULL,
    cells_total        INT,
    cells_insufficient INT,
    cell_size_m        INT,
    method             VARCHAR                                NOT NULL,
    model_version_id   UUID REFERENCES model_version (id),
    run_id             UUID                                   NOT NULL, -- groups the rows of one estimation run
    job_id             UUID REFERENCES processing_job (id),
    created_at         TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_area_estimate_lookup ON area_estimate (season_id, mandal_id, created_at DESC);

-- Latest run per (season, mandal) compared with the official figure for the same crop.
CREATE OR REPLACE VIEW v_area_comparison AS
WITH latest AS (SELECT DISTINCT ON (season_id, mandal_id) season_id, mandal_id, run_id
                FROM area_estimate
                ORDER BY season_id, mandal_id, created_at DESC),
     est AS (SELECT a.* FROM area_estimate a JOIN latest l ON l.run_id = a.run_id WHERE a.harvest_week IS NULL),
     official AS (SELECT o.mandal_id, o.dict_season_type_id, o.agri_year, o.dict_crop_id,
                         sum(o.actual_area_ha) AS actual_area_ha, sum(o.normal_area_ha) AS normal_area_ha,
                         string_agg(DISTINCT o.source, '; ') AS source
                  FROM official_crop_area o WHERE o.dict_crop_id IS NOT NULL AND o.mandal_id IS NOT NULL
                  GROUP BY 1, 2, 3, 4)
SELECT e.season_id,
       e.mandal_id,
       m.name                  AS mandal_name,
       d.id                    AS district_id,
       d.name                  AS district_name,
       c.code                  AS crop_code,
       e.estimated_ha,
       o.actual_area_ha        AS official_ha,
       o.normal_area_ha        AS official_normal_ha,
       CASE WHEN o.actual_area_ha > 0 THEN round(100.0 * (e.estimated_ha - o.actual_area_ha) / o.actual_area_ha, 1) END AS diff_pct,
       o.source                AS official_source,
       e.cells_total,
       e.cells_insufficient,
       e.cell_size_m,
       e.method,
       mv.name || ' ' || mv.version AS model,
       coalesce(mv.is_experimental, true) AS model_is_experimental,
       e.run_id,
       e.created_at
FROM est e
         JOIN crop_season s ON s.id = e.season_id
         JOIN mandal m ON m.id = e.mandal_id
         JOIN district d ON d.id = m.district_id
         JOIN dict_crop c ON c.id = e.dict_crop_id
         LEFT JOIN model_version mv ON mv.id = e.model_version_id
         LEFT JOIN official o ON o.mandal_id = e.mandal_id AND o.dict_crop_id = e.dict_crop_id
    AND o.dict_season_type_id = s.dict_season_type_id AND o.agri_year = s.agri_year;

-- ---------------------------------------------------------------- insurance integrity
CREATE TABLE insurance_declaration
(
    id               UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    season_id        UUID                                   NOT NULL REFERENCES crop_season (id),
    parcel_id        UUID                                   NOT NULL REFERENCES land_parcel (id),
    scheme           VARCHAR                                NOT NULL, -- e.g. PMFBY
    external_ref     VARCHAR                                NOT NULL UNIQUE,
    insured_name     VARCHAR,
    dict_crop_id     UUID                                   NOT NULL REFERENCES dict_crop (id),
    insured_area_ha  NUMERIC(12, 4)                         NOT NULL CHECK (insured_area_ha > 0),
    sum_insured      NUMERIC(14, 2),
    declared_on      DATE                                   NOT NULL,
    source           VARCHAR                                NOT NULL,
    is_simulated     BOOLEAN     DEFAULT false              NOT NULL,
    imported_at      TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_insurance_declaration_parcel ON insurance_declaration (parcel_id, season_id);

-- One row per declaration with two independent checks:
--   crop_check: VERIFIED_MISMATCH (field evidence disagrees) > SATELLITE_MISMATCH > NO_CROP_SIGNAL > CONSISTENT / UNVERIFIED
--   area_check: EXCEEDS_PARCEL when insured area > 110% of the mapped parcel area
-- A satellite-only disagreement is a reason to inspect, never proof.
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
           WHEN st.predicted_crop_code IS NOT NULL AND st.predicted_crop_code <> dc.code THEN 'SATELLITE_MISMATCH'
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
         LEFT JOIN v_parcel_season_status st ON st.parcel_id = i.parcel_id AND st.season_id = i.season_id;

-- ---------------------------------------------------------------- procurement planning
-- Yield norms (tonnes of marketable produce per hectare). District NULL = state default.
CREATE TABLE crop_yield_norm
(
    id                  UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    district_id         UUID REFERENCES district (id),
    dict_crop_id        UUID                                   NOT NULL REFERENCES dict_crop (id),
    dict_season_type_id UUID                                   NOT NULL REFERENCES dict_season_type (id),
    yield_t_per_ha      NUMERIC(8, 3)                          NOT NULL CHECK (yield_t_per_ha > 0),
    produce             VARCHAR                                NOT NULL, -- what is procured, e.g. paddy grain, kapas
    source              VARCHAR                                NOT NULL,
    is_assumption       BOOLEAN     DEFAULT true               NOT NULL,
    created_at          TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE UNIQUE INDEX unq_crop_yield_norm ON crop_yield_norm (coalesce(district_id, '00000000-0000-0000-0000-000000000000'::uuid),
                                                           dict_crop_id, dict_season_type_id);

-- Planning assumptions only; replace with official crop-cutting-experiment yields before any real use.
INSERT INTO crop_yield_norm (dict_crop_id, dict_season_type_id, yield_t_per_ha, produce, source, is_assumption)
SELECT c.id, s.id, v.y, v.produce, 'Planning assumption - replace with official CCE yields', true
FROM (VALUES ('PADDY', 5.0, 'Paddy (grain)'), ('MAIZE', 4.5, 'Maize (grain)'), ('COTTON', 1.3, 'Cotton (kapas)'))
         AS v(crop, y, produce)
         JOIN dict_crop c ON c.code = v.crop
         JOIN dict_season_type s ON s.code = 'KHARIF';
