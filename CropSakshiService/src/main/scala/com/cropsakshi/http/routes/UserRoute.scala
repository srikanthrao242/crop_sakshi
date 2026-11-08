package com.cropsakshi.http.routes

import com.cropsakshi.api.data.entity.{ CreateUserRequest, CreateUserRequestByAdmin, GetByUserRoleIdReq, GetUserPermissionReq, PasswordValidation, PermissionGroup, PersonImage, PersonImageReq, PersonImageUpdateReq, UpdateUserPermissionReq, UpdateUserRequest, User, UserRole, UserStatusUpdateRequst }
import com.cropsakshi.api.data.error.SMSError.httpErrors
import com.cropsakshi.api.data.error.ClientError._
import com.cropsakshi.api.data.request.{ ChangePasswordByUsernameRequest, ChangePasswordRequest, CheckUserByUsernameRequest, GetUsersRequest, PaginatedFilteredRequest, PaginatedRequest, SimpleRequest, UserRoleIdRequest }
import com.cropsakshi.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.cropsakshi.api.services.repository.UserRepositoryService.UserDataFilter
import com.cropsakshi.api.services.repository.{ SessionRepository, UserRepositoryService }
import com.cropsakshi.api.util.Permissions
import com.cropsakshi.http.Environment.AppEnv
import io.circe.syntax._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

import java.util.UUID

object UserRoute {

