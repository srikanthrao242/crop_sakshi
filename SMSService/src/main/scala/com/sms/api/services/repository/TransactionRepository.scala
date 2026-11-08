package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddTransactionReq, GetAllTransactionReq, PaymentOrder, PaymentWebhookEvent, PayoutRequest, RazorpayPayoutResponse, SMSPayoutReq, SMSSession, Transaction, TransactionFilter, VerifyPaymentReq, VerifyTransactionReq }
import com.sms.api.data.error.SMSError.{ BillingNotFoundError, DatabaseSMSError, NoTransactionFound, TenantSMSError }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.BillingRepository.BillingService
import com.sms.api.services.repository.TransactionRepository.TransactionService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio.{ Task, ULayer, ZIO, ZLayer }
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.services.payment.RazorpayService.RazorService
import com.sms.api.table.Tables
import com.sms.api.util.{ CryptoUtil, MiscHelper }
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import io.circe.Json

import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import java.nio.charset.StandardCharsets
import java.util.UUID
import java.util.UUID.randomUUID
import scala.concurrent.ExecutionContext

@accessible
object TransactionRepository {

  type TransactionService = Service

  trait Service {

    def getAllTransaction(
      req: PaginatedFilteredRequest[GetAllTransactionReq, TransactionFilter],
      session: SMSSession,
    ): Task[PaginatedResponse[Transaction]]

    def addTransaction(
      req: SimpleRequest[AddTransactionReq],
      session: SMSSession,
    ): Task[SimpleResponse[Transaction]]

    def verifyTransaction(
      req: SimpleRequest[VerifyTransactionReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def refreshTransaction(
      req: SimpleRequest[VerifyPaymentReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def createPayout(
      req: SimpleRequest[SMSPayoutReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def handleWebhook(req: PaymentWebhookEvent): ZIO[Any, Throwable, SimpleResponse[Boolean]]

  }

  val make: ZLayer[
    SMSProviderService with SMSApplicationConfigService with RazorService with BillingService,
    Nothing,
    Service,
  ] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        razor                <- ZIO.service[RazorService]
        billing              <- ZIO.service[BillingService]
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield TransactionRepositoryImpl(provider, database._1, config, razor, billing)
    }

}

case class TransactionRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
  razor: RazorService,
  billing: BillingService,
) extends TransactionService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def getAllTransaction(
    req: PaginatedFilteredRequest[GetAllTransactionReq, TransactionFilter],
    session: SMSSession,
  ): Task[PaginatedResponse[Transaction]] =
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          transactions <- Tables.Billing
                            .join(Tables.House.filterOpt(req.filter.houseNumber)((b, t) =>
                              b.number === t,
                            ))
                            .on((b, t) => b.houseId === t.id)
                            .join(Tables.Transaction
                              .filterOpt(req.filter.range)((b, t) =>
                                b.dateTime >= MiscHelper.localDateTimeToTimeStamp(
                                  t.start,
                                ) && b.dateTime <= MiscHelper.localDateTimeToTimeStamp(t.end),
                              )
                              .filterOpt(req.filter.description)((f, c) =>
                                f.description.toLowerCase.like(s"%${c.toLowerCase}%"),
                              )
                              .filterOpt(req.filter.status)((f, c) =>
                                f.status.toLowerCase.like(s"%${c.toLowerCase}%"),
                              ).filterOpt(req.filter.paymentId)((f, c) =>
                                f.paymentId.toLowerCase.like(s"%${c.toLowerCase}%"),
                              ).filterOpt(req.filter.orderId)((f, c) =>
                                f.orderId.toLowerCase.like(s"%${c.toLowerCase}%"),
                              ))
                            .on {
                              case ((b, _), t) => b.id === t.billingId
                            }
                            .map(_._2)
                            .sortBy(_.dateTime.desc)
                            .result
          count        <- Tables.Transaction.size.result
        } yield (transactions, count)
      },
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        {
          case (transactions, count) =>
            PaginatedResponse.apply(
              transactions.map(Transaction.applyRow).toList,
              count,
              req.offset,
              req.limit,
            )
        },
      )

