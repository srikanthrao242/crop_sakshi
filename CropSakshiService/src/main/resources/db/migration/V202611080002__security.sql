-- Users, roles (permission groups), permissions, sessions, OTP and geography scope.
-- Same model as water_measure: permissions and permission groups are dictionaries,
-- routes self-register their required permission codes in route_has_permission.

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000100', 'CS_PERMISSION_GROUP', 'Permission group (role)', 'పాత్ర', 'dict_permission_group');
SELECT cs_add_dictionary('CS_PERMISSION_GROUP', 'CS_SYS_ADMIN', 'System administrator', 'సిస్టమ్ నిర్వాహకుడు', 1);
SELECT cs_add_dictionary('CS_PERMISSION_GROUP', 'CS_STATE_ADMIN', 'State administrator', 'రాష్ట్ర నిర్వాహకుడు', 2);
SELECT cs_add_dictionary('CS_PERMISSION_GROUP', 'CS_DISTRICT_OFFICER', 'District agriculture officer', 'జిల్లా వ్యవసాయ అధికారి', 3);
SELECT cs_add_dictionary('CS_PERMISSION_GROUP', 'CS_MANDAL_OFFICER', 'Mandal agriculture officer', 'మండల వ్యవసాయ అధికారి', 4);
SELECT cs_add_dictionary('CS_PERMISSION_GROUP', 'CS_REVENUE_OFFICER', 'Revenue officer', 'రెవెన్యూ అధికారి', 5);
SELECT cs_add_dictionary('CS_PERMISSION_GROUP', 'CS_FIELD_OFFICER', 'Field officer (AEO)', 'క్షేత్ర అధికారి (AEO)', 6);
SELECT cs_add_dictionary('CS_PERMISSION_GROUP', 'CS_FARMER', 'Farmer', 'రైతు', 7);
SELECT cs_add_dictionary('CS_PERMISSION_GROUP', 'CS_SYS_OPERATOR', 'Data / ML operator', 'డేటా ఆపరేటర్', 8);

SELECT cs_create_dictionary('a1c0f0d0-0000-4000-8000-000000000101', 'CS_PERMISSION', 'Permission', 'అనుమతి', 'dict_permission');
SELECT cs_add_dictionary('CS_PERMISSION', code, name, NULL, ord::int)
FROM (VALUES ('CS_VIEW_DICTIONARY', 'View dictionaries', 1),
             ('CS_EDIT_DICTIONARY', 'Edit dictionaries', 2),
             ('CS_VIEW_USER', 'View users', 3),
             ('CS_EDIT_USER', 'Create / edit users', 4),
             ('CS_VIEW_PERMISSIONS', 'View roles and permissions', 5),
             ('CS_EDIT_PERMISSIONS', 'Edit roles and permissions', 6),
             ('CS_VIEW_GEOGRAPHY', 'View districts / mandals / villages', 7),
             ('CS_EDIT_GEOGRAPHY', 'Edit geography masters', 8),
             ('CS_VIEW_PARCEL', 'View parcels in scope', 9),
             ('CS_EDIT_PARCEL', 'Edit parcel attributes / geometry status', 10),
             ('CS_IMPORT_PARCEL', 'Import parcel geometry', 11),
             ('CS_VIEW_OWN_PARCEL', 'View own linked parcels (farmer)', 12),
             ('CS_EDIT_FARMER_LINK', 'Manage farmer-parcel links', 13),
             ('CS_VIEW_SEASON', 'View seasons', 14),
             ('CS_EDIT_SEASON', 'Configure seasons', 15),
             ('CS_CREATE_BOOKING', 'Report crop for a parcel', 16),
             ('CS_VIEW_BOOKING', 'View crop bookings in scope', 17),
             ('CS_VIEW_PREDICTION', 'View predictions and evidence', 18),
             ('CS_WRITE_PREDICTION', 'Write predictions (ML service)', 19),
             ('CS_VERIFY_OWN_CROP', 'Confirm / correct own parcel crop', 20),
             ('CS_INSPECT_PARCEL', 'Record field inspection', 21),
             ('CS_VIEW_TASK', 'View inspection tasks', 22),
             ('CS_ASSIGN_TASK', 'Create / assign inspection tasks', 23),
             ('CS_RESOLVE_DISPUTE', 'Resolve disputes', 24),
             ('CS_VIEW_DASHBOARD', 'View dashboard', 25),
             ('CS_VIEW_REPORTS', 'View reports', 26),
             ('CS_VIEW_STRESS', 'View crop-stress alerts', 27),
             ('CS_EDIT_STRESS', 'Act on crop-stress alerts', 28),
             ('CS_VIEW_SATELLITE', 'View satellite observations', 29),
             ('CS_MANAGE_JOBS', 'Create / inspect processing jobs', 30),
             ('CS_VIEW_AUDIT', 'View audit log', 31),
             ('CS_UPLOAD_PHOTO', 'Upload field photos', 32)) AS p(code, name, ord);

