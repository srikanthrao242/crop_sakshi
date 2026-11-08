-- Verification events, inspection tasks, photos, stress alerts, jobs and audit.

-- Append-only evidence from farmers, field officers and supervisors.
CREATE TABLE crop_verification
(
    id                            UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    parcel_id                     UUID                                   NOT NULL REFERENCES land_parcel (id),
    season_id                     UUID                                   NOT NULL REFERENCES crop_season (id),
    prediction_id                 UUID REFERENCES crop_prediction (id),
    task_id                       UUID,
    dict_evidence_source_id       UUID                                   NOT NULL REFERENCES dict_evidence_source (id),
    dict_verification_decision_id UUID                                   NOT NULL REFERENCES dict_verification_decision (id),
    dict_crop_id                  UUID                                   NOT NULL REFERENCES dict_crop (id),
    sown_area_ha                  NUMERIC(12, 4),
    verified_by                   UUID                                   NOT NULL REFERENCES user_role (id),
    notes                         VARCHAR,
    location                      geometry(Point, 4326),
    gps_accuracy_m                NUMERIC(8, 2),
    captured_at                   TIMESTAMPTZ,                           -- device time of observation
    uploaded_at                   TIMESTAMPTZ DEFAULT now()              NOT NULL,
    idempotency_key               VARCHAR UNIQUE,
    created_at                    TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_crop_verification_parcel_season ON crop_verification (parcel_id, season_id, created_at DESC);

CREATE TABLE inspection_task
(
    id                  UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    parcel_id           UUID                                   NOT NULL REFERENCES land_parcel (id),
    season_id           UUID                                   NOT NULL REFERENCES crop_season (id),
    dict_task_reason_id UUID                                   NOT NULL REFERENCES dict_task_reason (id),
    dict_task_status_id UUID                                   NOT NULL REFERENCES dict_task_status (id),
    prediction_id       UUID REFERENCES crop_prediction (id),
    trigger_verification_id UUID REFERENCES crop_verification (id),
    assigned_to         UUID REFERENCES user_role (id),
    assigned_by         UUID REFERENCES user_role (id),
    due_date            DATE,
    priority            INT         DEFAULT 3                  NOT NULL,
    resolution_crop_id  UUID REFERENCES dict_crop (id),
    resolution_note     VARCHAR,
    resolved_by         UUID REFERENCES user_role (id),
    resolved_at         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ DEFAULT now()              NOT NULL,
    updated_at          TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_inspection_task_assigned ON inspection_task (assigned_to, dict_task_status_id);
CREATE INDEX idx_inspection_task_parcel ON inspection_task (parcel_id, season_id);
-- Only one open task per parcel/season/reason.
CREATE UNIQUE INDEX unq_open_task ON inspection_task (parcel_id, season_id, dict_task_reason_id)
    WHERE resolved_at IS NULL;

ALTER TABLE crop_verification
    ADD CONSTRAINT fk_crop_verification_task FOREIGN KEY (task_id) REFERENCES inspection_task (id);

-- Photos live in object storage; only metadata here. Access via expiring links.
CREATE TABLE field_photo
(
    id              UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    verification_id UUID REFERENCES crop_verification (id),
    parcel_id       UUID                                   NOT NULL REFERENCES land_parcel (id),
    object_key      VARCHAR                                NOT NULL UNIQUE,
    content_type    VARCHAR                                NOT NULL,
    size_bytes      BIGINT,
    sha256          VARCHAR,
    location        geometry(Point, 4326),
    gps_accuracy_m  NUMERIC(8, 2),
    captured_at     TIMESTAMPTZ,
    uploaded_by     UUID                                   NOT NULL REFERENCES user_role (id),
    consent_id      UUID REFERENCES consent (id),
    created_at      TIMESTAMPTZ DEFAULT now()              NOT NULL
);

-- Vegetation/radar anomaly flag for inspection. NOT a disease diagnosis.
CREATE TABLE crop_stress_alert
(
    id                   UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    parcel_id            UUID                                   NOT NULL REFERENCES land_parcel (id),
    season_id            UUID                                   NOT NULL REFERENCES crop_season (id),
    observation_id       UUID REFERENCES satellite_observation (id),
    metric               VARCHAR                                NOT NULL, -- e.g. NDVI
    observed_value       NUMERIC(8, 4),
    expected_value       NUMERIC(8, 4),
    z_score              NUMERIC(8, 3),
    comparison_basis     VARCHAR,                                         -- own baseline / peer parcels
    dict_alert_status_id UUID                                   NOT NULL REFERENCES dict_alert_status (id),
    task_id              UUID REFERENCES inspection_task (id),
    is_illustrative      BOOLEAN     DEFAULT false              NOT NULL,
    created_at           TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_crop_stress_alert_parcel ON crop_stress_alert (parcel_id, season_id);

CREATE TABLE processing_job
(
    id                 UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    dict_job_type_id   UUID                                   NOT NULL REFERENCES dict_job_type (id),
    dict_job_status_id UUID                                   NOT NULL REFERENCES dict_job_status (id),
    params             JSONB,
    result             JSONB,
    error              VARCHAR,
    idempotency_key    VARCHAR UNIQUE,
    created_by         UUID REFERENCES user_role (id),
    created_at         TIMESTAMPTZ DEFAULT now()              NOT NULL,
    started_at         TIMESTAMPTZ,
    finished_at        TIMESTAMPTZ
);

ALTER TABLE land_parcel
    ADD CONSTRAINT fk_land_parcel_import_job FOREIGN KEY (import_job_id) REFERENCES processing_job (id);

CREATE TABLE audit_log
(
    id             UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    occurred_at    TIMESTAMPTZ DEFAULT now()              NOT NULL,
    actor_id       UUID REFERENCES user_role (id),
    action         VARCHAR                                NOT NULL,
    entity         VARCHAR                                NOT NULL,
    entity_id      UUID,
    detail         JSONB,
    correlation_id VARCHAR
);
CREATE INDEX idx_audit_log_entity ON audit_log (entity, entity_id);
CREATE INDEX idx_audit_log_time ON audit_log (occurred_at DESC);
