package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec
import java.time.LocalDateTime

import java.util.UUID

@JsonCodec
case class GenerateHouseBillsReq(
  houseId: UUID,
  description: String,
  year: Int,
  month: Int,
)

@JsonCodec
case class GetAllHousesBillsReq(
  blockId: UUID,
  year: Option[Int],
  month: Option[Int],
)

@JsonCodec
case class GetHouseBillsReq(
  houseId: UUID,
  blockId: UUID,
  year: Option[Int],
  month: Option[Int],
)

@JsonCodec
case class GenerateAllHousesInBlockBillsReq(
  description: String,
  blockId: UUID,
  year: Int,
  month: Int,
)

@JsonCodec
case class GenerateAllHousesBillsReq(
  description: String,
  year: Int,
  month: Int,
)

@JsonCodec
case class Bills(
  id: UUID,
  description: Option[String],
  house: House,
  year: Int,
  month: Int,
  totalBill: Double,
  pendingBill: Double,
  dateTime: LocalDateTime,
  transactions: Seq[Transaction],
)

object Bills {

  def applyRow(
    row: Tables.VBillingRow,
    hRow: Tables.VHouseRow,
    bsRow: Option[Tables.BillingStatusRow],
    transactions: Seq[Transaction],
  ): Bills = {
    Bills(
      id = row.id.get,
      description = row.description,
      house = House.applyRow(hRow),
      year = row.year.get,
      month = row.month.get,
      totalBill = row.totalBill.map(_.toDouble).getOrElse(0.0),
      pendingBill = bsRow.map(_.remainingPayment.toDouble).getOrElse(0.0),
      dateTime = MiscHelper.timestampToLocalDateTime(row.dateTime.get),
      transactions = transactions.filter(_.billingId == row.id.get),
    )
  }
}
