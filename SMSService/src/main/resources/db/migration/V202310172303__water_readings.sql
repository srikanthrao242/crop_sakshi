create table water_readings
(
     id               UUID         DEFAULT UUID_generate_v4() NOT NULL,
     house_id         UUID         NOT NULL references house (id),
     "month"          INT          NOT NULL,
     "year"           INT          NOT NULL,
     reading          DECIMAL      DEFAULT 0 NOT NULL ,
     override_reading  DECIMAL     NULL,
     cost_per_ml      DECIMAL      ,
     updated_at       TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
     create_at        TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
     CONSTRAINT pk_water_readings primary key (id, house_id, "month", "year")
);

create table water_readings_settings
(
     id               UUID         DEFAULT UUID_generate_v4() NOT NULL,
     block_id         UUID         NOT NULL references blocks (id),
     house_id         UUID         NULL references house (id),
     "month"          INT          NOT NULL,
     "year"           INT          NOT NULL,
     cost_per_ml      DECIMAL      NOT NULL,
     updated_at       TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
     created_at       TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
     CONSTRAINT pk_water_readings_settings primary key (id, block_id, "month", "year")
);

create table house_maintenance_settings
(
     id               UUID         DEFAULT UUID_generate_v4() NOT NULL,
     block_id         UUID         NOT NULL references blocks (id),
     house_id         UUID         NULL references house (id),
     "month"          INT          NOT NULL,
     "year"           INT          NOT NULL,
     cost             DECIMAL      NOT NULL,
     dict_area_unit_id            UUID      NOT NULL references dict_area_units(id),
     updated_at       TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
     created_at       TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
     CONSTRAINT pk_house_maintenance_settings primary key (id, block_id, "month", "year")
);


INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('8da94144-fb38-4e2b-ae20-086d6c990e8c', 'WM_VIEW_HOUSE_SETTINGS', 'User can view House Maintenance Settings', 'User View House Maintenance Settings', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');
INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('d7787171-e317-4ed4-a6cf-78fd98cf45d6', 'WM_EDIT_HOUSE_SETTINGS', 'User can edit House Maintenance Settings', 'User Edit House Maintenance Settings', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');