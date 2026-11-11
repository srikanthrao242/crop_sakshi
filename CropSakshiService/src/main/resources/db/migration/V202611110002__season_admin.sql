-- Step 5 of the deployment walkthrough: the State Admin creates a season and opens / closes crop booking from the UI.
-- A new season starts with booking CLOSED: the admin opens it when farmers should start reporting.

ALTER TABLE crop_season ALTER COLUMN booking_open SET DEFAULT false;
ALTER TABLE crop_season
    ADD COLUMN booking_opened_at TIMESTAMPTZ,
    ADD COLUMN booking_closed_at TIMESTAMPTZ,
    ADD COLUMN updated_at        TIMESTAMPTZ,
    ADD CONSTRAINT chk_crop_season_dates CHECK (end_date > start_date),
    ADD CONSTRAINT chk_crop_season_agri_year CHECK (agri_year ~ '^[0-9]{4}-[0-9]{2}$');
