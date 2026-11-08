package com.sms.http.routes

import com.sms.api.data.entity.{ AddBlocksReq, AddParkingReq, AllParkingReq, BlockFilter, Blocks, BlocksBySocietyIdReq, BlocksByUsernameIdReq, DeleteBlockReq, DeleteParkingReq, ParkingCount, UpdateBlocksReq, UpdateParkingReq }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.repository.{ BlockRepository, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object BlocksRoutes {

  def getBlockBySocietyId = {
    val route = "blocks" / "for" / "society" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[BlocksBySocietyIdReq]])
      .out(jsonBody[SimpleResponse[Seq[Blocks]]])
      .tag("Blocks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BLOCK),
          ).mapToClientError *>
            BlockRepository.getBlocksBySociety(req, session).mapToClientError,
      )
  }

  def getBlockFilter = {
    val route = "blocks" / "all" / "filter"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[BlocksBySocietyIdReq, BlockFilter]])
      .out(jsonBody[PaginatedResponse[Blocks]])
      .tag("Blocks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BLOCK),
          ).mapToClientError *>
            BlockRepository.getBlocks(req, session).mapToClientError,
      )
  }

  def getBlockByUsername = {
    val route = "blocks" / "for" / "username" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[BlocksByUsernameIdReq]])
      .out(jsonBody[SimpleResponse[Seq[Blocks]]])
      .tag("Blocks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_BLOCK),
          ).mapToClientError *>
            BlockRepository.getBlocksByUsername(req, session).mapToClientError,
      )
  }

  def addBlockToSociety = {
    val route = "blocks" / "for" / "society" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddBlocksReq]])
      .out(jsonBody[SimpleResponse[Seq[Blocks]]])
      .tag("Blocks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_BLOCK),
          ).mapToClientError *>
            BlockRepository.addBlocksToSociety(req, session).mapToClientError,
      )
  }

  def updateBlockToSociety = {
    val route = "blocks" / "for" / "society" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateBlocksReq]])
      .out(jsonBody[SimpleResponse[Seq[Blocks]]])
      .tag("Blocks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_BLOCK),
          ).mapToClientError *>
            BlockRepository.updateBlocksToSociety(req, session).mapToClientError,
      )
  }

  def deleteBlockToSociety = {
    val route = "blocks" / "for" / "society" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteBlockReq]])
      .out(jsonBody[SimpleResponse[Seq[Blocks]]])
      .tag("Blocks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_BLOCK),
          ).mapToClientError *>
            BlockRepository.deleteBlockFromSociety(req, session).mapToClientError,
      )
  }

  def addParkingEndpoint = {
    val route = "blocks" / "parking" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddParkingReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Blocks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_BLOCK),
          ).mapToClientError *>
            BlockRepository.addParkingToBlock(req, session).mapToClientError,
      )
  }

  def updateParkingEndpoint = {
    val route = "blocks" / "parking" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateParkingReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Blocks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_BLOCK),
          ).mapToClientError *>
            BlockRepository.updateParkingToBlock(req, session).mapToClientError,
      )
  }

  def deleteParkingEndpoint = {
    val route = "blocks" / "parking" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteParkingReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Blocks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_BLOCK),
          ).mapToClientError *>
            BlockRepository.deleteParkingToBlock(req, session).mapToClientError,
      )
  }

  def getAllParkingEndpoint = {
    val route = "blocks" / "parking" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AllParkingReq]])
      .out(jsonBody[SimpleResponse[Seq[ParkingCount]]])
      .tag("Blocks")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_BLOCK),
          ).mapToClientError *>
            BlockRepository.allParkingFromBlock(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getBlockByUsername.widen[AppEnv],
    getBlockBySocietyId.widen[AppEnv],
    addBlockToSociety.widen[AppEnv],
    updateBlockToSociety.widen[AppEnv],
    deleteBlockToSociety.widen[AppEnv],
    getBlockFilter.widen[AppEnv],
    addParkingEndpoint.widen[AppEnv],
    updateParkingEndpoint.widen[AppEnv],
    deleteParkingEndpoint.widen[AppEnv],
    getAllParkingEndpoint.widen[AppEnv],
  )

}
