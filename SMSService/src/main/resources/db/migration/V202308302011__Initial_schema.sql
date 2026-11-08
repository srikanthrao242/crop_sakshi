CREATE
    EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE permission_group_has_permission
(
    dict_permission_group_id UUID NOT NULL,
    dict_permission_id       UUID NOT NULL,
    start_date               TIMESTAMP DEFAULT CURRENT_DATE,
    end_date                 TIMESTAMP,
    CONSTRAINT pk_permission_group_has_permission PRIMARY KEY (dict_permission_group_id, dict_permission_id)
);

CREATE TABLE user_role
(
    id                        UUID           NOT NULL  primary key,
    username                  VARCHAR UNIQUE NOT NULL,
    dict_permission_group_id  UUID,
    person_id                 UUID           NOT NULL
);

create table configuration
(
    id                UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    conf_key          VARCHAR                         not null unique,
    value             VARCHAR,
    additional_fields JSONB
);

CREATE TABLE route_has_permission
(
    route              varchar not null,
    dict_permission_id UUID    not null
);


CREATE TABLE user_role_reset_token
(
    id           UUID DEFAULT UUID_generate_v4() NOT NULL,
    user_role_id UUID                            NOT NULL,
    expires      TIMESTAMP                       NOT NULL,
    valid        bool                            NOT NULL,
    CONSTRAINT pk_user_role_reset_token_id PRIMARY KEY (id),
    CONSTRAINT fk_reset_token_user_role_id FOREIGN KEY (user_role_id) REFERENCES user_role (id)
);


CREATE TABLE user_role_session
(
    id              UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    tenant_id       UUID                            not null,
    user_role_id    UUID                            NOT NULL REFERENCES user_role (id),
    session_token   VARCHAR                         NOT NULL,
    refresh_token   VARCHAR                         NOT NULL,
    session_expires TIMESTAMP(0)                    NOT NULL,
    refresh_expires TIMESTAMP(0)                    NOT NULL,
    "valid"         BOOLEAN
);


create table session_audit
(
    session_id   UUID                                NOT NULL REFERENCES user_role_session (id),
    tenant_id    UUID                                NOT NULL ,
    user_role_id UUID                                NOT NULL REFERENCES user_role (id),
    route        varchar,
    request_date timestamp DEFAULT current_timestamp NOT NULL,
    request      jsonb
);