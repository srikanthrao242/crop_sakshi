INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('f8014cff-783f-400f-8d5e-c7ff9ee2dc34', 'WM_ETHNICITY', 'Ethnicity', 'Ethnicity', true, 'dict_ethnicity');

create table dict_ethnicity
(
    id UUID primary key,
    CONSTRAINT dictionary_type_dict_ethnicity CHECK (dictionary_type_id = 'f8014cff-783f-400f-8d5e-c7ff9ee2dc34')
)
    INHERITS (dictionary);


INSERT INTO dict_ethnicity (id, code, description, display_name, active, dictionary_type_id)
VALUES ('069dd3c1-9869-43f6-8030-542a7979ac04', 'H', 'Hispanic or Latino', 'Hispanic or Latino', true, 'f8014cff-783f-400f-8d5e-c7ff9ee2dc34');

INSERT INTO dict_ethnicity (id, code, description, display_name, active, dictionary_type_id)
VALUES ('8d828316-e59c-4707-8a49-bbf97970d49e', 'N', 'Not hispanic or Latino', 'Not hispanic or Latino', true, 'f8014cff-783f-400f-8d5e-c7ff9ee2dc34');

INSERT INTO dict_ethnicity (id, code, description, display_name, active, dictionary_type_id)
VALUES ('767318f4-714f-4370-8bb9-e685436521f1', 'U', 'Unknown', 'Unknown', true, 'f8014cff-783f-400f-8d5e-c7ff9ee2dc34');