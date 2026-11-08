package com.cropsakshi.http.routes

import com.cropsakshi.api.data.entity.{ SMSSession, UserPermissionInfo }
import com.cropsakshi.api.data.error.ClientError
import com.cropsakshi.api.data.error.ClientError._
import com.cropsakshi.api.data.error.SMSError.httpErrors
import com.cropsakshi.api.data.request._
import com.cropsakshi.api.data.request.LoginRequest._
import com.cropsakshi.api.data.response.SimpleResponse
import com.cropsakshi.api.services.repository.SessionRepository
import com.cropsakshi.api.util.Permissions
import com.cropsakshi.http.Environment.AppEnv
import sttp.tapir.json.circe.{ jsonBody, _ }
import sttp.tapir.ztapir.{ endpoint, headers, _ }
import sttp.tapir.generic.auto.schemaForCaseClass
import io.circe.generic.auto._

object SessionRoutes {

  def secureEndpoint
    : ZPartialServerEndpoint[AppEnv, (String, String), SMSSession, Unit, ClientError, Unit, Any] =
    endpoint
      .post
      .securityIn(header[String]("X-AUTH-TOKEN"))
      .securityIn(header[String]("TENANT-ID"))
      .errorOut(httpErrors)
      .zServerSecurityLogic(s =>
        SessionRepository.parseTenantIdFromString(s._2).flatMap(tenantId =>
          SessionRepository.validateSession(SessionValidationRequest(s._1, tenantId)),
        )
          .mapToClientError,
      )

  def secureEndpointUrl
    : ZPartialServerEndpoint[AppEnv, (String, String), SMSSession, Unit, ClientError, Unit, Any] =
    endpoint
      .get
      .securityIn(query[String]("X-AUTH-TOKEN"))
      .securityIn(query[String]("TENANT-ID"))
      .errorOut(httpErrors)
      .zServerSecurityLogic(s =>
        SessionRepository.parseTenantIdFromString(s._2).flatMap(tenantId =>
          SessionRepository.validateSession(SessionValidationRequest(s._1, tenantId)),
        )
          .mapToClientError,
      )

  def refreshTokenEndpoint =
    endpoint
      .post
      .in("session" / "refreshToken")
      .in(jsonBody[SimpleRequest[RefreshTokenRequest]])
      .out(jsonBody[SimpleResponse[UserPermissionInfo]])
      .tag("Session")
      .errorOut(httpErrors)
      .zServerLogic(req =>
        SessionRepository.refreshSession(req)
          .map(v => SimpleResponse(v))
          .mapToClientError,
      )

  def validateTokenEndpoint =
    endpoint
      .post
      .in("session" / "validate")
      .in(headers)
      .in(jsonBody[SimpleRequest[ValidateTokenRequest]])
      .out(jsonBody[SimpleResponse[UserPermissionInfo]])
      .tag("Session")
      .errorOut(httpErrors)
      .zServerLogic {
        case (headers, request) =>
          SessionRepository.parseTenantIdFromString(
            headers.filter(_.name.equalsIgnoreCase("TENANT-ID")).head.value,
          ).flatMap(tenantId =>
            SessionRepository.validateUserSession(SessionValidationRequest(
              request.payload.token,
              tenantId,
            )),
          )
            .map(v => SimpleResponse(v))
            .mapToClientError
      }

  def loginEndpoint =
    endpoint
      .post
      .in("session" / "login")
      .in(jsonBody[SimpleRequest[LoginRequest]])
      .in(headers)
      .out(jsonBody[SimpleResponse[UserPermissionInfo]])
      .errorOut(httpErrors)
      .tag("Session")
      .zServerLogic {
        case (loginRequest, headers) =>
          SessionRepository.login(loginRequest.payload, headers).mapToClientError
      }

  def requestPasswordResetToken = {
    val route = "reset" / "token" / "send"
    endpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[PasswordTokenRequest]])
      .in(headers)
      .out(jsonBody[SimpleResponse[Boolean]])
      .errorOut(httpErrors)
      .tag("session")
      .zServerLogic {
        case (req, headers) =>
          SessionRepository.requestPasswordResetToken(req).mapToClientError
      }
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] =
    List(
      loginEndpoint.widen[AppEnv],
      refreshTokenEndpoint.widen[AppEnv],
      validateTokenEndpoint.widen[AppEnv],
      requestPasswordResetToken.widen[AppEnv],
    )

}