  def userEndpoint = {
    val route = "user"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UUID]])
      .out(jsonBody[SimpleResponse[UserRole]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER),
          ).mapToClientError *>
            UserRepositoryService.getUserById(req.payload, session)
              .mapToClientError,
      )
  }

  def userGetByRoleIdEndpoint = {
    val route = "user" / "get"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetByUserRoleIdReq]])
      .out(jsonBody[SimpleResponse[User]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER),
          ).mapToClientError *>
            UserRepositoryService.getUserByRoleId(req, session)
              .mapToClientError,
      )
  }

  def changePasswordEndpoint = {
    val route = "user" / "password" / "change"
    endpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[ChangePasswordRequest]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users")
      .errorOut(httpErrors)
      .zServerLogic(req => UserRepositoryService.updateUserPassword(req).mapToClientError)
  }

  def createUserEndpoint = {
    val route = "user" / "create"
    endpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[CreateUserRequest]])
      .out(jsonBody[SimpleResponse[User]])
      .tag("Users")
      .errorOut(httpErrors)
      .zServerLogic(req => UserRepositoryService.createUser(req).mapToClientError)
  }

  def createPersonEndpoint = {
    val route = "person" / "create"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[CreateUserRequest]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Person")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            UserRepositoryService.createPerson(req, session).mapToClientError,
      )
  }

  def addUserToSocietyEndpoint = {
    val route = "user" / "register" / "to" / "society"
    endpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[CreateUserRequestByAdmin]])
      .out(jsonBody[SimpleResponse[User]])
      .tag("Users")
      .errorOut(httpErrors)
      .zServerLogic(req => UserRepositoryService.addUserToSociety(req).mapToClientError)
  }

  def inactiveUserEndpoint = {
    val route = "user" / "status" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UserStatusUpdateRequst]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            UserRepositoryService.statusUpdate(req, session).mapToClientError,
      )
  }

  def allUserEndpoint = {
    val route = "user" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedRequest[GetUsersRequest]])
      .out(jsonBody[PaginatedResponse[User]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER),
          ).mapToClientError *>
            UserRepositoryService.getAllUsers(req, session).mapToClientError,
      )
  }

  def allUserFilterEndpoint = {
    val route = "user" / "filter" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[GetUsersRequest, UserDataFilter]])
      .out(jsonBody[PaginatedResponse[User]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER),
          ).mapToClientError *>
            UserRepositoryService.getAllUsersFilter(req, session).mapToClientError,
      )
  }

  def updateUserEndpoint = {
    val route = "user" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateUserRequest]])
      .out(jsonBody[SimpleResponse[User]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            UserRepositoryService.updateUser(req, session).mapToClientError,
      )
  }

  def updateUserPermissionEndpoint = {
    val route = "user" / "permission" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateUserPermissionReq]])
      .out(jsonBody[SimpleResponse[User]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            UserRepositoryService.updateAdminUser(req, session).mapToClientError,
      )
  }

  def getUserPermissionEndpoint = {
    val route = "user" / "permission" / "get"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetUserPermissionReq]])
      .out(jsonBody[SimpleResponse[PermissionGroup]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER),
          ).mapToClientError *>
            UserRepositoryService.userPermissionsByUser(req, session).mapToClientError,
      )
  }

  def checkUserByUsernameEndpoint = {
    val route = "user" / "check" / "username"
    endpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[CheckUserByUsernameRequest]])
      .out(jsonBody[SimpleResponse[User]])
      .tag("Users")
      .errorOut(httpErrors)
      .zServerLogic(req =>
        UserRepositoryService.checkUserByUsername(req.payload.username).mapToClientError,
      )
  }

  def checkPasswordExpressionEndpoint = {
    val route = "user" / "check" / "password" / "expression"
    endpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[PasswordValidation]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users")
      .errorOut(httpErrors)
      .zServerLogic(req => UserRepositoryService.checkPasswordExpression(req).mapToClientError)
  }

  def changePasswordByUsernameEndpoint = {
    val route = "user" / "password" / "change" / "by" / "username"
    endpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[ChangePasswordByUsernameRequest]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users")
      .errorOut(httpErrors)
      .zServerLogic(req => UserRepositoryService.updateUserPasswordByUserName(req).mapToClientError)
  }

  def getUserByUserRoleIdEndpoint = {
    val route = "user" / "id"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UserRoleIdRequest]])
      .out(jsonBody[SimpleResponse[User]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER),
          ).mapToClientError *>
            UserRepositoryService.getUserByUserRoleId(req, session).mapToClientError,
      )
  }

  def unlockUserEndpoint = {
    val route = "user" / "unlock"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UserRoleIdRequest]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_USER),
          ).mapToClientError *>
            UserRepositoryService.unlockUser(req, session).mapToClientError,
      )
  }

  def getPersonImage = {
    val route = "person" / "image" / "get"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[PersonImageReq]])
      .out(jsonBody[SimpleResponse[PersonImage]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER),
          ).mapToClientError *>
            UserRepositoryService.getPersonImage(req, session).mapToClientError,
      )
  }

  def updatePersonImage = {
    val route = "person" / "image" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[PersonImageUpdateReq]])
      .out(jsonBody[SimpleResponse[PersonImage]])
      .tag("Users")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_USER),
          ).mapToClientError *>
            UserRepositoryService.updatePersonImage(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] =
    List(
      userEndpoint.widen[AppEnv],
      createUserEndpoint.widen[AppEnv],
      inactiveUserEndpoint.widen[AppEnv],
      allUserEndpoint.widen[AppEnv],
      allUserFilterEndpoint.widen[AppEnv],
      updateUserEndpoint.widen[AppEnv],
      changePasswordEndpoint.widen[AppEnv],
      checkUserByUsernameEndpoint.widen[AppEnv],
      checkPasswordExpressionEndpoint.widen[AppEnv],
      getUserByUserRoleIdEndpoint.widen[AppEnv],
      unlockUserEndpoint.widen[AppEnv],
      changePasswordByUsernameEndpoint.widen[AppEnv],
      addUserToSocietyEndpoint.widen[AppEnv],
      userGetByRoleIdEndpoint.widen[AppEnv],
      updateUserPermissionEndpoint.widen[AppEnv],
      getPersonImage.widen[AppEnv],
      updatePersonImage.widen[AppEnv],
      getUserPermissionEndpoint.widen[AppEnv],
      createPersonEndpoint.widen[AppEnv],
    )

}
