package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.{ RefreshUserLoginReq, SMSSession, UserLogin, UserLoginReq, UserLoginTokensFilterReq, UserLoginTokensReq }
import com.cropsakshi.api.data.error.SMSError.DatabaseSMSError
import com.cropsakshi.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.cropsakshi.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.cropsakshi.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.cropsakshi.api.services.repository.UserLoginRepository.UserLoginService
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.MiscHelper
import com.cropsakshi.api.util.MiscHelper.getDbsCoreSMS
import com.cropsakshi.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio._
import zio.macros.accessible
import com.cropsakshi.api.interop.syntax._
import com.cropsakshi.api.services.email.EmailService.EmailService

import java.time.LocalDateTime
import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object UserLoginRepository {

  type UserLoginService = Service

  trait Service {

    def addUserLoginToken(
      session: SMSSession,
      req: SimpleRequest[UserLoginReq],
    ): Task[SimpleResponse[Boolean]]

    def refreshUserLoginToken(
      session: SMSSession,
      req: SimpleRequest[RefreshUserLoginReq],
    ): Task[SimpleResponse[Boolean]]

    def invalidateUserLoginToken(
      session: SMSSession,
      req: SimpleRequest[RefreshUserLoginReq],
    ): Task[SimpleResponse[Boolean]]

    def getUserLoginTokens(
      session: SMSSession,
      req: PaginatedFilteredRequest[UserLoginTokensReq, UserLoginTokensFilterReq],
    ): Task[PaginatedResponse[UserLogin]]

  }

  val make: ZLayer[
    SMSProviderService with SMSApplicationConfigService with EmailService,
    Nothing,
    Service,
  ] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
        emailService         <- ZIO.service[EmailService]
      } yield UserLoginRepositoryImpl(provider, database._1, emailService, config)
    }

}

