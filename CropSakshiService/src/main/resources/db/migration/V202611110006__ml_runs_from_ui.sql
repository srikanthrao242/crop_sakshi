-- Start satellite updates and model training from the web (Processing jobs page) instead of the command line.
-- The backend forwards the request to the geo/ML service; who pressed the button is recorded in the audit log.
SELECT cs_add_dictionary('CS_PERMISSION', code, name, NULL, ord::int)
FROM (VALUES ('CS_RUN_SATELLITE', 'Start a satellite update (imagery + predictions)', 40),
             ('CS_TRAIN_MODEL', 'Train a crop model', 41)) AS p(code, name, ord);

SELECT cs_grant('CS_SYS_ADMIN', ARRAY ['CS_RUN_SATELLITE', 'CS_TRAIN_MODEL']);
SELECT cs_grant('CS_STATE_ADMIN', ARRAY ['CS_RUN_SATELLITE', 'CS_TRAIN_MODEL', 'CS_VIEW_SATELLITE']);
SELECT cs_grant('CS_DISTRICT_OFFICER', ARRAY ['CS_RUN_SATELLITE']);
