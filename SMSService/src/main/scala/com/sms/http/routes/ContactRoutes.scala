package com.sms.http.routes

import com.sms.api.data.entity.{ AddContactAddressReq, AddContactEmailReq, AddContactPhoneReq, ContactEmailData, ContactPhoneData, ContactsAddressData, DeleteContactAddressReq, DeleteContactEmailReq, DeleteContactPhoneReq, GetContactAddressContactToId, GetContactEmailByUserRoleId, GetContactPhoneByUserRoleId, UpdateContactAddressReq, UpdateContactEmailReq, UpdateContactPhoneReq }
import com.sms.api.data.error.ClientError._
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ ContactRepositoryServices, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object ContactRoutes {

  def contactAddressByUserId = {
    val route = "contact" / "address" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetContactAddressContactToId]])
      .out(jsonBody[SimpleResponse[List[ContactsAddressData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.getContactAddressByUserRoleId(req, session).mapToClientError,
      )
  }

  def addContactAddressByUserId = {
    val route = "contact" / "address" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddContactAddressReq]])
      .out(jsonBody[SimpleResponse[List[ContactsAddressData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.addContactAddress(req, session).mapToClientError,
      )
  }

  def updateContactAddressByUserId = {
    val route = "contact" / "address" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateContactAddressReq]])
      .out(jsonBody[SimpleResponse[List[ContactsAddressData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.updateContactAddress(req, session).mapToClientError,
      )
  }

  def deleteContactAddressByUserId = {
    val route = "contact" / "address" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteContactAddressReq]])
      .out(jsonBody[SimpleResponse[List[ContactsAddressData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.deleteContactAddress(req, session).mapToClientError,
      )
  }

  def contactPhoneByUserId = {
    val route = "contact" / "phone" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetContactPhoneByUserRoleId]])
      .out(jsonBody[SimpleResponse[List[ContactPhoneData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.getContactPhoneByUserRoleId(req, session).mapToClientError,
      )
  }

  def addContactPhoneByUserId = {
    val route = "contact" / "phone" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddContactPhoneReq]])
      .out(jsonBody[SimpleResponse[List[ContactPhoneData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.addContactPhone(req, session).mapToClientError,
      )
  }

  def updateContactPhoneByUserId = {
    val route = "contact" / "phone" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateContactPhoneReq]])
      .out(jsonBody[SimpleResponse[List[ContactPhoneData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.updateContactPhone(req, session).mapToClientError,
      )
  }

  def deleteContactPhoneByUserId = {
    val route = "contact" / "phone" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteContactPhoneReq]])
      .out(jsonBody[SimpleResponse[List[ContactPhoneData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.deleteContactPhone(req, session).mapToClientError,
      )
  }

  def contactEmailByUserId = {
    val route = "contact" / "email" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetContactEmailByUserRoleId]])
      .out(jsonBody[SimpleResponse[List[ContactEmailData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.getContactEmailByUserRoleId(req, session).mapToClientError,
      )
  }

  def addContactEmailByUserId = {
    val route = "contact" / "email" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddContactEmailReq]])
      .out(jsonBody[SimpleResponse[List[ContactEmailData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.addContactEmail(req, session).mapToClientError,
      )
  }

  def updateContactEmailByUserId = {
    val route = "contact" / "email" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateContactEmailReq]])
      .out(jsonBody[SimpleResponse[List[ContactEmailData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.updateContactEmail(req, session).mapToClientError,
      )
  }

  def deleteContactEmailByUserId = {
    val route = "contact" / "email" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteContactEmailReq]])
      .out(jsonBody[SimpleResponse[List[ContactEmailData]]])
      .tag("Contacts")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            ContactRepositoryServices.deleteContactEmail(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    contactAddressByUserId.widen[AppEnv],
    addContactAddressByUserId.widen[AppEnv],
    updateContactAddressByUserId.widen[AppEnv],
    deleteContactAddressByUserId.widen[AppEnv],
    contactPhoneByUserId.widen[AppEnv],
    addContactPhoneByUserId.widen[AppEnv],
    deleteContactPhoneByUserId.widen[AppEnv],
    updateContactPhoneByUserId.widen[AppEnv],
    contactEmailByUserId.widen[AppEnv],
    addContactEmailByUserId.widen[AppEnv],
    deleteContactEmailByUserId.widen[AppEnv],
    updateContactEmailByUserId.widen[AppEnv],
  )
}
