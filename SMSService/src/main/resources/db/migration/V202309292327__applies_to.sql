INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('faca4357-9db7-4c80-8083-63dd9a302ec3','WM_APPLIES_TO_TYPES', 'Applies To Types', 'Applies To Types', true, 'dict_applies_to_types');

create table dict_applies_to_types
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_gender CHECK (dictionary_type_id = 'faca4357-9db7-4c80-8083-63dd9a302ec3')
)
    INHERITS (dictionary);


INSERT INTO dict_applies_to_types (id, code, description, display_name, dictionary_type_id)
VALUES ('1d342bef-28ab-49e2-a4a2-a7de55f4e7f1', 'SOCIETY', 'Society', 'Society', 'faca4357-9db7-4c80-8083-63dd9a302ec3');

INSERT INTO dict_applies_to_types (id, code, description, display_name, dictionary_type_id)
VALUES ('66a3a625-6ea8-4aec-b125-2d265fad98c7', 'BLOCK', 'Block', 'Block', 'faca4357-9db7-4c80-8083-63dd9a302ec3');

INSERT INTO dict_applies_to_types (id, code, description, display_name, dictionary_type_id)
VALUES ('c281621e-7982-482e-a38c-f60a455afec6', 'HOUSE', 'House', 'House', 'faca4357-9db7-4c80-8083-63dd9a302ec3');
