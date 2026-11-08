CREATE TABLE society
(
    id                         UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    title                      VARCHAR NOT NULL,
    date_of_registration       TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    active                     BOOLEAN DEFAULT true               NOT NULL
);

CREATE TABLE society_has_contact_address
(
    society_id          UUID                                NOT NULL,
    contact_address_id UUID                                NOT NULL,
    start_date         TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    end_date         TIMESTAMP,
    CONSTRAINT pk_society_has_address primary key (society_id, contact_address_id, start_date),
    CONSTRAINT fk_society_has_contact_address_society_id foreign key (society_id) references society (id),
    CONSTRAINT fk_society_has_address_address_id foreign key (contact_address_id) references contact_address (id)
);

CREATE TABLE society_has_contact_phone
(
    society_id        UUID                                NOT NULL,
    contact_phone_id UUID                                NOT NULL,
    start_date       TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    end_date         TIMESTAMP,
    CONSTRAINT pk_society_has_contact_phone primary key (society_id, contact_phone_id, start_date),
    CONSTRAINT fk_society_has_contact_phone_society_id foreign key (society_id) references society (id),
    CONSTRAINT fk_society_has_contact_phone_contact_phone_id foreign key (contact_phone_id) references contact_phone (id)
);

CREATE TABLE society_has_contact_email
(
    society_id        UUID                                NOT NULL,
    contact_email_id UUID                                NOT NULL,
    start_date       TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    end_date         TIMESTAMP,
    CONSTRAINT pk_society_has_contact_email primary key (society_id, contact_email_id, start_date),
    CONSTRAINT fk_society_has_contact_email_person_id foreign key (society_id) references society (id),
    CONSTRAINT fk_society_has_contact_email_contact_email_id foreign key (contact_email_id) references contact_email (id)
);

CREATE TABLE society_has_users
(
    society_id        UUID                                NOT NULL,
    user_role_id      UUID                                NOT NULL,
    created_date       TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_society_has_society_id foreign key (society_id) references society (id)
);

CREATE TABLE person
(
    id                         UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    title                      VARCHAR,
    first_name                 VARCHAR,
    last_name                  VARCHAR,
    middle_name                VARCHAR,
    date_of_birth              DATE,
    credentials                VARCHAR,
    dict_gender_id             UUID,
    suffix                     VARCHAR,
    dict_education_level_id    UUID,
    person_image              VARCHAR,
    dict_ethnicity_id          UUID,
    dict_race_id               UUID,
    dict_marital_status_id     UUID
);

CREATE TABLE users
(
    id                        UUID                    DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    person_id                 UUID           NOT NULL references person (id),
    username                  VARCHAR UNIQUE NOT NULL,
    active                    BOOLEAN                 default true,
    hash                      VARCHAR,
    secure                    VARCHAR,
    locked                    BOOLEAN        NOT NULL default false
);


CREATE TABLE person_has_contact_address
(
    person_id          UUID                                NOT NULL,
    contact_address_id UUID                                NOT NULL,
    start_date         TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    end_date           TIMESTAMP,
    CONSTRAINT pk_person_has_address primary key (person_id, contact_address_id, start_date),
    CONSTRAINT fk_person_has_address_person_id foreign key (person_id) references person (id),
    CONSTRAINT fk_person_has_address_address_id foreign key (contact_address_id) references contact_address (id)
);


CREATE TABLE person_has_contact_phone
(
    person_id        UUID                                NOT NULL,
    contact_phone_id UUID                                NOT NULL,
    start_date       TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    end_date         TIMESTAMP,
    CONSTRAINT pk_person_has_contact_phone primary key (person_id, contact_phone_id, start_date),
    CONSTRAINT fk_person_has_contact_phone_person_id foreign key (person_id) references person (id),
    CONSTRAINT fk_person_has_contact_phone_contact_phone_id foreign key (contact_phone_id) references contact_phone (id)
);

CREATE TABLE person_has_contact_email
(
    person_id        UUID                                NOT NULL,
    contact_email_id UUID                                NOT NULL,
    start_date       TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    end_date         TIMESTAMP,
    CONSTRAINT pk_person_has_contact_email primary key (person_id, contact_email_id, start_date),
    CONSTRAINT fk_person_has_contact_email_person_id foreign key (person_id) references person (id),
    CONSTRAINT fk_person_has_contact_email_contact_email_id foreign key (contact_email_id) references contact_email (id)
);


CREATE TABLE user_role_reset_token
(
    id           UUID DEFAULT UUID_generate_v4() NOT NULL,
    user_role_id UUID                            NOT NULL,
    expires      TIMESTAMP                       NOT NULL,
    valid        bool                            NOT NULL,
    CONSTRAINT pk_user_role_reset_token_id PRIMARY KEY (id),
    CONSTRAINT fk_reset_token_user_role_id FOREIGN KEY (user_role_id) REFERENCES users (id)
);

CREATE TABLE tenant
(
    id                 UUID DEFAULT UUID_generate_v4() NOT NULL primary key,
    code               varchar                         not null,
    entry_name         varchar,
    display_name       varchar,
    contact_address_id uuid references contact_address (id),
    CONSTRAINT unq_tenant_code_type UNIQUE (code)
);

CREATE TABLE user_role_session
(
    id              UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    tenant_id       UUID                            not null,
    user_role_id    UUID                            NOT NULL REFERENCES users (id),
    session_token   VARCHAR                         NOT NULL,
    refresh_token   VARCHAR                         NOT NULL,
    session_expires TIMESTAMP(0)                    NOT NULL,
    refresh_expires TIMESTAMP(0)                    NOT NULL,
    "valid"         BOOLEAN
);

create table session_audit
(
    session_id   UUID                                NOT NULL REFERENCES user_role_session (id),
    tenant_id    UUID                                NOT NULL REFERENCES tenant (id),
    user_role_id UUID                                NOT NULL REFERENCES users (id),
    route        varchar,
    request_date timestamp DEFAULT current_timestamp NOT NULL,
    request      jsonb
);

CREATE TABLE user_login_token_session
(
    id                             UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    society_id                     UUID                            not null,
    contact_email_id               UUID                            NOT NULL references contact_email(id),
    contact_phone_id               UUID                            NOT NULL references contact_phone(id),
    dict_permission_group_id       UUID             NOT NULL,
    session_token                  VARCHAR                         NOT NULL,
    session_expires                TIMESTAMP(0)                    NOT NULL,
    is_registered                  BOOLEAN,
    "valid"                        BOOLEAN
);

CREATE TABLE password_reset_tokens (
    id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (username) REFERENCES users(username) ON DELETE CASCADE
);