CREATE TABLE permission_group_has_permission
(
    dict_permission_group_id UUID NOT NULL REFERENCES dict_permission_group (id),
    dict_permission_id       UUID NOT NULL REFERENCES dict_permission (id),
    start_date               TIMESTAMP DEFAULT CURRENT_DATE,
    end_date                 TIMESTAMP,
    CONSTRAINT pk_permission_group_has_permission PRIMARY KEY (dict_permission_group_id, dict_permission_id)
);

CREATE TABLE route_has_permission
(
    route              VARCHAR NOT NULL,
    dict_permission_id UUID    NOT NULL REFERENCES dict_permission (id),
    CONSTRAINT pk_route_has_permission PRIMARY KEY (route, dict_permission_id)
);

CREATE TABLE person
(
    id                 UUID         DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    full_name          VARCHAR                                 NOT NULL,
    full_name_te       VARCHAR,
    phone              VARCHAR UNIQUE,
    email              VARCHAR,
    dict_gender_id     UUID REFERENCES dict_gender (id),
    preferred_language VARCHAR      DEFAULT 'te'               NOT NULL,
    created_at         TIMESTAMPTZ  DEFAULT now()              NOT NULL,
    updated_at         TIMESTAMPTZ  DEFAULT now()              NOT NULL
);

-- Login account. Officers/admins use username + password; farmers use phone + OTP (password_hash NULL).
CREATE TABLE user_role
(
    id                       UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    username                 VARCHAR UNIQUE                         NOT NULL,
    password_hash            VARCHAR,
    dict_permission_group_id UUID                                   NOT NULL REFERENCES dict_permission_group (id),
    person_id                UUID                                   NOT NULL REFERENCES person (id),
    active                   BOOLEAN     DEFAULT true               NOT NULL,
    last_login_at            TIMESTAMPTZ,
    created_at               TIMESTAMPTZ DEFAULT now()              NOT NULL
);

CREATE TABLE user_role_session
(
    id              UUID DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    user_role_id    UUID                            NOT NULL REFERENCES user_role (id),
    session_token   VARCHAR                         NOT NULL,
    refresh_token   VARCHAR                         NOT NULL,
    session_expires TIMESTAMPTZ                     NOT NULL,
    refresh_expires TIMESTAMPTZ                     NOT NULL,
    client          VARCHAR,
    valid           BOOLEAN DEFAULT true            NOT NULL,
    created_at      TIMESTAMPTZ DEFAULT now()       NOT NULL
);
CREATE INDEX idx_user_role_session_token ON user_role_session (session_token);
CREATE INDEX idx_user_role_session_refresh ON user_role_session (refresh_token);

-- One-time passwords for farmer phone login. Only a hash of the code is stored.
CREATE TABLE user_otp
(
    id         UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    phone      VARCHAR                                NOT NULL,
    code_hash  VARCHAR                                NOT NULL,
    expires_at TIMESTAMPTZ                            NOT NULL,
    attempts   INT         DEFAULT 0                  NOT NULL,
    consumed   BOOLEAN     DEFAULT false              NOT NULL,
    created_at TIMESTAMPTZ DEFAULT now()              NOT NULL
);
CREATE INDEX idx_user_otp_phone ON user_otp (phone, created_at DESC);

CREATE TABLE session_audit
(
    id           UUID        DEFAULT uuid_generate_v4() NOT NULL PRIMARY KEY,
    user_role_id UUID REFERENCES user_role (id),
    username     VARCHAR,
    event        VARCHAR                                NOT NULL, -- LOGIN, LOGIN_FAILED, OTP_SENT, LOGOUT, REFRESH
    detail       VARCHAR,
    occurred_at  TIMESTAMPTZ DEFAULT now()              NOT NULL
);

-- Helper to grant permissions to a group by code.
CREATE OR REPLACE FUNCTION cs_grant(p_group VARCHAR, p_permissions VARCHAR[])
    RETURNS VOID
    LANGUAGE sql AS
