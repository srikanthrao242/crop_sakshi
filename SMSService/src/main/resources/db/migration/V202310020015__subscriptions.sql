create table subscriptions
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    display_name     VARCHAR                                 not null,
    description      VARCHAR                                 not null,
    subscription_category   UUID 						     not null references dict_expenses_category_types (id),
    subscription_type    UUID 								 not null references dict_expenses_types (id),
    amount           DECIMAL                                 NOT NULL,
    active           BOOLEAN                                 default true NOT NULL,
    valid_start       DATE         DEFAULT CURRENT_DATE       NOT NULL,
    valid_end         DATE         ,
    created_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);

create table house_has_subscriptions
(
    subscriptions_id  UUID       not null references subscriptions (id),
    house_id         UUID       not null references house (id),
    CONSTRAINT pk_house_has_subscriptions primary key (subscriptions_id, house_id)
);

create table floor_has_subscriptions
(
    subscriptions_id  UUID       not null references subscriptions (id),
    floor_id         UUID       not null references floors (id),
    distribute       BOOLEAN    DEFAULT false not null,
    CONSTRAINT pk_floor_has_subscriptions primary key (subscriptions_id, floor_id)
);

create table block_has_subscriptions
(
    subscriptions_id      UUID       not null references subscriptions (id),
    block_id         UUID       not null references blocks (id),
    distribute       BOOLEAN    DEFAULT false not null,
    CONSTRAINT pk_block_has_subscriptions primary key (subscriptions_id, block_id)
);