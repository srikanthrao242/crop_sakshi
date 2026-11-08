package com.sms.http.routes

import cats.implicits._
import com.sms.api.data.entity.{ CreateEventNotificationsReq, EventNotifications, EventNotificationsReq, MarkReadReq, RemoveEventNotificationsReq, UpdateEventNotificationsReq }
import com.sms.api.data.error.ClientError.{ ApiError, mapError }
import com.sms.api.data.error.SMSError.StreamNotificationsError
import com.sms.api.data.request.{ PaginatedRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.repository.{ SessionRepository, UserNotificationsRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import sttp.capabilities.zio.ZioStreams
import sttp.model.sse.ServerSentEvent
import sttp.tapir.server.http4s.ztapir.serverSentEventsBody
import sttp.tapir.ztapir.ZServerEndpoint
import zio._
import io.circe._
import io.circe.syntax._
import zio.stream.ZStream
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._
import sttp.tapir.generic.auto.schemaForCaseClass

object NotificationsRoutes {

  val pollingInterval = 5.seconds

  private def notificationEndpoint =
    SessionRoutes.secureEndpointUrl
      .get
      .in("notifications")
      .out(serverSentEventsBody)
      .tag("Notifications")
      .serverLogic(session =>
        _ =>
          (for {
            // Get unread notifications from the repository
            notifications <- UserNotificationsRepository.getUnreadNotifications(session)
            // Create a stream of ServerSentEvent from the notifications
            eventStream    = ZStream.fromIterable(notifications.payload.map { notification =>
                               ServerSentEvent(
                                 data = Some(notification.asJson.noSpaces),
                                 eventType = None,
                                 id = None,
                                 retry = None,
                               )
                             }).schedule(Schedule.spaced(pollingInterval))
          } yield eventStream).mapToClientError,
      )

  private def markReadNotificationEndpoint =
    SessionRoutes.secureEndpoint
      .post
      .in("notifications" / "read")
      .in(jsonBody[SimpleRequest[MarkReadReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Notifications")
      .serverLogic(session =>
        req =>
          UserNotificationsRepository.markAsRead(req.payload, session).mapToClientError,
      )

  private def getAllEventNotifications =
    SessionRoutes.secureEndpoint
      .post
      .in("event" / "notifications" / "get" / "all")
      .in(jsonBody[PaginatedRequest[EventNotificationsReq]])
      .out(jsonBody[PaginatedResponse[EventNotifications]])
      .tag("Notifications")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            "event" / "notifications" / "add",
            List(Permissions.WM_VIEW_EVENT_NOTIFICATIONS),
          ).mapToClientError *>
            UserNotificationsRepository.getAllEventNotifications(req, session).mapToClientError,
      )

  private def createEventNotifications =
    SessionRoutes.secureEndpoint
      .post
      .in("event" / "notifications" / "add")
      .in(jsonBody[SimpleRequest[CreateEventNotificationsReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Notifications")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            "event" / "notifications" / "add",
            List(Permissions.WM_EDIT_EVENT_NOTIFICATIONS),
          ).mapToClientError *>
            UserNotificationsRepository.createEventNotification(req, session).mapToClientError,
      )

  private def updateEventNotifications =
    SessionRoutes.secureEndpoint
      .post
      .in("event" / "notifications" / "update")
      .in(jsonBody[SimpleRequest[UpdateEventNotificationsReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Notifications")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            "event" / "notifications" / "update",
            List(Permissions.WM_EDIT_EVENT_NOTIFICATIONS),
          ).mapToClientError *>
            UserNotificationsRepository.updateEventNotification(req, session).mapToClientError,
      )

  private def removeEventNotifications =
    SessionRoutes.secureEndpoint
      .post
      .in("event" / "notifications" / "remove")
      .in(jsonBody[SimpleRequest[RemoveEventNotificationsReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Notifications")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            "event" / "notifications" / "remove",
            List(Permissions.WM_EDIT_EVENT_NOTIFICATIONS),
          ).mapToClientError *>
            UserNotificationsRepository.removeEventNotification(req, session).mapToClientError,
      )

  val routes: Seq[ZServerEndpoint[AppEnv, Any with ZioStreams]] =
    Seq(
      notificationEndpoint.widen[AppEnv],
      markReadNotificationEndpoint.widen[AppEnv],
      getAllEventNotifications.widen[AppEnv],
      createEventNotifications.widen[AppEnv],
      updateEventNotifications.widen[AppEnv],
      removeEventNotifications.widen[AppEnv],
    )

}
