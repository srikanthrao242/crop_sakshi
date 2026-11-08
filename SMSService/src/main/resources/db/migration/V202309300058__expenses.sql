create table expenses
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    description      VARCHAR                                 not null,
    expenses_category    UUID 								 not null references dict_expenses_category_types (id),
    expenses_type    UUID 								     not null references dict_expenses_types (id),
    applies_to       UUID   							     not null references dict_applies_to_types (id),
    block_id         UUID                                    NULL,
    house_id         UUID                                    NULL,
    amount           DECIMAL                                 NOT NULL,
    active           BOOLEAN                                 default true NOT NULL,
    spend_date       DATE         DEFAULT CURRENT_DATE       NOT NULL,
    created_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);