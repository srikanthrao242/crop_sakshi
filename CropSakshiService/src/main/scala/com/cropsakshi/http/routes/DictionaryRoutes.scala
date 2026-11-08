package com.cropsakshi.http.routes

import com.cropsakshi.api.data.entity.{ CreateDictionaryType, Dictionary, DictionaryAndDictionaryTypeJoin, DictionaryIdOrCode, DictionarySearch, DictionarySearchRequest, DictionaryTextIndexSearch, DictionaryType, DictionaryTypeCode, DictionaryTypeSearch }
import com.cropsakshi.api.data.request.{ PaginatedFilteredRequest, PaginatedRequest, SimpleRequest }
import com.cropsakshi.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.cropsakshi.api.services.repository.{ DictionaryRepositoryService, SessionRepository }
import com.cropsakshi.api.util.Permissions
import com.cropsakshi.http.Environment.AppEnv
import com.cropsakshi.api.data.error.ClientError._
import io.circe.generic.auto._
import sttp.tapir.EndpointInput
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

import java.util.UUID

object DictionaryRoutes {

  val getDictionaryTypeEndpoint = {
    val route = "dictionary" / "type" / "get"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[UUID]])
      .out(jsonBody[SimpleResponse[DictionaryType]])
      .tag("DictionaryType Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.getDictionaryTypeById(req, session).mapToClientError,
      )
  }

  val addDictionaryTypeEndpoint = {
    val route = "dictionary" / "type" / "create"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[CreateDictionaryType]])
      .out(jsonBody[SimpleResponse[DictionaryType]])
      .tag("DictionaryType Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.createDictionaryType(req, session).mapToClientError,
      )
  }

  val updateDictionaryTypeEndpoint = {
    val route = "dictionary" / "type" / "update"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[DictionaryType]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("DictionaryType Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.updateDictionaryType(req, session).mapToClientError,
      )
  }

  val allDictionaryTypeEndpoint = {
    val route = "dictionary" / "type" / "all"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .out(jsonBody[SimpleResponse[Seq[DictionaryType]]])
      .tag("DictionaryType Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.getAllDictionaryType(session).mapToClientError,
      )
  }

  val getDictionaryEndpoint = {
    val route = "dictionary" / "get"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[UUID]])
      .out(jsonBody[SimpleResponse[DictionaryAndDictionaryTypeJoin]])
      .tag("Dictionary Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.getDictionaryById(req, session).mapToClientError,
      )
  }

  val addDictionaryEndpoint = {
    val route = "dictionary" / "create"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[Dictionary]])
      .out(jsonBody[SimpleResponse[DictionaryAndDictionaryTypeJoin]])
      .tag("Dictionary Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.createDictionary(req, session).mapToClientError,
      )
  }

  val updateDictionaryEndpoint = {
    val route = "dictionary" / "update"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[Dictionary]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Dictionary Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.updateDictionary(req, session).mapToClientError,
      )
  }

  val getDictionaryByIdOrCodeEndpoint = {
    val route = "dictionary" / "get" / "id" / "or" / "code"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[DictionaryIdOrCode]])
      .out(jsonBody[SimpleResponse[Dictionary]])
      .tag("Dictionary Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.getDictionaryByIdOrCode(req, session).mapToClientError,
      )
  }

  val allDictionaryEndpoint = {
    val route = "dictionary" / "all"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[PaginatedRequest[UUID]])
      .out(jsonBody[PaginatedResponse[DictionaryAndDictionaryTypeJoin]])
      .tag("Dictionary Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.getAllDictionaryById(req, session).mapToClientError,
      )
  }

  val getDictionaryByCodeEndpoint = {
    val route = "dictionary" / "code"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[PaginatedRequest[DictionaryTypeCode]])
      .out(jsonBody[PaginatedResponse[Dictionary]])
      .tag("Dictionary Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.getDictionaryByTypeCode(req, session).mapToClientError,
      )
  }

  val searchDictionaryByColumnEndpoint = {
    val route: EndpointInput[Unit] = "dictionary" / "search"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[DictionarySearchRequest, DictionarySearch]])
      .out(jsonBody[PaginatedResponse[Dictionary]])
      .tag("Dictionary Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.searchDictionaryByColumn(req, session).mapToClientError,
      )
  }

  val searchDictionaryTypeByColumnEndpoint = {
    val route = "dictionary" / "type" / "search"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[PaginatedRequest[DictionaryTypeSearch]])
      .out(jsonBody[PaginatedResponse[DictionaryType]])
      .tag("DictionaryType Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.searchDictionaryTypeByColumn(req, session).mapToClientError,
      )
  }

  val searchDictionaryByTextIndexEndpoint = {
    val route = "dictionary" / "search" / "index"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[PaginatedRequest[DictionaryTextIndexSearch]])
      .out(jsonBody[PaginatedResponse[Dictionary]])
      .tag("Dictionary Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.searchDictionaryByTextIndex(req, session).mapToClientError,
      )
  }

  val getDictionaryTypeByCodeEndpoint = {
    val route = "dictionary" / "type" / "get" / "by" / "code"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[DictionaryTypeCode]])
      .out(jsonBody[SimpleResponse[Option[DictionaryType]]])
      .tag("DictionaryType Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DICTIONARY),
          ).mapToClientError *>
            DictionaryRepositoryService.getDictionaryTypeByCode(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] =
    List(
      getDictionaryTypeEndpoint.widen[AppEnv],
      allDictionaryTypeEndpoint.widen[AppEnv],
      getDictionaryEndpoint.widen[AppEnv],
      allDictionaryEndpoint.widen[AppEnv],
      getDictionaryByCodeEndpoint.widen[AppEnv],
      searchDictionaryByColumnEndpoint.widen[AppEnv],
      searchDictionaryTypeByColumnEndpoint.widen[AppEnv],
      searchDictionaryByTextIndexEndpoint.widen[AppEnv],
      getDictionaryTypeByCodeEndpoint.widen[AppEnv],
      getDictionaryByIdOrCodeEndpoint.widen[AppEnv],
      addDictionaryTypeEndpoint.widen[AppEnv],
      updateDictionaryTypeEndpoint.widen[AppEnv],
      addDictionaryEndpoint.widen[AppEnv],
      updateDictionaryEndpoint.widen[AppEnv],
    )

}
