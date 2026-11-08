package com.cropsakshi.api.services.persistence

import com.github.tminglei.slickpg.*
import slick.basic.Capability

trait MyPostgresDriver
    extends ExPostgresProfile
    with PgArraySupport
    with PgDate2Support
    with PgPostGISSupport
    with PgCirceJsonSupport {
  def pgjson = "jsonb"

  override protected def computeCapabilities: Set[Capability] =
    super.computeCapabilities + slick.jdbc.JdbcCapabilities.insertOrUpdate

  override val api: MyAPI = new MyAPI {}

  trait MyAPI
      extends ExtPostgresAPI
      with ArrayImplicits
      with Date2DateTimeImplicitsDuration
      with PostGISImplicits
      with PostGISAssistants
      with CirceImplicits
      with JsonImplicits {
    implicit val strListTypeMapper: DriverJdbcType[List[String]] =
      new SimpleArrayJdbcType[String]("text").to(_.toList)
  }
}

object MyPostgresDriver extends MyPostgresDriver
