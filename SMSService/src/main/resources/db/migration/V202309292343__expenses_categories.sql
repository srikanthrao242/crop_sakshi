INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('eacdcaa9-1385-4525-959b-40c689a3c55e','WM_EXPENSES_CATEGORY_TYPES', 'Expenses Category Types', 'Expenses Category Types', true, 'dict_expenses_category_types');

create table dict_expenses_category_types
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_gender CHECK (dictionary_type_id = 'eacdcaa9-1385-4525-959b-40c689a3c55e')
)
    INHERITS (dictionary);


INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('614cbe67-c419-493d-9434-1f18c95b8ea3', 'MAINTENANCE', 'Maintenance', 'Maintenance', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('56504c37-7a34-456b-87b8-26863d09877a', 'WATER', 'Water', 'Water', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('80e6ce35-0d8a-41c2-ab90-fb4fbbcc5bfb', 'CLEANING', 'Cleaning', 'Cleaning', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('d85a373c-103e-4098-ad52-fdf604952dd0', 'GARBAGE', 'Garbage', 'Garbage', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('64d880b6-4a91-45bd-b92f-d397ae4d89bd', 'ELECTRICITY', 'Electricity', 'Electricity', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('730895fa-b0eb-4ae2-a3e2-e52677acd673', 'PLUMBING', 'Plumbing', 'Plumbing', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('cf3d5162-bde3-4a07-9809-2d1908e636c0', 'CIVIL', 'Civil', 'Civil', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('289ad703-7756-4631-b177-c9716423d692', 'DEVELOPMENT', 'Development', 'Development', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('6065b47d-437d-4d43-a563-437f1c7496b8', 'COSMETIC', 'Cosmetic', 'Cosmetic', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('f1fa2070-f0ef-4eeb-bdea-76eae118eb9c', 'WATCHMEN', 'Watchmen', 'Watchmen', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('497b11c7-3c0c-4ca0-98cf-5ad41776361d', 'LIFT', 'Lift', 'Lift', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('43cc0312-680a-40ed-a1ce-1a6f49e04478', 'EVENT', 'Event', 'Event', 'eacdcaa9-1385-4525-959b-40c689a3c55e');

INSERT INTO dict_expenses_category_types (id, code, description, display_name, dictionary_type_id)
VALUES ('3a3be302-0294-4e18-ad2f-fa4356bd3059', 'OTHERS', 'Others', 'Others', 'eacdcaa9-1385-4525-959b-40c689a3c55e');
