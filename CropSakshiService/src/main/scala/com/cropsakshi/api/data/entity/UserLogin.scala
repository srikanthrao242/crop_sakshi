package com.cropsakshi.api.data.entity

import com.cropsakshi.api.data.error.SMSError.ExpiredSessionToken
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.MiscHelper
import io.circe.generic.JsonCodec
import zio.{ Task, ZIO }

import java.time.LocalDateTime
import java.util.UUID

@JsonCodec
case class UserLogin(
  id: UUID,
  societyId: UUID,
  contactEmailId: UUID,
  contactPhoneId: UUID,
  dictPermissionGroupId: UUID,
  sessionToken: String,
  sessionExpires: LocalDateTime,
  isRegistered: Boolean = false,
  valid: Boolean,
) {

  def sessionExpired(): Task[Boolean] =
    if (LocalDateTime.now().isBefore(sessionExpires)) {
      ZIO.attempt(true)
    } else {
      ZIO.fail(ExpiredSessionToken())
    }
}

@JsonCodec
case class UserLoginReq(
  societyId: UUID,
  contactEmail: String,
  contactPhone: String,
  dictPermissionGroupId: UUID,
  isRegistered: Option[Boolean] = Some(false),
  valid: Option[Boolean] = Some(true),
)

@JsonCodec
case class RefreshUserLoginReq(
  id: UUID,
)

@JsonCodec
case class UserLoginTokensReq(
  societyId: UUID,
)

@JsonCodec
case class UserLoginTokensFilterReq(
  gt: Option[LocalDateTime],
  lt: Option[LocalDateTime],
)

object UserLogin {

  def apply(row: Tables.UserLoginTokenSessionRow): UserLogin =
    UserLogin(
      id = row.id,
      societyId = row.societyId,
      contactEmailId = row.contactEmailId,
      contactPhoneId = row.contactPhoneId,
      dictPermissionGroupId = row.dictPermissionGroupId,
      sessionToken = row.sessionToken,
      sessionExpires = MiscHelper.timestampToLocalDateTime(row.sessionExpires),
      isRegistered = row.isRegistered.getOrElse(false),
      valid = row.valid.getOrElse(true),
    )

  def sessionToken(): String =
    UUID.randomUUID().toString
}
