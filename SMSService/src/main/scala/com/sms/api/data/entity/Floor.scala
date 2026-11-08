package com.sms.api.data.entity

import com.sms.api.table.Tables
import io.circe.generic.JsonCodec

import java.util.UUID

@JsonCodec
case class GetFloorReq(blockId: Option[UUID], active: Boolean = true)

@JsonCodec
case class AddFloorReq(blockId: UUID, number: Int, active: Boolean = true)

@JsonCodec
case class Floor(
  id: UUID,
  number: Int,
  blockId: UUID,
  active: Option[Boolean],
)

object Floor {

  def applyRow(row: Tables.FloorsRow): Floor =
    Floor(id = row.id, number = row.number, blockId = row.blockId, active = row.active)
}
