package com.cropsakshi.http.routes

import com.cropsakshi.api.data.entity.CSSession
import com.cropsakshi.api.data.error.ClientError
import com.cropsakshi.api.data.error.ClientError.*
import com.cropsakshi.api.services.repository.{ PermissionRepository, SessionRepository }
import com.cropsakshi.http.AppEnv
import io.circe.{ Decoder, Encoder }
import sttp.tapir.json.circe.*
import sttp.tapir.ztapir.*
import sttp.tapir.{ EndpointInput, Schema }
import zio.*

/** Route builders mirroring water_measure's `SessionRoutes.secureEndpoint` + `checkPermissionWithCodes`.
  * Every endpoint is POST <path> with a JSON body, the X-AUTH-TOKEN header and a declared permission list.
  */
object Secure {

  val secureEndpoint: ZPartialServerEndpoint[SessionRepository, String, CSSession, Unit, ClientError, Unit, Any] =
    endpoint.post
      .securityIn(header[String]("X-AUTH-TOKEN"))
      .errorOut(httpErrors)
      .zServerSecurityLogic(token => ZIO.serviceWithZIO[SessionRepository](_.validate(token)).mapToClientError)

  def pathOf(route: String): EndpointInput[Unit] =
    route.split('/').filter(_.nonEmpty).map(s => stringToPath(s): EndpointInput[Unit]).reduce(_ / _)

  /** Authenticated + permission-checked endpoint. `permissions` = any-of. */
  def post[I: Encoder: Decoder: Schema, O: Encoder: Decoder: Schema](
    route: String,
    tag: String,
    permissions: String*,
  )(logic: (CSSession, I) => RIO[AppEnv, O]): ZServerEndpoint[AppEnv, Any] =
    secureEndpoint
      .in(pathOf(route))
      .in(jsonBody[I])
      .out(jsonBody[O])
      .tag(tag)
      .serverLogic[AppEnv](session =>
        req =>
          (ZIO.serviceWithZIO[PermissionRepository](_.check(session, route.toUpperCase, permissions)) *>
            logic(session, req)).mapToClientError,
      )
      .widen[AppEnv]

  /** Public (unauthenticated) endpoint, e.g. login. */
  def public[I: Encoder: Decoder: Schema, O: Encoder: Decoder: Schema](route: String, tag: String)(
    logic: I => RIO[AppEnv, O],
  ): ZServerEndpoint[AppEnv, Any] =
    endpoint.post
      .in(pathOf(route))
      .in(jsonBody[I])
      .out(jsonBody[O])
      .errorOut(httpErrors)
      .tag(tag)
      .zServerLogic[AppEnv](req => logic(req).mapToClientError)
}
