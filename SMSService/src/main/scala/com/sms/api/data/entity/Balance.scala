package com.sms.api.data.entity

import com.sms.api.table.Tables
import io.circe.generic.JsonCodec

import java.time.LocalDate
import java.util.UUID

@JsonCodec
case class BlockBalanceReq(
  blockId: UUID,
  month: Option[Int],
  year: Option[Int],
)

@JsonCodec
case class HouseBalanceReq(
  houseId: UUID,
  year: Option[Int],
  month: Option[Int],
)

@JsonCodec
case class HouseBalanceByRangeReq(
  houseId: UUID,
  from: MonthYear,
  to: MonthYear,
)

@JsonCodec
case class UserBalanceReq(
  userRoleId: UUID,
  monthYear: MonthYear,
)

@JsonCodec
case class SocietyBalanceReq(
  month: Option[Int],
  year: Option[Int],
)

@JsonCodec
case class ExpensesReq(
  id: UUID,
  month: Option[Int],
)

@JsonCodec
case class HouseMaintenanceByArea(
  id: Option[UUID],
  totalCost: Option[Double],
  houseId: Option[UUID],
  hMAreaUnitsDisplayName: Option[String],
  dictAreaUnitsDisplayName: Option[String],
  cost: Option[BigDecimal],
)

object HouseMaintenanceByArea {

  def applyRow(row: Tables.VHouseMaintenanceRow) =
    HouseMaintenanceByArea(
      id = row.id,
      totalCost = row.totalCost,
      houseId = row.houseId,
      hMAreaUnitsDisplayName = row.hMAreaUnitsDisplayName,
      dictAreaUnitsDisplayName = row.dictAreaUnitsDisplayName,
      cost = row.cost,
    )
}

@JsonCodec
case class BalanceResponse(
  id: UUID,
  total: BigDecimal,
  expenses: Seq[Expenses],
  subscriptions: Seq[Subscriptions],
  consumption: Option[BigDecimal],
  waterBill: Option[BigDecimal],
  maintenance: Option[BigDecimal],
  pendingBills: BigDecimal,
  totalBillsReceived: BigDecimal,
  savings: BigDecimal,
  houseMaintenanceByArea: Seq[HouseMaintenanceByArea],
)

@JsonCodec
case class HouseBalanceResponse(
  house: House,
  balance: BalanceResponse,
)

@JsonCodec
case class HouseBalanceByRangeRes(
  houseId: UUID,
  monthYear: MonthYear,
  pendingBills: BigDecimal,
  totalBill: BigDecimal,
  totalBillsReceived: BigDecimal,
  savings: BigDecimal,
)
