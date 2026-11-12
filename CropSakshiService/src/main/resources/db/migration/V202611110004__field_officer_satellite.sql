-- Field officers (AEOs) inspect the fields the satellite is unsure about and explain the result to farmers, so they
-- need to see the evidence: the NDVI and radar curves and the model's reasoning in the parcel panel.
-- The series endpoint is still limited to parcels in the officer's own villages (MlRepository.requireParcels).
SELECT cs_grant('CS_FIELD_OFFICER', ARRAY ['CS_VIEW_SATELLITE']);
