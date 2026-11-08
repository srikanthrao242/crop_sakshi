package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.Json
import io.circe.generic.JsonCodec

import java.time.LocalDateTime
import java.util.UUID

@JsonCodec
case class PaymentOrder(
  amount: BigDecimal,
  currency: String,
  receipt: String,
  notes: Map[String, String],
)

@JsonCodec
case class RazorpayPaymentResponse(id: String, entity: String, amount: Double, currency: String)

@JsonCodec
case class PayoutRequest(
  account_number: String,
  fund_account_id: String,
  amount: BigDecimal,
  currency: String,
  mode: String,
  purpose: String,
  queue_if_low_balance: Boolean,
  reference_id: String,
  narration: String,
  notes: Json,
)

@JsonCodec
case class RazorpayPayoutResponse(id: String, entity: String, amount: Double, currency: String)

@JsonCodec
case class PaymentStatus(
  id: String,
  entity: String,
  amount: Double,
  currency: String,
  status: String,
)

@JsonCodec
case class WebhookPayloadNotes(user: UUID, tenant: UUID, transaction: UUID, address: Option[String])

@JsonCodec
case class WebhookPayloadPaymentEntity(
  id: String,
  entity: String,
  amount: Double,
  currency: String,
  status: String,
  order_id: String,
  notes: WebhookPayloadNotes,
)

@JsonCodec
case class WebhookPayloadPayment(entity: WebhookPayloadPaymentEntity)

@JsonCodec
case class WebhookPayload(payment: WebhookPayloadPayment)

@JsonCodec
case class PaymentWebhookEvent(event: String, payload: WebhookPayload)

@JsonCodec
case class AddTransactionReq(
  houseId: UUID,
  billingId: UUID,
  description: String,
  received: Double,
)

@JsonCodec
case class VerifyTransactionReq(
  paymentId: String,
  orderId: String,
  paySignature: String,
)

@JsonCodec
case class VerifyPaymentReq(
  payment_id: String,
)

@JsonCodec
case class SMSPayoutReq(
  transactionId: List[UUID],
)

@JsonCodec
case class TransactionDateRange(
  start: LocalDateTime,
  end: LocalDateTime,
)

@JsonCodec
case class TransactionFilter(
  houseNumber: Option[Int],
  id: Option[UUID],
  range: Option[TransactionDateRange],
  status: Option[String],
  description: Option[String],
  paymentId: Option[String],
  orderId: Option[String],
)

@JsonCodec
case class GetAllTransactionReq(
)

@JsonCodec
case class Transaction(
  id: UUID,
  billingId: UUID,
  description: String,
  received: Double,
  paymentId: Option[String],
  orderId: Option[String],
  status: String,
  dateTime: LocalDateTime,
)

object Transaction {

  def applyRow(row: Tables.TransactionRow): Transaction =
    Transaction(
      id = row.id,
      billingId = row.billingId,
      description = row.description,
      received = row.received.toDouble,
      paymentId = row.paymentId,
      orderId = row.orderId,
      status = row.status,
      dateTime = MiscHelper.timestampToLocalDateTime(row.dateTime),
    )
}

@JsonCodec
case class BankAccount(name: String, ifsc: String, account_number: String)

@JsonCodec
case class FundAccountRequest(contact_id: String, account_type: String, bank_account: BankAccount)

@JsonCodec
case class DeactivateFundAccountRequest(id: String, active: Boolean)

@JsonCodec
case class FundAccountDeactivateRequest(id: String, active: Boolean)

@JsonCodec
case class FundAccountResponse(id: String, active: Boolean)
