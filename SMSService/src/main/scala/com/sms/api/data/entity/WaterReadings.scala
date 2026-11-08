package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.time.{ LocalDate, LocalDateTime }
import java.util.UUID

@JsonCodec
case class MonthYear(month: Int, year: Int)

@JsonCodec
case class GetWaterReadingsReq(
  houseId: UUID,
  monthYear: Option[MonthYear],
)

@JsonCodec
case class GetAllWaterReadingsReq()

@JsonCodec
case class GetFilterWaterReadingsReq(
  month: Option[Int],
  year: Option[Int],
  blockId: Option[UUID],
  houseId: Option[UUID],
  houseNumber: Option[Int],
  blockName: Option[String],
)

@JsonCodec
case class DateRange(from: LocalDate, to: LocalDate)

@JsonCodec
case class GetWaterReadingsByRangeReq(
  dateRange: DateRange,
  houseId: UUID,
)

@JsonCodec
case class AddWaterReadingsReq(
  houseId: UUID,
  reading: BigDecimal,
  isOverride: Boolean,
  month: Int,
  year: Int,
)

@JsonCodec
case class UpdateWaterReadingsReq(
  id: UUID,
  houseId: UUID,
  reading: BigDecimal,
  isOverride: Boolean,
  month: Int,
  year: Int,
)

@JsonCodec
case class WaterReadings(
  id: UUID,
  houseId: UUID,
  houseNumber: Int,
  blockId: UUID,
  costPerMl: BigDecimal,
  globalCostPerMl: BigDecimal,
  reading: BigDecimal,
  consumption: BigDecimal,
  waterBill: BigDecimal,
  previousReading: BigDecimal,
  month: Int,
  year: Int,
  createdAt: LocalDateTime,
  updatedAt: LocalDateTime,
  isOverride: Boolean,
)

@JsonCodec
case class BalWaterReadings(
  consumption: BigDecimal,
  waterBill: BigDecimal,
)

object WaterReadings {

  def applyRow(row: Tables.VWaterReadingsRow): WaterReadings = {
    WaterReadings(
      id = row.id.get,
      houseId = row.houseId.get,
      houseNumber = row.number.get,
      blockId = row.blockId.get,
      costPerMl = row.costPerMl.get,
      globalCostPerMl = row.globalCostPerMl.get,
      reading = row.reading.get,
      month = row.month.get,
      year = row.year.get,
      previousReading = row.previousReading.get,
      consumption = row.consumption.get,
      waterBill = row.waterBill.get,
      createdAt = MiscHelper.timestampToLocalDateTime(row.createAt.get),
      updatedAt = MiscHelper.timestampToLocalDateTime(row.updatedAt.get),
      isOverride = row.isOverride.get,
    )
  }

  def blockWaterReading(rows: Seq[Tables.VWaterReadingsRow]): BalWaterReadings =
    BalWaterReadings(
      consumption =
        rows.foldLeft(BigDecimal(0))((a, v) => a + v.consumption.getOrElse(BigDecimal(0))),
      waterBill = rows.foldLeft(BigDecimal(0))((a, v) => a + v.waterBill.getOrElse(BigDecimal(0))),
    )
}
