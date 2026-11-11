-- Procurement forecast: a normal harvest window per crop and season type, in days after the season start date.
-- A satellite harvest date outside the window (e.g. an early-season dip read as "harvest") is replaced by the
-- typical day, and so is a missing one (e.g. a crop verified by an officer on a field the model thought fallow).
-- Values are planning assumptions for Telangana Kharif (season starts 1 June) - replace with the department's calendar.
ALTER TABLE crop_yield_norm
    ADD COLUMN harvest_earliest_day integer,
    ADD COLUMN harvest_typical_day  integer,
    ADD COLUMN harvest_latest_day   integer,
    ADD CONSTRAINT chk_crop_yield_norm_harvest_window CHECK (
        harvest_typical_day IS NULL
        OR (harvest_earliest_day <= harvest_typical_day AND harvest_typical_day <= harvest_latest_day));

UPDATE crop_yield_norm n
SET harvest_earliest_day = v.e, harvest_typical_day = v.t, harvest_latest_day = v.l
FROM (VALUES ('PADDY', 110, 153, 200),   -- mid Sep .. mid Dec, typically early Nov
             ('MAIZE',  85, 122, 160),   -- late Aug .. early Nov, typically early Oct
             ('COTTON', 120, 167, 245))  -- Oct .. Jan (several pickings), typically mid Nov
         AS v(crop, e, t, l)
         JOIN dict_crop c ON c.code = v.crop
         JOIN dict_season_type s ON s.code = 'KHARIF'
WHERE n.dict_crop_id = c.id AND n.dict_season_type_id = s.id;
