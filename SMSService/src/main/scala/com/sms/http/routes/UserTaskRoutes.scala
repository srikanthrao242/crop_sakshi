package com.sms.http.routes

import com.sms.api.data.entity._
import com.sms.api.data.error.SMSError.httpErrors
import com.sms.api.data.error.ClientError._
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ SessionRepository, UserTasksRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

import java.util.UUID

object UserTaskRoutes {

  def addUserTaskEndpoint = {
    val route = "user" / "task" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddUserTask]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users Tasks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER_TASK),
          ).mapToClientError *>
            UserTasksRepository.addUserTask(req, session)
              .mapToClientError,
      )
  }

  def updateUserTaskEndpoint = {
    val route = "user" / "task" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateUserTask]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users Tasks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER_TASK),
          ).mapToClientError *>
            UserTasksRepository.updateUserTask(req, session)
              .mapToClientError,
      )
  }

  def deleteUserTaskEndpoint = {
    val route = "user" / "task" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteUserTask]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users Tasks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER_TASK),
          ).mapToClientError *>
            UserTasksRepository.deleteUserTask(req, session)
              .mapToClientError,
      )
  }

  def getUserTaskEndpoint = {
    val route = "user" / "task" / "id"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetUserTask]])
      .out(jsonBody[SimpleResponse[Option[VUserTask]]])
      .tag("Users Tasks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER_TASK),
          ).mapToClientError *>
            UserTasksRepository.getUserTask(req, session)
              .mapToClientError,
      )
  }

  def getUserTaskListEndpoint = {
    val route = "user" / "task" / "list"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[GetUserTasks, UserTasksFilter]])
      .out(jsonBody[SimpleResponse[List[VUserTask]]])
      .tag("Users Tasks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER_TASK),
          ).mapToClientError *>
            UserTasksRepository.getUserTaskList(req, session)
              .mapToClientError,
      )
  }

  def assignUserTaskEndpoint = {
    val route = "user" / "task" / "assign"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AssignUserTaskReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users Tasks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER_TASK),
          ).mapToClientError *>
            UserTasksRepository.assignUserTask(req, session)
              .mapToClientError,
      )
  }

  def updateAssignUserTaskEndpoint = {
    val route = "user" / "task" / "assign" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateUserTaskAssignmentReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users Tasks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER_TASK),
          ).mapToClientError *>
            UserTasksRepository.updateUserTaskAssignment(req, session)
              .mapToClientError,
      )
  }

  def updateTaskTrackingStatusEndpoint = {
    val route = "user" / "task" / "tracking" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateUserTaskTrackingStatusReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users Tasks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_WORK_TASKS_STATUS),
          ).mapToClientError *>
            UserTasksRepository.updateUserTaskTrackingStatus(req, session)
              .mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] =
    List(
      addUserTaskEndpoint.widen[AppEnv],
      updateUserTaskEndpoint.widen[AppEnv],
      deleteUserTaskEndpoint.widen[AppEnv],
      getUserTaskEndpoint.widen[AppEnv],
      getUserTaskListEndpoint.widen[AppEnv],
      assignUserTaskEndpoint.widen[AppEnv],
      updateAssignUserTaskEndpoint.widen[AppEnv],
      updateTaskTrackingStatusEndpoint.widen[AppEnv],
    )

}
