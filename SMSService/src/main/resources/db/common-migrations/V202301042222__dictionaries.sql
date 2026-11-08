CREATE
    EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE dictionary_type
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    code             VARCHAR                                 NOT NULL UNIQUE,
    description      VARCHAR                                 NOT NULL,
    display_name     VARCHAR,
    created_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
    system_generated BOOLEAN                                 NOT NULL,
    start_date       DATE         DEFAULT current_date,
    end_date         DATE,
    table_name       varchar                                 not null
);

CREATE TABLE "dictionary"
(
    id                   UUID    DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    code                 VARCHAR                            NOT NULL,
    description          VARCHAR                            NOT NULL,
    display_name         VARCHAR                            NOT NULL,
    dictionary_type_id   UUID                               NOT NULL references dictionary_type (id),
    active               BOOLEAN DEFAULT true               NOT NULL,
    inactivate_date      TIMESTAMP,
    CONSTRAINT unq_code_type UNIQUE (dictionary_type_id, code)
);

