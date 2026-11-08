package com.sms.http.routes

import com.sms.api.data.entity.{ BalanceResponse, Bills, BlockBalanceReq, GenerateAllHousesBillsReq, GenerateAllHousesInBlockBillsReq, GetAllHousesBillsReq, GetHouseBillsReq, HouseBalanceReq, SocietyBalanceReq }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ BalanceRepository, BillingRepository, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object BillsRoutes {

  def getAllBillings = {
    val route = "billing" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetAllHousesBillsReq]])
      .out(jsonBody[SimpleResponse[Seq[Bills]]])
      .tag("billing")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BILLING),
          ).mapToClientError *>
            BillingRepository.getBillsForHouses(req, session).mapToClientError,
      )
  }

  def getHouseBillings = {
    val route = "billing" / "house" / "get"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetHouseBillsReq]])
      .out(jsonBody[SimpleResponse[Option[Bills]]])
      .tag("billing")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BILLING),
          ).mapToClientError *>
            BillingRepository.getBillForHouse(req, session).mapToClientError,
      )
  }

  def generateAllHousesBillings = {
    val route = "billing" / "house" / "generate" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GenerateAllHousesBillsReq]])
      .out(jsonBody[SimpleResponse[Seq[Bills]]])
      .tag("billing")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_BILLING),
          ).mapToClientError *>
            BillingRepository.generateBillsForAllHouses(req, session).mapToClientError,
      )
  }

  def generateAllHousesInBlockBillings = {
    val route = "billing" / "block" / "generate" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GenerateAllHousesInBlockBillsReq]])
      .out(jsonBody[SimpleResponse[Seq[Bills]]])
      .tag("billing")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_BILLING),
          ).mapToClientError *>
            BillingRepository.generateBillsForAllHousesInBlock(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getAllBillings.widen[AppEnv],
    generateAllHousesBillings.widen[AppEnv],
    getHouseBillings.widen[AppEnv],
    generateAllHousesInBlockBillings.widen[AppEnv],
  )
}
