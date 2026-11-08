package com.sms.http.routes

import com.sms.api.data.entity.{ AddHouseReq, AddParkingSlotReq, CreateHouseSalesRequest, DeleteHousesById, DeleteParkingSlotReq, GerHousesById, GerHousesBySocietyId, GerHousesByUsername, GetAllSalesFilter, GetAllSalesHistoryReq, GetAllTenantsFilter, GetAllTenantsReq, GetParkingSlotReq, House, HouseFilter, HouseSales, HouseTenants, ParkingSlots, UpdateHouseRentalRequest, UpdateHouseReq, UpdateHouseSalesRequest, UpdateHouseStatusReq, UpdateParkingSlotReq, UpdateParkingSlotStatusReq }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.repository.{ HouseRepository, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object HouseRoutes {

  def getHouseBySocietyId = {
    val route = "house" / "for" / "society" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[GerHousesBySocietyId, HouseFilter]])
      .out(jsonBody[PaginatedResponse[House]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_HOUSE),
          ).mapToClientError *>
            HouseRepository.getFilterHouses(req, session).mapToClientError,
      )
  }

  def getHouseByUsername = {
    val route = "house" / "by" / "username" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GerHousesByUsername]])
      .out(jsonBody[SimpleResponse[Seq[House]]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_HOUSE),
          ).mapToClientError *>
            HouseRepository.getHousesByUsername(req, session).mapToClientError,
      )
  }

  def getHouseById = {
    val route = "house" / "by" / "id"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GerHousesById]])
      .out(jsonBody[SimpleResponse[House]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_HOUSE),
          ).mapToClientError *>
            HouseRepository.getHousesById(req, session).mapToClientError,
      )
  }

  def addHouseToSociety = {
    val route = "house" / "to" / "society" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddHouseReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE),
          ).mapToClientError *>
            HouseRepository.addHousesBySocietyId(req, session).mapToClientError,
      )
  }

  def updateHouseToSociety = {
    val route = "house" / "to" / "society" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateHouseReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE),
          ).mapToClientError *>
            HouseRepository.updateHousesBySocietyId(req, session).mapToClientError,
      )
  }

  def deleteHouseToSociety = {
    val route = "house" / "to" / "society" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteHousesById]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE),
          ).mapToClientError *>
            HouseRepository.deleteHousesById(req, session).mapToClientError,
      )
  }

  def updateHouseStatus = {
    val route = "house" / "status" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateHouseStatusReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE),
          ).mapToClientError *>
            HouseRepository.updateHouseStatus(req, session).mapToClientError,
      )
  }

  def getHouseTenants = {
    val route = "house" / "tenant" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[GetAllTenantsReq, GetAllTenantsFilter]])
      .out(jsonBody[PaginatedResponse[HouseTenants]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_HOUSE),
          ).mapToClientError *>
            HouseRepository.getAllTenantsForHouse(req, session).mapToClientError,
      )
  }

  def updateHouseTenants = {
    val route = "house" / "tenant" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateHouseRentalRequest]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE),
          ).mapToClientError *>
            HouseRepository.updateHouseTenants(req, session).mapToClientError,
      )
  }

  def getHouseSales = {
    val route = "house" / "sales" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[GetAllSalesHistoryReq, GetAllSalesFilter]])
      .out(jsonBody[PaginatedResponse[HouseSales]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_HOUSE),
          ).mapToClientError *>
            HouseRepository.getAllSalesHistoryForHouse(req, session).mapToClientError,
      )
  }

  def createHouseSales = {
    val route = "house" / "sales" / "create"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[CreateHouseSalesRequest]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE),
          ).mapToClientError *>
            HouseRepository.AddHouseSalesDetails(req, session).mapToClientError,
      )
  }

  def updateHouseSales = {
    val route = "house" / "sales" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateHouseSalesRequest]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE),
          ).mapToClientError *>
            HouseRepository.UpdateHouseSalesDetails(req, session).mapToClientError,
      )
  }

  def addParking = {
    val route = "house" / "parking" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddParkingSlotReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE),
          ).mapToClientError *>
            HouseRepository.addParkingSlot(req, session).mapToClientError,
      )
  }

  def editParking = {
    val route = "house" / "parking" / "edit"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateParkingSlotReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE),
          ).mapToClientError *>
            HouseRepository.updateParkingSlot(req, session).mapToClientError,
      )
  }

  def editParkingStatus = {
    val route = "house" / "parking" / "status" / "edit"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateParkingSlotStatusReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE),
          ).mapToClientError *>
            HouseRepository.updateParkingSlotStatus(req, session).mapToClientError,
      )
  }

  def deleteParking = {
    val route = "house" / "parking" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteParkingSlotReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_HOUSE),
          ).mapToClientError *>
            HouseRepository.deleteParkingSlot(req, session).mapToClientError,
      )
  }

  def getAllParking = {
    val route = "house" / "parking" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetParkingSlotReq]])
      .out(jsonBody[SimpleResponse[Seq[ParkingSlots]]])
      .tag("House")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_HOUSE),
          ).mapToClientError *>
            HouseRepository.getAllParkingSlot(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getHouseByUsername.widen[AppEnv],
    getHouseBySocietyId.widen[AppEnv],
    getHouseById.widen[AppEnv],
    addHouseToSociety.widen[AppEnv],
    updateHouseToSociety.widen[AppEnv],
    deleteHouseToSociety.widen[AppEnv],
    updateHouseStatus.widen[AppEnv],
    getHouseTenants.widen[AppEnv],
    updateHouseTenants.widen[AppEnv],
    getHouseSales.widen[AppEnv],
    createHouseSales.widen[AppEnv],
    updateHouseSales.widen[AppEnv],
    addParking.widen[AppEnv],
    editParking.widen[AppEnv],
    deleteParking.widen[AppEnv],
    getAllParking.widen[AppEnv],
    editParkingStatus.widen[AppEnv],
  )

}
