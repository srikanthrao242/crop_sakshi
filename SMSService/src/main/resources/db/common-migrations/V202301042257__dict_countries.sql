INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('2fe3c06f-d72d-42a1-9bc8-4edf440f2647', 'WM_COUNTRIES', 'Country', 'Country', true, 'dict_countries');

create table dict_countries
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_countries CHECK (dictionary_type_id = '2fe3c06f-d72d-42a1-9bc8-4edf440f2647')
)
    INHERITS (dictionary);

INSERT INTO public.dict_countries (id, code, description, display_name, dictionary_type_id, active) VALUES ('57a1c627-59f9-486c-b709-c0ba2402e3a1', 'IN', 'India', 'India', '2fe3c06f-d72d-42a1-9bc8-4edf440f2647', 'True');