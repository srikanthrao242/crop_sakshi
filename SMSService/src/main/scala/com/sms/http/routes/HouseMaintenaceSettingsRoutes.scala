package com.sms.http.routes

import com.sms.api.data.entity.{ GetHouseMaintenanceSettingsReq, UpdateHouseMaintenanceSettingsReq, AddHouseMaintenanceSettingsReq, HouseMaintenanceSettings }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ SessionRepository, HouseMaintenanceSettingsRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object HouseMaintenanceSettingsRoutes {

  def getHouseMaintenanceSettings = {
    val route = "house" / "settings" / "get"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[GetHouseMaintenanceSettingsReq]])
      .out(jsonBody[SimpleResponse[HouseMaintenanceSettings]])
      .tag("house reading settings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_HOUSE_SETTINGS),
          ).mapToClientError *>
            HouseMaintenanceSettingsRepository.getHouseMaintenanceSettings(
              req,
              session,
            ).mapToClientError,
      )
  }

  def addHouseMaintenanceSettings = {
    val route = "house" / "settings" / "add"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[AddHouseMaintenanceSettingsReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("house readings settings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE_SETTINGS),
          ).mapToClientError *>
            HouseMaintenanceSettingsRepository.addHouseMaintenanceSettings(
              req,
              session,
            ).mapToClientError,
      )
  }

  def updateHouseMaintenanceSettings = {
    val route = "house" / "settings" / "update"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateHouseMaintenanceSettingsReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("house readings settings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE_SETTINGS),
          ).mapToClientError *>
            HouseMaintenanceSettingsRepository.updateHouseMaintenanceSettings(
              req,
              session,
            ).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getHouseMaintenanceSettings.widen[AppEnv],
    addHouseMaintenanceSettings.widen[AppEnv],
    updateHouseMaintenanceSettings.widen[AppEnv],
  )
}
