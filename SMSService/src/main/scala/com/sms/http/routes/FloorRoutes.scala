package com.sms.http.routes

import com.sms.api.data.entity.{ Floor, GetFloorReq }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ FloorRepository, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

import java.util.UUID

object FloorRoutes {

  def getAllFloors = {
    val route = "floor" / "get" / "all"
    SessionRoutes.secureEndpoint.post
      .in(route)
      .in(jsonBody[SimpleRequest[GetFloorReq]])
      .out(jsonBody[SimpleResponse[List[Floor]]])
      .tag("floor")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BLOCK),
          ).mapToClientError *>
            FloorRepository.getFloors(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getAllFloors.widen[AppEnv],
  )

}
