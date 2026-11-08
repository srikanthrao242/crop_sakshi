package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddSocietyData, GetAllSocietyByUserIdReq, GetAllSocietyReq, SMSSession, SearchSocietyFilter, Society, SocietyData, UpdateSocietyData, ValidateSocietyToken }
import com.sms.api.data.error.SMSError.{ AddSocietyFail, DatabaseSMSError }
import com.sms.api.data.request.{ PaginatedFilteredRequest, PaginatedRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.persistence.SMSDatabaseProviderService.{ SMSProviderService, reloadable }
import com.sms.api.services.repository.SocietyRepository.SocietyService
import slick.jdbc.JdbcProfile
import zio._
import zio.macros._
import io.circe._
import io.circe.syntax._
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.services.email.EmailService.EmailService
import com.sms.api.services.persistence.SMSDatabaseProviderService
import com.sms.api.system.transactor.Migration
import com.sms.api.system.transactor.Migration.migrate
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import com.sms.api.util.{ Constants, MiscHelper }
import com.sms.http.Environment.productionEnvironment

import java.util.UUID
import java.util.UUID.randomUUID
import scala.concurrent.ExecutionContext

@accessible
object SocietyRepository {

  type SocietyService = Service

  trait Service {

    def getAllSocieties(
      req: PaginatedFilteredRequest[GetAllSocietyReq, SearchSocietyFilter],
      session: SMSSession,
    ): Task[PaginatedResponse[SocietyData]]

    def getAllSocietiesByUserId(
      req: SimpleRequest[GetAllSocietyByUserIdReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[Society]]]

    def addSociety(
      req: SimpleRequest[AddSocietyData],
      session: SMSSession,
    ): ZIO[SMSProviderService, Any, SimpleResponse[Boolean]]

    def updateSociety(
      req: SimpleRequest[UpdateSocietyData],
      session: SMSSession,
    ): ZIO[SMSProviderService, Throwable, SimpleResponse[Boolean]]

    def validateToken(req: SimpleRequest[ValidateSocietyToken])
      : ZIO[SMSProviderService, Throwable, SimpleResponse[Boolean]]
  }

  val make: ZLayer[SMSProviderService with EmailService, Nothing, SocietyRepository] =
    ZLayer {
      for {
        emailService         <- ZIO.service[EmailService]
        (provider, database) <- getDbsCoreSMS()
      } yield SocietyRepository(provider, emailService, database._1)
    }

}

case class SocietyRepository(
  db: SMSProviderService,
  emailService: EmailService,
  profile: JdbcProfile,
) extends SocietyService {

  import profile.api._

  val dbLayer = ZLayer.succeed(db)

  def getAllSocieties(
    req: PaginatedFilteredRequest[GetAllSocietyReq, SearchSocietyFilter],
    session: SMSSession,
  ): Task[PaginatedResponse[SocietyData]] = {
    (for {
      societies   <-
        ZIO.fromMaster(Tables.Society
          .filterOpt(req.payload.id)((c, f) => c.id === f)
          .filterOpt(req.filter.id)((c, f) => c.id === f)
          .filterOpt(req.filter.title)((c, f) => c.title.toLowerCase.like(s"%${f.toLowerCase()}%"))
          .sortBy(_.title)
          .drop(req.offset)
          .take(req.limit)
          .result)
      societyData <- ZIO.foreach(societies)(society => {
                       for {
                         address <- ZIO.fromMaster(Tables.VSocietyHasContactAddress.filter(
                                      _.societyId === society.id,
                                    ).result)
                         email   <- ZIO.fromMaster(Tables.VSocietyHasContactEmail.filter(
                                      _.societyId === society.id,
                                    ).result)
                         phone   <- ZIO.fromMaster(Tables.VSocietyHasContactPhone.filter(
                                      _.societyId === society.id,
                                    ).result)
                       } yield SocietyData.apply(
                         societyRow = society,
                         contactAddress = address,
                         contactEmail = email,
                         contactPhone = phone,
                       )
                     })
      count       <- ZIO.fromMaster(Tables.Society.length.result)
    } yield PaginatedResponse(societyData.toList, count, req.offset, req.limit))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  def getAllSocietiesByUserId(
    req: SimpleRequest[GetAllSocietyByUserIdReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[Society]]] =
    ZIO.fromMaster(
      Tables.VSociety.join(Tables.SocietyHasUsers.filter(_.userRoleId === req.payload.id))
        .on {
          case (vs, shu) => vs.id === shu.societyId
        }
        .map(_._1)
        .sortBy(_.title)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap(rows => ZIO.succeed(SimpleResponse(rows.map(Society.applyWithRow).toList)))

  override def addSociety(
    req: SimpleRequest[AddSocietyData],
    session: SMSSession,
  ): ZIO[SMSProviderService, Any, SimpleResponse[Boolean]] = {
    val reqPayload                  = req.payload
    val id                          = randomUUID
    val societyRow                  = Tables.SocietyRow(
      id = id,
      title = reqPayload.title,
      dateOfRegistration = MiscHelper.sqlTimestampNow(),
      active = req.payload.active,
    )
    val address                     = req.payload.contactAddress.map { add =>
      val addressId = randomUUID
      Tables.ContactAddressRow(
        id = addressId,
        dictAddressTypeId = add.dictAddressTypeId,
        street1 = add.street1,
        street2 = add.street2,
        city = Some(add.city),
        dictStateId = Some(add.stateId),
        zipCode = Some(add.zipCode),
        dictCountryId = Some(add.countryId),
        isPrimary = add.isPrimary,
      )
    }
    val phone                       = req.payload.contactPhone.map { p =>
      val phoneId = randomUUID
      Tables.ContactPhoneRow(
        id = phoneId,
        dictPhoneTypeId = p.dictPhoneTypeId,
        phone = Some(p.phone),
        isPrimary = p.isPrimary,
      )
    }
    val email                       = req.payload.contactEmail.map { e =>
      val emailId = randomUUID
      Tables.ContactEmailRow(
        id = emailId,
        dictEmailTypeId = e.dictEmailTypeId,
        email = Some(e.email),
        isPrimary = e.isPrimary,
      )
    }
    val societyHasContactAddressRow = address.map(a => {
      Tables.SocietyHasContactAddressRow(
        societyId = id,
        contactAddressId = a.id,
        startDate = MiscHelper.sqlTimestampNow(),
        endDate = None,
      )
    })
    val societyHasContactPhoneRow   = phone.map(p => {
      Tables.SocietyHasContactPhoneRow(
        societyId = id,
        contactPhoneId = p.id,
        startDate = MiscHelper.sqlTimestampNow(),
        endDate = None,
      )
    })
    val societyHasContactEmailRow   = email.map(e => {
      Tables.SocietyHasContactEmailRow(
        societyId = id,
        contactEmailId = e.id,
        startDate = MiscHelper.sqlTimestampNow(),
        endDate = None,
      )
    })
    val addedSociety                = ZIO.fromMaster { implicit ec: ExecutionContext =>
      {
        (for {
          soc <- Tables.Society += societyRow
          _   <- Tables.ContactAddress ++= address
          _   <- Tables.SocietyHasContactAddress ++= societyHasContactAddressRow
          _   <- Tables.ContactPhone ++= phone
          _   <- Tables.SocietyHasContactPhone ++= societyHasContactPhoneRow
          _   <- Tables.ContactEmail ++= email
          _   <- Tables.SocietyHasContactEmail ++= societyHasContactEmailRow
        } yield soc).transactionally
      }
    }

    (for {
      add          <- addedSociety
      primaryEmail <-
        ZIO.fromOption(req.payload.contactEmail.find(_.isPrimary).map(_.email)).orElseFail()
      _            <- emailService.sendmail(primaryEmail, "SMS: Registration Token", id.toString, "text/html")
      _            <- Migration.addSociety(id).provideLayer(productionEnvironment).catchAll(e =>
                        ZIO.logError(e.getMessage),
                      )
      reloadable   <- ZIO.service[SMSProviderService]
      service      <- reloadable.get
      _             = service.shutdown()
      _            <- reloadable.reload
    } yield add)
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows Inserted Successfully"))
        case _           => ZIO.fail(AddSocietyFail())
      }
  }

  override def updateSociety(
    req: SimpleRequest[UpdateSocietyData],
    session: SMSSession,
  ): ZIO[SMSProviderService, Throwable, SimpleResponse[Boolean]] = {
    val reqPayload    = req.payload
    val societyUpdate = Tables.Society.filter(_.id === reqPayload.id)
      .map(v => (v.title, v.active, v.dateOfRegistration))
      .update((
        req.payload.title,
        req.payload.active,
        MiscHelper.localDateTimeToTimeStamp(req.payload.dateOfRegistration),
      ))
    (for {
      update <- ZIO.fromMaster(societyUpdate)
    } yield update)
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows Updated Successfully"))
        case _           => ZIO.fail(AddSocietyFail())
      }

  }

  def validateToken(req: SimpleRequest[ValidateSocietyToken])
    : ZIO[SMSProviderService, Throwable, SimpleResponse[Boolean]] =
    ZIO.fromMaster(Tables.VSociety.filter(_.id === req.payload.id).result.headOption)
      .flatMap {
        case Some(_) => ZIO.succeed(SimpleResponse(true, "valid token"))
        case _       => ZIO.succeed(SimpleResponse(false, "Invalid token"))
      }
}
