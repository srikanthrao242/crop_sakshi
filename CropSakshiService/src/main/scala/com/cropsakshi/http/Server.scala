package com.cropsakshi.http

import com.cropsakshi.config.AppConfig
import com.cropsakshi.http.routes.*
import org.http4s.HttpRoutes
import org.http4s.blaze.server.BlazeServerBuilder
import org.http4s.server.Router
import org.http4s.server.middleware.{ CORS, Logger }
import sttp.tapir.server.http4s.ztapir.ZHttp4sServerInterpreter
import sttp.tapir.swagger.bundle.SwaggerInterpreter
import sttp.tapir.ztapir.*
import zio.*
import zio.interop.catz.*

type AppTask[A] = RIO[AppEnv, A]

object Server {

  val endpoints: List[ZServerEndpoint[AppEnv, Any]] =
    SessionRoutes.routes ++ PermissionRoutes.routes ++ DictionaryRoutes.routes ++ UserRoutes.routes ++
      GeographyRoutes.routes ++ ParcelRoutes.routes ++ CropRoutes.routes ++ TaskRoutes.routes ++ DashboardRoutes.routes ++ MlRoutes.routes ++ InsightRoutes.routes ++
      FarmerRoutes.routes ++ SeasonRoutes.routes ++ CropRecordRoutes.routes ++ MlServiceRoutes.routes

  private val swagger: List[ZServerEndpoint[AppEnv, Any]] =
    SwaggerInterpreter().fromServerEndpoints[AppTask](endpoints, "CropSakshi API", "0.1.0")

  val run: RIO[AppEnv, Unit] =
    ZIO.serviceWithZIO[com.cropsakshi.api.services.repository.WeeklyRunner](_.loop.forkDaemon) *>
    ZIO.executor.flatMap { executor =>
      ZIO.serviceWithZIO[AppConfig] { cfg =>
        val routes: HttpRoutes[AppTask] = ZHttp4sServerInterpreter[AppEnv]().from(endpoints ++ swagger).toRoutes
        val app    = Logger.httpApp[AppTask](logHeaders = false, logBody = false)(
          Router[AppTask]("/api" -> routes, "/" -> routes).orNotFound,
        )
        BlazeServerBuilder[AppTask]
          .withExecutionContext(executor.asExecutionContext)
          .bindHttp(cfg.http.port, cfg.http.host)
          .withHttpApp(CORS.policy.withAllowOriginAll(app))
          .serve
          .compile
          .drain
      }
    }
}