case class UserLoginRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  emailService: EmailService,
  config: SMSApplicationConfigService,
) extends UserLoginService {

  import profile.api._

  val dbLayer = ZLayer.succeed(db)

  override def addUserLoginToken(
    session: SMSSession,
    req: SimpleRequest[UserLoginReq],
  ): Task[SimpleResponse[Boolean]] = {
    val id             = UUID.randomUUID()
    val reqPayload     = req.payload
    val contactEmailId = UUID.randomUUID()
    val contactPhoneId = UUID.randomUUID()
    val emailRow       = (typeId: UUID) =>
      Tables.ContactEmailRow(
        id = contactEmailId,
        dictEmailTypeId = typeId,
        email = Some(reqPayload.contactEmail),
        isPrimary = true,
      )
    val phoneRow       = (typeId: UUID) =>
      Tables.ContactPhoneRow(
        id = contactPhoneId,
        dictPhoneTypeId = typeId,
        phone = Some(reqPayload.contactPhone),
        isPrimary = true,
      )

    val sessionToken = UUID.randomUUID().toString
    val row          = Tables.UserLoginTokenSessionRow(
      id = id,
      societyId = reqPayload.societyId,
      contactEmailId = contactEmailId,
      contactPhoneId = contactPhoneId,
      dictPermissionGroupId = reqPayload.dictPermissionGroupId,
      sessionToken = sessionToken,
      sessionExpires = MiscHelper.localDateTimeToTimeStamp(LocalDateTime.now().plusHours(
        config.applicationConfig.userLoginTokenSession.sessionExpireHours,
      )),
      isRegistered = Some(false),
      valid = Some(true),
    )

    val res = ZIO.fromMaster { implicit ec: ExecutionContext =>
      (for {
        emailType <- Tables.DictEmailType.filter(_.code === "WM_WORK_EMAIL").result.head
        phoneType <- Tables.DictPhoneType.filter(_.code === "WM_WORK_PHONE").result.head
        _         <- Tables.ContactEmail += emailRow(emailType.id)
        _         <- Tables.ContactPhone += phoneRow(phoneType.id)
        add       <- Tables.UserLoginTokenSession += row
      } yield add).transactionally
    }.provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

    for {
      r <- res
      _ <-
        emailService.sendmail(reqPayload.contactEmail, "register token", sessionToken, "text/html")
    } yield r match {
      case 1 => SimpleResponse(true, "Inserted successfully")
      case _ => SimpleResponse(false, "Insertion failed")
    }
  }

  override def refreshUserLoginToken(
    session: SMSSession,
    req: SimpleRequest[RefreshUserLoginReq],
  ): Task[SimpleResponse[Boolean]] = {
    val sessionToken = UUID.randomUUID().toString
    val res          = ZIO.fromMaster { implicit ec: ExecutionContext =>
      for {
        update <- Tables.UserLoginTokenSession.filter(_.id === req.payload.id)
                    .map(v => (v.sessionToken, v.sessionExpires))
                    .update((
                      sessionToken,
                      MiscHelper.localDateTimeToTimeStamp(LocalDateTime.now().plusHours(
                        config.applicationConfig.userLoginTokenSession.sessionExpireHours,
                      )),
                    ))
      } yield update
    }.provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
    val emailOption  = ZIO.fromDBIO(
      session,
      Tables.UserLoginTokenSession.filter(_.id === req.payload.id)
        .join(Tables.ContactEmail)
        .on {
          case (ultk, ce) => ultk.contactEmailId === ce.id
        }
        .result.headOption,
    ).provideLayer(dbLayer).mapError(err => DatabaseSMSError(err.getMessage))
      .map {
        case Some((_, elementType)) => elementType.email
        case _                      => None
      }
    for {
      r     <- res
      email <- emailOption
      _     <- emailService.sendmail(email.getOrElse(""), "register token", sessionToken, "text/html")
    } yield r match {
      case 1 => SimpleResponse(true, "Updated successfully")
      case _ => SimpleResponse(false, "Update failed")
    }
  }

  override def invalidateUserLoginToken(
    session: SMSSession,
    req: SimpleRequest[RefreshUserLoginReq],
  ): Task[SimpleResponse[Boolean]] = {
    val sessionToken = UUID.randomUUID().toString
    val res          = ZIO.fromMaster { implicit ec: ExecutionContext =>
      for {
        update <- Tables.UserLoginTokenSession.filter(_.id === req.payload.id)
                    .map(v => v.valid)
                    .update(Some(false))
      } yield update
    }.provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
    val emailOption  = ZIO.fromDBIO(
      session,
      Tables.UserLoginTokenSession.filter(_.id === req.payload.id)
        .join(Tables.ContactEmail)
        .on {
          case (ultk, ce) => ultk.contactEmailId === ce.id
        }
        .result.headOption,
    ).provideLayer(dbLayer).mapError(err => DatabaseSMSError(err.getMessage))
      .map {
        case Some((_, elementType)) => elementType.email
        case _                      => None
      }
    for {
      r     <- res
      email <- emailOption
      _     <- emailService.sendmail(email.getOrElse(""), "register token", sessionToken, "text/html")
    } yield r match {
      case 1 => SimpleResponse(true, "Invalidate token successfully")
      case _ => SimpleResponse(false, "Invalidate token failed")
    }
  }

  override def getUserLoginTokens(
    session: SMSSession,
    req: PaginatedFilteredRequest[UserLoginTokensReq, UserLoginTokensFilterReq],
  ): Task[PaginatedResponse[UserLogin]] =
    ZIO.fromMaster { implicit ec: ExecutionContext =>
      for {
        ultk  <- Tables.UserLoginTokenSession
                   .filterOpt(req.filter.gt)((f, r) =>
                     f.sessionExpires < MiscHelper.localDateTimeToTimeStamp(r),
                   )
                   .filterOpt(req.filter.lt)((f, r) =>
                     f.sessionExpires > MiscHelper.localDateTimeToTimeStamp(r),
                   )
                   .result
        count <- Tables.UserLoginTokenSession.size.result
      } yield (ultk, count)

    }.provideLayer(dbLayer).mapError(err => DatabaseSMSError(err.getMessage))
      .map {
        case (rows, count) =>
          PaginatedResponse(rows.map(UserLogin.apply).toList, count, req.offset, req.limit)
        case _             => PaginatedResponse(List.empty, 0, req.offset, req.limit)
      }
}
