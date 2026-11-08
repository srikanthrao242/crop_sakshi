-- Dictionary framework (same inheritance model as water_measure):
--   dictionary_type  : one row per dictionary, points at its child table
--   dictionary       : base table; every dict_* table INHERITS from it
-- CropSakshi addition: display_name_te for Telugu labels on every dictionary entry.

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS postgis;

CREATE TABLE dictionary_type
(
    id               UUID         DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    code             VARCHAR                                 NOT NULL UNIQUE,
    description      VARCHAR                                 NOT NULL,
    display_name     VARCHAR,
    display_name_te  VARCHAR,
    created_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
    system_generated BOOLEAN                                 NOT NULL,
    start_date       DATE         DEFAULT current_date,
    end_date         DATE,
    table_name       VARCHAR                                 NOT NULL
);

CREATE TABLE dictionary
(
    id                 UUID    DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    code               VARCHAR                            NOT NULL,
    description        VARCHAR                            NOT NULL,
    display_name       VARCHAR                            NOT NULL,
    display_name_te    VARCHAR,
    sort_order         INT     DEFAULT 0                  NOT NULL,
    dictionary_type_id UUID                               NOT NULL REFERENCES dictionary_type (id),
    active             BOOLEAN DEFAULT true               NOT NULL,
    inactivate_date    TIMESTAMP,
    CONSTRAINT unq_code_type UNIQUE (dictionary_type_id, code)
);

-- Helper: register a dictionary type and create its inherited child table.
CREATE OR REPLACE FUNCTION cs_create_dictionary(p_type_id UUID, p_code VARCHAR, p_name VARCHAR,
                                                p_name_te VARCHAR, p_table VARCHAR)
    RETURNS VOID
    LANGUAGE plpgsql AS
$$
BEGIN
    INSERT INTO dictionary_type (id, code, description, display_name, display_name_te, system_generated, table_name)
    VALUES (p_type_id, p_code, p_name, p_name, p_name_te, true, p_table);

    EXECUTE format(
            'CREATE TABLE %I (id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                              CONSTRAINT %I CHECK (dictionary_type_id = %L),
                              CONSTRAINT %I UNIQUE (code)) INHERITS (dictionary)',
            p_table, 'chk_' || p_table || '_type', p_type_id, 'unq_' || p_table || '_code');
END;
$$;

-- Helper: add an entry to a dictionary child table by dictionary type code.
CREATE OR REPLACE FUNCTION cs_add_dictionary(p_type_code VARCHAR, p_code VARCHAR, p_name VARCHAR,
                                             p_name_te VARCHAR, p_sort INT DEFAULT 0,
                                             p_description VARCHAR DEFAULT NULL)
    RETURNS VOID
    LANGUAGE plpgsql AS
$$
DECLARE
    v_type  UUID;
    v_table VARCHAR;
BEGIN
    SELECT id, table_name INTO v_type, v_table FROM dictionary_type WHERE code = p_type_code;
    IF v_type IS NULL THEN
        RAISE EXCEPTION 'Unknown dictionary type %', p_type_code;
    END IF;
    EXECUTE format(
            'INSERT INTO %I (code, description, display_name, display_name_te, sort_order, dictionary_type_id)
             VALUES (%L, %L, %L, %L, %s, %L)',
            v_table, p_code, coalesce(p_description, p_name), p_name, p_name_te, p_sort, v_type);
END;
$$;

-- ---------------------------------------------------------------------------
-- Domain dictionaries
-- ---------------------------------------------------------------------------
SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000001', 'CS_GENDER', 'Gender', 'లింగం', 'dict_gender');
SELECT cs_add_dictionary('CS_GENDER', 'MALE', 'Male', 'పురుషుడు', 1);
SELECT cs_add_dictionary('CS_GENDER', 'FEMALE', 'Female', 'స్త్రీ', 2);
SELECT cs_add_dictionary('CS_GENDER', 'OTHER', 'Other', 'ఇతర', 3);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000002', 'CS_LANGUAGE', 'Language', 'భాష', 'dict_language');
SELECT cs_add_dictionary('CS_LANGUAGE', 'te', 'Telugu', 'తెలుగు', 1);
SELECT cs_add_dictionary('CS_LANGUAGE', 'en', 'English', 'ఇంగ్లీష్', 2);

