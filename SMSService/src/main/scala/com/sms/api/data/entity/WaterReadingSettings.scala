package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.time.LocalDateTime
import java.util.UUID

@JsonCodec
case class GetWaterReadingSettingsReq(
  blockId: UUID,
  monthYear: Option[MonthYear],
)

@JsonCodec
case class AddWaterReadingSettingsReq(
  blockId: UUID,
  costPerMl: Double,
  monthYear: MonthYear,
)

@JsonCodec
case class UpdateWaterReadingSettingsReq(
  id: UUID,
  blockId: UUID,
  costPerMl: Double,
  monthYear: MonthYear,
)

@JsonCodec
case class WaterReadingSettings(
  id: UUID,
  blockId: UUID,
  costPerMl: Double,
  previousMonth: Option[Int],
  previousYear: Option[Int],
  previousCostPerMl: Option[Double],
  month: Int,
  year: Int,
  createdAt: LocalDateTime,
)

object WaterReadingSettings {

  def applyRow(
    row: Tables.WaterReadingsSettingsRow,
    preRow: Option[Tables.WaterReadingsSettingsRow],
  ): WaterReadingSettings = {
    WaterReadingSettings(
      id = row.id,
      blockId = row.blockId,
      costPerMl = row.costPerMl.toDouble,
      month = row.month,
      year = row.year,
      previousMonth = preRow.map(_.month),
      previousYear = preRow.map(_.year),
      previousCostPerMl = preRow.map(_.costPerMl.toDouble),
      createdAt = MiscHelper.timestampToLocalDateTime(row.createdAt),
    )
  }
}
