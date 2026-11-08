package com.cropsakshi.api.services.persistence

import slick.jdbc.{ GetResult, PositionedParameters, SetParameter }

import java.util.UUID

/** Plain-SQL support for UUIDs (used with sql"..." interpolation). */
object PlainSql {
  given SetParameter[UUID] = (v: UUID, pp: PositionedParameters) => pp.setObject(v, java.sql.Types.OTHER)
  given GetResult[UUID]    = GetResult(r => UUID.fromString(r.nextString()))
}
