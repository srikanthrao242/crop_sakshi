package com.sms.http.routes

import com.sms.api.data.entity.{ BalanceResponse, BlockBalanceReq, HouseBalanceReq, HouseBalanceResponse, SocietyBalanceReq, UserBalanceReq, HouseBalanceByRangeReq, HouseBalanceByRangeRes }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ BalanceRepository, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object BalanceRoutes {

  def getBlockBalance = {
    val route = "balance" / "block" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[BlockBalanceReq]])
      .out(jsonBody[SimpleResponse[BalanceResponse]])
      .tag("balance")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BALANCE),
          ).mapToClientError *>
            BalanceRepository.getBalanceForBlock(req, session).mapToClientError,
      )
  }

  def getHouseBalance = {
    val route = "balance" / "house" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[HouseBalanceReq]])
      .out(jsonBody[SimpleResponse[HouseBalanceResponse]])
      .tag("balance")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BALANCE),
          ).mapToClientError *>
            BalanceRepository.getBalanceForHouse(req, session).mapToClientError,
      )
  }

  def getHouseBalanceByRange = {
    val route = "balance" / "house" / "get" / "by" / "range"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[HouseBalanceByRangeReq]])
      .out(jsonBody[SimpleResponse[Seq[HouseBalanceByRangeRes]]])
      .tag("balance")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BALANCE),
          ).mapToClientError *>
            BalanceRepository.getBalanceForHouseByRange(req, session).mapToClientError,
      )
  }

  def getSocietyBalance = {
    val route = "balance" / "society" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[SocietyBalanceReq]])
      .out(jsonBody[SimpleResponse[BalanceResponse]])
      .tag("balance")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BALANCE),
          ).mapToClientError *>
            BalanceRepository.getBalanceForSociety(req, session).mapToClientError,
      )

  }

  def getUserBalance = {
    val route = "balance" / "user" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UserBalanceReq]])
      .out(jsonBody[SimpleResponse[Seq[HouseBalanceResponse]]])
      .tag("balance")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BALANCE),
          ).mapToClientError *>
            BalanceRepository.getBalanceForUser(req, session).mapToClientError,
      )

  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getBlockBalance.widen[AppEnv],
    getHouseBalance.widen[AppEnv],
    getSocietyBalance.widen[AppEnv],
    getUserBalance.widen[AppEnv],
    getHouseBalanceByRange.widen[AppEnv],
  )

}
