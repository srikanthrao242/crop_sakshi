-- Where a district / mandal outline came from: UPLOADED (an official boundary file) or DERIVED (union of its villages,
-- built by geography/boundaries/rebuild). Village boundaries are always uploaded. NULL = no outline.
ALTER TABLE district ADD COLUMN boundary_source VARCHAR CHECK (boundary_source IN ('UPLOADED', 'DERIVED'));
ALTER TABLE mandal ADD COLUMN boundary_source VARCHAR CHECK (boundary_source IN ('UPLOADED', 'DERIVED'));
ALTER TABLE district ADD COLUMN updated_at TIMESTAMPTZ;
ALTER TABLE mandal ADD COLUMN updated_at TIMESTAMPTZ;
ALTER TABLE village ADD COLUMN updated_at TIMESTAMPTZ;

UPDATE district SET boundary_source = 'UPLOADED' WHERE geom IS NOT NULL;
UPDATE mandal SET boundary_source = 'UPLOADED' WHERE geom IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_district_name ON district (lower(name));
CREATE INDEX IF NOT EXISTS idx_mandal_name ON mandal (lower(name));
CREATE INDEX IF NOT EXISTS idx_village_name ON village (lower(name));
