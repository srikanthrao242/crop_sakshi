INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('954021e4-1bbb-4db3-83cc-bacb1363a3ce','WM_EXPENSES_TYPES', 'Expenses Types', 'Expenses Types', true, 'dict_expenses_types');

create table dict_expenses_types
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_gender CHECK (dictionary_type_id = '954021e4-1bbb-4db3-83cc-bacb1363a3ce')
)
    INHERITS (dictionary);


INSERT INTO dict_expenses_types (id, code, description, display_name, dictionary_type_id)
VALUES ('5e744849-dceb-4525-a660-db3804e2f695', 'MONTHLY', 'Monthly', 'Monthly', '954021e4-1bbb-4db3-83cc-bacb1363a3ce');

INSERT INTO dict_expenses_types (id, code, description, display_name, dictionary_type_id)
VALUES ('0d413795-3123-419a-a4ec-93c3c63d38fb', 'QUARTERLY', 'Quarterly', 'Quarterly', '954021e4-1bbb-4db3-83cc-bacb1363a3ce');

INSERT INTO dict_expenses_types (id, code, description, display_name, dictionary_type_id)
VALUES ('47e390d4-cdfa-4146-85dc-98a591ba805d', 'HALF_YEARLY', 'HalfYearly', 'HalfYearly', '954021e4-1bbb-4db3-83cc-bacb1363a3ce');

INSERT INTO dict_expenses_types (id, code, description, display_name, dictionary_type_id)
VALUES ('ca5f66a8-d276-410c-a9e2-b6e1a1b25c84', 'YEARLY', 'Yearly', 'Yearly', '954021e4-1bbb-4db3-83cc-bacb1363a3ce');

INSERT INTO dict_expenses_types (id, code, description, display_name, dictionary_type_id)
VALUES ('8e111bc9-d701-4119-9c37-0afc4dcb468f', 'ONE_TIME', 'OneTime', 'OneTime', '954021e4-1bbb-4db3-83cc-bacb1363a3ce');
