package com.cropsakshi.api.data.entity

import com.cropsakshi.api.data.error.SMSError.{ ExpiredSessionToken, InvalidRefreshToken }
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.MiscHelper.localDateTimeToTimeStamp
import io.circe.Codec
import io.circe.generic.semiauto.deriveCodec
import zio._

import java.time.LocalDateTime
import java.util.UUID

final case class SMSSession(
  id: UUID,
  userRoleId: UUID,
  tenantId: UUID,
  sessionToken: SessionToken,
  refreshToken: RefreshToken,
  sessionExpires: LocalDateTime,
  refreshExpires: LocalDateTime,
  permissions: Seq[String],
  society: Society,
  valid: Boolean,
) {

  def sessionExpired(): Task[Boolean] =
    if (LocalDateTime.now().isBefore(sessionExpires)) {
      ZIO.attempt(true)
    } else {
      ZIO.fail(ExpiredSessionToken())
    }

  def refreshExpired(): Task[Boolean] =
    if (refreshExpires.isBefore(LocalDateTime.now)) {
      ZIO.attempt(true)
    } else {
      ZIO.fail(InvalidRefreshToken())
    }
}

object SMSSession {
  implicit val codec: Codec[SMSSession] = deriveCodec[SMSSession]

  def fromUserRoleSessionRow(
    userRoleSessionRow: Tables.UserRoleSessionRow,
    permissions: Seq[String],
    society: Society,
  ): Task[SMSSession] =
    ZIO.succeed(
      SMSSession(
        userRoleSessionRow.id,
        userRoleSessionRow.userRoleId,
        userRoleSessionRow.tenantId,
        SessionToken(userRoleSessionRow.sessionToken),
        RefreshToken(userRoleSessionRow.refreshToken),
        userRoleSessionRow.sessionExpires.toLocalDateTime,
        userRoleSessionRow.refreshExpires.toLocalDateTime,
        permissions,
        society,
        userRoleSessionRow.valid.get,
      ),
    )

  def toUserRoleSessionRow(session: SMSSession): Task[Tables.UserRoleSessionRow] =
    ZIO.succeed(
      Tables.UserRoleSessionRow(
        id = session.id,
        tenantId = session.tenantId,
        userRoleId = session.userRoleId,
        sessionToken = session.sessionToken.token,
        refreshToken = session.refreshToken.token,
        sessionExpires = localDateTimeToTimeStamp(session.sessionExpires),
        refreshExpires = localDateTimeToTimeStamp(session.refreshExpires),
        valid = Option(session.valid),
      ),
    )
}

final case class Token(token: String)

final case class RefreshToken(token: String)

final case class SessionToken(token: String)

object SessionToken {

  def apply(): SessionToken =
    SessionToken(UUID.randomUUID().toString)

  implicit val codec: Codec[SessionToken] = deriveCodec[SessionToken]
}

object RefreshToken {

  def apply(): RefreshToken =
    RefreshToken(UUID.randomUUID().toString)

  implicit val codec: Codec[RefreshToken] = deriveCodec[RefreshToken]
}

object Token {
  implicit val codec: Codec[Token] = deriveCodec[Token]
}
