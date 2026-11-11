-- The State Admin loads the master data from the web UI (geography, land parcels, official statistics),
-- so the state administrator group gets the import permissions previously held only by the ML operator / system admin.
SELECT cs_grant('CS_STATE_ADMIN', ARRAY ['CS_EDIT_GEOGRAPHY', 'CS_IMPORT_PARCEL', 'CS_IMPORT_DATA']);
