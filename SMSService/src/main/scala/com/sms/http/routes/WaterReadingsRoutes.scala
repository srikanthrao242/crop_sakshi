package com.sms.http.routes

import com.sms.api.data.entity.{ AddWaterReadingsReq, GetAllWaterReadingsReq, GetFilterWaterReadingsReq, GetWaterReadingsByRangeReq, GetWaterReadingsReq, UpdateWaterReadingsReq, WaterReadings }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.repository.{ SessionRepository, WaterReadingsRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object WaterReadingsRoutes {

  def getWaterReadings = {
    val route = "water" / "readings" / "get"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[GetWaterReadingsReq]])
      .out(jsonBody[SimpleResponse[Option[WaterReadings]]])
      .tag("water readings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_WATER_READINGS),
          ).mapToClientError *>
            WaterReadingsRepository.getWaterReading(req, session).mapToClientError,
      )
  }

  def filterWaterReadings = {
    val route = "water" / "readings" / "filter"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[GetAllWaterReadingsReq, GetFilterWaterReadingsReq]])
      .out(jsonBody[PaginatedResponse[WaterReadings]])
      .tag("water readings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_WATER_READINGS),
          ).mapToClientError *>
            WaterReadingsRepository.getWaterReadingFilter(req, session).mapToClientError,
      )
  }

  def filterWaterReadingsByRange = {
    val route = "water" / "readings" / "by" / "range"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[GetWaterReadingsByRangeReq]])
      .out(jsonBody[SimpleResponse[Seq[WaterReadings]]])
      .tag("water readings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_WATER_READINGS),
          ).mapToClientError *>
            WaterReadingsRepository.getWaterReadingByRange(req, session).mapToClientError,
      )
  }

  def addWaterReadings = {
    val route = "water" / "readings" / "add"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[AddWaterReadingsReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("water readings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_WATER_READINGS),
          ).mapToClientError *>
            WaterReadingsRepository.addWaterReading(req, session).mapToClientError,
      )
  }

  def updateWaterReadings = {
    val route = "water" / "readings" / "update"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateWaterReadingsReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("water readings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_WATER_READINGS),
          ).mapToClientError *>
            WaterReadingsRepository.updateWaterReading(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getWaterReadings.widen[AppEnv],
    addWaterReadings.widen[AppEnv],
    updateWaterReadings.widen[AppEnv],
    filterWaterReadings.widen[AppEnv],
    filterWaterReadingsByRange.widen[AppEnv],
  )
}
