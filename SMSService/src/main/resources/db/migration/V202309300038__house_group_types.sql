INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('7bdbe02d-26f1-4aaa-b74a-3e8d4b20fa9d','WM_HOUSE_GROUP_TYPES', 'Flat Group Types', 'Flat Group Types', true, 'dict_house_group_types');

create table dict_house_group_types
(
id UUID primary key,
    CONSTRAINT dict_house_group_types CHECK (dictionary_type_id = '7bdbe02d-26f1-4aaa-b74a-3e8d4b20fa9d')
)
    INHERITS (dictionary);


INSERT INTO dict_house_group_types (id, code, description, display_name, dictionary_type_id)
VALUES ('734f5b11-16b1-4a3d-92af-28980d458abf', '0_TO_500', 'House in between 0 to 500 sq.feet', '0 to 500 sq feet', '7bdbe02d-26f1-4aaa-b74a-3e8d4b20fa9d');

INSERT INTO dict_house_group_types (id, code, description, display_name, dictionary_type_id)
VALUES ('6dacf25b-3c35-444a-bff3-d7c3dad5528a', '501_TO_1000', 'House in between 501 to 1000', '501 to 1000 sq feet', '7bdbe02d-26f1-4aaa-b74a-3e8d4b20fa9d');

INSERT INTO dict_house_group_types (id, code, description, display_name, dictionary_type_id)
VALUES ('5d8914b9-14c7-4299-81d1-5a04663e7efd', '1001_TO_1500', 'House in between 1001 to 1500', '1001 to 1500 sq feet', '7bdbe02d-26f1-4aaa-b74a-3e8d4b20fa9d');

INSERT INTO dict_house_group_types (id, code, description, display_name, dictionary_type_id)
VALUES ('957cca86-bdd4-4671-9a63-61997996c348', '1501_TO_2000', 'House in between 1501 to 2000', '1501 to 2000 sq feet', '7bdbe02d-26f1-4aaa-b74a-3e8d4b20fa9d');

INSERT INTO dict_house_group_types (id, code, description, display_name, dictionary_type_id)
VALUES ('536d602f-e18d-49ec-b8b9-92d779a1585c', '2001_TO_2500', 'House in between 2001 to 2500', '2001 to 2500 sq feet', '7bdbe02d-26f1-4aaa-b74a-3e8d4b20fa9d');

INSERT INTO dict_house_group_types (id, code, description, display_name, dictionary_type_id)
VALUES ('4f9ad631-465c-4c9f-880b-5bce1a1f8692', '2501_TO_3000', 'House in between 2501 to 3000', '2501 to 3000 sq feet', '7bdbe02d-26f1-4aaa-b74a-3e8d4b20fa9d');

INSERT INTO dict_house_group_types (id, code, description, display_name, dictionary_type_id)
VALUES ('3aac4055-edf3-4900-8de0-bd2d05b919b2', '3001_AND_ABOVE', 'House more than 3001', 'More than 3001 sq feet', '7bdbe02d-26f1-4aaa-b74a-3e8d4b20fa9d');