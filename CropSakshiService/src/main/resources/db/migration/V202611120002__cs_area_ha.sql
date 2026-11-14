-- Area in hectares on the spheroid: the same sum the land_parcel trigger stores in area_ha, available to typed Slick
-- queries (as PostGis.areaHa) for districts, mandals and villages, which keep no area column.
CREATE OR REPLACE FUNCTION cs_area_ha(g geometry) RETURNS numeric
    LANGUAGE sql IMMUTABLE PARALLEL SAFE AS
$$ SELECT (ST_Area(g::geography) / 10000.0)::numeric $$;
