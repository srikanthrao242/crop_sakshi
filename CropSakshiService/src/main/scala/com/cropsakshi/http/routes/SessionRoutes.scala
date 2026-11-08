package com.cropsakshi.http.routes

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.request.{ Empty, SimpleRequest }
import com.cropsakshi.api.data.response.SimpleResponse
import com.cropsakshi.api.services.repository.SessionRepository
import io.circe.generic.auto.*
import sttp.tapir.generic.auto.*
import sttp.tapir.ztapir.*
import zio.*

object SessionRoutes {
  private val Tag = "Session"
  private def repo = ZIO.service[SessionRepository]

  val routes = List(
    Secure.public[SimpleRequest[LoginRequest], SimpleResponse[UserPermissionInfo]]("session/login", Tag)(req =>
      repo.flatMap(_.login(req.payload)).map(SimpleResponse(_)),
    ),
    Secure.public[SimpleRequest[OtpRequest], SimpleResponse[OtpRequested]]("session/otp/request", Tag)(req =>
      repo.flatMap(_.requestOtp(req.payload)).map(SimpleResponse(_, "If the number is registered, an OTP has been sent")),
    ),
    Secure.public[SimpleRequest[OtpVerifyRequest], SimpleResponse[UserPermissionInfo]]("session/otp/verify", Tag)(req =>
      repo.flatMap(_.verifyOtp(req.payload)).map(SimpleResponse(_)),
    ),
    Secure.public[SimpleRequest[RefreshRequest], SimpleResponse[UserPermissionInfo]]("session/refresh", Tag)(req =>
      repo.flatMap(_.refresh(req.payload)).map(SimpleResponse(_)),
    ),
    Secure.secureEndpoint
      .in(Secure.pathOf("session/logout"))
      .out(sttp.tapir.json.circe.jsonBody[SimpleResponse[Boolean]])
      .tag(Tag)
      .serverLogic[com.cropsakshi.http.AppEnv](s =>
        _ => repo.flatMap(_.logout(s)).as(SimpleResponse(true)).mapError(com.cropsakshi.api.data.error.ClientError.fromThrowable),
      )
      .widen[com.cropsakshi.http.AppEnv],
    Secure.secureEndpoint
      .in(Secure.pathOf("session/me"))
      .in(sttp.tapir.json.circe.jsonBody[SimpleRequest[Empty]])
      .out(sttp.tapir.json.circe.jsonBody[SimpleResponse[UserPermissionInfo]])
      .tag(Tag)
      .serverLogic[com.cropsakshi.http.AppEnv](s =>
        _ => repo.flatMap(_.me(s)).map(SimpleResponse(_)).mapError(com.cropsakshi.api.data.error.ClientError.fromThrowable),
      )
      .widen[com.cropsakshi.http.AppEnv],
  )
}
