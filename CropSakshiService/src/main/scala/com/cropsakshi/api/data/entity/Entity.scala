package com.cropsakshi.api.data.entity

import io.circe.generic.JsonCodec

import java.util.UUID
import scala.language.implicitConversions

@JsonCodec final case class EntityId(value: UUID) extends AnyVal

trait Entity {
  val id: UUID
  override def toString: String = this.id.toString
}
