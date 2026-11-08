package com.sms.http.routes

import com.sms.api.data.entity.{ MaintenancePDFReq, MaintenancePDFRes }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ MaintenancePDFRepository, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object MaintenancePDFRoutes {

  def generatePDF = {
    val route = "maintenance" / "pdf" / "generate"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[MaintenancePDFReq]])
      .out(jsonBody[SimpleResponse[MaintenancePDFRes]])
      .tag("PDF")
      .serverLogic(session =>
        req => /*SessionRepository.checkPermissionWithCodes(session, route, List(Permissions.WM_VIEW_PDF)).mapToClientError *>*/
          MaintenancePDFRepository.generateMaintenancePdf(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    generatePDF.widen[AppEnv],
  )

}
