package com.cropsakshi.api.util

import com.vividsolutions.jts.geom.{ Geometry, GeometryFactory }
import com.vividsolutions.jts.io.{ WKTReader, WKTWriter }

object GeometryUtils {
  private val geometryFactory = new GeometryFactory()
  private val wktWriter       = new WKTWriter()
  private val wktReader       = new WKTReader(geometryFactory)

  // Convert Geometry to WKT string
  def geometryToWKT(geometry: Geometry): String = wktWriter.write(geometry)

  // Convert WKT string to Geometry
  def wktToGeometry(wkt: String): Geometry = wktReader.read(wkt)
}
