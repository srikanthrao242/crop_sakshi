package com.sms.http.routes

import com.sms.api.data.entity.{ AddBlockSubscriptionReq, AddHouseSubscriptionReq, AddSocietySubscriptions, AddSubscriptionReq, AddSubscriptionToAllBlocksReq, AddSubscriptionToAllHousesInBlockReq, AddSubscriptionToAllHousesInSocietyReq, DeleteBlockSubscriptionReq, DeleteHouseSubscriptionReq, DeleteSocietySubscriptions, DeleteSubscriptionsReq, Expenses, FilterSubscription, GetAllSubscriptions, GetBlockSubscriptionReq, GetExpensesByMonth, GetHouseSubscriptionReq, GetSocietySubscriptions, GetSubscriptions, Subscriptions, UpdateSubscriptionsReq }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.repository.{ SessionRepository, SubscriptionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object SubscriptionsRoutes {

  def getSubscriptions = {
    val route = "subscriptions" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetSubscriptions]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.getSubscriptionsForMonth(req, session).mapToClientError,
      )
  }

  def getSubscriptionFilter = {
    val route = "subscriptions" / "get" / "filter"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[GetAllSubscriptions, FilterSubscription]])
      .out(jsonBody[PaginatedResponse[Subscriptions]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.getFilterSubscriptions(req, session).mapToClientError,
      )
  }

  def addSubscription = {
    val route = "subscriptions" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddSubscriptionReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.addSubscriptions(req, session).mapToClientError,
      )
  }

  def addSubscriptionToBlock = {
    val route = "subscriptions" / "block" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddBlockSubscriptionReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.addSubscriptionToBlock(req, session).mapToClientError,
      )
  }

  def addSubscriptionToAllBlock = {
    val route = "subscriptions" / "block" / "add" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddSubscriptionToAllBlocksReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.addSubscriptionToAllBlock(req, session).mapToClientError,
      )
  }

  def addSubscriptionToAllHousesInBlock = {
    val route = "subscriptions" / "block" / "add" / "all" / "houses"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddSubscriptionToAllHousesInBlockReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.addSubscriptionToAllHousesInBlock(req, session).mapToClientError,
      )
  }

  def addSubscriptionToAllHousesInSociety = {
    val route = "subscriptions" / "add" / "all" / "houses"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddSubscriptionToAllHousesInSocietyReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.addSubscriptionToAllHousesInSociety(
              req,
              session,
            ).mapToClientError,
      )
  }

  def getSubscriptionsToBlock = {
    val route = "subscriptions" / "block" / "get"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetBlockSubscriptionReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.getSubscriptionToBlock(req, session).mapToClientError,
      )
  }

  def getSubscriptionsToHouse = {
    val route = "subscriptions" / "house" / "get"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetHouseSubscriptionReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.getSubscriptionToHouse(req, session).mapToClientError,
      )
  }

  def addSubscriptionToHouse = {
    val route = "subscriptions" / "house" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddHouseSubscriptionReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.addSubscriptionToHouse(req, session).mapToClientError,
      )
  }

  def deleteSubscriptionToBlock = {
    val route = "subscriptions" / "block" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteBlockSubscriptionReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.deleteSubscriptionToBlock(req, session).mapToClientError,
      )
  }

  def deleteSubscriptionToHouse = {
    val route = "subscriptions" / "house" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteHouseSubscriptionReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.deleteSubscriptionToHouse(req, session).mapToClientError,
      )
  }

  def updateSubscriptions = {
    val route = "subscriptions" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateSubscriptionsReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.updateSubscriptions(req, session).mapToClientError,
      )
  }

  def deleteSubscriptions = {
    val route = "subscriptions" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteSubscriptionsReq]])
      .out(jsonBody[SimpleResponse[Seq[Subscriptions]]])
      .tag("subscriptions")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SUBSCRIPTIONS),
          ).mapToClientError *>
            SubscriptionRepository.deleteSubscriptions(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getSubscriptions.widen[AppEnv],
    addSubscription.widen[AppEnv],
    updateSubscriptions.widen[AppEnv],
    deleteSubscriptions.widen[AppEnv],
    addSubscriptionToBlock.widen[AppEnv],
    addSubscriptionToHouse.widen[AppEnv],
    deleteSubscriptionToBlock.widen[AppEnv],
    deleteSubscriptionToHouse.widen[AppEnv],
    getSubscriptionsToBlock.widen[AppEnv],
    getSubscriptionsToHouse.widen[AppEnv],
    getSubscriptionFilter.widen[AppEnv],
    addSubscriptionToAllBlock.widen[AppEnv],
    addSubscriptionToAllHousesInBlock.widen[AppEnv],
    addSubscriptionToAllHousesInSociety.widen[AppEnv],
  )

}
