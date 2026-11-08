package com.cropsakshi.http.routes

import com.cropsakshi.api.data.entity.{ RefreshUserLoginReq, UserLogin, UserLoginReq, UserLoginTokensFilterReq, UserLoginTokensReq }
import com.cropsakshi.api.data.error.SMSError.httpErrors
import com.cropsakshi.api.data.error.ClientError._
import com.cropsakshi.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.cropsakshi.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.cropsakshi.api.services.repository.{ SessionRepository, UserLoginRepository }
import com.cropsakshi.api.util.Permissions
import com.cropsakshi.http.Environment.AppEnv
import io.circe.syntax._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

import java.util.UUID

object UserLoginRoutes {

  def addUserLogin = {
    val route = "user" / "login" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UserLoginReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users-login")
      .serverLogic(session =>
        req =>
          UserLoginRepository.addUserLoginToken(session, req).mapToClientError,
      )
  }

  def refreshUserLogin = {
    val route = "user" / "login" / "refresh" / "token"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[RefreshUserLoginReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users-login")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(session, route, List()).mapToClientError *>
            UserLoginRepository.refreshUserLoginToken(session, req).mapToClientError,
      )
  }

  def invalidateUserLogin = {
    val route = "user" / "login" / "invalidate" / "token"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[RefreshUserLoginReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Users-login")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(session, route, List()).mapToClientError *>
            UserLoginRepository.invalidateUserLoginToken(session, req).mapToClientError,
      )
  }

  def listUserLogins = {
    val route = "user" / "login" / "list" / "tokens"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[UserLoginTokensReq, UserLoginTokensFilterReq]])
      .out(jsonBody[PaginatedResponse[UserLogin]])
      .tag("Users-login")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(session, route, List()).mapToClientError *>
            UserLoginRepository.getUserLoginTokens(session, req).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] =
    List(
      addUserLogin.widen[AppEnv],
      refreshUserLogin.widen[AppEnv],
      invalidateUserLogin.widen[AppEnv],
      listUserLogins.widen[AppEnv],
    )

}
