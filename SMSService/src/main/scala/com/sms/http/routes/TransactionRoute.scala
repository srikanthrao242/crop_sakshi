package com.sms.http.routes

import com.sms.api.data.entity.{ AddTransactionReq, GetAllTransactionReq, PaymentWebhookEvent, Transaction, TransactionFilter, VerifyPaymentReq, VerifyTransactionReq }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.repository.{ SessionRepository, TransactionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import com.sms.api.data.error.SMSError
import com.sms.api.services.payment.RazorpayService
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object TransactionRoute {

  def getAllTransactions = {
    val route = "transaction" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[PaginatedFilteredRequest[GetAllTransactionReq, TransactionFilter]])
      .out(jsonBody[PaginatedResponse[Transaction]])
      .tag("transaction")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_TRANSACTION),
          ).mapToClientError *>
            TransactionRepository.getAllTransaction(req, session).mapToClientError,
      )
  }

  def addTransaction = {
    val route = "transaction" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddTransactionReq]])
      .out(jsonBody[SimpleResponse[Transaction]])
      .tag("transaction")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_ADD_TRANSACTION),
          ).mapToClientError *>
            TransactionRepository.addTransaction(req, session).mapToClientError,
      )
  }

  def verifyTransaction = {
    val route = "transaction" / "verify"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[VerifyTransactionReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("transaction")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_TRANSACTION),
          ).mapToClientError *>
            TransactionRepository.verifyTransaction(req, session).mapToClientError,
      )
  }

  def refreshTransaction = {
    val route = "transaction" / "refresh"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[VerifyPaymentReq]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("transaction")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_TRANSACTION),
          ).mapToClientError *>
            TransactionRepository.refreshTransaction(req, session).mapToClientError,
      )
  }

  def transactionWebHook = {
    val route = "transaction" / "webhook"
    endpoint
      .post
      .in(route)
      .in(jsonBody[PaymentWebhookEvent])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("transaction")
      .errorOut(SMSError.httpErrors)
      .zServerLogic(req =>
        TransactionRepository.handleWebhook(req).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getAllTransactions.widen[AppEnv],
    addTransaction.widen[AppEnv],
    verifyTransaction.widen[AppEnv],
    transactionWebHook.widen[AppEnv],
    refreshTransaction.widen[AppEnv],
  )
}
