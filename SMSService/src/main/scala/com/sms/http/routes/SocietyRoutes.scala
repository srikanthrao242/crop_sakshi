package com.sms.http.routes

import com.sms.api.data.entity.{ AddSocietyData, AddSocietyRequest, GetAllSocietyReq, SearchSocietyFilter, Society, SocietyData, UpdateSocietyData, UpdateSocietyRequest, ValidateSocietyToken }
import com.sms.api.data.error.ClientError._
import com.sms.api.data.error.SMSError.httpErrors
import com.sms.api.data.request.{ PaginatedFilteredRequest, PaginatedRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.repository.{ SessionRepository, SocietyRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import sttp.tapir.json.circe.jsonBody
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._
import io.circe.generic.auto._

object SocietyRoutes {

  def getAllSocieties = {
    val route = "society" / "get" / "all"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[GetAllSocietyReq, SearchSocietyFilter]])
      .out(jsonBody[PaginatedResponse[SocietyData]])
      .tag("Society Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_SOCIETY_VIEW),
          ).mapToClientError *>
            SocietyRepository.getAllSocieties(req, session)
              .mapToClientError,
      )
  }

  def addSociety = {
    val route = "society" / "add"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[AddSocietyData]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Society Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_SOCIETY_EDIT),
          ).mapToClientError *>
            SocietyRepository.addSociety(req, session)
              .mapToClientError,
      )
  }

  def updateSociety = {
    val route = "society" / "update"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateSocietyData]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Society Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_SOCIETY_EDIT),
          ).mapToClientError *>
            SocietyRepository.updateSociety(req, session)
              .mapToClientError,
      )
  }

  def validateTokenEndpoint = {
    val route = "validate" / "token"
    endpoint
      .in(route)
      .in(jsonBody[SimpleRequest[ValidateSocietyToken]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Society Endpoints")
      .errorOut(httpErrors)
      .zServerLogic(req => SocietyRepository.validateToken(req).mapToClientError)
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] =
    List(
      getAllSocieties.widen[AppEnv],
      addSociety.widen[AppEnv],
      updateSociety.widen[AppEnv],
      validateTokenEndpoint.widen[AppEnv],
    )

}
