package com.cropsakshi.http

import com.cropsakshi.api.services.persistence.Migration
import com.cropsakshi.config.AppConfig
import zio.*
import zio.logging.backend.SLF4J

object Main extends ZIOAppDefault {

  override val bootstrap: ZLayer[ZIOAppArgs, Any, Any] = Runtime.removeDefaultLoggers >>> SLF4J.slf4j

  override def run: ZIO[ZIOAppArgs & Scope, Any, Any] =
    (Migration.migrate.provideLayer(AppConfig.live) *> Server.run.provideLayer(AppEnv.live))
      .tapErrorCause(c => ZIO.logErrorCause("CropSakshi failed to start", c))
}
