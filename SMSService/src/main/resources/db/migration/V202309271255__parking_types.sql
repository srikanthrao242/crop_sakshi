
INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('54cdc5f4-a8de-4e91-9743-ee357f8545aa','WM_PARKING_TYPES', 'Parking Types', 'Parking Types', true, 'dict_parking_types');

create table dict_parking_types
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_gender CHECK (dictionary_type_id = '54cdc5f4-a8de-4e91-9743-ee357f8545aa')
)
    INHERITS (dictionary);



INSERT INTO dict_parking_types (id, code, description, display_name, dictionary_type_id)
VALUES ('bc2665e5-66ef-4320-a2a5-86a057acc9f5', 'CAR', 'Car', 'Car', '54cdc5f4-a8de-4e91-9743-ee357f8545aa');


INSERT INTO dict_parking_types (id, code, description, display_name, dictionary_type_id)
VALUES ('4c31c79f-30ec-4947-b654-f9dbd8a49a61', 'BIKE', 'Bike', 'Bike', '54cdc5f4-a8de-4e91-9743-ee357f8545aa');
