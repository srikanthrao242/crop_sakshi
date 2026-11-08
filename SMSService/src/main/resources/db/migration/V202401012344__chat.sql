CREATE TABLE chat_groups (
  id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  created_by UUID REFERENCES user_role(id)
);

CREATE TABLE chat_group_members (
  group_id UUID REFERENCES chat_groups(id),
  user_id UUID REFERENCES user_role(id),
  PRIMARY KEY(group_id, user_id)
);

CREATE TABLE chat_messages (
  id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
  sender_id UUID REFERENCES user_role(id),
  recipient_id UUID REFERENCES user_role(id),
  group_id UUID REFERENCES chat_groups(id),
  reply_to_id UUID,
  content TEXT,
  content_type VARCHAR,
  timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE chat_attachments (
  id UUID DEFAULT UUID_generate_v4() NOT NULL PRIMARY KEY,
  message_id UUID REFERENCES chat_messages(id),
  file_content VARCHAR,
  file_type VARCHAR(50)
);

CREATE INDEX idx_chat_messages_timestamp ON chat_messages (timestamp);
CREATE INDEX idx_chat_messages_sender_recipient ON chat_messages (sender_id, recipient_id);
CREATE INDEX idx_chat_messages_group ON chat_messages (group_id);

INSERT INTO public.chat_groups
(id, "name", created_by)
VALUES('971f7c85-7706-497c-a63f-c0a5eeb39a1e'::uuid, 'SGRR', '971f7c85-7706-497c-a63f-c0a5eeb39a1e'::uuid);

CREATE TABLE notifications (
    id UUID  DEFAULT UUID_generate_v4() NOT NULL primary key,
    user_id UUID NOT NULL REFERENCES user_role (id), -- The user this notification belongs to
    message TEXT NOT NULL, -- The notification message
    is_read BOOLEAN DEFAULT FALSE, -- Whether the notification has been read
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP -- When the notification was created
);