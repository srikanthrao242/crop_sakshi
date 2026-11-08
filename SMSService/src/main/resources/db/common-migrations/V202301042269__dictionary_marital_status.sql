-- Marital Status --
INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('9b1cf44e-4595-4091-bef9-90be420d594b', 'WM_MARITAL_STATUS', 'Marital Status',
        'Marital Status', true, 'dict_marital_status');

create table dict_marital_status
(
    id UUID primary key,
    CONSTRAINT dictionary_type_dict_marital_status CHECK (dictionary_type_id = '9b1cf44e-4595-4091-bef9-90be420d594b')
)
    INHERITS (dictionary);

INSERT
INTO dict_marital_status (id, code, description, display_name, dictionary_type_id)
VALUES ('bc87a050-26b3-49d9-a3c0-2ed81a0f7d0f', 'WM_SINGLE', 'Single', 'Single', '9b1cf44e-4595-4091-bef9-90be420d594b');

INSERT
INTO dict_marital_status (id, code, description, display_name, dictionary_type_id)
VALUES ('9a212b26-7255-485d-b918-576e067c9168', 'WM_MARRIED', 'Married', 'Married', '9b1cf44e-4595-4091-bef9-90be420d594b');

INSERT
INTO dict_marital_status (id, code, description, display_name, dictionary_type_id)
VALUES ('6beac488-3824-4e01-8795-91dffbfe5810', 'WM_WIDOWED', 'Widowed', 'Widowed', '9b1cf44e-4595-4091-bef9-90be420d594b');

INSERT
INTO dict_marital_status (id, code, description, display_name, dictionary_type_id)
VALUES ('4e10bb2f-9be2-4564-b468-15400698187d', 'WM_SEPARATED', 'Separated', 'Separated', '9b1cf44e-4595-4091-bef9-90be420d594b');