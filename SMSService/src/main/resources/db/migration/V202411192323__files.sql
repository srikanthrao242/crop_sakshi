INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('b825bffb-c581-491e-9b24-aa80b314cf73', 'WM_VIEW_DOCUMENT', 'User View documents', 'User View documents', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');
INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('548f378b-e862-4a9b-a125-1c8d71ef5950', 'WM_EDIT_DOCUMENT', 'User Edit documents', 'User Edit documents', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');
INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('0ae8836b-17fb-4d98-a31a-3a492c810cf9', 'WM_CREATE_DOCUMENT', 'User create documents', 'User create documents', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');


INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES
    ('e555a9f6-9e4f-4c76-8fa9-ee1063b4766d', 'WM_DOC_STATUS_TYPE', 'Document status type', 'Document status type', true, 'dict_document_status_type');

CREATE TABLE dict_document_status_type
(
    id UUID PRIMARY KEY,
    CONSTRAINT dictionary_type_dict_document_status_type CHECK (dictionary_type_id = 'e555a9f6-9e4f-4c76-8fa9-ee1063b4766d')
) INHERITS (dictionary);

INSERT INTO dict_document_status_type (id, code, description, display_name, dictionary_type_id)
VALUES
    ('d2e0007e-19f4-4894-bcb5-f0b6c8905ae9', 'WM_DOC_PENDING', 'Document upload pending', 'Document upload pending', 'e555a9f6-9e4f-4c76-8fa9-ee1063b4766d'),
    ('4cd50031-8bbf-4748-a524-8be6a6505310', 'WM_DOC_COMPLETED', 'Document upload completed', 'Document upload complement', 'e555a9f6-9e4f-4c76-8fa9-ee1063b4766d'),
    ('92161e4c-f2ff-44a5-8324-94ba32f82d85', 'WM_DOC_ERROR', 'Document upload error', 'Document upload error', 'e555a9f6-9e4f-4c76-8fa9-ee1063b4766d');

-- Files table
CREATE TABLE files (
    file_id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    file_name TEXT NOT NULL,
    displayName TEXT NOT NULL,
    title TEXT NOT NULL,
    active BOOLEAN NOT NULL,
    status UUID NOT NULL REFERENCES dict_document_status_type(id),
    owner_id UUID NOT NULL REFERENCES user_role(id) ON DELETE CASCADE,
    total_chunks INT NOT NULL,
    created_at TIMESTAMP DEFAULT now()
);

-- File chunks table
CREATE TABLE file_chunks (
    chunk_id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    file_id UUID NOT NULL REFERENCES files(file_id) ON DELETE CASCADE,
    chunk_number INT NOT NULL,
    chunk_data BYTEA NOT NULL,
    UNIQUE (file_id, chunk_number)
);

-- File permissions table
CREATE TABLE file_permissions (
    permission_id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    file_id UUID NOT NULL REFERENCES files(file_id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES user_role(id) ON DELETE CASCADE,
    access_level TEXT CHECK (access_level IN ('read', 'write', 'read_write')) NOT NULL,
    UNIQUE (file_id, user_id)
);