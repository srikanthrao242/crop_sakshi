package com.cropsakshi.api.util

import com.cropsakshi.api.data.entity.{ Coordinates, Geo, GeoLineType, GeoMultiLineType, GeoMultiPointType, GeoMultiPolygonType, GeoPointType, GeoPolygonType, GeoShape, GeoShapeRequest }
import com.vividsolutions.jts.geom.{ Coordinate, Geometry, GeometryFactory, LineString, Polygon }

object GeoShapeImplicits {

  val geometryFactory = new GeometryFactory()

  // Implicit conversion from GeoShapeRequest to GeoShape
  implicit class GeoToGeometry(request: Geo) {

    def toGeometry: Geometry = {
      request.`type` match {
        case GeoPointType =>
          val coord = new com.vividsolutions.jts.geom.Coordinate(
            request.coordinates.head.lat,
            request.coordinates.head.lng,
          )
          geometryFactory.createPoint(coord)

        case GeoLineType =>
          val coords: Array[com.vividsolutions.jts.geom.Coordinate] = request.coordinates.map {
            case Coordinates(lat, lng) => new com.vividsolutions.jts.geom.Coordinate(lat, lng)
          }.toArray
          geometryFactory.createLineString(coords)

        case GeoPolygonType =>
          val coords: Array[com.vividsolutions.jts.geom.Coordinate] = request.coordinates.map {
            case Coordinates(lat, lng) => new com.vividsolutions.jts.geom.Coordinate(lat, lng)
          }.toArray
          // Close the polygon if not already closed
          val closedCoords                                          = if (coords.head != coords.last) {
            coords :+ coords.head
          } else {
            coords
          }
          val linearRing                                            = geometryFactory.createLinearRing(closedCoords)
          geometryFactory.createPolygon(linearRing, null)

        case GeoMultiPointType =>
          val coords: Array[com.vividsolutions.jts.geom.Coordinate] = request.coordinates.map {
            case Coordinates(lat, lng) => new com.vividsolutions.jts.geom.Coordinate(lat, lng)
          }.toArray
          geometryFactory.createMultiPoint(coords)

        case GeoMultiLineType =>
          val lines: Array[LineString] = request.coordinates.grouped(2).toArray.map { pair =>
            val coords: Array[Coordinate] = pair.map { case Coordinates(lat, lng) =>
              new Coordinate(lat, lng)
            }.toArray
            geometryFactory.createLineString(coords)
          }
          geometryFactory.createMultiLineString(lines)

        case GeoMultiPolygonType =>
          val polygons: Array[Polygon] = request.coordinates.grouped(3).toArray.map { triplet =>
            val coords: Array[Coordinate] = triplet.map { case Coordinates(lat, lng) =>
              new Coordinate(lat, lng)
            }.toArray
            val closedCoords              = if (coords.head != coords.last) {
              coords :+ coords.head
            } else {
              coords
            }
            val linearRing                = geometryFactory.createLinearRing(closedCoords)
            geometryFactory.createPolygon(linearRing, null)
          }
          geometryFactory.createMultiPolygon(polygons)

        case _ =>
          throw new IllegalArgumentException(s"Unsupported shape type: ${request.`type`}")
      }
    }

  }

  def fromGeometry(geometry: Geometry): Geo = {
    val shapeType = geometry.getGeometryType match {
      case "Point"           => GeoPointType
      case "LineString"      => GeoLineType
      case "Polygon"         => GeoPolygonType
      case "MultiPoint"      => GeoMultiPointType
      case "MultiLineString" => GeoMultiLineType
      case "MultiPolygon"    => GeoMultiPolygonType
      case _                 => throw new IllegalArgumentException(
          s"Unsupported geometry type: ${geometry.getGeometryType}",
        )
    }

    val coordinates = geometry.getCoordinates.map(coord => Coordinates(coord.x, coord.y)).toSeq
    Geo(shapeType, coordinates)
  }
}
