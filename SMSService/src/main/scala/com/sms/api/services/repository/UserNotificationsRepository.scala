package com.sms.api.services.repository

import com.sms.api.data.entity.{ CreateEventNotificationsReq, EventNotifications, EventNotificationsReq, MarkReadReq, Notifications, RemoveEventNotificationsReq, SMSSession, SaveNotificationReq, UpdateEventNotificationsReq }
import com.sms.api.data.error.SMSError.{ AddNotificationsError, DatabaseSMSError, UpdateNotificationsError }
import com.sms.api.data.request.{ PaginatedRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio.{ Task, ULayer, ZIO, ZLayer }
import com.sms.api.services.repository.UserNotificationsRepository.UserNotificationsService
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import com.sms.api.util.MiscHelper.{ getDbsCoreSMS, sqlTimestampNow }
import zio.macros.accessible
import com.sms.api.interop.syntax._
import sttp.model.sse.ServerSentEvent
import zio.stream.ZStream
import io.circe.syntax._
import io.circe._

import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object UserNotificationsRepository {

  type UserNotificationsService = Service

  trait Service {

    def saveNotification(
      req: SaveNotificationReq,
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def getUnreadNotifications(session: SMSSession): Task[SimpleResponse[Seq[Notifications]]]

    def markAsRead(req: MarkReadReq, session: SMSSession): Task[SimpleResponse[Boolean]]

    def getAllEventNotifications(
      req: PaginatedRequest[EventNotificationsReq],
      session: SMSSession,
    ): Task[PaginatedResponse[EventNotifications]]

    def createEventNotification(
      req: SimpleRequest[CreateEventNotificationsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateEventNotification(
      req: SimpleRequest[UpdateEventNotificationsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def removeEventNotification(
      req: SimpleRequest[RemoveEventNotificationsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield UserNotificationsRepositoryImpl(provider, database._1, config)
    }

}

case class UserNotificationsRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends UserNotificationsService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def saveNotification(
    req: SaveNotificationReq,
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val row = Tables.NotificationsRow(
      id = UUID.randomUUID(),
      userId = session.userRoleId,
      message = req.message,
      isRead = Some(false),
      createdAt = Some(MiscHelper.sqlTimestampNow()),
    )

    ZIO.fromDBIO(session, Tables.Notifications += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "added row successfully"))
        case _           => ZIO.fail(AddNotificationsError())
      }

  }

  override def getUnreadNotifications(session: SMSSession)
    : Task[SimpleResponse[Seq[Notifications]]] =
    ZIO.fromDBIO(
      session,
      Tables.Notifications.filter(v => v.userId === session.userRoleId && v.isRead === false).result,
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        v => SimpleResponse(v.map(Notifications.applyRow)),
      )

  override def markAsRead(req: MarkReadReq, session: SMSSession): Task[SimpleResponse[Boolean]] =
    ZIO.fromDBIO(
      session,
      Tables.Notifications.filter(_.id inSet req.id).map(_.isRead).update(Some(true)),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "updated row successfully"))
        case _           => ZIO.fail(UpdateNotificationsError())
      }

  override def getAllEventNotifications(
    req: PaginatedRequest[EventNotificationsReq],
    session: SMSSession,
  ): Task[PaginatedResponse[EventNotifications]] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          notifications <- if (req.payload.withImage) {
                             Tables.EventNotification
                               .filter(v => v.inactiveDate >= sqlTimestampNow())
                               .filterOpt(req.payload.referenceId)((f, id) => f.referenceId === id)
                               .result
                           } else {
                             Tables.EventNotification
                               .filterOpt(req.payload.referenceId)((f, id) => f.referenceId === id)
                               .result
                           }
          count         <- Tables.EventNotification
                             .filterOpt(req.payload.referenceId)((f, id) =>
                               f.referenceId === id,
                             ).countDistinct.result
        } yield (notifications, count)
      },
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        { case (v, count) =>
          PaginatedResponse(
            v.map(s => {
              if (req.payload.withImage) {
                EventNotifications.applyRow(s)
              } else {
                EventNotifications.applyRow(s.copy(image = None))
              }
            }).toList,
            count,
            req.offset,
            req.limit,
          )
        },
      )
  }

  override def createEventNotification(
    req: SimpleRequest[CreateEventNotificationsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val row = Tables.EventNotificationRow(
      id = MiscHelper.randomUUID,
      userRoleId = session.userRoleId,
      referenceId = req.payload.referenceId,
      createdDate = sqlTimestampNow(),
      updatedDate = sqlTimestampNow(),
      active = Some(true),
      displayMessage = req.payload.displayMessage,
      reason = req.payload.reason,
      dueDate = MiscHelper.localDateTimeToTimeStamp(req.payload.dueDate),
      inactiveDate = MiscHelper.localDateTimeToTimeStamp(req.payload.inactiveDate),
      image = req.payload.image,
    )

    ZIO.fromDBIO(session, Tables.EventNotification += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "created row successfully"))
        case _           => ZIO.fail(UpdateNotificationsError())
      }
  }

  override def updateEventNotification(
    req: SimpleRequest[UpdateEventNotificationsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload
    ZIO.fromDBIO(
      session,
      Tables.EventNotification.filter(_.id === payload.id)
        .map(v => (v.reason, v.image, v.inactiveDate, v.dueDate, v.displayMessage, v.active))
        .update((
          payload.reason,
          payload.image,
          MiscHelper.localDateTimeToTimeStamp(payload.inactiveDate),
          MiscHelper.localDateTimeToTimeStamp(payload.dueDate),
          payload.displayMessage,
          payload.active,
        )),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "updated row successfully"))
        case _           => ZIO.fail(UpdateNotificationsError())
      }
  }

  override def removeEventNotification(
    req: SimpleRequest[RemoveEventNotificationsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(session, Tables.EventNotification.filter(_.id === req.payload.id).delete)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "removed row successfully"))
        case _           => ZIO.fail(UpdateNotificationsError())
      }
  }
}
