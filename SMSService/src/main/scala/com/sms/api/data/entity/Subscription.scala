package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic._
import io.circe.syntax._

import java.time.{ LocalDate, LocalDateTime }
import java.util.UUID

@JsonCodec
case class Validity(
  from: LocalDate,
  to: LocalDate,
)

@JsonCodec
case class AmountRange(
  from: BigDecimal,
  to: BigDecimal,
)

@JsonCodec
case class FilterSubscription(
  id: Option[UUID],
  displayName: Option[String],
  subscriptionsCategoryDisplayName: Option[String],
  subscriptionsTypeDisplayName: Option[String],
  validity: Option[Validity],
  active: Option[Boolean],
  amount: Option[AmountRange],
  month: Option[Int],
  year: Option[Int],
)

@JsonCodec
case class GetAllSubscriptions()

@JsonCodec
case class GetSubscriptions(date: LocalDate)

@JsonCodec
case class DeleteSubscriptionsReq(id: UUID)

@JsonCodec
case class Subscriptions(
  id: Option[UUID],
  displayName: Option[String],
  description: Option[String],
  subscriptionCategory: Option[UUID],
  subscriptionCategoryCode: Option[String],
  subscriptionCategoryDescription: Option[String],
  subscriptionCategoryDisplayName: Option[String],
  subscriptionType: Option[UUID],
  subscriptionTypeCode: Option[String],
  subscriptionTypeDescription: Option[String],
  subscriptionTypeDisplayName: Option[String],
  amount: Option[BigDecimal],
  active: Option[Boolean],
  validStart: Option[LocalDate],
  validEnd: Option[LocalDate],
  createdDate: Option[LocalDateTime],
)

@JsonCodec
case class AddSubscriptionReq(
  displayName: String,
  description: String,
  subscriptionsCategory: UUID,
  subscriptionsType: UUID,
  amount: BigDecimal,
  active: Boolean,
  validStart: LocalDate,
  validEnd: Option[LocalDate],
)

@JsonCodec
case class UpdateSubscriptionsReq(
  id: UUID,
  displayName: String,
  description: String,
  subscriptionsCategory: UUID,
  subscriptionsType: UUID,
  amount: BigDecimal,
  active: Boolean,
  validStart: LocalDate,
  validEnd: Option[LocalDate],
)

object Subscriptions {

  def applyRow(row: Tables.VSubscriptionsRow): Subscriptions =
    Subscriptions(
      id = row.id,
      description = row.description,
      subscriptionCategory = row.subscriptionCategory,
      subscriptionCategoryCode = row.dictSubscriptionCategoryTypeCode,
      subscriptionCategoryDescription = row.dictSubscriptionCategoryTypeDescription,
      subscriptionCategoryDisplayName = row.dictSubscriptionCategoryTypeDisplayName,
      subscriptionType = row.subscriptionType,
      subscriptionTypeCode = row.dictSubscriptionTypeCode,
      subscriptionTypeDescription = row.dictSubscriptionTypeDescription,
      subscriptionTypeDisplayName = row.dictSubscriptionTypeDisplayName,
      amount = row.amount,
      active = row.active,
      validStart = MiscHelper.sqlDateToLocalDate(row.validStart),
      validEnd = MiscHelper.sqlDateToLocalDate(row.validEnd),
      createdDate = MiscHelper.timestampToLocalDateTime(row.createdDate),
      displayName = row.displayName,
    )

}
