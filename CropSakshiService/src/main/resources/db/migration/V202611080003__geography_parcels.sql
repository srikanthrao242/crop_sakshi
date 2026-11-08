-- Geography masters, land parcels, user geography scope, farmer-parcel links, consent.
-- All geometries are EPSG:4326. Areas are computed on the geography type (metres) and stored in hectares.

CREATE TABLE district
(
    id         UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    lgd_code   VARCHAR UNIQUE,
    name       VARCHAR                                NOT NULL,
    name_te    VARCHAR,
    geom       geometry(MultiPolygon, 4326),
    is_demo    BOOLEAN     DEFAULT false              NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()              NOT NULL
);

CREATE TABLE mandal
(
    id          UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    district_id UUID                                   NOT NULL REFERENCES district (id),
    lgd_code    VARCHAR UNIQUE,
    name        VARCHAR                                NOT NULL,
    name_te     VARCHAR,
    geom        geometry(MultiPolygon, 4326),
    is_demo     BOOLEAN     DEFAULT false              NOT NULL,
    created_at  TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_mandal_district ON mandal (district_id);

CREATE TABLE village
(
    id         UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    mandal_id  UUID                                   NOT NULL REFERENCES mandal (id),
    lgd_code   VARCHAR UNIQUE,
    name       VARCHAR                                NOT NULL,
    name_te    VARCHAR,
    geom       geometry(MultiPolygon, 4326),
    is_demo    BOOLEAN     DEFAULT false              NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_village_mandal ON village (mandal_id);
CREATE INDEX idx_village_geom ON village USING gist (geom);

-- A survey number is NOT globally unique: identity is (village, survey_number, subdivision, source_version).
CREATE TABLE land_parcel
(
    id                      UUID          DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    village_id              UUID                                     NOT NULL REFERENCES village (id),
    survey_number           VARCHAR                                  NOT NULL,
    subdivision             VARCHAR       DEFAULT ''                 NOT NULL,
    geom                    geometry(MultiPolygon, 4326),
    area_ha                 NUMERIC(12, 4),
    recorded_area_ha        NUMERIC(12, 4),
    dict_parcel_source_id   UUID                                     NOT NULL REFERENCES dict_parcel_source (id),
    dict_geometry_status_id UUID                                     NOT NULL REFERENCES dict_geometry_status (id),
    source_reference        VARCHAR,
    source_version          VARCHAR       DEFAULT 'v1'               NOT NULL,
    imported_at             TIMESTAMPTZ   DEFAULT now()              NOT NULL,
    import_job_id           UUID,
    active                  BOOLEAN       DEFAULT true               NOT NULL,
    created_at              TIMESTAMPTZ   DEFAULT now()              NOT NULL,
    updated_at              TIMESTAMPTZ   DEFAULT now()              NOT NULL,
    CONSTRAINT unq_parcel_identity UNIQUE (village_id, survey_number, subdivision, source_version)
);
CREATE INDEX idx_land_parcel_geom ON land_parcel USING gist (geom);
CREATE INDEX idx_land_parcel_village_survey ON land_parcel (village_id, survey_number);

-- Keep area_ha consistent with geometry.
CREATE OR REPLACE FUNCTION cs_parcel_area() RETURNS TRIGGER
    LANGUAGE plpgsql AS
$$
BEGIN
    IF NEW.geom IS NOT NULL THEN
        NEW.area_ha := round((ST_Area(NEW.geom::geography) / 10000.0)::numeric, 4);
    END IF;
    NEW.updated_at := now();
    RETURN NEW;
END;
$$;
CREATE TRIGGER trg_land_parcel_area
    BEFORE INSERT OR UPDATE OF geom
    ON land_parcel
    FOR EACH ROW
EXECUTE FUNCTION cs_parcel_area();

-- Geography scope of a user. Server filters every officer query by these rows.
-- STATE level: all ids NULL. DISTRICT: district_id set. MANDAL: mandal_id set. VILLAGE: village_id set.
CREATE TABLE user_geo_scope
(
    id               UUID DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    user_role_id     UUID                            NOT NULL REFERENCES user_role (id),
    dict_geo_level_id UUID                           NOT NULL REFERENCES dict_geo_level (id),
    district_id      UUID REFERENCES district (id),
    mandal_id        UUID REFERENCES mandal (id),
    village_id       UUID REFERENCES village (id)
);
CREATE INDEX idx_user_geo_scope_user ON user_geo_scope (user_role_id);

-- Resolve the set of villages a user may access.
CREATE OR REPLACE FUNCTION cs_user_village_ids(p_user_role_id UUID)
    RETURNS TABLE (village_id UUID)
    LANGUAGE sql
    STABLE AS
$$
SELECT v.id
FROM village v
         JOIN mandal m ON m.id = v.mandal_id
         JOIN user_geo_scope s ON s.user_role_id = p_user_role_id
         JOIN dict_geo_level l ON l.id = s.dict_geo_level_id
WHERE (l.code = 'STATE')
   OR (l.code = 'DISTRICT' AND m.district_id = s.district_id)
   OR (l.code = 'MANDAL' AND v.mandal_id = s.mandal_id)
   OR (l.code = 'VILLAGE' AND v.id = s.village_id);
$$;

CREATE TABLE farmer
(
    id           UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    person_id    UUID                                   NOT NULL UNIQUE REFERENCES person (id),
    user_role_id UUID UNIQUE REFERENCES user_role (id),
    village_id   UUID REFERENCES village (id),
    is_demo      BOOLEAN     DEFAULT false              NOT NULL,
    created_at   TIMESTAMPTZ DEFAULT now()              NOT NULL
);

-- Farmer-parcel linkage must come from an approved process; never inferred from phone number.
CREATE TABLE farmer_land_link
(
    id                  UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    farmer_id           UUID                                   NOT NULL REFERENCES farmer (id),
    parcel_id           UUID                                   NOT NULL REFERENCES land_parcel (id),
    dict_link_source_id UUID                                   NOT NULL REFERENCES dict_link_source (id),
    share_fraction      NUMERIC(5, 4),
    verified_by         UUID REFERENCES user_role (id),
    valid_from          DATE        DEFAULT current_date       NOT NULL,
    valid_to            DATE,
    created_at          TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_farmer_land_link_farmer ON farmer_land_link (farmer_id);
CREATE INDEX idx_farmer_land_link_parcel ON farmer_land_link (parcel_id);

CREATE TABLE consent
(
    id                      UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    person_id               UUID                                   NOT NULL REFERENCES person (id),
    dict_consent_purpose_id UUID                                   NOT NULL REFERENCES dict_consent_purpose (id),
    notice_version          VARCHAR                                NOT NULL,
    granted_at              TIMESTAMPTZ DEFAULT now()              NOT NULL,
    revoked_at              TIMESTAMPTZ
);
CREATE INDEX idx_consent_person ON consent (person_id);
