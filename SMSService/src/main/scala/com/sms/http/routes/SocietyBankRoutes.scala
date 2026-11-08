package com.sms.http.routes

import com.sms.api.data.entity.{ AddSocietyBankDetailsReq, GetSocietyBankDetailsReq, SocietyBankDetails, UpdateSocietyBankDetailsReq }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ SessionRepository, SocietyBankRepository }
import com.sms.api.util.Permissions
import sttp.tapir.generic.auto.schemaForCaseClass
import com.sms.api.data.error.ClientError
import com.sms.api.data.error.ClientError._
import com.sms.http.Environment.AppEnv
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._
import io.circe.syntax._

object SocietyBankRoutes {

  def getSocietyBankDetails = {
    val route = "society" / "bank" / "get"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetSocietyBankDetailsReq]])
      .out(jsonBody[SimpleResponse[Seq[SocietyBankDetails]]])
      .tag("society-bank")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BANK),
          ).mapToClientError *>
            SocietyBankRepository.getBankDetails(req, session).mapToClientError,
      )
  }

  def addSocietyBankDetails = {
    val route = "society" / "bank" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddSocietyBankDetailsReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("society-bank")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_BANK),
          ).mapToClientError *>
            SocietyBankRepository.addBankDetails(req, session).mapToClientError,
      )
  }

  def updateSocietyBankDetails = {
    val route = "society" / "bank" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateSocietyBankDetailsReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("society-bank")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_BANK),
          ).mapToClientError *>
            SocietyBankRepository.updateBankDetails(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] =
    List(
      getSocietyBankDetails.widen[AppEnv],
      addSocietyBankDetails.widen[AppEnv],
      updateSocietyBankDetails.widen[AppEnv],
    )

}
