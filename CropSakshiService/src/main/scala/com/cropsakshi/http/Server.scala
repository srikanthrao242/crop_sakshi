package com.cropsakshi.http

import cats.implicits._
import com.cropsakshi.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import com.cropsakshi.http.Environment.AppEnv
import com.cropsakshi.http.routes.{ BalanceRoutes, BillsRoutes, BlocksRoutes, ChatRoutes, ContactRoutes, DashboardRoutes, DictionaryRoutes, ExpensesRoutes, FloorRoutes, GeoFenceRoutes, HouseMaintenanceSettingsRoutes, HouseRoutes, MaintenancePDFRoutes, NotificationsRoutes, PermissionRoutes, SessionRoutes, SocietyBankRoutes, SocietyRoutes, SubscriptionsRoutes, TaskAssignmentRoutes, TransactionRoute, UserLoginRoutes, UserRoute, UserTaskRoutes, WaterReadingsRoutes, WaterReadingsSettingsRoutes, WebSocketRoutes, MeetingRoutes, DocumentRoutes }
import org.http4s.HttpRoutes
import org.http4s.blaze.server.BlazeServerBuilder
import org.http4s.implicits._
import org.http4s.server.middleware.{ CORS, Logger }
import org.http4s.server.websocket.WebSocketBuilder2
import org.http4s.server.{ DefaultServiceErrorHandler, Router }
import org.typelevel.ci.CIString
import sttp.capabilities.zio.ZioStreams
import sttp.tapir.server.http4s.Http4sServerInterpreter
import sttp.tapir.server.http4s.ztapir.ZHttp4sServerInterpreter
import sttp.tapir.swagger.bundle.SwaggerInterpreter
import sttp.tapir.ztapir.ZServerEndpoint
import zio._
import zio.interop.catz._

object Server {

  // All the routes
  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any with ZioStreams]] =
    SessionRoutes.routes ++
      SocietyRoutes.routes ++
      DictionaryRoutes.routes ++
      UserRoute.routes ++
      ContactRoutes.routes ++
      BlocksRoutes.routes ++
      HouseRoutes.routes ++
      ExpensesRoutes.routes ++
      FloorRoutes.routes ++
      SubscriptionsRoutes.routes ++
      BalanceRoutes.routes ++
      DashboardRoutes.routes ++
      WaterReadingsRoutes.routes ++
      WaterReadingsSettingsRoutes.routes ++
      BillsRoutes.routes ++
      TransactionRoute.routes ++
      PermissionRoutes.routes ++
      MaintenancePDFRoutes.routes ++
      UserTaskRoutes.routes ++
      TaskAssignmentRoutes.routes ++
      UserLoginRoutes.routes ++
      ChatRoutes.routes ++
      SocietyBankRoutes.routes ++
      GeoFenceRoutes.routes ++
      HouseMaintenanceSettingsRoutes.routes ++
      NotificationsRoutes.routes ++
      MeetingRoutes.routes ++
      DocumentRoutes.routes

  // Main HTTP routes
  def mainRoutes = ZHttp4sServerInterpreter().from(routes.toList).toRoutes

  // Swagger routes for API documentation
  def swaggerRoutes =
    ZHttp4sServerInterpreter().from(SwaggerInterpreter().fromEndpoints[RIO[AppEnv, *]](
      routes.map(_.endpoint).toList,
      "Water Measure",
      "1.0",
    )).toRoutes

  // Main application routes
  private val appRoutes =
    Router(
      "/" -> (mainRoutes <+> swaggerRoutes),
    ).orNotFound

  // Logger middleware
  private val withLogger = Logger.httpApp(
    logHeaders = false,
    logBody = true,
    redactHeadersWhen = (h: CIString) => h.toString.contains("X-AUTH-TOKEN"),
  )(appRoutes)

  // Run server
  val runServer: ZIO[AppEnv, Throwable, Unit] =
    for {
      config                        <- ZIO.service[SMSApplicationConfigService]
      svConfig                       = config.applicationConfig.httpServer
      implicit0(r: Runtime[AppEnv]) <- ZIO.runtime[AppEnv]

      // Start the HTTP server
      server <- BlazeServerBuilder[RIO[AppEnv, *]]
                  .bindHttp(svConfig.port.value, svConfig.host.value)
                  // .withHttpWebSocketApp(wsb => Router("/" -> WebSocketRoutes.wsRoutes(wsb)).orNotFound)
                  .withServiceErrorHandler(DefaultServiceErrorHandler)
                  .withHttpApp(CORS.policy.withAllowOriginAll(withLogger))
                  .serve
                  .compile
                  .drain
    } yield server
}
