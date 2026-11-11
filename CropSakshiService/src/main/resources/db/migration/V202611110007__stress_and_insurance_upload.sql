-- Stress alerts now come from every satellite run (CropSakshiML stress.py). The same field, image and metric must not
-- alert twice when a run is repeated.
CREATE UNIQUE INDEX IF NOT EXISTS unq_crop_stress_alert_obs
    ON crop_stress_alert (parcel_id, season_id, observation_id, metric) WHERE observation_id IS NOT NULL;

-- Insurance declarations can be uploaded from the web (Insurance integrity page); the State Admin receives the file
-- from the insurer / scheme portal under the data agreement.
SELECT cs_grant('CS_STATE_ADMIN', ARRAY ['CS_IMPORT_DATA']);
