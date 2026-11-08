CREATE TABLE society_bank_account
(
    id                        UUID           NOT NULL PRIMARY KEY,
    bank_name                 VARCHAR        NOT NULL,
    account_number_encrypted  BYTEA          NOT NULL, -- Use encrypted data type
    ifsc_encrypted            BYTEA          NOT NULL, -- Use encrypted data type
    added_by                  UUID           NOT NULL REFERENCES user_role (id),
    updated_by                UUID           NOT NULL REFERENCES user_role (id),
    created_at                TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at                TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);
