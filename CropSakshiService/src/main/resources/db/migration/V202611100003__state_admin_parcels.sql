-- The State Admin loads the authorised cadastral (survey-number) file from the web UI, so may import OFFICIAL parcels.
SELECT cs_grant('CS_STATE_ADMIN', ARRAY ['CS_EDIT_PARCEL']);
