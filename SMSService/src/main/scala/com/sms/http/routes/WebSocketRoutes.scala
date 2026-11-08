package com.sms.http.routes

import com.sms.http.Environment.AppEnv
import sttp.capabilities.zio.ZioStreams
import sttp.tapir.CodecFormat
import sttp.tapir.ztapir._
import sttp.tapir.server.http4s.ztapir.ZHttp4sServerInterpreter
import zio._
import sttp.model.sse.ServerSentEvent

object WebSocketRoutes {

  val wsEndpoint =
    SessionRoutes.secureEndpointUrl.get
      .in("messages")
      .out(webSocketBody[String, CodecFormat.TextPlain, String, CodecFormat.TextPlain](ZioStreams))
      .tag("notifications")
      .serverLogic(session =>
        req => ???,
      )

  val wsRoutes =
    ZHttp4sServerInterpreter().fromWebSocket(List(wsEndpoint)).toRoutes
}
