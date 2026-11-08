create table user_task
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    type_of_work     UUID         NOT NULL references dict_work_types (id),
    display_name     varchar      NOT NULL,
    description      varchar      NOT NULL,
    dict_work_duration UUID       NOT NULL references dict_work_duration (id),
    block_id         UUID         NOT NULL references blocks (id),
    active           BOOLEAN      default true,
    created_at       TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);

create table task_assignment
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    task_id          UUID         NOT NULL references user_task (id),
    user_id          UUID         NOT NULL references user_role (id),
    start_date       TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
    end_date         TIMESTAMP(0),
    dict_work_status_id     UUID  NOT NULL references dict_work_status (id),
    approved_by      UUID         NOT NULL references user_role (id),
    block_id         UUID         NOT NULL references blocks (id),
    active           BOOLEAN      default true,
    created_at       TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);

create table task_tracking
(
    id               UUID         DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
    task_assignment_id          UUID         NOT NULL references task_assignment (id),
    user_id          UUID         NOT NULL references user_role (id),
    start_date       TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL,
    end_date         TIMESTAMP(0),
    dict_work_status_id     UUID  NOT NULL references dict_work_status (id),
    dict_work_approval_status_id     UUID  NULL references dict_work_approval_status (id),
    approved_by      UUID         NOT NULL references user_role (id),
    block_id         UUID         NOT NULL references blocks (id),
    active           BOOLEAN      default true,
    created_at       TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP  NOT NULL
);