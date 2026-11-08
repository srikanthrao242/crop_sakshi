
INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('c1ef4584-2b45-4bae-9def-dd051a7ae794','WM_WORK_TYPES', 'Work Types', 'Work Types', true, 'dict_work_types');

create table dict_work_types
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_work_types CHECK (dictionary_type_id = 'c1ef4584-2b45-4bae-9def-dd051a7ae794')
)
    INHERITS (dictionary);

INSERT INTO dict_work_types (code, description, display_name, dictionary_type_id)
VALUES ('WM_WORK_SWEEP', 'Sweep', 'Sweep', 'c1ef4584-2b45-4bae-9def-dd051a7ae794');

INSERT INTO dict_work_types (code, description, display_name, dictionary_type_id)
VALUES ('WM_WORK_GARDENING', 'Gardening', 'Gardening', 'c1ef4584-2b45-4bae-9def-dd051a7ae794');


INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('25537c82-1636-486b-94b5-7951fa3a8bb6','WM_WORK_DURATION', 'Work Duration', 'Work Duration', true, 'dict_work_duration');

create table dict_work_duration
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_work_types CHECK (dictionary_type_id = '25537c82-1636-486b-94b5-7951fa3a8bb6')
)
    INHERITS (dictionary);



INSERT INTO dict_work_duration (id, code, description, display_name, dictionary_type_id)
VALUES ('feb79266-4721-48a5-b788-2fc65298f4f3', 'WM_WORK_HOURLY', 'Hourly', 'Hourly', '25537c82-1636-486b-94b5-7951fa3a8bb6');

INSERT INTO dict_work_duration (id, code, description, display_name, dictionary_type_id)
VALUES ('ec674b0f-7c1a-4c01-a330-f1c56c650769', 'WM_WORK_DAILY', 'Daily', 'Daily', '25537c82-1636-486b-94b5-7951fa3a8bb6');

INSERT INTO dict_work_duration (id, code, description, display_name, dictionary_type_id)
VALUES ('8d13ba75-f96f-4820-8142-76a8dec96e64', 'WM_WORK_MONTHLY', 'Monthly', 'Monthly', '25537c82-1636-486b-94b5-7951fa3a8bb6');

INSERT INTO dict_work_duration (id, code, description, display_name, dictionary_type_id)
VALUES ('ddee8d60-e07b-4557-bc6f-780f90a1619c', 'WM_WORK_YEARLY', 'Yearly', 'Yearly', '25537c82-1636-486b-94b5-7951fa3a8bb6');


INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('b0b9d04b-0f63-4057-b3c8-e6f0d5c3fa9f','WM_WORK_STATUS', 'Work Status', 'Work Status', true, 'dict_work_status');

create table dict_work_status
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_work_status CHECK (dictionary_type_id = 'b0b9d04b-0f63-4057-b3c8-e6f0d5c3fa9f')
)
    INHERITS (dictionary);



INSERT INTO dict_work_status (id, code, description, display_name, dictionary_type_id)
VALUES ('7aeff3da-7724-417e-bf47-812689bb2471', 'WM_WORK_PENDING', 'Pending', 'Pending', 'b0b9d04b-0f63-4057-b3c8-e6f0d5c3fa9f');

INSERT INTO dict_work_status (id, code, description, display_name, dictionary_type_id)
VALUES ('c4463951-972e-433e-836f-4231b3759665', 'WM_WORK_STARTED', 'Started', 'Started', 'b0b9d04b-0f63-4057-b3c8-e6f0d5c3fa9f');

INSERT INTO dict_work_status (id, code, description, display_name, dictionary_type_id)
VALUES ('65723293-f72b-41ac-9148-b2aebfa7346f', 'WM_WORK_WORKING', 'Working', 'Working', 'b0b9d04b-0f63-4057-b3c8-e6f0d5c3fa9f');

INSERT INTO dict_work_status (id, code, description, display_name, dictionary_type_id)
VALUES ('096a6d2e-8ac7-47f1-bd33-6e0a94eb18cd', 'WM_WORK_CANCELLED', 'Cancelled', 'Cancelled', 'b0b9d04b-0f63-4057-b3c8-e6f0d5c3fa9f');

INSERT INTO dict_work_status (id, code, description, display_name, dictionary_type_id)
VALUES ('1d03f4c7-893a-41d7-bcdf-ad62194b3722', 'WM_WORK_COMPLETED', 'Completed', 'Completed', 'b0b9d04b-0f63-4057-b3c8-e6f0d5c3fa9f');

INSERT INTO dict_work_status (id, code, description, display_name, dictionary_type_id)
VALUES ('b8e21843-ae3f-450f-9194-e905e4020db1', 'WM_WORK_WAITING_APPROVAL', 'Waiting For Approval', 'Waiting For Approval', 'b0b9d04b-0f63-4057-b3c8-e6f0d5c3fa9f');

INSERT INTO dictionary_type (id, code, description, display_name, system_generated, table_name)
VALUES ('cb31574e-f82e-4dc7-a011-1126128335e6','WM_WORK_APPROVAL_STATUS', 'Work Approval Status', 'Work Approval Status', true, 'dict_work_approval_status');

create table dict_work_approval_status
(
id UUID primary key,
    CONSTRAINT dictionary_type_dict_work_status CHECK (dictionary_type_id = 'cb31574e-f82e-4dc7-a011-1126128335e6')
)
    INHERITS (dictionary);



INSERT INTO dict_work_approval_status (id, code, description, display_name, dictionary_type_id)
VALUES ('ee0e6dd1-5974-4919-b438-9b98fb7ffb6f', 'WM_WORK_APPROVED', 'Approved', 'Approved', 'cb31574e-f82e-4dc7-a011-1126128335e6');

INSERT INTO dict_work_approval_status (id, code, description, display_name, dictionary_type_id)
VALUES ('cd34cc97-b8bd-4252-be1d-0171b94297a6', 'WM_WORK_DECLINED', 'Declined', 'Declined', 'cb31574e-f82e-4dc7-a011-1126128335e6');
