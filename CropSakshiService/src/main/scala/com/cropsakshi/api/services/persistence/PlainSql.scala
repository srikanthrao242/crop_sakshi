package com.cropsakshi.api.services.persistence

import slick.jdbc.{ GetResult, PositionedParameters, SetParameter }

import java.util.UUID

/** Plain-SQL support for UUIDs (used with sql"..." interpolation). */
object PlainSql {
  given SetParameter[UUID] = (v: UUID, pp: PositionedParameters) => pp.setObject(v, java.sql.Types.OTHER)
  given GetResult[UUID]    = GetResult(r => UUID.fromString(r.nextString()))
  given SetParameter[Option[UUID]] = (v: Option[UUID], pp: PositionedParameters) =>
    v match {
      case Some(id) => pp.setObject(id, java.sql.Types.OTHER)
      case None     => pp.setNull(java.sql.Types.OTHER)
    }

  /** SQL literal for a uuid[] built from typed UUIDs (safe: UUID.toString is hex and dashes only). */
  def uuidArray(ids: Iterable[UUID]): String =
    if (ids.isEmpty) "ARRAY[]::uuid[]" else ids.map(id => s"'$id'").mkString("ARRAY[", ",", "]::uuid[]")
}
