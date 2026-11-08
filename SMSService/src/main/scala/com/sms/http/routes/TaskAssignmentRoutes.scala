package com.sms.http.routes

import com.sms.api.data.entity._
import com.sms.api.data.error.SMSError.httpErrors
import com.sms.api.data.error.ClientError._
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.repository.{ SessionRepository, TaskAssignmentRepository, UserTasksRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

import java.util.UUID

object TaskAssignmentRoutes {

  def addUserTaskAssignmentEndpoint = {
    val route = "user" / "task" / "assignment"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[CreateTaskAssignmentReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users Tasks assignment")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER_TASK),
          ).mapToClientError *>
            TaskAssignmentRepository.createTaskAssignment(req, session)
              .mapToClientError,
      )
  }

  def updateUserTaskAssignmentEndpoint = {
    val route = "user" / "task" / "assignment" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateTaskAssignmentReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users Tasks assignment")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER_TASK),
          ).mapToClientError *>
            TaskAssignmentRepository.updateTaskAssignment(req, session)
              .mapToClientError,
      )
  }

  def deleteUserTaskAssignmentEndpoint = {
    val route = "user" / "task" / "assignment" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteTaskAssignmentReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users Tasks assignment")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER_TASK),
          ).mapToClientError *>
            TaskAssignmentRepository.deleteTaskAssignment(req, session)
              .mapToClientError,
      )
  }

  def getUserTaskAssignmentEndpoint = {
    val route = "user" / "task" / "assignment" / "id"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetTaskAssignmentReq]])
      .out(jsonBody[SimpleResponse[Option[TaskAssignment]]])
      .tag("Users Tasks assignment")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER_TASK),
          ).mapToClientError *>
            TaskAssignmentRepository.getTaskAssignment(req, session)
              .mapToClientError,
      )
  }

  def getUserTaskAssignmentByTaskIdEndpoint = {
    val route = "user" / "task" / "assignment" / "by" / "task" / "id"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetTaskAssignmentByTaskIdReq]])
      .out(jsonBody[SimpleResponse[List[TaskAssignment]]])
      .tag("Users Tasks assignment")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER_TASK),
          ).mapToClientError *>
            TaskAssignmentRepository.getTaskAssignmentByTaskId(req, session)
              .mapToClientError,
      )
  }

  def getUserTaskAssignmentListEndpoint = {
    val route = "user" / "task" / "assignment" / "list"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[GetAllTaskAssignmentReq, GetTaskAssignmentReqFilter]])
      .out(jsonBody[PaginatedResponse[TaskAssignment]])
      .tag("Users Tasks assignment")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER_TASK),
          ).mapToClientError *>
            TaskAssignmentRepository.getAllTaskAssignment(req, session)
              .mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] =
    List(
      addUserTaskAssignmentEndpoint.widen[AppEnv],
      updateUserTaskAssignmentEndpoint.widen[AppEnv],
      deleteUserTaskAssignmentEndpoint.widen[AppEnv],
      getUserTaskAssignmentEndpoint.widen[AppEnv],
      getUserTaskAssignmentListEndpoint.widen[AppEnv],
      getUserTaskAssignmentByTaskIdEndpoint.widen[AppEnv],
    )

}
