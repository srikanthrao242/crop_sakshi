-- Seasons, farmer crop bookings, satellite observations, parcel features, models and predictions.
-- Rule: farmer-reported, model-predicted and officer-verified crops are separate records; nothing overwrites another.

CREATE TABLE crop_season
(
    id                  UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    dict_season_type_id UUID                                   NOT NULL REFERENCES dict_season_type (id),
    agri_year           VARCHAR                                NOT NULL, -- e.g. 2026-27
    start_date          DATE                                   NOT NULL,
    end_date            DATE                                   NOT NULL,
    booking_open        BOOLEAN     DEFAULT true               NOT NULL,
    active              BOOLEAN     DEFAULT true               NOT NULL,
    created_at          TIMESTAMPTZ DEFAULT now()              NOT NULL,
    CONSTRAINT unq_crop_season UNIQUE (dict_season_type_id, agri_year)
);

-- A farmer (or officer on their behalf) reports what is sown on a parcel for a season.
-- New reports are appended; the latest non-superseded one is current.
CREATE TABLE crop_booking
(
    id                 UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    parcel_id          UUID                                   NOT NULL REFERENCES land_parcel (id),
    season_id          UUID                                   NOT NULL REFERENCES crop_season (id),
    farmer_id          UUID REFERENCES farmer (id),
    reported_by        UUID                                   NOT NULL REFERENCES user_role (id),
    sowing_date        DATE,
    dict_irrigation_id UUID REFERENCES dict_irrigation (id),
    notes              VARCHAR,
    superseded_by      UUID REFERENCES crop_booking (id),
    idempotency_key    VARCHAR UNIQUE,
    client_captured_at TIMESTAMPTZ,
    created_at         TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_crop_booking_parcel_season ON crop_booking (parcel_id, season_id);

-- Mixed cropping: one booking can carry several crops with their areas.
CREATE TABLE crop_booking_item
(
    id               UUID DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    crop_booking_id  UUID                            NOT NULL REFERENCES crop_booking (id),
    dict_crop_id     UUID                            NOT NULL REFERENCES dict_crop (id),
    area_ha          NUMERIC(12, 4)                  NOT NULL CHECK (area_ha > 0),
    is_intercrop     BOOLEAN DEFAULT false           NOT NULL
);
CREATE INDEX idx_crop_booking_item_booking ON crop_booking_item (crop_booking_id);

CREATE TABLE satellite_observation
(
    id                       UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    dict_satellite_source_id UUID                                   NOT NULL REFERENCES dict_satellite_source (id),
    scene_id                 VARCHAR                                NOT NULL UNIQUE,
    acquired_at              TIMESTAMPTZ                            NOT NULL,
    processed_at             TIMESTAMPTZ,
    cloud_cover_pct          NUMERIC(5, 2),
    footprint                geometry(MultiPolygon, 4326),
    asset_uri                VARCHAR,
    metadata                 JSONB,
    created_at               TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_satellite_observation_acquired ON satellite_observation (acquired_at);
CREATE INDEX idx_satellite_observation_footprint ON satellite_observation USING gist (footprint);

-- Parcel-level statistics for one observation (written by the Python geo service).
CREATE TABLE parcel_feature
(
    id               UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    parcel_id        UUID                                   NOT NULL REFERENCES land_parcel (id),
    observation_id   UUID                                   NOT NULL REFERENCES satellite_observation (id),
    valid_pixels     INT                                    NOT NULL,
    interior_pixels  INT,
    cloud_fraction   NUMERIC(5, 4),
    ndvi_mean        NUMERIC(6, 4),
    ndvi_median      NUMERIC(6, 4),
    ndvi_p10         NUMERIC(6, 4),
    ndvi_p90         NUMERIC(6, 4),
    ndvi_std         NUMERIC(6, 4),
    ndwi_mean        NUMERIC(6, 4),
    evi_mean         NUMERIC(6, 4),
    vv_mean_db       NUMERIC(7, 3),
    vh_mean_db       NUMERIC(7, 3),
    extra            JSONB,
    quality_ok       BOOLEAN                                NOT NULL,
    created_at       TIMESTAMPTZ DEFAULT now()              NOT NULL,
    CONSTRAINT unq_parcel_feature UNIQUE (parcel_id, observation_id)
);
CREATE INDEX idx_parcel_feature_parcel ON parcel_feature (parcel_id);

CREATE TABLE model_version
(
    id              UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    name            VARCHAR                                NOT NULL,
    version         VARCHAR                                NOT NULL,
    algorithm       VARCHAR                                NOT NULL,
    crop_classes    VARCHAR[]                              NOT NULL,
    trained_at      TIMESTAMPTZ,
    training_data   VARCHAR,
    metrics         JSONB,       -- per-class precision/recall/F1, macro-F1, holdout description
    is_experimental BOOLEAN     DEFAULT true               NOT NULL,
    artifact_uri    VARCHAR,
    created_at      TIMESTAMPTZ DEFAULT now()              NOT NULL,
    CONSTRAINT unq_model_version UNIQUE (name, version)
);

-- Every new inference creates a new row. Latest per (parcel, season) is "current".
CREATE TABLE crop_prediction
(
    id                        UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    parcel_id                 UUID                                   NOT NULL REFERENCES land_parcel (id),
    season_id                 UUID                                   NOT NULL REFERENCES crop_season (id),
    model_version_id          UUID                                   NOT NULL REFERENCES model_version (id),
    dict_crop_id              UUID REFERENCES dict_crop (id),        -- NULL when INSUFFICIENT_DATA
    confidence                NUMERIC(5, 4),
    probabilities             JSONB,                                 -- {"PADDY":0.71,"COTTON":0.18,...}
    dict_prediction_status_id UUID                                   NOT NULL REFERENCES dict_prediction_status (id),
    status_reason             VARCHAR,
    evidence_cutoff           DATE                                   NOT NULL,
    observation_count         INT         DEFAULT 0                  NOT NULL,
    valid_pixel_count         INT,
    is_illustrative           BOOLEAN     DEFAULT false              NOT NULL, -- demo-only, not from a validated model
    created_at                TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_crop_prediction_parcel_season ON crop_prediction (parcel_id, season_id, created_at DESC);
