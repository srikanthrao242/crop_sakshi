package com.sms.api.services.repository

import com.sms.api.data.entity.{ CreateTaskAssignmentReq, DeleteTaskAssignmentReq, GetAllTaskAssignmentReq, GetTaskAssignmentByTaskIdReq, GetTaskAssignmentReq, GetTaskAssignmentReqFilter, SMSSession, TaskAssignment, UpdateTaskAssignmentReq }
import com.sms.api.data.error.SMSError.{ DatabaseSMSError, TaskAssignmentFailure }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.TaskAssignmentRepository.TaskAssignmentService
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio.{ Task, ULayer, ZIO, ZLayer }
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.util.MiscHelper.getDbsCoreSMS

import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object TaskAssignmentRepository {

  type TaskAssignmentService = Service

  trait Service {

    def createTaskAssignment(
      req: SimpleRequest[CreateTaskAssignmentReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateTaskAssignment(
      req: SimpleRequest[UpdateTaskAssignmentReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def deleteTaskAssignment(
      req: SimpleRequest[DeleteTaskAssignmentReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def getAllTaskAssignment(
      req: PaginatedFilteredRequest[GetAllTaskAssignmentReq, GetTaskAssignmentReqFilter],
      session: SMSSession,
    ): Task[PaginatedResponse[TaskAssignment]]

    def getTaskAssignment(
      req: SimpleRequest[GetTaskAssignmentReq],
      session: SMSSession,
    ): Task[SimpleResponse[Option[TaskAssignment]]]

    def getTaskAssignmentByTaskId(
      req: SimpleRequest[GetTaskAssignmentByTaskIdReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[TaskAssignment]]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield TaskAssignmentRepositoryImpl(provider, database._1, config)
    }

}

case class TaskAssignmentRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends TaskAssignmentService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def createTaskAssignment(
    req: SimpleRequest[CreateTaskAssignmentReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload
    val row     = Tables.TaskAssignmentRow(
      id = UUID.randomUUID(),
      taskId = payload.taskId,
      userId = payload.userId,
      startDate = MiscHelper.localDateTimeToTimeStamp(payload.startDate),
      endDate = MiscHelper.localDateTimeToTimeStamp(payload.endDate),
      dictWorkStatusId = payload.dictWorkStatusId,
      approvedBy = payload.approvedBy,
      blockId = payload.blockId,
      active = Some(true),
      createdAt = MiscHelper.sqlTimestampNow(),
    )

    ZIO.fromDBIO(session, Tables.TaskAssignment += row)
      .flatMap {
        case i if i > 0 => ZIO.succeed(SimpleResponse(true))
        case _          => ZIO.fail(TaskAssignmentFailure())
      }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  }

  override def updateTaskAssignment(
    req: SimpleRequest[UpdateTaskAssignmentReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload
    val row     = Tables.TaskAssignmentRow(
      id = payload.id,
      taskId = payload.taskId,
      userId = payload.userId,
      startDate = MiscHelper.localDateTimeToTimeStamp(payload.startDate),
      endDate = MiscHelper.localDateTimeToTimeStamp(payload.endDate),
      dictWorkStatusId = payload.dictWorkStatusId,
      approvedBy = payload.approvedBy,
      blockId = payload.blockId,
      active = payload.active,
      createdAt = MiscHelper.sqlTimestampNow(),
    )
    ZIO.fromDBIO(session, Tables.TaskAssignment.insertOrUpdate(row))
      .flatMap {
        case i if i > 0 => ZIO.succeed(SimpleResponse(true))
        case _          => ZIO.fail(TaskAssignmentFailure())
      }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  }

  override def deleteTaskAssignment(
    req: SimpleRequest[DeleteTaskAssignmentReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] =
    ZIO.fromDBIO(session, Tables.TaskAssignment.filter(_.id === req.payload.id).delete)
      .flatMap {
        case i if i > 0 => ZIO.succeed(SimpleResponse(true))
        case _          => ZIO.fail(TaskAssignmentFailure())
      }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  override def getAllTaskAssignment(
    req: PaginatedFilteredRequest[GetAllTaskAssignmentReq, GetTaskAssignmentReqFilter],
    session: SMSSession,
  ): Task[PaginatedResponse[TaskAssignment]] = {
    val payload = req.payload
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          data <-
            Tables.VUserTasks
              .filter(_.blockId === payload.blockId)
              .filterOpt(req.filter.taskDisplayName)((vu, f) => vu.description === f)
              .filterOpt(req.filter.taskDisplayName)((vu, f) => vu.displayName === f)
              .filterOpt(req.filter.workDurationDisplayName)((vu, f) =>
                vu.workDurationDisplayName === f,
              )
              .filterOpt(req.filter.workDurationDescription)((vu, f) =>
                vu.workDurationDescription === f,
              )
              .filterOpt(req.filter.workTypeDisplayName)((vu, f) => vu.workTypeDisplayName === f)
              .filterOpt(req.filter.workTypeDescription)((vu, f) => vu.workTypeDescription === f)
              .drop(req.offset)
              .take(req.limit)
              .result
          count = data.size
        } yield PaginatedResponse.applyWithFn(
          data.toList,
          count,
          req.offset,
          req.limit,
          TaskAssignment.apply,
        )
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def getTaskAssignment(
    req: SimpleRequest[GetTaskAssignmentReq],
    session: SMSSession,
  ): Task[SimpleResponse[Option[TaskAssignment]]] =
    ZIO.fromDBIO(
      session,
      Tables.VUserTasks.filter(_.id === req.payload.id).filterOpt(req.payload.blockId)((t, b) =>
        t.blockId === b,
      )
        .result.headOption,
    )
      .flatMap { v =>
        ZIO.succeed(SimpleResponse(v.map(TaskAssignment.apply)))
      }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  override def getTaskAssignmentByTaskId(
    req: SimpleRequest[GetTaskAssignmentByTaskIdReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[TaskAssignment]]] =
    ZIO.fromDBIO(
      session,
      Tables.VUserTasks.filter(_.taskId === req.payload.taskId)
        .filterOpt(req.payload.blockId)((t, b) => t.blockId === b)
        .result,
    )
      .flatMap { v =>
        ZIO.succeed(SimpleResponse(v.map(TaskAssignment.apply).toList))
      }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
}
