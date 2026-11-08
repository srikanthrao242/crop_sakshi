package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddUserTask, AssignUserTaskReq, DeleteUserTask, GetUserTask, GetUserTasks, SMSSession, UpdateUserTask, UpdateUserTaskAssignmentReq, UpdateUserTaskTrackingStatusReq, UserTask, UserTasksFilter, VUserTask }
import com.sms.api.data.error.SMSError.{ DatabaseSMSError, UserDoesNotHavePermissionToApprovalError }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.UserTasksRepository.UserTaskService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio._
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.table.Tables
import com.sms.api.util.{ MiscHelper, NotificationsStrings }
import com.sms.api.util.MiscHelper.{ getDbsCoreSMS, randomUUID }

import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object UserTasksRepository {

  type UserTaskService = Service

  trait Service {

    def addUserTask(
      req: SimpleRequest[AddUserTask],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateUserTask(
      req: SimpleRequest[UpdateUserTask],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def deleteUserTask(
      req: SimpleRequest[DeleteUserTask],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def getUserTask(
      req: SimpleRequest[GetUserTask],
      session: SMSSession,
    ): Task[SimpleResponse[Option[VUserTask]]]

    def getUserTaskList(
      req: PaginatedFilteredRequest[GetUserTasks, UserTasksFilter],
      session: SMSSession,
    ): Task[SimpleResponse[List[VUserTask]]]

    def assignUserTask(
      req: SimpleRequest[AssignUserTaskReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateUserTaskAssignment(
      req: SimpleRequest[UpdateUserTaskAssignmentReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateUserTaskTrackingStatus(
      req: SimpleRequest[UpdateUserTaskTrackingStatusReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield UserTasksRepositoryImpl(provider, database._1, config)
    }

}

case class UserTasksRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends UserTaskService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def addUserTask(
    req: SimpleRequest[AddUserTask],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload
    val row     = Tables.UserTaskRow(
      id = UUID.randomUUID(),
      typeOfWork = payload.typeOfWork,
      displayName = payload.displayName,
      description = payload.description,
      dictWorkDuration = payload.dictWorkDuration,
      blockId = payload.blockId,
      active = Some(payload.active),
      createdAt = MiscHelper.sqlTimestampNow(),
    )
    ZIO.fromDBIO(session, Tables.UserTask += row)
      .flatMap {
        case v if v >= 0 => ZIO.succeed(SimpleResponse(true))
        case _           => ZIO.succeed(SimpleResponse(false))
      }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def updateUserTask(
    req: SimpleRequest[UpdateUserTask],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload
    ZIO.fromDBIO(
      session,
      Tables.UserTask.filter(v => v.id === payload.id && v.blockId === payload.blockId)
        .map(v => (v.description, v.displayName, v.typeOfWork, v.dictWorkDuration, v.active))
        .update((
          payload.description,
          payload.displayName,
          payload.typeOfWork,
          payload.dictWorkDuration,
          Some(payload.active),
        )),
    ).flatMap {
      case v if v >= 0 => ZIO.succeed(SimpleResponse(true))
      case _           => ZIO.succeed(SimpleResponse(false))
    }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def deleteUserTask(
    req: SimpleRequest[DeleteUserTask],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(session, Tables.UserTask.filter(_.id === req.payload.id).delete).flatMap {
      case v if v >= 0 => ZIO.succeed(SimpleResponse(true))
      case _           => ZIO.succeed(SimpleResponse(false))
    }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def getUserTask(
    req: SimpleRequest[GetUserTask],
    session: SMSSession,
  ): Task[SimpleResponse[Option[VUserTask]]] =
    ZIO.fromDBIO(session, Tables.VUserTasks.filter(_.id === req.payload.id).result.headOption)
      .map(v => SimpleResponse(v.map(VUserTask.applyRow)))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  override def getUserTaskList(
    req: PaginatedFilteredRequest[GetUserTasks, UserTasksFilter],
    session: SMSSession,
  ): Task[SimpleResponse[List[VUserTask]]] =
    ZIO.fromDBIO(
      session,
      Tables.VUserTasks
        .filterOpt(req.payload.blockId)((t, dn) => t.blockId === dn)
        .filterOpt(req.filter.displayName)((t, dn) => t.displayName === dn)
        .filterOpt(req.filter.description)((t, dn) => t.displayName === dn)
        .result,
    )
      .map(v => SimpleResponse(v.map(VUserTask.applyRow).toList))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  override def assignUserTask(
    req: SimpleRequest[AssignUserTaskReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload      = req.payload
    val assignmentId = randomUUID
    val row          = (status: UUID) =>
      Tables.TaskAssignmentRow(
        id = assignmentId,
        taskId = payload.taskId,
        userId = payload.userId,
        startDate = MiscHelper.localDateTimeToTimeStamp(payload.startDate),
        endDate = Some(MiscHelper.localDateTimeToTimeStamp(payload.endDate)),
        dictWorkStatusId = status,
        approvedBy = payload.approvedBy,
        blockId = payload.blockId,
        active = Some(true),
        createdAt = MiscHelper.sqlTimestampNow(),
      )
    val trackingRow  = (status: UUID) =>
      Tables.TaskTrackingRow(
        id = randomUUID,
        taskAssignmentId = assignmentId,
        userId = payload.userId,
        startDate = MiscHelper.localDateTimeToTimeStamp(payload.startDate),
        endDate = Some(MiscHelper.localDateTimeToTimeStamp(payload.endDate)),
        dictWorkStatusId = status,
        approvedBy = payload.approvedBy,
        blockId = payload.blockId,
        dictWorkApprovalStatusId = None,
        active = Some(true),
        createdAt = MiscHelper.sqlTimestampNow(),
      )
    val notification = Tables.NotificationsRow(
      id = UUID.randomUUID(),
      userId = payload.userId,
      message = NotificationsStrings.notifications("AssignedTask"),
      isRead = Some(false),
      createdAt = Some(MiscHelper.sqlTimestampNow()),
    )
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          status     <- Tables.DictWorkStatus.filter(_.code === "WM_WORK_PENDING").result.head
          assignment <- Tables.TaskAssignment += row(status.id)
          _          <- Tables.TaskTracking += trackingRow(status.id)
          _          <- Tables.Notifications += notification
        } yield assignment).transactionally
      },
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        v => SimpleResponse(v > 0),
      )

  }

  override def updateUserTaskAssignment(
    req: SimpleRequest[UpdateUserTaskAssignmentReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload      = req.payload
    val notification = Tables.NotificationsRow(
      id = UUID.randomUUID(),
      userId = payload.userId,
      message = NotificationsStrings.notifications("UpdatedTask"),
      isRead = Some(false),
      createdAt = Some(MiscHelper.sqlTimestampNow()),
    )
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          assignment <- Tables.TaskAssignment.filter(_.id === req.payload.id)
                          .map(v =>
                            (
                              v.taskId,
                              v.userId,
                              v.startDate,
                              v.dictWorkStatusId,
                              v.endDate,
                              v.approvedBy,
                              v.blockId,
                              v.active,
                            ),
                          )
                          .update((
                            payload.taskId,
                            payload.userId,
                            MiscHelper.localDateTimeToTimeStamp(payload.startDate),
                            payload.dictWorkStatusId,
                            Some(MiscHelper.localDateTimeToTimeStamp(payload.endDate)),
                            payload.approvedBy,
                            payload.blockId,
                            Some(payload.active),
                          ))
          _          <- Tables.TaskTracking.filter(_.taskAssignmentId === req.payload.id)
                          .map(v =>
                            (
                              v.userId,
                              v.startDate,
                              v.endDate,
                              v.dictWorkStatusId,
                              v.approvedBy,
                              v.blockId,
                              v.active,
                              v.createdAt,
                            ),
                          )
                          .update((
                            payload.userId,
                            MiscHelper.localDateTimeToTimeStamp(payload.startDate),
                            Some(MiscHelper.localDateTimeToTimeStamp(payload.endDate)),
                            payload.dictWorkStatusId,
                            payload.approvedBy,
                            payload.blockId,
                            Some(payload.active),
                            MiscHelper.sqlTimestampNow(),
                          ))
          _          <- Tables.Notifications += notification
        } yield assignment
      },
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        v => SimpleResponse(v > 0),
      )
  }

  override def updateUserTaskTrackingStatus(
    req: SimpleRequest[UpdateUserTaskTrackingStatusReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val notification = (userId: UUID) =>
      Tables.NotificationsRow(
        id = UUID.randomUUID(),
        userId = userId,
        message = NotificationsStrings.notifications("UpdatedTask"),
        isRead = Some(false),
        createdAt = Some(MiscHelper.sqlTimestampNow()),
      )
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          isApprovedUserId <-
            Tables.TaskAssignment.filter(v =>
              v.taskId === req.payload.taskId && v.approvedBy === session.userRoleId,
            ).result.headOption
          taskAssignment    =
            isApprovedUserId.getOrElse(throw UserDoesNotHavePermissionToApprovalError())
          update           <-
            Tables.TaskTracking.filter(v => v.taskAssignmentId === taskAssignment.id && v.active)
              .map(v => v.dictWorkApprovalStatusId).update(Some(req.payload.dictWorkApprovalStatus))
          status           <- Tables.DictWorkStatus.filter(_.code === "WM_WORK_COMPLETED").result.head
          _                <- Tables.TaskAssignment.filter(v =>
                                v.id === taskAssignment.id && v.approvedBy === session.userRoleId,
                              ).map(_.dictWorkStatusId).update(status.id)
          _                <- Tables.Notifications += notification(taskAssignment.userId)
        } yield update).transactionally
      },
    ).provideLayer(dbLayer).mapBoth(
      err => DatabaseSMSError(err.getMessage),
      v => SimpleResponse(v > 0),
    )
  }
}
