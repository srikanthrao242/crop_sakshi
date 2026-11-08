create table block_has_parking
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    block_id         UUID         NOT NULL,
    parking_type     UUID                                    NOT NULL REFERENCES dict_parking_types (id),
    number_of_parking  INT       NOT NULL DEFAULT 0                              ,
    active           BOOLEAN     NOT NULL default true,
    updated_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
    created_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);
