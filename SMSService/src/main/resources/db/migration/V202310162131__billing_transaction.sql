create table billing
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    description      VARCHAR                                 NOT NULL,
    house_id         UUID                                    NOT NULL references house (id),
    total_bill       DECIMAL                                 NOT NULL,
    year             INT                                 NOT NULL,
    month            INT                                 NOT NULL,
    date_time        TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);

create table "transaction"
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    billing_id       UUID                                    NOT NULL references billing (id),
    description      VARCHAR                                 NOT NULL,
    received         DECIMAL                                 NOT NULL,
    status           VARCHAR                                 NOT NULL,
    order_id         VARCHAR                                 ,
    payment_id       VARCHAR                                 ,
    pay_signature    VARCHAR                                 ,
    payout_id        VARCHAR                                 ,
    date_time        TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);

create table billing_status
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    billing_id       UUID                                    NOT NULL references billing (id),
    description      VARCHAR                                 NOT NULL,
    remaining_payment         DECIMAL                                 NOT NULL,
    total_received_payment    DECIMAL                                 NOT NULL,
    last_received_payment     DECIMAL                                 NOT NULL,
    updated_date_time        TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);

create table Invoices
(
	id UUID default UUID_generate_v4() not null primary key,
	total_monthly_expenses DECIMAL default 0 not null,
	total_monthly_bill DECIMAL default 0 not null,
	last_received_amount DECIMAL default 0 not null,
    year INT not null,
    month INT not null,
    remaining_amount DECIMAL default 0 not null,
    block_id         UUID                                    NOT NULL references blocks (id),
	date_time TIMESTAMP(0) default CURRENT_TIMESTAMP not null,
	active BOOLEAN not null default false
);