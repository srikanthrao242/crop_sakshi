INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('f7f2b1b6-0e2c-401c-8b45-7468f1f16113','WM_GENDER', 'Gender', 'Gender', true, 'dict_gender');

create table dict_gender
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_gender CHECK (dictionary_type_id = 'f7f2b1b6-0e2c-401c-8b45-7468f1f16113')
)
    INHERITS (dictionary);



INSERT INTO dict_gender (id, code, description, display_name, dictionary_type_id)
VALUES ('d8521488-efaf-4bcb-aed9-86a87faeb4ae', 'Male', 'Male', 'Male', 'f7f2b1b6-0e2c-401c-8b45-7468f1f16113');


INSERT INTO dict_gender (id, code, description, display_name, dictionary_type_id)
VALUES ('13d03df3-f1a7-4e22-9870-9ba0ad9e03b5', 'Female', 'Female', 'Female', 'f7f2b1b6-0e2c-401c-8b45-7468f1f16113');



INSERT INTO dict_gender (id, code, description, display_name, dictionary_type_id)
VALUES ('eeb87a0d-3b57-4984-8a0c-0a16898f06fc', 'Unknown', 'Unknown', 'Unknown', 'f7f2b1b6-0e2c-401c-8b45-7468f1f16113');


INSERT INTO dict_gender (id, code, description, display_name, dictionary_type_id)
VALUES ('5c3ab64c-ef1b-47e3-b6e8-7899ea9e4bca', 'Transgender', 'Transgender', 'Transgender', 'f7f2b1b6-0e2c-401c-8b45-7468f1f16113');