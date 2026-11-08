package com.sms.http.routes

import com.sms.api.data.entity.{ AddExpensesReq, DeleteExpensesReq, Expenses, GetExpenses, GetExpensesByMonth, GetExpensesFilter, UpdateExpensesReq }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.repository.{ ExpensesRepository, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object ExpensesRoutes {

  def getExpensesByMonth = {
    val route = "expenses" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetExpensesByMonth]])
      .out(jsonBody[SimpleResponse[Seq[Expenses]]])
      .tag("Expenses")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_EXPENSES),
          ).mapToClientError *>
            ExpensesRepository.getExpensesForMonth(req, session).mapToClientError,
      )
  }

  def getExpensesFilter = {
    val route = "expenses" / "filter" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[GetExpenses, GetExpensesFilter]])
      .out(jsonBody[PaginatedResponse[Expenses]])
      .tag("Expenses")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_EXPENSES),
          ).mapToClientError *>
            ExpensesRepository.getExpenses(req, session).mapToClientError,
      )
  }

  def addExpenses = {
    val route = "expenses" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddExpensesReq]])
      .out(jsonBody[SimpleResponse[Seq[Expenses]]])
      .tag("Expenses")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_EXPENSES),
          ).mapToClientError *>
            ExpensesRepository.addExpenses(req, session).mapToClientError,
      )
  }

  def updateExpenses = {
    val route = "expenses" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateExpensesReq]])
      .out(jsonBody[SimpleResponse[Seq[Expenses]]])
      .tag("Expenses")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_EXPENSES),
          ).mapToClientError *>
            ExpensesRepository.updateExpenses(req, session).mapToClientError,
      )
  }

  def deleteExpenses = {
    val route = "expenses" / "delete"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[DeleteExpensesReq]])
      .out(jsonBody[SimpleResponse[Seq[Expenses]]])
      .tag("Expenses")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_EXPENSES),
          ).mapToClientError *>
            ExpensesRepository.deleteExpenses(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getExpensesFilter.widen[AppEnv],
    getExpensesByMonth.widen[AppEnv],
    addExpenses.widen[AppEnv],
    updateExpenses.widen[AppEnv],
    deleteExpenses.widen[AppEnv],
  )

}
