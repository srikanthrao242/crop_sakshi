INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('d7c62f9d-c889-4f58-8395-5b915467d495', 'WM_RACE', 'Race', 'Race', true, 'dict_race');

create table dict_race
(
    id UUID primary key,
    CONSTRAINT dictionary_type_dict_race CHECK (dictionary_type_id = 'd7c62f9d-c889-4f58-8395-5b915467d495')
)
    INHERITS (dictionary);


INSERT INTO dict_race (id, code, description, display_name, active, dictionary_type_id)
VALUES ('be9f7be9-99bd-49e3-9924-21f58f43fe5a', '1002-5', 'Native American or Alaska Native', 'Native American or Alaska Native', true, 'd7c62f9d-c889-4f58-8395-5b915467d495');

INSERT INTO dict_race (id, code, description, display_name, active, dictionary_type_id)
VALUES ('04498219-f585-4abc-93a5-26d6b740be7b', '2028-9', 'Asian', 'Asian', true, 'd7c62f9d-c889-4f58-8395-5b915467d495');

INSERT INTO dict_race (id, code, description, display_name, active, dictionary_type_id)
VALUES ('a4694cd0-2c4f-4277-be92-ee936728755d', '2054-5', 'Black or African American', 'Black or African American', true, 'd7c62f9d-c889-4f58-8395-5b915467d495');

INSERT INTO dict_race (id, code, description, display_name, active, dictionary_type_id)
VALUES ('c3c5f58e-f53c-4ad6-ac17-ac58dc3ec2fd', '2076-8', 'Native Hawaiian or Pacific Islander', 'Native Hawaiian or Pacific Islander', true, 'd7c62f9d-c889-4f58-8395-5b915467d495');

INSERT INTO dict_race (id, code, description, display_name, active, dictionary_type_id)
VALUES ('a56e3a18-0699-4aff-b5e3-96214a5315e0', '2106-3', 'White', 'White', true, 'd7c62f9d-c889-4f58-8395-5b915467d495');

INSERT INTO dict_race (id, code, description, display_name, active, dictionary_type_id)
VALUES ('19799d8d-fa02-4445-ae7d-16a5c180bb63', '2131-1', 'Other Race', 'Other Race', true, 'd7c62f9d-c889-4f58-8395-5b915467d495');