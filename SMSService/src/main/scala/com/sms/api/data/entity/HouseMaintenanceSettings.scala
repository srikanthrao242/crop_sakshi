package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.time.LocalDateTime
import java.util.UUID

@JsonCodec
case class GetHouseMaintenanceSettingsReq(
  blockId: UUID,
  monthYear: Option[MonthYear],
)

@JsonCodec
case class AddHouseMaintenanceSettingsReq(
  blockId: UUID,
  cost: Double,
  dictAreaUnitId: UUID,
  monthYear: MonthYear,
)

@JsonCodec
case class UpdateHouseMaintenanceSettingsReq(
  id: UUID,
  blockId: UUID,
  cost: Double,
  dictAreaUnitId: UUID,
  monthYear: MonthYear,
)

@JsonCodec
case class HouseMaintenanceSettings(
  id: UUID,
  blockId: UUID,
  cost: Double,
  dictAreaUnitId: UUID,
  previousMonth: Option[Int],
  previousYear: Option[Int],
  previousCostPerMl: Option[Double],
  month: Int,
  year: Int,
  createdAt: LocalDateTime,
)

object HouseMaintenanceSettings {

  def applyRow(
    row: Tables.HouseMaintenanceSettingsRow,
    preRow: Option[Tables.HouseMaintenanceSettingsRow],
  ): HouseMaintenanceSettings = {
    HouseMaintenanceSettings(
      id = row.id,
      blockId = row.blockId,
      cost = row.cost.doubleValue,
      dictAreaUnitId = row.dictAreaUnitId,
      month = row.month,
      year = row.year,
      previousMonth = preRow.map(_.month),
      previousYear = preRow.map(_.year),
      previousCostPerMl = preRow.map(_.cost.doubleValue),
      createdAt = MiscHelper.timestampToLocalDateTime(row.createdAt),
    )
  }
}
