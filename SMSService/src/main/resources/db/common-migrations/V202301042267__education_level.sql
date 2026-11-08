INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('5f1452bc-b837-4ef7-b700-9fac7896e52d', 'WM_EDUCATION_LEVEL', 'Education Level', 'Education Level', true,
        'dict_education_level');

create table dict_education_level
( 
id UUID primary key,
    CONSTRAINT dictionary_type_dict_education_level CHECK (dictionary_type_id = '5f1452bc-b837-4ef7-b700-9fac7896e52d')
)
    INHERITS (dictionary);

INSERT INTO public.dict_education_level (id, code, description, display_name, dictionary_type_id, active) VALUES ('af2d5a88-713b-441f-8734-70c289e8d3ab', 'WM_HIGH_SCHOOL', 'High School - Did Not Graduate', 'High School - Did Not Graduate', '5f1452bc-b837-4ef7-b700-9fac7896e52d', 'True');
INSERT INTO public.dict_education_level (id, code, description, display_name, dictionary_type_id, active) VALUES ('d6736f19-c3f3-4c84-b3b5-045243b09ea9', 'WM_HIGH_SCHOOL_GRADUATE', 'High School Graduate', 'High School Graduate', '5f1452bc-b837-4ef7-b700-9fac7896e52d', 'True');
INSERT INTO public.dict_education_level (id, code, description, display_name, dictionary_type_id, active) VALUES ('64a943fc-c403-4e12-a18b-016c00a597a0', 'WM_ONE_YEAR_COLLEGE', 'One year College', 'One year College', '5f1452bc-b837-4ef7-b700-9fac7896e52d', 'True');
INSERT INTO public.dict_education_level (id, code, description, display_name, dictionary_type_id, active) VALUES ('d7db9ed7-1e4c-4734-9b1b-0942e18edb98', 'WM_TWO_YEARS_COLLEGE', 'Two Years College', 'Two Years College', '5f1452bc-b837-4ef7-b700-9fac7896e52d', 'True');
INSERT INTO public.dict_education_level (id, code, description, display_name, dictionary_type_id, active) VALUES ('f2604c7d-ee99-414e-965c-cdcbb3fabe12', 'WM_ASSOCIATE_DEGREE', 'Associate Degree', 'Associate Degree', '5f1452bc-b837-4ef7-b700-9fac7896e52d', 'True');
INSERT INTO public.dict_education_level (id, code, description, display_name, dictionary_type_id, active) VALUES ('a50e014c-7172-4eae-b548-de612ebc0e95', 'WM_BACHELORS_DEGREE', 'Bachelor’s Degree', 'Bachelor’s Degree', '5f1452bc-b837-4ef7-b700-9fac7896e52d', 'True');
INSERT INTO public.dict_education_level (id, code, description, display_name, dictionary_type_id, active) VALUES ('5cdab745-4cf3-48cf-ac18-55f473458b32', 'WM_MASTERS_DEGREE', 'Master’s Degree', 'Master’s Degree', '5f1452bc-b837-4ef7-b700-9fac7896e52d', 'True');
INSERT INTO public.dict_education_level (id, code, description, display_name, dictionary_type_id, active) VALUES ('f5e4edd1-33af-4b4e-9bb0-efc33582696d', 'WM_PROFESSIONAL_DEGREE', 'Professional Degree', 'Professional Degree', '5f1452bc-b837-4ef7-b700-9fac7896e52d', 'True');
INSERT INTO public.dict_education_level (id, code, description, display_name, dictionary_type_id, active) VALUES ('dfb6f46d-b467-471a-b293-d440a32f5843', 'WM_DOCTORATE_DEGREE', 'Doctorate Degree', 'Doctorate Degree', '5f1452bc-b837-4ef7-b700-9fac7896e52d', 'True');