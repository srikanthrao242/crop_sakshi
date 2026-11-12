-- Area-wide crop stress: most growing fields of one crop in a village fell together on the same clear image.
-- Field alerts (crop_stress_alert) deliberately ignore such shared dips; this records them once per village + crop + image.
-- No cause is stored or guessed: the officer notes what they found (dry spell, heavy rain, pest...) or dismisses it.
CREATE TABLE crop_area_alert
(
    id                   uuid PRIMARY KEY                  DEFAULT uuid_generate_v4(),
    village_id           uuid                     NOT NULL REFERENCES village (id),
    season_id            uuid                     NOT NULL REFERENCES crop_season (id),
    dict_crop_id         uuid                     NOT NULL REFERENCES dict_crop (id),
    observed_on          date                     NOT NULL,
    fields_seen          integer                  NOT NULL CHECK (fields_seen > 0),
    fields_dropped       integer                  NOT NULL CHECK (fields_dropped BETWEEN 0 AND fields_seen),
    median_before        numeric(6, 4),
    median_now           numeric(6, 4),
    comparison_basis     varchar(300),
    dict_alert_status_id uuid                     NOT NULL REFERENCES dict_alert_status (id),
    note                 varchar(500),
    actioned_by          uuid REFERENCES user_role (id),
    actioned_at          timestamp with time zone,
    created_at           timestamp with time zone NOT NULL DEFAULT now(),
    CONSTRAINT unq_crop_area_alert UNIQUE (village_id, season_id, dict_crop_id, observed_on)
);
CREATE INDEX idx_crop_area_alert_season ON crop_area_alert (season_id, village_id);