-- Crop master (bilingual). Start small; the pilot decides which classes are modelled.
SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000003', 'CS_CROP', 'Crop', 'పంట', 'dict_crop');
SELECT cs_add_dictionary('CS_CROP', 'PADDY', 'Paddy', 'వరి', 1);
SELECT cs_add_dictionary('CS_CROP', 'COTTON', 'Cotton', 'పత్తి', 2);
SELECT cs_add_dictionary('CS_CROP', 'MAIZE', 'Maize', 'మొక్కజొన్న', 3);
SELECT cs_add_dictionary('CS_CROP', 'REDGRAM', 'Red gram', 'కంది', 4);
SELECT cs_add_dictionary('CS_CROP', 'GROUNDNUT', 'Groundnut', 'వేరుశనగ', 5);
SELECT cs_add_dictionary('CS_CROP', 'SOYBEAN', 'Soybean', 'సోయాబీన్', 6);
SELECT cs_add_dictionary('CS_CROP', 'CHILLI', 'Chilli', 'మిరప', 7);
SELECT cs_add_dictionary('CS_CROP', 'FALLOW', 'Fallow / not sown', 'బీడు / సాగు లేదు', 90);
SELECT cs_add_dictionary('CS_CROP', 'OTHER', 'Other crop', 'ఇతర పంట', 99);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000004', 'CS_SEASON_TYPE', 'Season', 'సీజన్', 'dict_season_type');
SELECT cs_add_dictionary('CS_SEASON_TYPE', 'KHARIF', 'Kharif (Vanakalam)', 'వానాకాలం', 1);
SELECT cs_add_dictionary('CS_SEASON_TYPE', 'RABI', 'Rabi (Yasangi)', 'యాసంగి', 2);
SELECT cs_add_dictionary('CS_SEASON_TYPE', 'SUMMER', 'Summer', 'వేసవి', 3);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000005', 'CS_IRRIGATION', 'Irrigation source', 'నీటి వనరు', 'dict_irrigation');
SELECT cs_add_dictionary('CS_IRRIGATION', 'RAINFED', 'Rainfed', 'వర్షాధారం', 1);
SELECT cs_add_dictionary('CS_IRRIGATION', 'BOREWELL', 'Borewell', 'బోరుబావి', 2);
SELECT cs_add_dictionary('CS_IRRIGATION', 'CANAL', 'Canal', 'కాలువ', 3);
SELECT cs_add_dictionary('CS_IRRIGATION', 'TANK', 'Tank', 'చెరువు', 4);
SELECT cs_add_dictionary('CS_IRRIGATION', 'OPEN_WELL', 'Open well', 'బావి', 5);

-- Where a parcel boundary came from. DEMO_SYNTHETIC must always be shown as "demo" in UI.
SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000006', 'CS_PARCEL_SOURCE', 'Parcel geometry source', 'సరిహద్దు మూలం', 'dict_parcel_source');
SELECT cs_add_dictionary('CS_PARCEL_SOURCE', 'OFFICIAL', 'Official cadastral (authorised)', 'అధికారిక కాడస్ట్రల్', 1);
SELECT cs_add_dictionary('CS_PARCEL_SOURCE', 'FIELD_SURVEY', 'Field survey', 'క్షేత్ర సర్వే', 2);
SELECT cs_add_dictionary('CS_PARCEL_SOURCE', 'DEMO_SYNTHETIC', 'Synthetic demo geometry', 'డెమో (కృత్రిమ)', 9);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000007', 'CS_GEOMETRY_STATUS', 'Geometry status', 'సరిహద్దు స్థితి', 'dict_geometry_status');
SELECT cs_add_dictionary('CS_GEOMETRY_STATUS', 'VALID', 'Valid', 'సరైనది', 1);
SELECT cs_add_dictionary('CS_GEOMETRY_STATUS', 'UNVERIFIED', 'Unverified', 'ధృవీకరించలేదు', 2);
SELECT cs_add_dictionary('CS_GEOMETRY_STATUS', 'INVALID', 'Invalid geometry', 'చెల్లని సరిహద్దు', 3);
SELECT cs_add_dictionary('CS_GEOMETRY_STATUS', 'MISSING', 'Missing geometry', 'సరిహద్దు లేదు', 4);

