CREATE TABLE account_holder_details
(
    id UUID NOT NULL,
    name  varchar NOT NULL,
    contact  varchar NOT NULL,
    type  varchar NOT NULL,
    account_type  varchar NOT NULL,
    reference_id  varchar NOT NULL,
    razor_contact_id  varchar NOT NULL,
    fund_account_id  varchar NOT NULL,
    notes  jsonb NULL,
    created_at  TIMESTAMP DEFAULT current_timestamp NOT NULL
);