INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('22bcd35f-682c-4b3b-ab51-0b4375bcc8ef', 'WM_VIEW_SCHEDULER', 'User View Scheduler', 'User View Scheduler', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');
INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('9e035592-231b-49c6-a5d4-410a234a90b5', 'WM_CREATE_SCHEDULER', 'User Create Scheduler', 'User Create Scheduler', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');
INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('600958fb-93b8-465a-ad96-5cb8b88ec24b', 'WM_EDIT_SCHEDULER', 'User Edit Scheduler', 'User Edit Scheduler', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');

INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('c1b7026b-de76-45d2-bef4-132a6ce7964c', 'WM_VIEW_EVENT_NOTIFICATIONS', 'User View event notifications', 'User View event notifications', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');
INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('b55847d6-554c-450d-a3bd-02f0e4cb9a79', 'WM_EDIT_EVENT_NOTIFICATIONS', 'User Edit event notifications', 'User Edit event notifications', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');

INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('dce6e4b9-7ffa-417e-a32a-c776f1d37f80', 'WM_VIEW_SCHEDULER_PROPOSALS', 'User View scheduler proposals', 'User View scheduler proposals', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');
INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('922d261f-8ffe-4796-a06d-f1ab619bb377', 'WM_EDIT_SCHEDULER_PROPOSALS', 'User Edit scheduler proposals', 'User Edit scheduler proposals', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');

INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('99e8dbaf-8795-44e0-ae4b-2a9d6e5e483c', 'WM_VIEW_PROPOSALS_COMMENTS', 'User View proposals comments', 'User View proposals comments', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');
INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('77ce1774-c99f-400d-9bd8-54fdeb0c68a6', 'WM_EDIT_PROPOSALS_COMMENTS', 'User Edit proposals comments', 'User Edit proposals comments', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');

INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('e93b5858-45d6-437f-96d0-b23aa60f60a4', 'WM_VIEW_PROPOSALS_RATINGS', 'User View proposals ratings', 'User View proposals ratings', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');
INSERT INTO public.dict_permission (id, code, description, display_name, dictionary_type_id, active) VALUES ('1d23093f-590e-40fb-8ba4-ab50ac413b39', 'WM_EDIT_PROPOSALS_RATINGS', 'User Edit proposals ratings', 'User Edit proposals ratings', '3f63e24d-751a-4630-903d-2b6fad4ef21e', 'True');


-- Insert meeting type details
INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES
    ('f7f5a360-376e-46cf-8037-ec01902877a6', 'WM_MEETING_TYPE', 'Meeting type', 'Meeting type', true, 'dict_meeting_type');

CREATE TABLE dict_meeting_type
(
    id UUID PRIMARY KEY,
    CONSTRAINT dictionary_type_dict_meeting_type CHECK (dictionary_type_id = 'f7f5a360-376e-46cf-8037-ec01902877a6')
) INHERITS (dictionary);

-- Insert meeting types (e.g., Video, In-Person)
INSERT INTO dict_meeting_type (id, code, description, display_name, dictionary_type_id)
VALUES
    ('bf297d7f-1d87-4ffc-aaa9-0ec7299c0e80', 'WM_VIDEO', 'Video Meeting', 'Video', 'f7f5a360-376e-46cf-8037-ec01902877a6'),
    ('ab22b340-44e7-485a-b92a-93060fdf8f62', 'WM_IN_PERSON', 'In-Person Meeting', 'In-Person', 'f7f5a360-376e-46cf-8037-ec01902877a6');

-- Table to store schedulers
CREATE TABLE schedulers (
    id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    created_by UUID REFERENCES user_role(id),
    meeting_type_id UUID NOT NULL references dict_meeting_type (id),
    recurrence_rule TEXT NOT NULL,
    recurrence_start TIMESTAMP, -- The start date of the recurrence
    recurrence_end TIMESTAMP, -- The end date of the recurrence (nullable if infinite)
    start_date_time TIMESTAMP NOT NULL,
    end_date_time TIMESTAMP NOT NULL,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Insert participant roles
INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES
    ('45cc10fd-e2f0-4f20-9266-df6882bcaed5', 'WM_MEETING_PARTICIPANTS_ROLE', 'Meeting participants role', 'Meeting participants role', true, 'dict_meeting_participant_role');

CREATE TABLE dict_meeting_participant_role
(
    id UUID PRIMARY KEY,
    CONSTRAINT dictionary_type_dict_meeting_participant_role CHECK (dictionary_type_id = '45cc10fd-e2f0-4f20-9266-df6882bcaed5')
) INHERITS (dictionary);

-- Insert roles like Organizer, Attendee, Speaker
INSERT INTO dict_meeting_participant_role (id, code, description, display_name, dictionary_type_id)
VALUES
    ('01346dbb-68a3-4440-9734-bb059e545394', 'WM_ORGANIZER', 'Organizer', 'Organizer', '45cc10fd-e2f0-4f20-9266-df6882bcaed5'),
    ('046b79e3-d345-49d7-afb5-840983eb8908', 'WM_ATTENDEE', 'Attendee', 'Attendee', '45cc10fd-e2f0-4f20-9266-df6882bcaed5'),
    ('f20ef852-db27-4bc0-8367-f568fe197900', 'WM_SPEAKER', 'Speaker', 'Speaker', '45cc10fd-e2f0-4f20-9266-df6882bcaed5');

-- Insert join status values
INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES
    ('9fc61a05-784c-4f63-98d5-ffc71e8352ca', 'WM_PARTICIPANTS_JOIN_STATUS', 'Participants join status', 'Participants join status', true, 'dict_participant_join_status');

CREATE TABLE dict_participant_join_status
(
    id UUID PRIMARY KEY,
    CONSTRAINT dictionary_type_dict_participant_join_status CHECK (dictionary_type_id = '9fc61a05-784c-4f63-98d5-ffc71e8352ca')
) INHERITS (dictionary);

-- Insert join status values (Pending, Confirmed, Declined)
INSERT INTO dict_participant_join_status (id, code, description, display_name, dictionary_type_id)
VALUES
    ('262f83b2-5fa1-42aa-935a-a249c9547f7a', 'WM_PENDING', 'Pending', 'Pending', '9fc61a05-784c-4f63-98d5-ffc71e8352ca'),
    ('c86309c0-e8ce-4a83-9b3b-0562f1aaad9d', 'WM_CONFIRMED', 'Confirmed', 'Confirmed', '9fc61a05-784c-4f63-98d5-ffc71e8352ca'),
    ('e5e4340a-33c4-4bc0-b73d-f408385553bf', 'WM_DECLINED', 'Declined', 'Declined', '9fc61a05-784c-4f63-98d5-ffc71e8352ca');

-- Table to store participants for each meeting
CREATE TABLE participants (
    id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    meeting_id UUID REFERENCES schedulers(id) ON DELETE CASCADE,
    user_id UUID REFERENCES user_role(id),
    dict_meeting_participant_role_id UUID NOT NULL references dict_meeting_participant_role (id),
    dict_participant_join_status_id UUID NOT NULL references dict_participant_join_status (id),
    joined_at TIMESTAMP,
    created_date TIMESTAMP
);

-- Table to store proposals for each meeting
CREATE TABLE proposals (
    id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    meeting_id UUID REFERENCES schedulers(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    created_by UUID REFERENCES user_role(id),
    description TEXT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Table to store comments for each proposal
CREATE TABLE proposals_comments (
    id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    proposal_id UUID REFERENCES proposals(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    commented_by UUID REFERENCES user_role(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table to store ratings for each proposal (agreement/disagreement)
CREATE TABLE proposals_ratings (
    id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    proposal_id UUID REFERENCES proposals(id) ON DELETE CASCADE,
    score INT CHECK (score >= 1 AND score <= 5),
    rated_by UUID REFERENCES user_role(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_rating_per_user UNIQUE (proposal_id, rated_by)
);

CREATE TABLE event_notification
(
    id                        UUID      DEFAULT UUID_generate_v4() NOT NULL,
    user_role_id              UUID      REFERENCES user_role(id)   NOT NULL,
    reference_id              UUID ,
    created_date              TIMESTAMP DEFAULT CURRENT_TIMESTAMP  NOT NULL,
    updated_date              TIMESTAMP DEFAULT CURRENT_TIMESTAMP  NOT NULL,
    active                    BOOLEAN   default true,
    display_message           VARCHAR,
    reason                    VARCHAR,
    due_date                  TIMESTAMP,
    inactive_date             TIMESTAMP,
    image                     VARCHAR
);

-- View for schedulers with participants and recurrence details
CREATE VIEW v_schedulers AS
SELECT
    m.id AS meeting_id,
    m.name AS meeting_name,
    m.description AS meeting_description,
    m.start_date_time AS meeting_start,  -- Corrected to use start time for the meeting
    m.end_date_time AS meeting_end,      -- Corrected to use end time for the meeting
    m.recurrence_start,        -- Added recurrence start
    m.recurrence_end,          -- Added recurrence end
    m.recurrence_rule,
    mt.display_name AS meeting_type,
    mt.id AS meeting_type_id,
    JSON_AGG(JSON_BUILD_OBJECT(
        'participant_id', p.user_id,
        'participant_role', r.display_name,
        'join_status', prs.code
    )) AS participants
FROM
    schedulers m
LEFT JOIN
    participants p ON p.meeting_id = m.id
LEFT JOIN
    dict_meeting_participant_role r ON p.dict_meeting_participant_role_id = r.id
LEFT JOIN
    dict_participant_join_status prs ON p.dict_participant_join_status_id = prs.id
LEFT JOIN
    dict_meeting_type mt ON m.meeting_type_id = mt.id
GROUP BY
    m.id, m.name, m.start_date_time, m.end_date_time, m.recurrence_start, m.recurrence_rule, m.recurrence_end, mt.display_name, mt.id;

