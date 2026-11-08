package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.time.LocalDateTime
import java.util.UUID

@JsonCodec
case class BlocksBySocietyIdReq()

@JsonCodec
case class BlockFilter(id: Option[UUID], name: Option[String])

@JsonCodec
case class BlocksByUsernameIdReq(societyId: UUID, username: String)

@JsonCodec
case class Blocks(
  id: UUID,
  name: String,
  numberOfHouses: Int,
  numberOfFloors: Option[Int],
  area: Option[String],
  areaUnits: Option[UUID],
  createdDate: Option[LocalDateTime],
  active: Option[Boolean] = Some(true),
)

@JsonCodec
case class AddBlocksReq(
  name: String,
  numberOfHouses: Int,
  numberOfFloors: Option[Int],
  area: Option[String],
  areaUnits: Option[UUID],
  createdDate: Option[LocalDateTime],
  active: Option[Boolean] = Some(true),
)

@JsonCodec
case class UpdateBlocksReq(
  id: UUID,
  name: String,
  numberOfHouses: Int,
  numberOfFloors: Option[Int],
  area: Option[String],
  areaUnits: Option[UUID],
  active: Option[Boolean] = Some(true),
)

@JsonCodec
case class DeleteBlockReq(
  id: UUID,
)

@JsonCodec
case class AddBlockSubscriptionReq(
  subscriptionId: UUID,
  blockId: UUID,
  distribute: Option[Boolean] = Some(false),
)

@JsonCodec
case class AddSubscriptionToAllBlocksReq(
  subscriptionId: UUID,
)

@JsonCodec
case class AddSubscriptionToAllHousesInBlockReq(
  subscriptionId: UUID,
  blockId: UUID,
)

@JsonCodec
case class AddSubscriptionToAllHousesInSocietyReq(
  subscriptionId: UUID,
)

@JsonCodec
case class GetBlockSubscriptionReq(
  subscriptionId: Option[UUID],
  blockId: UUID,
)

@JsonCodec
case class DeleteBlockSubscriptionReq(
  subscriptionId: UUID,
  blockId: UUID,
)

@JsonCodec
case class AddParkingReq(blockId: UUID, numberOfParking: Int, dictParkingType: UUID)

@JsonCodec
case class UpdateParkingReq(id: UUID, numberOfParking: Int, dictParkingType: UUID)

@JsonCodec
case class DeleteParkingReq(id: UUID, dictParkingType: UUID)

@JsonCodec
case class AllParkingReq(blockId: UUID)

@JsonCodec
case class ParkingCount(
  id: UUID,
  blockId: UUID,
  numberOfParking: Int,
  dictParkingType: UUID,
  dictParkingTypeDisplayName: String,
)

object Blocks {

  def applyRow(rows: List[Tables.BlocksRow]): List[Blocks] = rows.map(applyRow)

  def applyRow(row: Tables.BlocksRow): Blocks =
    Blocks(
      id = row.id,
      name = row.name,
      numberOfHouses = row.numberOfHouses,
      numberOfFloors = row.numberOfFloors,
      area = row.area,
      areaUnits = row.areaUnits,
      createdDate = MiscHelper.timestampToLocalDateTime(Some(row.createdDate)),
      active = row.active,
    )
}
