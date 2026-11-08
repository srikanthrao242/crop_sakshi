package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.time.LocalDateTime
import java.util.UUID

@JsonCodec
case class Notifications(
  id: UUID,
  userId: UUID,
  message: String,
  isRead: Option[Boolean],
  createdAt: Option[LocalDateTime],
)

@JsonCodec
case class SaveNotificationReq(message: String)

@JsonCodec
case class MarkReadReq(id: Seq[UUID])

@JsonCodec
case class EventNotificationsReq(referenceId: Option[UUID], withImage: Boolean = false)

@JsonCodec
case class EventNotifications(
  id: UUID,
  userRoleId: UUID,
  referenceId: Option[UUID] = None,
  active: Option[Boolean] = Some(true),
  displayMessage: Option[String] = None,
  reason: Option[String] = None,
  dueDate: Option[LocalDateTime] = None,
  inactiveDate: Option[LocalDateTime] = None,
  image: Option[String] = None,
)

@JsonCodec
case class CreateEventNotificationsReq(
  referenceId: Option[UUID] = None,
  active: Option[Boolean] = Some(true),
  displayMessage: Option[String] = None,
  reason: Option[String] = None,
  dueDate: Option[LocalDateTime] = None,
  inactiveDate: Option[LocalDateTime] = None,
  image: Option[String] = None,
)

@JsonCodec
case class UpdateEventNotificationsReq(
  id: UUID,
  referenceId: Option[UUID] = None,
  active: Option[Boolean] = Some(true),
  displayMessage: Option[String] = None,
  reason: Option[String] = None,
  dueDate: Option[LocalDateTime] = None,
  inactiveDate: Option[LocalDateTime] = None,
  image: Option[String] = None,
)

@JsonCodec
case class RemoveEventNotificationsReq(id: UUID)

object EventNotifications {

  def applyRow(row: Tables.EventNotificationRow): EventNotifications =
    EventNotifications(
      id = row.id,
      userRoleId = row.userRoleId,
      referenceId = row.referenceId,
      active = row.active,
      displayMessage = row.displayMessage,
      reason = row.reason,
      dueDate = MiscHelper.timestampToLocalDateTime(row.dueDate),
      inactiveDate = MiscHelper.timestampToLocalDateTime(row.inactiveDate),
      image = row.image,
    )
}

object Notifications {

  def applyRow(row: Tables.NotificationsRow): Notifications =
    Notifications(
      id = row.id,
      userId = row.userId,
      message = row.message,
      isRead = row.isRead,
      createdAt = MiscHelper.timestampToLocalDateTime(row.createdAt),
    )
}
