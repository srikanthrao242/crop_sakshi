INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('ea412d11-6df2-45b0-a0ee-b52698873f41','WM_PARKING_SLOT_STATUS', 'Parking Slot Status', 'Parking Slot Status', true, 'dict_parking_status');

create table dict_parking_status
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_parking_status CHECK (dictionary_type_id = 'ea412d11-6df2-45b0-a0ee-b52698873f41')
)
    INHERITS (dictionary);


INSERT INTO dict_parking_status (id, code, description, display_name, dictionary_type_id)
VALUES ('256f9792-ee7b-4e57-85a1-b6bd648f73a0', 'OCCUPIED_BY_OWNER_FOR_RENT', 'Occupied by owner for rent', 'Occupied by owner for rent', 'ea412d11-6df2-45b0-a0ee-b52698873f41');

INSERT INTO dict_parking_status (id, code, description, display_name, dictionary_type_id)
VALUES ('e0bd9682-eab1-437e-9b2e-7e5cf9fa9b09', 'OCCUPIED_BY_OWNER_FOR_SALE', 'Occupied by owner for sale', 'Occupied by owner for sale', 'ea412d11-6df2-45b0-a0ee-b52698873f41');

INSERT INTO dict_parking_status (id, code, description, display_name, dictionary_type_id)
VALUES ('23797bd7-3245-4650-a044-a7e925a4a571', 'OCCUPIED_BY_OWNER', 'Occupied by owner', 'Occupied by owner', 'ea412d11-6df2-45b0-a0ee-b52698873f41');

INSERT INTO dict_parking_status (id, code, description, display_name, dictionary_type_id)
VALUES ('e75278cc-770e-4001-8f2c-ff015bb65b8f', 'OCCUPIED_BY_TENANT', 'Occupied by tenant', 'Occupied by tenant', 'ea412d11-6df2-45b0-a0ee-b52698873f41');

INSERT INTO dict_parking_status (id, code, description, display_name, dictionary_type_id)
VALUES ('190d0d86-6851-4719-99aa-7229b0718bcc', 'VACANT_FOR_RENT', 'Vacant for rent', 'Vacant for rent', 'ea412d11-6df2-45b0-a0ee-b52698873f41');

INSERT INTO dict_parking_status (id, code, description, display_name, dictionary_type_id)
VALUES ('20f8c6e8-7c80-4689-b228-567a78ed9508', 'VACANT_FOR_SALE', 'Vacant for sale', 'Vacant for sale', 'ea412d11-6df2-45b0-a0ee-b52698873f41');

INSERT INTO dict_parking_status (id, code, description, display_name, dictionary_type_id)
VALUES ('78ad4da2-0430-457e-b0b0-aec873bf9e53', 'NOT_FOR_RENT_OR_SALE', 'Not for rent or sale', 'Not for rent or sale', 'ea412d11-6df2-45b0-a0ee-b52698873f41');



CREATE TABLE parking
(
    id               UUID         DEFAULT UUID_generate_v4()  NOT NULL PRIMARY KEY,
    house_id         UUID                                     NOT NULL REFERENCES house (id),
    parking_slot     VARCHAR(50)                              NOT NULL, -- Slot number or identifier
    parking_type     UUID                                     REFERENCES dict_parking_types (id), -- e.g., Covered, Open, etc.
    vehicle_number   VARCHAR(20)                              NULL,     -- Vehicle's registration number (optional)
    owner_id         UUID                                     NOT NULL REFERENCES user_role (id), -- Owner of the parking space
    occupied_by      UUID                                     NOT NULL REFERENCES user_role (id), -- Owner of the parking space
    status           UUID                                     REFERENCES dict_parking_status (id), -- Rent, Occupied, or Sale
    active           BOOLEAN      DEFAULT true,              -- Status of the parking (active/inactive)
    updated_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
    created_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);
