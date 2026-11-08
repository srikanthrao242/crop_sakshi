package com.cropsakshi.api.services.persistence

import com.github.tminglei.slickpg._
import slick.basic.Capability

trait MyPostgresDriver
    extends ExPostgresProfile
    with PgArraySupport
    with PgEnumSupport
    with PgRangeSupport
    with PgHStoreSupport
    with PgSearchSupport
    with PgPostGISSupport
    with PgCirceJsonSupport {
  def pgjson = "jsonb" // jsonb support is in postgres 9.4.0 onward; for 9.3.x use "json"

  // Add back `capabilities.insertOrUpdate` to enable native `upsert` support; for postgres 9.5+
  override protected def computeCapabilities: Set[Capability] =
    super.computeCapabilities + slick.jdbc.JdbcCapabilities.insertOrUpdate

  override val api = MyAPI

  object MyAPI
      extends ExtPostgresAPI
      with ArrayImplicits
      with Date2DateTimeImplicitsDuration
      with RangeImplicits
      with HStoreImplicits
      with CirceImplicits
      with SearchImplicits
      with PostGISImplicits
      with PostGISAssistants
      with SearchAssistants {
    implicit val strListTypeMapper = new SimpleArrayJdbcType[String]("text").to(_.toList)
  }

}
object MyPostgresDriver extends MyPostgresDriver