  private def getBillingBlockId(
    billingId: UUID,
    session: UUID,
  ): ZIO[Any, DatabaseSMSError, UUID] =
    ZIO.fromDBIO(
      session,
      Tables.Billing
        .filter(_.id === billingId)
        .join(Tables.House)
        .on(_.houseId === _.id)
        .map(_._2.blockId)
        .result
        .headOption,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(Some(blockId)) => ZIO.succeed(blockId)
        case _                   => ZIO.fail(DatabaseSMSError("Billing not found"))
      }

  private def processSuccessTransaction(
    row: Tables.TransactionRow,
    paymentStatus: String,
    paymentId: String,
    session: UUID,
  ): ZIO[Any, DatabaseSMSError, SimpleResponse[Boolean]] =
    if (row.status.equalsIgnoreCase("captured")) {
      ZIO.succeed(SimpleResponse(true, "Payment already captured"))
    } else {
      val transactionDate  = row.dateTime.toLocalDateTime
      val transactionMonth = transactionDate.getMonthValue
      val transactionYear  = transactionDate.getYear

      for {
        blockId <- getBillingBlockId(row.billingId, session)
        updated <- ZIO.fromDBIO(
                     session,
                     { implicit ec: ExecutionContext =>
                       (for {
                         transactionUpdated <-
                           Tables.Transaction.filter(_.id === row.id).map(v => (v.status, v.paymentId))
                             .update(paymentStatus, Some(paymentId))
                         billingOpt          <- Tables.VBilling.filter(_.id === row.billingId).result.headOption
                         totalBill            =
                           billingOpt.flatMap(_.totalBill).getOrElse(throw BillingNotFoundError())
                         billingStatus       <-
                           Tables.BillingStatus.filter(_.billingId === row.billingId).result.headOption
                         _                   <- billingStatus match {
                                                  case Some(value) =>
                                                    Tables.BillingStatus
                                                      .filter(_.billingId === value.billingId)
                                                      .map(v =>
                                                        (
                                                          v.remainingPayment,
                                                          v.totalReceivedPayment,
                                                          v.lastReceivedPayment,
                                                          v.updatedDateTime,
                                                        ),
                                                      )
                                                      .update(
                                                        value.remainingPayment.toDouble - row.received,
                                                        value.totalReceivedPayment + row.received,
                                                        row.received,
                                                        MiscHelper.sqlTimestampNow(),
                                                      )
                                                  case None        =>
                                                    val id    = randomUUID()
                                                    val bsRow = Tables.BillingStatusRow(
                                                      id = id,
                                                      billingId = row.billingId,
                                                      description = row.description,
                                                      remainingPayment = totalBill.toDouble - row.received,
                                                      totalReceivedPayment = row.received,
                                                      lastReceivedPayment = row.received,
                                                      updatedDateTime = MiscHelper.sqlTimestampNow(),
                                                    )
                                                    Tables.BillingStatus += bsRow
                                                }
                       } yield transactionUpdated > 0).transactionally
                     },
                   )
                     .provideLayer(dbLayer)
                     .mapError(err => DatabaseSMSError(err.getMessage))
        _       <- billing.generateInvoiceForTenant(
                     blockId,
                     transactionMonth,
                     transactionYear,
                     session,
                   ).mapError(err => DatabaseSMSError(err.getMessage)).when(updated)
      } yield SimpleResponse(updated)
    }