$$
INSERT INTO permission_group_has_permission (dict_permission_group_id, dict_permission_id)
SELECT g.id, p.id
FROM dict_permission_group g
         JOIN dict_permission p ON p.code = ANY (p_permissions)
WHERE g.code = p_group
ON CONFLICT DO NOTHING;
$$;

-- System admin: everything.
INSERT INTO permission_group_has_permission (dict_permission_group_id, dict_permission_id)
SELECT g.id, p.id
FROM dict_permission_group g
         CROSS JOIN dict_permission p
WHERE g.code = 'CS_SYS_ADMIN';

SELECT cs_grant('CS_STATE_ADMIN', ARRAY ['CS_VIEW_DICTIONARY','CS_VIEW_USER','CS_EDIT_USER','CS_VIEW_PERMISSIONS',
    'CS_VIEW_GEOGRAPHY','CS_VIEW_PARCEL','CS_VIEW_SEASON','CS_EDIT_SEASON','CS_VIEW_BOOKING','CS_VIEW_PREDICTION',
    'CS_VIEW_TASK','CS_ASSIGN_TASK','CS_RESOLVE_DISPUTE','CS_VIEW_DASHBOARD','CS_VIEW_REPORTS','CS_VIEW_STRESS',
    'CS_EDIT_STRESS','CS_VIEW_SATELLITE','CS_VIEW_AUDIT']);

SELECT cs_grant('CS_DISTRICT_OFFICER', ARRAY ['CS_VIEW_DICTIONARY','CS_VIEW_USER','CS_VIEW_GEOGRAPHY','CS_VIEW_PARCEL',
    'CS_VIEW_SEASON','CS_VIEW_BOOKING','CS_VIEW_PREDICTION','CS_VIEW_TASK','CS_ASSIGN_TASK','CS_RESOLVE_DISPUTE',
    'CS_VIEW_DASHBOARD','CS_VIEW_REPORTS','CS_VIEW_STRESS','CS_EDIT_STRESS','CS_VIEW_SATELLITE']);

SELECT cs_grant('CS_MANDAL_OFFICER', ARRAY ['CS_VIEW_DICTIONARY','CS_VIEW_USER','CS_EDIT_USER','CS_VIEW_GEOGRAPHY',
    'CS_VIEW_PARCEL','CS_EDIT_FARMER_LINK','CS_VIEW_SEASON','CS_VIEW_BOOKING','CS_CREATE_BOOKING','CS_VIEW_PREDICTION',
    'CS_VIEW_TASK','CS_ASSIGN_TASK','CS_RESOLVE_DISPUTE','CS_VIEW_DASHBOARD','CS_VIEW_REPORTS','CS_VIEW_STRESS',
    'CS_EDIT_STRESS','CS_VIEW_SATELLITE']);

SELECT cs_grant('CS_REVENUE_OFFICER', ARRAY ['CS_VIEW_DICTIONARY','CS_VIEW_GEOGRAPHY','CS_EDIT_GEOGRAPHY','CS_VIEW_PARCEL',
    'CS_EDIT_PARCEL','CS_IMPORT_PARCEL','CS_EDIT_FARMER_LINK','CS_VIEW_SEASON','CS_VIEW_DASHBOARD']);

SELECT cs_grant('CS_FIELD_OFFICER', ARRAY ['CS_VIEW_DICTIONARY','CS_VIEW_GEOGRAPHY','CS_VIEW_PARCEL','CS_VIEW_SEASON',
    'CS_VIEW_BOOKING','CS_CREATE_BOOKING','CS_VIEW_PREDICTION','CS_INSPECT_PARCEL','CS_VIEW_TASK','CS_VIEW_STRESS',
    'CS_UPLOAD_PHOTO']);

SELECT cs_grant('CS_FARMER', ARRAY ['CS_VIEW_DICTIONARY','CS_VIEW_OWN_PARCEL','CS_VIEW_SEASON','CS_CREATE_BOOKING',
    'CS_VERIFY_OWN_CROP','CS_UPLOAD_PHOTO']);

SELECT cs_grant('CS_SYS_OPERATOR', ARRAY ['CS_VIEW_DICTIONARY','CS_VIEW_GEOGRAPHY','CS_VIEW_PARCEL','CS_IMPORT_PARCEL',
    'CS_VIEW_SEASON','CS_VIEW_PREDICTION','CS_WRITE_PREDICTION','CS_VIEW_SATELLITE','CS_MANAGE_JOBS','CS_VIEW_STRESS',
    'CS_EDIT_STRESS']);
