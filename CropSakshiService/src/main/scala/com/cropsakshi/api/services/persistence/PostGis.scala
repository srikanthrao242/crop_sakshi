package com.cropsakshi.api.services.persistence

import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import org.locationtech.jts.geom.Geometry

import scala.concurrent.ExecutionContext.Implicits.global

/** PostGIS functions slick-pg does not provide, as typed Slick functions. */
object PostGis {
  val makeValid: Rep[Geometry] => Rep[Geometry] = SimpleFunction.unary[Geometry, Geometry]("ST_MakeValid")

  /** Hectares on the spheroid (ST_Area(geom::geography) / 10000) via the cs_area_ha SQL function. */
  val areaHa: Rep[Option[Geometry]] => Rep[Option[BigDecimal]] = SimpleFunction.unary[Option[Geometry], Option[BigDecimal]]("cs_area_ha")

  /** GeoJSON -> EPSG:4326 -> repaired (ST_MakeValid) -> polygons only -> MultiPolygon. None stays None. */
  def polygons(geojson: Option[io.circe.Json]): DBIO[Option[Geometry]] =
    geojson.filterNot(_.isNull).fold(DBIO.successful(Option.empty[Geometry])) { g =>
      Query(makeValid(geomFromGeoJSON[String, Geometry](g.noSpaces.bind).setSRID(4326)).collectionExtract(3).multi).result.head.map(Some(_))
    }

  /** Whether the GeoJSON is a valid geometry as given (before any repair). */
  def isValid(geojson: io.circe.Json): DBIO[Boolean] =
    Query(geomFromGeoJSON[String, Geometry](geojson.noSpaces.bind).setSRID(4326).isValid).result.head
}
