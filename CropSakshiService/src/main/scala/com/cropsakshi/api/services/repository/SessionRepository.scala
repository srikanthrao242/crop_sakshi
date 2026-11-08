package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.security.{ Crypto, OtpSender }
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.Time.*
import com.cropsakshi.config.AppConfig
import zio.*


import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

trait SessionRepository {
  def login(req: LoginRequest): Task[UserPermissionInfo]
  def requestOtp(req: OtpRequest): Task[OtpRequested]
  def verifyOtp(req: OtpVerifyRequest): Task[UserPermissionInfo]
  def refresh(req: RefreshRequest): Task[UserPermissionInfo]
  def logout(session: CSSession): Task[Unit]
  def validate(token: String): Task[CSSession]
  def me(session: CSSession): Task[UserPermissionInfo]
}

object SessionRepository {
  val live: ZLayer[Db & AppConfig & OtpSender, Nothing, SessionRepository] =
    ZLayer.fromFunction(SessionRepositoryImpl.apply)
}

final case class SessionRepositoryImpl(db: Db, config: AppConfig, otpSender: OtpSender) extends SessionRepository {

  private val phonePattern = "^\\+91[6-9][0-9]{9}$".r

  private def audit(userRoleId: Option[UUID], username: String, event: String, detail: Option[String] = None) =
    db.run(
      Tables.SessionAudit += Tables.SessionAuditRow(UUID.randomUUID(), userRoleId, Some(username), event, detail, now()),
    ).unit

  private def permissionsOf(userRoleId: UUID): DBIO[Seq[String]] =
    (for {
      u   <- Tables.UserRole if u.id === userRoleId
      gp  <- Tables.PermissionGroupHasPermission if gp.dictPermissionGroupId === u.dictPermissionGroupId &&
               (gp.endDate.isEmpty || gp.endDate > now())
      p   <- Tables.DictPermission if p.id === gp.dictPermissionId && p.active
    } yield p.code).result

  private def userInfo(userRoleId: UUID): Task[Tables.VUserRow] =
    db.run(Tables.VUser.filter(_.id === userRoleId).result.headOption).someOrFail(CSError.NotFound("User"))

  private def toInfo(user: Tables.VUserRow, perms: Seq[String], s: Tables.UserRoleSessionRow, token: String, refresh: String) =
    UserPermissionInfo(
      userRoleId = user.id.get,
      personId = user.personId.get,
      username = user.username.get,
      fullName = user.fullName.getOrElse(""),
      fullNameTe = user.fullNameTe,
      groupCode = user.permissionGroupCode.getOrElse(""),
      groupName = user.permissionGroupName.getOrElse(""),
      farmerId = user.farmerId,
      language = user.preferredLanguage.getOrElse("te"),
      permissions = perms.toList.sorted,
      sessionToken = token,
      refreshToken = refresh,
      sessionExpires = s.sessionExpires.instant,
      refreshExpires = s.refreshExpires.instant,
    )

  private def createSession(userRoleId: UUID, client: String): Task[UserPermissionInfo] = {
    val token   = Crypto.newToken()
    val refresh = Crypto.newToken()
    val nowI    = Instant.now()
    val row     = Tables.UserRoleSessionRow(
      id = UUID.randomUUID(),
      userRoleId = userRoleId,
      sessionToken = Crypto.sha256(token),
      refreshToken = Crypto.sha256(refresh),
      sessionExpires = nowI.plus(config.session.sessionExpireMinutes.toLong, ChronoUnit.MINUTES).ts,
      refreshExpires = nowI.plus(config.session.refreshExpireHours.toLong, ChronoUnit.HOURS).ts,
      client = Some(client),
      valid = true,
      createdAt = now(),
    )
    for {
      _     <- db.run(
                 DBIO.seq(
                   Tables.UserRoleSession += row,
                   Tables.UserRole.filter(_.id === userRoleId).map(_.lastLoginAt).update(Some(now())),
                 ).transactionally,
               )
      user  <- userInfo(userRoleId)
      perms <- db.run(permissionsOf(userRoleId))
    } yield toInfo(user, perms, row, token, refresh)
  }

  override def login(req: LoginRequest): Task[UserPermissionInfo] =
    for {
      user <- db.run(Tables.UserRole.filter(u => u.username === req.username.trim.toLowerCase && u.active).result.headOption)
      ok    = user.exists(_.passwordHash.exists(h => Crypto.verifyPassword(req.password, h)))
      _    <- (audit(user.map(_.id), req.username, "LOGIN_FAILED") *> ZIO.fail(CSError.InvalidCredentials())).unless(ok)
      info <- createSession(user.get.id, "password")
      _    <- audit(Some(info.userRoleId), info.username, "LOGIN")
    } yield info

  private def farmerAccountByPhone(phone: String): DBIO[Option[Tables.UserRoleRow]] =
    (for {
      p <- Tables.Person if p.phone === phone
      u <- Tables.UserRole if u.personId === p.id && u.active
      f <- Tables.Farmer if f.userRoleId === u.id
    } yield u).result.headOption

  override def requestOtp(req: OtpRequest): Task[OtpRequested] = {
    val phone = req.phone.replaceAll("\\s", "")
    for {
      _       <- ZIO.fail(CSError.Validation("Enter a 10-digit Indian mobile number with +91", Some("phone")))
                   .unless(phonePattern.matches(phone))
      account <- db.run(farmerAccountByPhone(phone))
      recent  <- db.run(
                   Tables.UserOtp.filter(o => o.phone === phone && o.createdAt > Instant.now().minusSeconds(30).ts).exists.result,
                 )
      _       <- ZIO.fail(CSError.Conflict("Please wait 30 seconds before requesting another OTP")).when(recent)
      code     = Crypto.newOtp()
      // Do not reveal whether the phone is registered: only send if it is, but answer identically.
      _       <- ZIO.when(account.isDefined) {
                   db.run(
                     Tables.UserOtp += Tables.UserOtpRow(
                       UUID.randomUUID(),
                       phone,
                       Crypto.sha256(code),
                       Instant.now().plus(config.otp.ttlMinutes.toLong, ChronoUnit.MINUTES).ts,
                       0,
                       false,
                       now(),
                     ),
                   ) *> otpSender.send(phone, code) *> audit(account.map(_.id), phone, "OTP_SENT")
                 }
    } yield OtpRequested(
      phone,
      config.otp.ttlMinutes * 60,
      Option.when(config.otp.devMode)("DEV mode: OTP is printed in the backend log"),
    )
  }

  override def verifyOtp(req: OtpVerifyRequest): Task[UserPermissionInfo] = {
    val phone = req.phone.replaceAll("\\s", "")
    for {
      otp     <- db.run(
                   Tables.UserOtp.filter(o => o.phone === phone && !o.consumed && o.expiresAt > now())
                     .sortBy(_.createdAt.desc).result.headOption,
                 ).someOrFail(CSError.InvalidOtp("OTP expired. Request a new one."))
      _       <- ZIO.fail(CSError.InvalidOtp("Too many attempts. Request a new OTP."))
                   .when(otp.attempts >= config.otp.maxAttempts)
      matches  = Crypto.sha256(req.code.trim) == otp.codeHash
      _       <- db.run(Tables.UserOtp.filter(_.id === otp.id).map(o => (o.attempts, o.consumed)).update((otp.attempts + 1, matches)))
      _       <- ZIO.fail(CSError.InvalidOtp("Incorrect OTP")).unless(matches)
      account <- db.run(farmerAccountByPhone(phone)).someOrFail(CSError.InvalidOtp("Account not found"))
      info    <- createSession(account.id, "otp")
      _       <- audit(Some(account.id), phone, "LOGIN_OTP")
    } yield info
  }

  override def refresh(req: RefreshRequest): Task[UserPermissionInfo] =
    for {
      s    <- db.run(
                Tables.UserRoleSession.filter(s => s.refreshToken === Crypto.sha256(req.refreshToken) && s.valid && s.refreshExpires > now())
                  .result.headOption,
              ).someOrFail(CSError.SessionExpired())
      _    <- db.run(Tables.UserRoleSession.filter(_.id === s.id).map(_.valid).update(false))
      info <- createSession(s.userRoleId, s.client.getOrElse("refresh"))
    } yield info

  override def logout(session: CSSession): Task[Unit] =
    db.run(Tables.UserRoleSession.filter(_.id === session.sessionId).map(_.valid).update(false)) *>
      audit(Some(session.userRoleId), session.username, "LOGOUT")

  override def validate(token: String): Task[CSSession] =
    for {
      s     <- db.run(
                 Tables.UserRoleSession.filter(s => s.sessionToken === Crypto.sha256(token) && s.valid).result.headOption,
               ).someOrFail(CSError.SessionExpired())
      _     <- ZIO.fail(CSError.SessionExpired()).when(s.sessionExpires.before(now()))
      user  <- userInfo(s.userRoleId)
      _     <- ZIO.fail(CSError.SessionExpired()).unless(user.active.contains(true))
      perms <- db.run(permissionsOf(s.userRoleId))
    } yield CSSession(
      sessionId = s.id,
      userRoleId = s.userRoleId,
      personId = user.personId.get,
      username = user.username.getOrElse(""),
      fullName = user.fullName.getOrElse(""),
      groupCode = user.permissionGroupCode.getOrElse(""),
      farmerId = user.farmerId,
      language = user.preferredLanguage.getOrElse("te"),
      permissions = perms.toSet,
    )

  override def me(session: CSSession): Task[UserPermissionInfo] =
    for {
      user <- userInfo(session.userRoleId)
      s    <- db.run(Tables.UserRoleSession.filter(_.id === session.sessionId).result.head)
    } yield toInfo(user, session.permissions.toSeq, s, "", "")
}