-- Model output states only. Farmer/officer evidence is NOT a model status (kept in crop_verification).
SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000008', 'CS_PREDICTION_STATUS', 'Prediction status', 'అంచనా స్థితి', 'dict_prediction_status');
SELECT cs_add_dictionary('CS_PREDICTION_STATUS', 'PROVISIONAL', 'Provisional', 'తాత్కాలికం', 1);
SELECT cs_add_dictionary('CS_PREDICTION_STATUS', 'PREDICTED', 'Predicted', 'అంచనా వేయబడింది', 2);
SELECT cs_add_dictionary('CS_PREDICTION_STATUS', 'NEEDS_REVIEW', 'Needs review', 'పరిశీలన అవసరం', 3);
SELECT cs_add_dictionary('CS_PREDICTION_STATUS', 'INSUFFICIENT_DATA', 'Insufficient data', 'సమాచారం సరిపోదు', 4);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000009', 'CS_EVIDENCE_SOURCE', 'Evidence source', 'సాక్ష్య మూలం', 'dict_evidence_source');
SELECT cs_add_dictionary('CS_EVIDENCE_SOURCE', 'FARMER', 'Farmer', 'రైతు', 1);
SELECT cs_add_dictionary('CS_EVIDENCE_SOURCE', 'FIELD_OFFICER', 'Field officer', 'క్షేత్ర అధికారి', 2);
SELECT cs_add_dictionary('CS_EVIDENCE_SOURCE', 'SUPERVISOR', 'Supervisor resolution', 'పర్యవేక్షకుడి నిర్ణయం', 3);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000010', 'CS_VERIFICATION_DECISION', 'Verification decision', 'ధృవీకరణ నిర్ణయం', 'dict_verification_decision');
SELECT cs_add_dictionary('CS_VERIFICATION_DECISION', 'CONFIRMED', 'Confirmed', 'నిర్ధారించారు', 1);
SELECT cs_add_dictionary('CS_VERIFICATION_DECISION', 'CORRECTED', 'Corrected', 'సరిచేశారు', 2);
SELECT cs_add_dictionary('CS_VERIFICATION_DECISION', 'REPORTED', 'Reported (no prediction)', 'నివేదించారు', 3);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000011', 'CS_TASK_REASON', 'Inspection reason', 'తనిఖీ కారణం', 'dict_task_reason');
SELECT cs_add_dictionary('CS_TASK_REASON', 'DISPUTE', 'Farmer disagrees with prediction', 'అంచనాతో రైతు విభేదం', 1);
SELECT cs_add_dictionary('CS_TASK_REASON', 'LOW_CONFIDENCE', 'Low-confidence prediction', 'తక్కువ నమ్మకం అంచనా', 2);
SELECT cs_add_dictionary('CS_TASK_REASON', 'INSUFFICIENT_DATA', 'Insufficient satellite evidence', 'ఉపగ్రహ సమాచారం సరిపోదు', 3);
SELECT cs_add_dictionary('CS_TASK_REASON', 'STRESS_ALERT', 'Vegetation anomaly', 'పంట ఒత్తిడి సంకేతం', 4);
SELECT cs_add_dictionary('CS_TASK_REASON', 'RANDOM_AUDIT', 'Random audit', 'యాదృచ్ఛిక తనిఖీ', 5);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000012', 'CS_TASK_STATUS', 'Task status', 'పని స్థితి', 'dict_task_status');
SELECT cs_add_dictionary('CS_TASK_STATUS', 'OPEN', 'Open', 'తెరిచి ఉంది', 1);
SELECT cs_add_dictionary('CS_TASK_STATUS', 'ASSIGNED', 'Assigned', 'కేటాయించారు', 2);
SELECT cs_add_dictionary('CS_TASK_STATUS', 'INSPECTED', 'Inspected', 'తనిఖీ చేశారు', 3);
SELECT cs_add_dictionary('CS_TASK_STATUS', 'RESOLVED', 'Resolved', 'పరిష్కరించారు', 4);
SELECT cs_add_dictionary('CS_TASK_STATUS', 'CANCELLED', 'Cancelled', 'రద్దు', 5);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000013', 'CS_ALERT_STATUS', 'Stress alert status', 'హెచ్చరిక స్థితి', 'dict_alert_status');
SELECT cs_add_dictionary('CS_ALERT_STATUS', 'NEW', 'New', 'కొత్తది', 1);
SELECT cs_add_dictionary('CS_ALERT_STATUS', 'INSPECTION_ASSIGNED', 'Inspection assigned', 'తనిఖీ కేటాయించారు', 2);
SELECT cs_add_dictionary('CS_ALERT_STATUS', 'DISMISSED', 'Dismissed', 'తోసిపుచ్చారు', 3);
SELECT cs_add_dictionary('CS_ALERT_STATUS', 'CONFIRMED_ISSUE', 'Issue confirmed in field', 'క్షేత్రంలో నిర్ధారణ', 4);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000014', 'CS_SATELLITE_SOURCE', 'Satellite source', 'ఉపగ్రహం', 'dict_satellite_source');
SELECT cs_add_dictionary('CS_SATELLITE_SOURCE', 'S2_L2A', 'Sentinel-2 L2A (optical)', 'సెంటినెల్-2', 1);
SELECT cs_add_dictionary('CS_SATELLITE_SOURCE', 'S1_GRD', 'Sentinel-1 GRD (radar)', 'సెంటినెల్-1', 2);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000015', 'CS_JOB_TYPE', 'Processing job type', 'ప్రాసెసింగ్ రకం', 'dict_job_type');
SELECT cs_add_dictionary('CS_JOB_TYPE', 'PARCEL_IMPORT', 'Parcel import', 'సరిహద్దుల దిగుమతి', 1);
SELECT cs_add_dictionary('CS_JOB_TYPE', 'SCENE_INGEST', 'Satellite scene ingest', 'ఉపగ్రహ చిత్రాల దిగుమతి', 2);
SELECT cs_add_dictionary('CS_JOB_TYPE', 'FEATURE_EXTRACTION', 'Parcel feature extraction', 'లక్షణాల గణన', 3);
SELECT cs_add_dictionary('CS_JOB_TYPE', 'PREDICTION', 'Crop prediction', 'పంట అంచనా', 4);
SELECT cs_add_dictionary('CS_JOB_TYPE', 'STRESS_SCAN', 'Stress anomaly scan', 'ఒత్తిడి పరిశీలన', 5);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000016', 'CS_JOB_STATUS', 'Job status', 'పని స్థితి', 'dict_job_status');
SELECT cs_add_dictionary('CS_JOB_STATUS', 'QUEUED', 'Queued', 'వరుసలో', 1);
SELECT cs_add_dictionary('CS_JOB_STATUS', 'RUNNING', 'Running', 'నడుస్తోంది', 2);
SELECT cs_add_dictionary('CS_JOB_STATUS', 'SUCCEEDED', 'Succeeded', 'విజయవంతం', 3);
SELECT cs_add_dictionary('CS_JOB_STATUS', 'FAILED', 'Failed', 'విఫలం', 4);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000017', 'CS_LINK_SOURCE', 'Farmer-parcel link source', 'రైతు-భూమి అనుసంధానం', 'dict_link_source');
SELECT cs_add_dictionary('CS_LINK_SOURCE', 'REVENUE_RECORD', 'Revenue record (authorised)', 'రెవెన్యూ రికార్డు', 1);
SELECT cs_add_dictionary('CS_LINK_SOURCE', 'OFFICER_VERIFIED', 'Verified by officer', 'అధికారి ధృవీకరణ', 2);
SELECT cs_add_dictionary('CS_LINK_SOURCE', 'DEMO', 'Demo link', 'డెమో', 9);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000018', 'CS_CONSENT_PURPOSE', 'Consent purpose', 'అనుమతి ఉద్దేశ్యం', 'dict_consent_purpose');
SELECT cs_add_dictionary('CS_CONSENT_PURPOSE', 'PHOTO', 'Field photos', 'పొలం ఫోటోలు', 1);
SELECT cs_add_dictionary('CS_CONSENT_PURPOSE', 'LOCATION', 'GPS location', 'స్థాన సమాచారం', 2);
SELECT cs_add_dictionary('CS_CONSENT_PURPOSE', 'CROP_DATA', 'Crop data use for planning', 'పంట సమాచార వినియోగం', 3);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000019', 'CS_GEO_LEVEL', 'Geography level', 'భౌగోళిక స్థాయి', 'dict_geo_level');
SELECT cs_add_dictionary('CS_GEO_LEVEL', 'STATE', 'State', 'రాష్ట్రం', 1);
SELECT cs_add_dictionary('CS_GEO_LEVEL', 'DISTRICT', 'District', 'జిల్లా', 2);
SELECT cs_add_dictionary('CS_GEO_LEVEL', 'MANDAL', 'Mandal', 'మండలం', 3);
SELECT cs_add_dictionary('CS_GEO_LEVEL', 'VILLAGE', 'Village', 'గ్రామం', 4);
