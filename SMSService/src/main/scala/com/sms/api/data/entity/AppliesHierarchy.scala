package com.sms.api.data.entity

import io.circe.Codec
import io.circe.generic.JsonCodec
import io.circe.generic.extras.{ Configuration, ConfiguredJsonCodec }
import io.circe.generic.extras.semiauto.deriveEnumerationCodec

import java.util.UUID
import io.circe.syntax._

@ConfiguredJsonCodec sealed trait AppliesTo

@JsonCodec
case class BlockHierarchy(blockId: Option[UUID]) extends AppliesTo

@JsonCodec
case class FloorHierarchy(floorId: Option[UUID], blockId: UUID) extends AppliesTo

@JsonCodec
case class HouseGroupHierarchy(blockId: UUID, houseGroupId: Option[UUID]) extends AppliesTo

@JsonCodec
case class HouseHierarchy(blockId: UUID, houseId: Option[UUID]) extends AppliesTo

object AppliesTo {
  implicit val config: Configuration = Configuration.default.withDiscriminator("type")

}
