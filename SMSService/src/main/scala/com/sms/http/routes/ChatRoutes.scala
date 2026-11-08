package com.sms.http.routes

import com.sms.api.data.entity.{ ChatMessageGroup, ChatMessages, FetchGroups, FetchMessagesInGroup, SendMessage }
import com.sms.api.data.request.{ PaginatedRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.repository.{ ChatRepository, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object ChatRoutes {

  def getAllMessages = {
    val route = "chat" / "get" / "messages"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[PaginatedRequest[FetchMessagesInGroup]])
      .out(jsonBody[PaginatedResponse[ChatMessages]])
      .tag("chat")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_CHAT),
          ).mapToClientError *>
            ChatRepository.fetchMessagesInGroup(req, session).mapToClientError,
      )
  }

  def sendMessage = {
    val route = "chat" / "send" / "message"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[SendMessage]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("chat")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_CHAT),
          ).mapToClientError *>
            ChatRepository.sendMessage(req, session).mapToClientError,
      )
  }

  def getAllGroups = {
    val route = "chat" / "groups" / "all"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[FetchGroups]])
      .out(jsonBody[SimpleResponse[Seq[ChatMessageGroup]]])
      .tag("chat")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_CHAT),
          ).mapToClientError *>
            ChatRepository.getAllGroups(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getAllMessages.widen[AppEnv],
    sendMessage.widen[AppEnv],
    getAllGroups.widen[AppEnv],
  )

}
