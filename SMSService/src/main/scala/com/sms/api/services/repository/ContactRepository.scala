package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddContactAddressReq, AddContactEmailReq, AddContactPhoneReq, ContactEmailData, ContactPhoneData, ContactsAddressData, DeleteContactAddressReq, DeleteContactEmailReq, DeleteContactPhoneReq, GetContactAddressContactToId, GetContactEmailByUserRoleId, GetContactPhoneByUserRoleId, PersonContact, SMSSession, SocietyContact, UpdateContactAddressReq, UpdateContactEmailReq, UpdateContactPhoneReq }
import com.sms.api.data.error.SMSError.DatabaseSMSError
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.ContactRepositoryServices.ContactRepositoryServices
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio._
import com.sms.api.interop.syntax._
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper.{ getDbsCoreSMS, sqlTimestampNow }
import zio.macros.accessible

import java.util.UUID.randomUUID
import scala.concurrent.ExecutionContext

@accessible
object ContactRepositoryServices {
  type ContactRepositoryServices = Service

  trait Service {

    def getContactAddressByUserRoleId(
      req: SimpleRequest[GetContactAddressContactToId],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactsAddressData]]]

    def getContactPhoneByUserRoleId(
      req: SimpleRequest[GetContactPhoneByUserRoleId],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactPhoneData]]]

    def getContactEmailByUserRoleId(
      req: SimpleRequest[GetContactEmailByUserRoleId],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactEmailData]]]

    def addContactAddress(
      req: SimpleRequest[AddContactAddressReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactsAddressData]]]

    def addContactPhone(
      req: SimpleRequest[AddContactPhoneReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactPhoneData]]]

    def addContactEmail(
      req: SimpleRequest[AddContactEmailReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactEmailData]]]

    def updateContactPhone(
      req: SimpleRequest[UpdateContactPhoneReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactPhoneData]]]

    def updateContactEmail(
      req: SimpleRequest[UpdateContactEmailReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactEmailData]]]

    def updateContactAddress(
      req: SimpleRequest[UpdateContactAddressReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactsAddressData]]]

    def deleteContactAddress(
      req: SimpleRequest[DeleteContactAddressReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactsAddressData]]]

    def deleteContactPhone(
      req: SimpleRequest[DeleteContactPhoneReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactPhoneData]]]

    def deleteContactEmail(
      req: SimpleRequest[DeleteContactEmailReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[ContactEmailData]]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield ContactRepositoryImpl(provider, database._1, config)
    }
}

