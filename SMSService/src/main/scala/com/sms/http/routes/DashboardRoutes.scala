package com.sms.http.routes

import com.sms.api.data.entity.{ DashboardResponse, GetSocietyDetails }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ DashboardRepository, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object DashboardRoutes {

  def getDashboardDetails = {
    val route = "dashboard" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetSocietyDetails]])
      .out(jsonBody[SimpleResponse[DashboardResponse]])
      .tag("dashboard")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BALANCE),
          ).mapToClientError *>
            DashboardRepository.getSocietyDetails(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getDashboardDetails.widen[AppEnv],
  )

}
