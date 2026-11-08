package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.time.LocalDateTime
import java.util.UUID

@JsonCodec
case class SendMessage(
  senderId: Option[UUID],
  recipientId: Option[UUID],
  groupId: Option[UUID],
  replyToId: Option[UUID],
  content: String,
  contentType: String,
)

@JsonCodec
case class FetchMessagesBetweenUsers(user1: UUID, user2: UUID)

@JsonCodec
case class FetchGroups()

@JsonCodec
case class FetchMessagesInGroup(groupId: UUID)

@JsonCodec
case class ChatMessageGroup(id: UUID, name: String, createdBy: Option[UUID])

object ChatMessageGroup {

  def apply(row: Tables.ChatGroupsRow): ChatMessageGroup =
    ChatMessageGroup(id = row.id, name = row.name, createdBy = row.createdBy)
}

@JsonCodec
case class ChatAttachment(fileContent: Option[String], fileType: Option[String])

object ChatAttachment {

  def apply(row: Tables.ChatAttachmentsRow): ChatAttachment =
    ChatAttachment(fileContent = row.fileContent, fileType = row.fileType)
}

@JsonCodec
case class ChatMessages(
  id: UUID,
  user: User,
  recipientId: Option[UUID],
  replyToId: Option[UUID],
  group: Option[ChatMessageGroup],
  content: Option[String],
  contentType: Option[String],
  attachment: Seq[ChatAttachment],
  createdAt: Option[LocalDateTime],
)

object ChatMessages {

  def apply(
    msgRows: Seq[Tables.ChatMessagesRow],
    group: Option[Tables.ChatGroupsRow],
    attachment: Seq[Tables.ChatAttachmentsRow],
    users: Seq[User],
  ): Seq[ChatMessages] = {
    msgRows.map(msg => {
      ChatMessages(
        id = msg.id,
        user = users.filter(_.userRoleId == msg.senderId).head,
        replyToId = msg.replyToId,
        recipientId = msg.recipientId,
        group = group.map(ChatMessageGroup.apply),
        content = msg.content,
        contentType = msg.contentType,
        attachment = attachment.filter(_.messageId.contains(msg.id)).map(ChatAttachment.apply),
        createdAt = MiscHelper.timestampToLocalDateTime(msg.timestamp),
      )
    })
  }
}
