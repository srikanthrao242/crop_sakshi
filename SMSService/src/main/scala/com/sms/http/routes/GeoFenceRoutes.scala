package com.sms.http.routes

import com.sms.api.data.entity.{ GeoShapeResponse, GetGeoShapeRequest, GeoShapeRequest, UpdateGeoShapeRequest }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import com.sms.api.services.repository.{ GeofenceRepository, SessionRepository }
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

import java.util.UUID

object GeoFenceRoutes {

  def getAllGeoShapes = {
    val route = "geo" / "get" / "all"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[GetGeoShapeRequest]])
      .out(jsonBody[SimpleResponse[Seq[GeoShapeResponse]]])
      .tag("geofence")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_GEO),
          ).mapToClientError *>
            GeofenceRepository.getGeometry(req, session).mapToClientError,
      )
  }

  def addGeoShapes = {
    val route = "geo" / "add"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[GeoShapeRequest]])
      .out(jsonBody[SimpleResponse[Seq[GeoShapeResponse]]])
      .tag("geofence")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_GEO),
          ).mapToClientError *>
            GeofenceRepository.addGeometry(req, session).mapToClientError,
      )
  }

  def updateGeoShapes = {
    val route = "geo" / "update"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateGeoShapeRequest]])
      .out(jsonBody[SimpleResponse[Seq[GeoShapeResponse]]])
      .tag("geofence")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_GEO),
          ).mapToClientError *>
            GeofenceRepository.updateGeometry(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getAllGeoShapes.widen[AppEnv],
    addGeoShapes.widen[AppEnv],
    updateGeoShapes.widen[AppEnv],
  )

}
