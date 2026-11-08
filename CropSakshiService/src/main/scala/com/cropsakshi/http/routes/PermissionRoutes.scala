package com.cropsakshi.http.routes

import com.cropsakshi.api.data.entity.{ AssignPermissionToPermissionGroup, CreatePermissionGroupReq, GetPermissions, Permission, PermissionGroup, RemovePermissionFromPermissionGroup, UpdatePermissionGroupReq }
import com.cropsakshi.api.data.request.SimpleRequest
import com.cropsakshi.api.data.response.SimpleResponse
import com.cropsakshi.api.services.repository.{ PermissionRepository, SessionRepository }
import com.cropsakshi.api.util.Permissions
import sttp.tapir.generic.auto.schemaForCaseClass
import com.cropsakshi.api.data.error.ClientError
import com.cropsakshi.api.data.error.ClientError._
import com.cropsakshi.http.Environment.AppEnv
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._
import io.circe.syntax._

object PermissionRoutes {

  def getAllPermissionGroupEndpoint = {
    val route = "permissions" / "group" / "get"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetPermissions]])
      .out(jsonBody[SimpleResponse[Seq[PermissionGroup]]])
      .tag("Permissions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_PERMISSIONS),
          ).mapToClientError *>
            PermissionRepository.getAllPermissions(req, session).mapToClientError,
      )
  }

  def createPermissionGroupEndpoint = {
    val route = "permissions" / "group" / "create"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[CreatePermissionGroupReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Permissions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_PERMISSIONS),
          ).mapToClientError *>
            PermissionRepository.createPermissionGroup(req, session).mapToClientError,
      )
  }

  def updatePermissionGroupEndpoint = {
    val route = "permissions" / "group" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdatePermissionGroupReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Permissions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_PERMISSIONS),
          ).mapToClientError *>
            PermissionRepository.updatePermissionGroup(req, session).mapToClientError,
      )
  }

  def addPermissionToPermissionGroupEndpoint = {
    val route = "permissions" / "group" / "permission" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AssignPermissionToPermissionGroup]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Permissions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_PERMISSIONS),
          ).mapToClientError *>
            PermissionRepository.AddPermissionsToGroup(req, session).mapToClientError,
      )
  }

  def removePermissionToPermissionGroupEndpoint = {
    val route = "permissions" / "group" / "permission" / "remove"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[RemovePermissionFromPermissionGroup]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Permissions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_PERMISSIONS),
          ).mapToClientError *>
            PermissionRepository.removePermissionsToGroup(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] =
    List(
      getAllPermissionGroupEndpoint.widen[AppEnv],
      createPermissionGroupEndpoint.widen[AppEnv],
      updatePermissionGroupEndpoint.widen[AppEnv],
      addPermissionToPermissionGroupEndpoint.widen[AppEnv],
      removePermissionToPermissionGroupEndpoint.widen[AppEnv],
    )

}
