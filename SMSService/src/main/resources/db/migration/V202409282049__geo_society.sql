CREATE
EXTENSION IF NOT EXISTS  postgis;

create table geo_fence
(
    id              UUID               DEFAULT UUID_generate_v4() NOT NULL primary key,
    created_at      TIMESTAMP not null DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP not null DEFAULT CURRENT_TIMESTAMP,
    created_by      UUID      NOT NULL REFERENCES user_role (id),
    updated_by      UUID      NOT NULL REFERENCES user_role (id),
    geo             geometry not null,
    active          BOOLEAN  not null
);