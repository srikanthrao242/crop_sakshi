package com.cropsakshi.api.data.entity

import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.MiscHelper
import com.vividsolutions.jts.geom.Geometry
import io.circe.{ Decoder, Encoder, Json }
import io.circe.generic.JsonCodec

import java.util.UUID
import java.sql.Timestamp
import java.time.LocalDateTime

// Base trait for geometric shapes
sealed trait GeoType

// Extend GeoType for each specific shape
case object GeoPointType        extends GeoType
case object GeoLineType         extends GeoType
case object GeoPolygonType      extends GeoType
case object GeoMultiPointType   extends GeoType
case object GeoMultiLineType    extends GeoType
case object GeoMultiPolygonType extends GeoType

// Unified GeoShape case class
case class GeoShape(
  id: UUID,
  createdAt: Timestamp,
  updatedAt: Timestamp,
  createdBy: UUID,
  updatedBy: UUID,
  geo: Geometry, // General JTS Geometry type
  active: Boolean,
)

// Case class representing the structure for API requests
object GeoType {

  implicit val geoTypeEncoder: Encoder[GeoType] = Encoder.instance {
    case GeoPointType        => Json.fromString("Point")
    case GeoLineType         => Json.fromString("Line")
    case GeoPolygonType      => Json.fromString("Polygon")
    case GeoMultiPointType   => Json.fromString("MultiPoint")
    case GeoMultiLineType    => Json.fromString("MultiLine")
    case GeoMultiPolygonType => Json.fromString("MultiPolygon")
  }

  implicit val geoTypeDecoder: Decoder[GeoType] = Decoder.decodeString.emap {
    case "Point"        => Right(GeoPointType)
    case "Line"         => Right(GeoLineType)
    case "Polygon"      => Right(GeoPolygonType)
    case "MultiPoint"   => Right(GeoMultiPointType)
    case "MultiLine"    => Right(GeoMultiLineType)
    case "MultiPolygon" => Right(GeoMultiPolygonType)
    case other          => Left(s"Unknown GeoType: $other")
  }
}

import GeoType._

@JsonCodec
case class Coordinates(lat: Double, lng: Double)

@JsonCodec
case class Geo(`type`: GeoType, coordinates: Seq[Coordinates])

@JsonCodec
case class GeoShapeRequest(
  geo: Geo,
)

@JsonCodec
case class GetGeoShapeRequest(
  createdBy: Option[UUID],
  updatedBy: Option[UUID],
  active: Option[Boolean],
)

@JsonCodec
case class UpdateGeoShapeRequest(
  id: UUID,
  geo: Geo, // List of coordinates
  active: Boolean,
)

@JsonCodec
case class GeoShapeResponse(
  id: UUID,
  createdAt: LocalDateTime,
  updatedAt: LocalDateTime,
  createdBy: UUID,
  updatedBy: UUID,
  geo: Geo,
  active: Boolean,
)

object GeoShapeResponse {

  import com.cropsakshi.api.util.GeoShapeImplicits._

  def apply(row: Tables.GeoFenceRow): GeoShapeResponse = GeoShapeResponse(
    id = row.id,
    createdAt = MiscHelper.timestampToLocalDateTime(row.createdAt),
    updatedAt = MiscHelper.timestampToLocalDateTime(row.updatedAt),
    createdBy = row.createdBy,
    updatedBy = row.updatedBy,
    geo = fromGeometry(row.geo),
    active = row.active,
  )

}
