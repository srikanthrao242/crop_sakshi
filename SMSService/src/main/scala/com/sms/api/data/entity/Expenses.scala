package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic._
import io.circe.syntax._

import java.time.{ LocalDate, LocalDateTime }
import java.util.UUID

import AppliesTo._

@JsonCodec
case class GetExpenses()

@JsonCodec
case class GetExpensesFilter(
  description: Option[String],
  dictExpensesCategoryTypeCode: Option[String],
  dictExpensesCategoryTypeDescription: Option[String],
  dictExpensesCategoryTypeDisplayName: Option[String],
  dictExpensesTypeCode: Option[String],
  dictExpensesTypeDescription: Option[String],
  dictExpensesTypeDisplayName: Option[String],
  month: Option[Int],
  year: Option[Int],
)

@JsonCodec
case class GetExpensesByMonth(month: Option[Int] = Some(LocalDate.now().getMonthValue))

@JsonCodec
case class DeleteExpensesReq(id: UUID)

@JsonCodec
case class Expenses(
  id: Option[UUID],
  description: Option[String],
  expensesCategory: Option[UUID],
  dictExpensesCategoryTypeCode: Option[String],
  dictExpensesCategoryTypeDescription: Option[String],
  dictExpensesCategoryTypeDisplayName: Option[String],
  expensesType: Option[UUID],
  dictExpensesTypeCode: Option[String],
  dictExpensesTypeDescription: Option[String],
  dictExpensesTypeDisplayName: Option[String],
  appliesTo: Option[UUID],
  blockId: Option[UUID],
  houseId: Option[UUID],
  houseNumber: Option[Int],
  blockName: Option[String],
  amount: Option[BigDecimal],
  active: Option[Boolean],
  spendDate: Option[LocalDate],
  createdDate: Option[LocalDateTime],
)

@JsonCodec
case class AddExpensesReq(
  description: String,
  expensesCategory: UUID,
  expensesType: UUID,
  appliesTo: UUID,
  blockId: Option[UUID],
  houseId: Option[UUID],
  amount: BigDecimal,
  active: Boolean,
  spendDate: LocalDate,
)

@JsonCodec
case class UpdateExpensesReq(
  id: UUID,
  description: String,
  expensesCategory: UUID,
  expensesType: UUID,
  appliesTo: UUID,
  blockId: Option[UUID],
  houseId: Option[UUID],
  amount: BigDecimal,
  active: Boolean,
  spendDate: LocalDate,
)

object Expenses {

  def applyRow(row: Tables.VExpensesRow): Expenses =
    Expenses(
      id = row.id,
      description = row.description,
      expensesCategory = row.expensesCategory,
      dictExpensesCategoryTypeCode = row.dictExpensesCategoryTypeCode,
      dictExpensesCategoryTypeDescription = row.dictExpensesCategoryTypeDescription,
      dictExpensesCategoryTypeDisplayName = row.dictExpensesCategoryTypeDisplayName,
      expensesType = row.expensesType,
      dictExpensesTypeCode = row.dictExpensesTypeCode,
      dictExpensesTypeDescription = row.dictExpensesTypeDescription,
      dictExpensesTypeDisplayName = row.dictExpensesTypeDisplayName,
      appliesTo = row.appliesTo,
      blockId = row.blockId,
      houseId = row.houseId,
      houseNumber = row.houseNumber,
      blockName = row.blockName,
      amount = row.amount,
      active = row.active,
      spendDate = MiscHelper.sqlDateToLocalDate(row.spendDate),
      createdDate = MiscHelper.timestampToLocalDateTime(row.createdDate),
    )
}
