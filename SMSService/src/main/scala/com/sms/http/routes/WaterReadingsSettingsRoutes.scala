package com.sms.http.routes

import com.sms.api.data.entity.{ AddWaterReadingSettingsReq, GetWaterReadingSettingsReq, UpdateWaterReadingSettingsReq, WaterReadingSettings }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ SessionRepository, WaterReadingSettingsRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object WaterReadingsSettingsRoutes {

  def getWaterReadingsSettings = {
    val route = "water" / "settings" / "get"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[GetWaterReadingSettingsReq]])
      .out(jsonBody[SimpleResponse[WaterReadingSettings]])
      .tag("water reading settings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_WATER_SETTINGS),
          ).mapToClientError *>
            WaterReadingSettingsRepository.getWaterReadingSettings(req, session).mapToClientError,
      )
  }

  def addWaterReadingsSettings = {
    val route = "water" / "settings" / "add"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[AddWaterReadingSettingsReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("water readings settings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_WATER_SETTINGS),
          ).mapToClientError *>
            WaterReadingSettingsRepository.addWaterReadingSettings(req, session).mapToClientError,
      )
  }

  def updateWaterReadingsSettings = {
    val route = "water" / "settings" / "update"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateWaterReadingSettingsReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("water readings settings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_WATER_SETTINGS),
          ).mapToClientError *>
            WaterReadingSettingsRepository.updateWaterReadingSettings(
              req,
              session,
            ).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getWaterReadingsSettings.widen[AppEnv],
    addWaterReadingsSettings.widen[AppEnv],
    updateWaterReadingsSettings.widen[AppEnv],
  )
}