case class ContactRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends ContactRepositoryServices {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def getContactAddressByUserRoleId(
    req: SimpleRequest[GetContactAddressContactToId],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactsAddressData]]] = {
    (req.payload.id match {
      case PersonContact(cId)  =>
        ZIO.fromMaster(Tables.VUserRoleHasContactAddress.filter(_.userRoleId === cId).result)
          .map(v => SimpleResponse(v.map(ContactsAddressData.applyWithRow).toList))
      case SocietyContact(sId) =>
        ZIO.fromMaster(Tables.VSocietyHasContactAddress.filter(_.societyId === sId).result)
          .map(v => SimpleResponse(v.map(ContactsAddressData.applyWithRow).toList))
    })
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def addContactAddress(
    req: SimpleRequest[AddContactAddressReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactsAddressData]]] = {
    val id      = randomUUID()
    val payload = req.payload
    val row     = Tables.ContactAddressRow(
      id = id,
      dictAddressTypeId = payload.dictAddressTypeId,
      street1 = payload.street1,
      street2 = payload.street2,
      city = payload.city,
      dictStateId = payload.stateId,
      zipCode = payload.zipCode,
      dictCountryId = payload.countryId,
      isPrimary = payload.isPrimary,
    )

    (payload.contactsTo match {
      case PersonContact(pId)  =>
        val personHasContactRow = Tables.PersonHasContactAddressRow(
          personId = pId,
          contactAddressId = id,
          startDate = sqlTimestampNow(),
          endDate = None,
        )
        ZIO.fromMaster { implicit ec: ExecutionContext =>
          (for {
            add <- Tables.ContactAddress += row
            _   <- Tables.PersonHasContactAddress += personHasContactRow
          } yield add).transactionally
        }
      case SocietyContact(sId) =>
        val societyHasContactRow = Tables.SocietyHasContactAddressRow(
          societyId = sId,
          contactAddressId = id,
          startDate = sqlTimestampNow(),
          endDate = None,
        )
        ZIO.fromMaster { implicit ec: ExecutionContext =>
          (for {
            add <- Tables.ContactAddress += row
            _   <- Tables.SocietyHasContactAddress += societyHasContactRow
          } yield add).transactionally
        }
    }).provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage)) *> getContactAddressByUserRoleId(
      SimpleRequest(GetContactAddressContactToId(payload.contactsTo)),
      session,
    )
  }

  override def deleteContactAddress(
    req: SimpleRequest[DeleteContactAddressReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactsAddressData]]] = {
    (req.payload.contactsTo match {
      case SocietyContact(_) =>
        ZIO.fromMaster { implicit ec: ExecutionContext =>
          (for {
            _      <-
              Tables.SocietyHasContactAddress.filter(_.contactAddressId === req.payload.id).delete
            delete <- Tables.ContactAddress.filter(_.id === req.payload.id).delete
          } yield delete).transactionally
        }
      case PersonContact(_)  =>
        ZIO.fromMaster { implicit ec: ExecutionContext =>
          (for {
            _      <- Tables.PersonHasContactAddress.filter(_.contactAddressId === req.payload.id).delete
            delete <- Tables.ContactAddress.filter(_.id === req.payload.id).delete
          } yield delete).transactionally
        }
    })
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getContactAddressByUserRoleId(
    SimpleRequest(GetContactAddressContactToId(req.payload.contactsTo)),
    session,
  )

  override def getContactPhoneByUserRoleId(
    req: SimpleRequest[GetContactPhoneByUserRoleId],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactPhoneData]]] = {
    (req.payload.id match {
      case PersonContact(cId)  =>
        ZIO.fromMaster(Tables.VUserRoleHasContactPhone.filter(_.userRoleId === cId).result)
          .map(v => SimpleResponse(v.map(ContactPhoneData.applyRow).toList))
      case SocietyContact(sId) =>
        ZIO.fromMaster(Tables.VSocietyHasContactPhone.filter(_.societyId === sId).result)
          .map(v => SimpleResponse(v.map(ContactPhoneData.applyRow).toList))
    })
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def addContactPhone(
    req: SimpleRequest[AddContactPhoneReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactPhoneData]]] = {
    val id       = randomUUID()
    val phoneRow = Tables.ContactPhoneRow(
      id = id,
      dictPhoneTypeId = req.payload.dictPhoneTypeId,
      phone = Some(req.payload.phone),
      isPrimary = req.payload.isPrimary,
    )
    val add      = req.payload.contactsTo match {
      case PersonContact(pId)  =>
        val personHasContactRow = Tables.PersonHasContactPhoneRow(
          personId = pId,
          contactPhoneId = id,
          startDate = sqlTimestampNow(),
          endDate = None,
        )
        ZIO.fromMaster { implicit ec: ExecutionContext =>
          (for {
            add <- Tables.ContactPhone += phoneRow
            _   <- Tables.PersonHasContactPhone += personHasContactRow
          } yield add).transactionally
        }
      case SocietyContact(sId) =>
        val societyHasContactRow = Tables.SocietyHasContactPhoneRow(
          societyId = sId,
          contactPhoneId = id,
          startDate = sqlTimestampNow(),
          endDate = None,
        )
        ZIO.fromMaster { implicit ec: ExecutionContext =>
          (for {
            add <- Tables.ContactPhone += phoneRow
            _   <- Tables.SocietyHasContactPhone += societyHasContactRow
          } yield add).transactionally
        }
    }
    {
      add
        .provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))
    } *> getContactPhoneByUserRoleId(
      SimpleRequest(GetContactPhoneByUserRoleId(req.payload.contactsTo)),
      session,
    )
  }

  override def deleteContactPhone(
    req: SimpleRequest[DeleteContactPhoneReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactPhoneData]]] = {
    (req.payload.contactsTo match {
      case SocietyContact(_) =>
        ZIO.fromMaster { implicit ec: ExecutionContext =>
          (for {
            _      <- Tables.SocietyHasContactPhone.filter(_.contactPhoneId === req.payload.id).delete
            delete <- Tables.ContactPhone.filter(_.id === req.payload.id).delete
          } yield delete).transactionally
        }
      case PersonContact(_)  =>
        ZIO.fromMaster { implicit ec: ExecutionContext =>
          (for {
            _      <- Tables.PersonHasContactPhone.filter(_.contactPhoneId === req.payload.id).delete
            delete <- Tables.ContactAddress.filter(_.id === req.payload.id).delete
          } yield delete).transactionally
        }
    })
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getContactPhoneByUserRoleId(
    SimpleRequest(GetContactPhoneByUserRoleId(req.payload.contactsTo)),
    session,
  )

  override def updateContactPhone(
    req: SimpleRequest[UpdateContactPhoneReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactPhoneData]]] = {
    ZIO.fromMaster(Tables.ContactPhone
      .filter(_.id === req.payload.id)
      .map(v => (v.phone, v.dictPhoneTypeId, v.isPrimary))
      .update((Some(req.payload.phone), req.payload.dictPhoneTypeId, req.payload.isPrimary)))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getContactPhoneByUserRoleId(
    SimpleRequest(GetContactPhoneByUserRoleId(req.payload.contactsTo)),
    session,
  )

  override def getContactEmailByUserRoleId(
    req: SimpleRequest[GetContactEmailByUserRoleId],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactEmailData]]] =
    (req.payload.id match {
      case PersonContact(cId)  =>
        ZIO.fromMaster(Tables.VUserRoleHasContactEmail.filter(_.userRoleId === cId).result)
          .map(v => SimpleResponse(v.map(ContactEmailData.applyRow).toList))
      case SocietyContact(sId) =>
        ZIO.fromMaster(Tables.VSocietyHasContactEmail.filter(_.societyId === sId).result)
          .map(v => SimpleResponse(v.map(ContactEmailData.applyRow).toList))
    })
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  override def addContactEmail(
    req: SimpleRequest[AddContactEmailReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactEmailData]]] = {
    val id       = randomUUID()
    val emailRow = Tables.ContactEmailRow(
      id = id,
      dictEmailTypeId = req.payload.dictEmailTypeId,
      email = Some(req.payload.email),
      isPrimary = req.payload.isPrimary,
    )
    (req.payload.contactsTo match {
      case PersonContact(pId)  =>
        val personHasContactRow = Tables.PersonHasContactEmailRow(
          personId = pId,
          contactEmailId = id,
          startDate = sqlTimestampNow(),
          endDate = None,
        )
        ZIO.fromMaster { implicit ec: ExecutionContext =>
          (for {
            add <- Tables.ContactEmail += emailRow
            _   <- Tables.PersonHasContactEmail += personHasContactRow
          } yield add).transactionally
        }
      case SocietyContact(sId) =>
        val societyHasContactRow = Tables.SocietyHasContactEmailRow(
          societyId = sId,
          contactEmailId = id,
          startDate = sqlTimestampNow(),
          endDate = None,
        )
        ZIO.fromMaster { implicit ec: ExecutionContext =>
          (for {
            add <- Tables.ContactEmail += emailRow
            _   <- Tables.SocietyHasContactEmail += societyHasContactRow
          } yield add).transactionally
        }
    }).provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getContactEmailByUserRoleId(
    SimpleRequest(GetContactEmailByUserRoleId(req.payload.contactsTo)),
    session,
  )

  override def updateContactEmail(
    req: SimpleRequest[UpdateContactEmailReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactEmailData]]] = {
    ZIO.fromMaster(
      Tables.ContactEmail
        .filter(_.id === req.payload.id)
        .map(v => (v.email, v.dictEmailTypeId, v.isPrimary))
        .update((Some(req.payload.email), req.payload.dictEmailTypeId, req.payload.isPrimary)),
    ).provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getContactEmailByUserRoleId(
    SimpleRequest(GetContactEmailByUserRoleId(req.payload.contactsTo)),
    session,
  )

  override def deleteContactEmail(
    req: SimpleRequest[DeleteContactEmailReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactEmailData]]] = {
    ZIO.fromMaster { implicit ec: ExecutionContext =>
      (for {
        _      <- Tables.SocietyHasContactEmail.filter(_.contactEmailId === req.payload.id).delete
        _      <- Tables.PersonHasContactEmail.filter(_.contactEmailId === req.payload.id).delete
        delete <- Tables.ContactEmail.filter(_.id === req.payload.id).delete
      } yield delete).transactionally
    }.provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getContactEmailByUserRoleId(
    SimpleRequest(GetContactEmailByUserRoleId(req.payload.contactsTo)),
    session,
  )

  override def updateContactAddress(
    req: SimpleRequest[UpdateContactAddressReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[ContactsAddressData]]] = {
    ZIO.fromMaster(Tables.ContactAddress
      .filter(_.id === req.payload.id)
      .map(v =>
        (
          v.city,
          v.street1,
          v.street2,
          v.dictAddressTypeId,
          v.dictStateId,
          v.dictCountryId,
          v.zipCode,
          v.isPrimary,
        ),
      )
      .update((
        req.payload.city,
        req.payload.street1,
        req.payload.street2,
        req.payload.dictAddressTypeId,
        req.payload.stateId,
        req.payload.countryId,
        req.payload.zipCode,
        req.payload.isPrimary,
      ))).provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getContactAddressByUserRoleId(
    SimpleRequest(GetContactAddressContactToId(req.payload.contactsTo)),
    session,
  )
}
