create table blocks
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    name             VARCHAR                                 NOT NULL,
    number_of_houses  INT                                    NOT NULL,
    number_of_floors  INT                                     ,
    area             VARCHAR                                 NULL,
    area_units       UUID                                    references dict_area_units (id),
    active           BOOLEAN      default true,
    created_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);

create table floors
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    number           INT                                     NOT NULL,
    block_id         UUID                                    NOT NULL references blocks (id),
    active           BOOLEAN      default true,
    created_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);

create table house
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    name             VARCHAR                                 ,
    number 		     INT 								     not null,
    house_group      UUID   							     not null,
    floor            UUID                                    references floors (id),
    area             VARCHAR                                 NULL,
    area_units       UUID                                    references dict_area_units (id),
    block_id         UUID                                    references blocks (id),
    occupied_by      UUID								     references user_role(id),
    owner_id         UUID								     NOT NULL references user_role(id),
    active           BOOLEAN      default true,
    created_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);