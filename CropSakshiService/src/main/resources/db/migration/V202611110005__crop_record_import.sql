-- Past-season crop records (e.g. the department's crop booking / pahani crop entries for Kharif 2025-26), imported as
-- extra TRAINING LABELS for the crop classifier. They are not verifications: nobody from CropSakshi looked at the field,
-- so they rank below officer / supervisor evidence and above farmer self-reports, are used only when training asks for
-- them (--include-records), and never count toward the model's release gate (see train.py).
--   One row per survey number, season and crop; a field with several crops is used as a label only when one crop
--   covers >= 75% of the recorded area (a mixed field has a mixed satellite signal).
--   batch_id groups one upload so a wrong file can be withdrawn as a whole.

CREATE TABLE crop_record
(
    id               UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    parcel_id        UUID                                   NOT NULL REFERENCES land_parcel (id),
    season_id        UUID                                   NOT NULL REFERENCES crop_season (id),
    dict_crop_id     UUID                                   NOT NULL REFERENCES dict_crop (id),
    sown_area_ha     NUMERIC(12, 4) CHECK (sown_area_ha IS NULL OR sown_area_ha > 0),
    sowing_date      DATE,
    recorded_by_role VARCHAR(40),                            -- as written in the source, e.g. AEO, VRO
    source_reference VARCHAR(200)                           NOT NULL,
    batch_id         UUID                                   NOT NULL,
    imported_by      UUID                                   NOT NULL REFERENCES user_role (id),
    created_at       TIMESTAMPTZ DEFAULT now()              NOT NULL,
    updated_at       TIMESTAMPTZ
);
CREATE UNIQUE INDEX unq_crop_record ON crop_record (parcel_id, season_id, dict_crop_id);
CREATE INDEX idx_crop_record_season ON crop_record (season_id);
CREATE INDEX idx_crop_record_batch ON crop_record (batch_id);

SELECT cs_add_dictionary('CS_PERMISSION', 'CS_IMPORT_CROP_RECORD', 'Import past crop records (training labels)', NULL, 39);
SELECT cs_grant('CS_SYS_ADMIN', ARRAY ['CS_IMPORT_CROP_RECORD']);
SELECT cs_grant('CS_STATE_ADMIN', ARRAY ['CS_IMPORT_CROP_RECORD']);
