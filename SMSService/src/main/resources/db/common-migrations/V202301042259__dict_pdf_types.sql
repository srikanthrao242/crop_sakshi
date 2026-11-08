
INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('a05ea0cb-4e23-446f-8670-1f67132c9f08','WM_PDF_TYPES', 'PDF Types', 'PDF Types', true, 'dict_pdf_types');

create table dict_pdf_types
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_pdf_types CHECK (dictionary_type_id = 'a05ea0cb-4e23-446f-8670-1f67132c9f08')
)
    INHERITS (dictionary);



INSERT INTO dict_pdf_types (id, code, description, display_name, dictionary_type_id)
VALUES ('25631754-3cd4-4c2b-a6ee-0f2401842308', 'Monthly Invoice', 'Monthly Invoice', 'Monthly Invoice', 'a05ea0cb-4e23-446f-8670-1f67132c9f08');


INSERT INTO dict_pdf_types (id, code, description, display_name, dictionary_type_id)
VALUES ('6001ac67-02f1-42e4-9c33-eb9cdfe530a0', 'Monthly Maintenance', 'Monthly Maintenance', 'Monthly Maintenance', 'a05ea0cb-4e23-446f-8670-1f67132c9f08');