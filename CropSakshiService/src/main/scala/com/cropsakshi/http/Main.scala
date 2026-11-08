package com.cropsakshi.http

import com.cropsakshi.api.system.transactor.Migration.migrate
import com.cropsakshi.api.util.LogFormat.myConsoleLogger
import com.cropsakshi.http.Environment.productionEnvironment
import com.cropsakshi.http.Server.runServer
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
