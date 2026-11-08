package com.sms.http.routes

import com.sms.api.data.entity._
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ DocumentRepository, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import com.sms.api.data.error.ClientError._
import io.circe.generic.auto._
import sttp.tapir.EndpointInput
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object DocumentRoutes {

  def createDocumentEndpoint = {
    val route = "document" / "create"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(multipartBody[DocumentUpload])
      .out(jsonBody[SimpleResponse[Seq[DocumentGet]]])
      .tag("Document Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_CREATE_DOCUMENT),
          )
            .mapToClientError *> DocumentRepository.createDocument(req, session).mapToClientError,
      )
  }

  def getDocumentsEndpoint = {
    val route = "document" / "get" / "all"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[DocumentGetById]])
      .out(jsonBody[SimpleResponse[Seq[DocumentGet]]])
      .tag("Document Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DOCUMENT),
          )
            .mapToClientError *>
            DocumentRepository.getDocuments(req, session).mapToClientError,
      )
  }

  def downloadDocumentEndpoint = {
    val route = "document" / "download"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[DocumentDownload]])
      .out(jsonBody[SimpleResponse[DocumentDownloadResponse]])
      .tag("Document Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_DOCUMENT),
          )
            .mapToClientError *>
            DocumentRepository.downloadDocument(req, session).mapToClientError,
      )
  }

  def editDocumentEndpoint = {
    val route = "document" / "edit"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[DocumentEdit]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Document Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_DOCUMENT),
          )
            .mapToClientError *>
            DocumentRepository.editDocument(req, session).mapToClientError,
      )
  }

  def deleteDocumentEndpoint = {
    val route = "document" / "delete"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[DocumentDelete]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Document Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_DOCUMENT),
          )
            .mapToClientError *>
            DocumentRepository.deleteDocument(req, session).mapToClientError,
      )
  }

  def shareDocumentEndpoint = {
    val route = "document" / "share"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[DocumentShareReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Document Endpoints")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_DOCUMENT),
          )
            .mapToClientError *>
            DocumentRepository.shareDocument(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] =
    List(
      createDocumentEndpoint.widen[AppEnv],
      downloadDocumentEndpoint.widen[AppEnv],
      editDocumentEndpoint.widen[AppEnv],
      deleteDocumentEndpoint.widen[AppEnv],
      getDocumentsEndpoint.widen[AppEnv],
      shareDocumentEndpoint.widen[AppEnv],
    )

}
