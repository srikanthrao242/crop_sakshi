CREATE TABLE contact_address
(
    id                   UUID DEFAULT UUID_generate_v4() primary key,
    dict_address_type_id UUID    NOT NULL,
    street1              VARCHAR,
    street2              VARCHAR,
    city                 VARCHAR,
    dict_state_id        UUID,
    zip_code             VARCHAR,
    dict_country_id      UUID,
    is_primary           BOOLEAN not null
);


CREATE TABLE contact_phone
(
    id                 UUID DEFAULT UUID_generate_v4() primary key,
    dict_phone_type_id UUID    NOT NULL,
    phone              VARCHAR,
    is_primary         BOOLEAN not null

);

CREATE TABLE contact_email
(
    id                 UUID DEFAULT UUID_generate_v4() primary key,
    dict_email_type_id UUID    NOT NULL,
    email              VARCHAR,
    is_primary         BOOLEAN not null
);