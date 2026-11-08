package com.sms.api.data.entity

import io.circe.generic.JsonCodec

import java.util.UUID

@JsonCodec
case class GetSocietyDetails(societyId: UUID)

@JsonCodec
case class HouseWaterReadings(reading: BigDecimal, month: Int, year: Int)

@JsonCodec
case class HouseBills(reading: BigDecimal, month: Int, year: Int)

@JsonCodec
case class BlockWaterReadings(reading: BigDecimal, month: Int, year: Int)

@JsonCodec
case class BlockBills(reading: BigDecimal, month: Int, year: Int)

@JsonCodec
case class HouseResponse(
  house: House,
  houseReadings: List[HouseWaterReadings],
  houseBills: List[HouseBills],
  houseBalance: BalanceResponse,
)

@JsonCodec
case class BlockResponse(
  block: Blocks,
  blocksBalance: BalanceResponse,
  blockReadings: List[BlockWaterReadings],
  blockBills: List[BlockBills],
  houses: Seq[HouseResponse],
)

@JsonCodec
case class DashboardResponse(
  society: Society,
  blocksCount: Int,
  houseCount: Int,
  blocks: Seq[BlockResponse],
  societyBalance: BalanceResponse,
)