  override def addTransaction(
    req: SimpleRequest[AddTransactionReq],
    session: SMSSession,
  ): Task[SimpleResponse[Transaction]] = {
    val id           = randomUUID()
    val received     = req.payload.received
    val tRow         = Tables.TransactionRow(
      id = id,
      billingId = req.payload.billingId,
      description = req.payload.description,
      received = received,
      status = "ordered",
      paymentId = None,
      orderId = None,
      paySignature = None,
      payoutId = None,
      dateTime = MiscHelper.sqlTimestampNow(),
    )
    val transactions = (row: Tables.TransactionRow) =>
      ZIO.fromDBIO(
        session,
        Tables.Transaction += row,
      ).provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))

    for {
      razorRes <- razor.createPaymentOrder(PaymentOrder(
                    amount = req.payload.received * 100,
                    currency = "INR",
                    receipt = tRow.id.toString,
                    notes = Map(
                      "tenant"      -> session.tenantId.toString,
                      "user"        -> session.userRoleId.toString,
                      "transaction" -> tRow.id.toString,
                    ),
                  ))
      _        <- transactions(tRow.copy(orderId = Some(razorRes.id)))
      // payoutRes <- razor.createPayout(PayoutRequest())
    } yield SimpleResponse(Transaction.applyRow(tRow.copy(orderId = Some(razorRes.id))))
  }

  private def hmacSha256(data: String, key: String): Array[Byte] = {
    val hmacKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256")
    val mac     = Mac.getInstance("HmacSHA256")
    mac.init(hmacKey)
    mac.doFinal(data.getBytes(StandardCharsets.UTF_8))
  }

  private def bytesToHex(bytes: Array[Byte]): String =
    bytes.map("%02x".format(_)).mkString

  private def verifyPayment(paymentId: String, orderId: String, signature: String): Boolean = {
    val secret = config.applicationConfig.razorPay.apiSecret // Fetch secret from config

    // Prepare data for signature calculation
    val data = s"$orderId|$paymentId"

    // Calculate expected signature
    val expectedSignatureBytes = hmacSha256(data, secret)
    val expectedSignature      = bytesToHex(expectedSignatureBytes)

    expectedSignature == signature
  }

  private def updateTransactionStatus(
    status: String,
    paymentId: Option[String],
    id: UUID,
    session: UUID,
  ): ZIO[Any, DatabaseSMSError, Int] =
    ZIO.fromDBIO(
      session,
      Tables.Transaction.filter(_.id === id).map(v => (v.status, v.paymentId))
        .update(status, paymentId),
    ).provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  private def checkStatusAndUpdate(
    transaction: Tables.TransactionRow,
    paymentId: String,
    status: String,
    session: UUID,
  ) = status match {
    case paymentStatus if paymentStatus.equalsIgnoreCase("captured")   =>
      processSuccessTransaction(transaction, "captured", paymentId, session)
    case paymentStatus if paymentStatus.equalsIgnoreCase("failed")     =>
      updateTransactionStatus("failed", Some(paymentId), transaction.id, session).as(SimpleResponse(
        false,
        "Payment failed",
      ))
    case paymentStatus if paymentStatus.equalsIgnoreCase("authorized") =>
      updateTransactionStatus("authorized", Some(paymentId), transaction.id, session).as {
        SimpleResponse(
          false,
          " The payment has been authorized but not yet captured. This typically means the payment is pending and needs to be captured manually",
        )
      }
    case paymentStatus if paymentStatus.equalsIgnoreCase("pending")    =>
      updateTransactionStatus("pending", Some(paymentId), transaction.id, session).as {
        SimpleResponse(
          false,
          "The payment is pending. This could be due to various reasons, such as the payment method being processed or awaiting confirmation.",
        )
      }
    case paymentStatus if paymentStatus.equalsIgnoreCase("cancelled")  =>
      updateTransactionStatus("cancelled", Some(paymentId), transaction.id, session).as {
        SimpleResponse(
          false,
          "The payment has been canceled. This usually happens when a payment is manually canceled or a payment attempt was aborted.",
        )
      }
    case paymentStatus if paymentStatus.equalsIgnoreCase("refunded")   =>
      updateTransactionStatus("refunded", Some(paymentId), transaction.id, session).as {
        SimpleResponse(
          false,
          "The payment has been refunded. This means the funds have been returned to the payer.",
        )
      }
    case _                                                             =>
      updateTransactionStatus("unknown", Some(paymentId), transaction.id, session).as(
        SimpleResponse(
          false,
          "The payment status is unknown",
        ),
      )
  }

  override def verifyTransaction(
    req: SimpleRequest[VerifyTransactionReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      Tables.Transaction.filter(v => v.orderId === req.payload.orderId).result.headOption,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(transaction)
            if transaction.orderId.isDefined && verifyPayment(
              req.payload.paymentId,
              req.payload.orderId,
              req.payload.paySignature,
            ) =>
          ZIO.succeed(SimpleResponse(true, "Verified successfully"))
        case Some(_) =>
          ZIO.succeed(SimpleResponse(true, "The payment is not correct"))
        case _       => ZIO.fail(NoTransactionFound())
      }
  }

  override def handleWebhook(req: PaymentWebhookEvent)
    : ZIO[Any, Throwable, SimpleResponse[Boolean]] = {
    ZIO.fromMaster(
      Tables.Society.filter(_.id === req.payload.payment.entity.notes.tenant).result.headOption,
    )
      .flatMap {
        case Some(s) => ZIO.succeed(s.id)
        case None    => ZIO.fail(TenantSMSError())
      }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap(id => {
        ZIO.fromDBIO(
          id,
          Tables.Transaction.filter(
            _.id === req.payload.payment.entity.notes.transaction,
          ).result.headOption,
        )
          .provideLayer(dbLayer)
          .mapError(err => DatabaseSMSError(err.getMessage))
          .flatMap {
            case Some(transaction) => checkStatusAndUpdate(
                transaction,
                req.payload.payment.entity.id,
                req.payload.payment.entity.status,
                req.payload.payment.entity.notes.tenant,
              )
            case None              => ZIO.fail(NoTransactionFound())
          }
      })
  }

  override def refreshTransaction(
    req: SimpleRequest[VerifyPaymentReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      Tables.Transaction.filter(
        _.paymentId === req.payload.payment_id,
      ).result.headOption,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(transaction) =>
          razor.checkPaymentStatus(req.payload).flatMap(paymentStatus => {
            checkStatusAndUpdate(
              transaction,
              req.payload.payment_id,
              paymentStatus.status,
              session.tenantId,
            )
          })
        case None              => ZIO.fail(NoTransactionFound())
      }
  }

  override def createPayout(
    req: SimpleRequest[SMSPayoutReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payoutRequest = ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          transactions         <- Tables.Transaction.filter(v =>
                                    v.id.inSet(req.payload.transactionId) && v.status === "ordered",
                                  ).result
          amount                = transactions.foldLeft(BigDecimal(0.0))((acc, v) => acc + v.received)
          bankAccountDetails   <- Tables.SocietyBankAccount.result.head
          accountHolderDetails <- Tables.AccountHolderDetails.filter(
                                    _.referenceId === bankAccountDetails.id.toString,
                                  ).result.head
          payoutReq             = PayoutRequest(
                                    account_number =
                                      CryptoUtil.decrypt(bankAccountDetails.accountNumberEncrypted),
                                    fund_account_id = accountHolderDetails.fundAccountId,
                                    amount = amount,
                                    currency = "INR",
                                    mode = "NEFT",
                                    purpose = "payout",
                                    queue_if_low_balance = true,
                                    reference_id = UUID.randomUUID().toString,
                                    narration = s"SMS payouts",
                                    notes = Json.Null,
                                  )
        } yield payoutReq
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

    payoutRequest.flatMap(pr => {
      razor.createPayout(pr)
        .map {
          case RazorpayPayoutResponse(id, entity, amount, currency) => SimpleResponse(true)
          case _                                                    => SimpleResponse(false)
        }
    })

  }
}
