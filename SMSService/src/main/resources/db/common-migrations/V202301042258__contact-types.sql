INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('52453039-8c02-4aa1-ae35-28ec11bac113', 'WM_ADDRESS', 'Address Types', 'Address Types', true,
        'dict_address_type');

create table dict_address_type
( 
id UUID primary key,
    CONSTRAINT dictionary_type_dict_address_type CHECK (dictionary_type_id = '52453039-8c02-4aa1-ae35-28ec11bac113')
)
    INHERITS (dictionary);

INSERT INTO public.dict_address_type (id, code, description, display_name, dictionary_type_id, active) VALUES ('0f3aa1f8-37e6-47b5-b8c8-a25a0789b7be', 'WM_HOME_ADDRESS', 'Home Address', 'Home Address', '52453039-8c02-4aa1-ae35-28ec11bac113', 'True');
INSERT INTO public.dict_address_type (id, code, description, display_name, dictionary_type_id, active) VALUES ('60294c0e-6232-4f72-8467-8b91a6026591', 'WM_WORK_ADDRESS', 'Work Address', 'Work Address', '52453039-8c02-4aa1-ae35-28ec11bac113', 'True');


-- Contact Phone

INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('116a0252-0c1d-4c3d-b07c-5573999b157a', 'WM_CONTACT_PHONE', 'Phone Number Type', 'Phone Number Type', true,
        'dict_phone_type');

create table dict_phone_type
( 
id UUID primary key,
    CONSTRAINT dictionary_type_dict_phone_type CHECK (dictionary_type_id = '116a0252-0c1d-4c3d-b07c-5573999b157a')
)
    INHERITS (dictionary);



INSERT INTO public.dict_phone_type (id, code, description, display_name, dictionary_type_id, active) VALUES ('73a12d76-bd0d-48d2-8e1c-854c19e4e3df', 'WM_HOME_PHONE', 'Home Phone', 'Home Phone', '116a0252-0c1d-4c3d-b07c-5573999b157a', 'True');
INSERT INTO public.dict_phone_type (id, code, description, display_name, dictionary_type_id, active) VALUES ('8dd32449-29c4-4603-9c57-0bea636ec752', 'WM_WORK_PHONE', 'Work Phone', 'Work Phone', '116a0252-0c1d-4c3d-b07c-5573999b157a', 'True');
INSERT INTO public.dict_phone_type (id, code, description, display_name, dictionary_type_id, active) VALUES ('b94e8946-3189-4eea-a119-c2b1572b305d', 'WM_CELL_PHONE', 'Cell Phone', 'Cell Phone', '116a0252-0c1d-4c3d-b07c-5573999b157a', 'True');


-- Contact Email

INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('33953a18-a759-479a-bcbf-72630bbfeacd', 'WM_CONTACT_EMAIL', 'Email Type', 'Email Type', true,
        'dict_email_type');


create table dict_email_type
( 
id UUID primary key,
    CONSTRAINT dictionary_type_dict_email_type CHECK (dictionary_type_id = '33953a18-a759-479a-bcbf-72630bbfeacd')
)
    INHERITS (dictionary);
INSERT INTO public.dict_email_type (id, code, description, display_name, dictionary_type_id, active) VALUES ('ddedc22a-7181-43cd-8893-c0cbeac9b578', 'WM_WORK_EMAIL', 'Work Email', 'Work Email', '33953a18-a759-479a-bcbf-72630bbfeacd', 'True');
INSERT INTO public.dict_email_type (id, code, description, display_name, dictionary_type_id, active) VALUES ('73d4c053-e3c6-42f4-afc8-064564c4bd84', 'WM_PERSONAL_EMAIL', 'Personal Email', 'Personal Email', '33953a18-a759-479a-bcbf-72630bbfeacd', 'True');


