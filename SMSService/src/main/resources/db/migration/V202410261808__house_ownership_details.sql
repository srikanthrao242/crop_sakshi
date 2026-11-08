
INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('f2e1678e-b6e2-4796-9e5d-077d4fb5950c','WM_HOUSE_STATUS', 'House Status', 'House Status', true, 'dict_house_status');

create table dict_house_status
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_house_status CHECK (dictionary_type_id = 'f2e1678e-b6e2-4796-9e5d-077d4fb5950c')
)
    INHERITS (dictionary);



INSERT INTO dict_house_status (id, code, description, display_name, dictionary_type_id)
VALUES ('edc288c4-bec6-4803-8e9a-aa879a0b74be', 'OCCUPIED_BY_OWNER_FOR_RENT', 'Occupied by owner for rent', 'Occupied by owner for rent', 'f2e1678e-b6e2-4796-9e5d-077d4fb5950c');

INSERT INTO dict_house_status (id, code, description, display_name, dictionary_type_id)
VALUES ('af6e8947-31c2-4396-98eb-698008416bc9', 'OCCUPIED_BY_OWNER_FOR_SALE', 'Occupied by owner for sale', 'Occupied by owner for sale', 'f2e1678e-b6e2-4796-9e5d-077d4fb5950c');

INSERT INTO dict_house_status (id, code, description, display_name, dictionary_type_id)
VALUES ('89373433-fd9d-4400-b3bc-92bd6019eec9', 'OCCUPIED_BY_OWNER', 'Occupied by owner', 'Occupied by owner', 'f2e1678e-b6e2-4796-9e5d-077d4fb5950c');

INSERT INTO dict_house_status (id, code, description, display_name, dictionary_type_id)
VALUES ('1d91859d-2a93-4922-8b2e-e6156d6e6ef7', 'OCCUPIED_BY_TENANT', 'Occupied by tenant', 'Occupied by tenant', 'f2e1678e-b6e2-4796-9e5d-077d4fb5950c');

INSERT INTO dict_house_status (id, code, description, display_name, dictionary_type_id)
VALUES ('fecf59f9-3bf3-40ac-9a2c-5ffc74464103', 'VACANT_FOR_RENT', 'Vacant for rent', 'Vacant for rent', 'f2e1678e-b6e2-4796-9e5d-077d4fb5950c');

INSERT INTO dict_house_status (id, code, description, display_name, dictionary_type_id)
VALUES ('333a1575-0966-41df-87bd-3eca1696af91', 'VACANT_FOR_SALE', 'Vacant for sale', 'Vacant for sale', 'f2e1678e-b6e2-4796-9e5d-077d4fb5950c');

INSERT INTO dict_house_status (id, code, description, display_name, dictionary_type_id)
VALUES ('684cc1bc-7b96-4033-ac26-a81ed1a38ff3', 'NOT_FOR_RENT_OR_SALE', 'Not for rent or sale', 'Not for rent or sale', 'f2e1678e-b6e2-4796-9e5d-077d4fb5950c');


ALTER TABLE house ADD COLUMN dict_house_status_id UUID DEFAULT '89373433-fd9d-4400-b3bc-92bd6019eec9' NOT NULL  references dict_house_status (id);

CREATE TABLE house_ownership_history
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    house_id         UUID         NOT NULL REFERENCES house(id),
    owner_id         UUID         NOT NULL REFERENCES user_role(id),
    start_date       TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    end_date         TIMESTAMP,
    CONSTRAINT unique_house_owner UNIQUE (house_id, owner_id, start_date)
);


CREATE TABLE house_rental_details
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    house_id         UUID         NOT NULL REFERENCES house(id),
    rental_price     DECIMAL(10, 2) NOT NULL,
    available_from   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    lease_start_date TIMESTAMP NOT NULL,
    lease_end_date   TIMESTAMP,
    security_deposit DECIMAL(10, 2),
    tenant_id        UUID         REFERENCES user_role(id),  -- Current tenant
    created_date     TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE house_sales_details
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    house_id         UUID         NOT NULL REFERENCES house(id),
    available_from   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    sale_price       DECIMAL(10, 2) NULL,
    buyer_id         UUID         REFERENCES user_role(id),  -- Buyer information
    sale_date        TIMESTAMP NULL,
    created_date     TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);