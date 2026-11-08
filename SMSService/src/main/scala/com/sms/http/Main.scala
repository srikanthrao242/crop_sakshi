package com.sms.http

import com.sms.api.system.transactor.Migration.migrate
import com.sms.api.util.LogFormat.myConsoleLogger
import com.sms.http.Environment.productionEnvironment
import com.sms.http.Server.runServer
import zio._
import zio.logging.slf4j.bridge.Slf4jBridge

object Main extends ZIOAppDefault {

  override val bootstrap: ZLayer[ZIOAppArgs, Any, Any] =
    Runtime.removeDefaultLoggers >>> myConsoleLogger >>> Slf4jBridge.initialize

  override def run: ZIO[Any with ZIOAppArgs with Scope, Any, Any] =
    for {
      _      <- migrate.provideLayer(productionEnvironment).catchAll(e => ZIO.logError(e.getMessage))
      server <- runServer.provideLayer(productionEnvironment).exitCode
    } yield server
}
