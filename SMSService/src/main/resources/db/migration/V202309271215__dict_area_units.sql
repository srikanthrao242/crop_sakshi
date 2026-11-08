
INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('7751b3e4-6500-45d0-bc39-69441dc7cbd3','WM_AREA_UNITS', 'Area Units', 'Area Units', true, 'dict_area_units');

create table dict_area_units
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_gender CHECK (dictionary_type_id = '7751b3e4-6500-45d0-bc39-69441dc7cbd3')
)
    INHERITS (dictionary);



INSERT INTO dict_area_units (id, code, description, display_name, dictionary_type_id)
VALUES ('10b63bde-b310-40e5-a9aa-ec24a5525267', 'SQ_FEET', 'Sq Feet', 'Sq Feet', '7751b3e4-6500-45d0-bc39-69441dc7cbd3');


INSERT INTO dict_area_units (id, code, description, display_name, dictionary_type_id)
VALUES ('63463c16-0514-4b69-bd22-95c498b7e3bf', 'SQ_YARDS', 'Sq Yards', 'Sq Yard', '7751b3e4-6500-45d0-bc39-69441dc7cbd3');
