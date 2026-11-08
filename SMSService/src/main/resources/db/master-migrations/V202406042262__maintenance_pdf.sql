CREATE TABLE maintenance_pdf
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    society_id       UUID                                    NOT NULL references society (id),
    html_content     VARCHAR,
    parameters       JSONB,
    sql_query        VARCHAR                                 NOT NULL,
    pdf_type_id      UUID                                    NOT NULL references dict_pdf_types (id),
    created_date     TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);