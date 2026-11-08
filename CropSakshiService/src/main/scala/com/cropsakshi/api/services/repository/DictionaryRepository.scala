package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PlainSql.given
import com.cropsakshi.api.table.Tables
import zio.*

import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** Same dictionary model as water_measure: querying the parent `dictionary` table returns every child row. */
trait DictionaryRepository {
  def types(): Task[List[DictionaryTypeDto]]
  def byTypeCodes(codes: List[String], includeInactive: Boolean): Task[Map[String, List[DictionaryEntry]]]
  def create(req: DictionaryCreate, session: CSSession): Task[DictionaryEntry]
  def update(req: DictionaryUpdate, session: CSSession): Task[Boolean]
}

object DictionaryRepository {
  val live: ZLayer[Db & AuditRepository, Nothing, DictionaryRepository] = ZLayer.fromFunction(DictionaryRepositoryImpl.apply)
}

final case class DictionaryRepositoryImpl(db: Db, audit: AuditRepository) extends DictionaryRepository {

  private def entry(d: Tables.DictionaryRow, typeCode: String) =
    DictionaryEntry(d.id, typeCode, d.code, d.displayName, d.displayNameTe, d.description, d.sortOrder, d.active)

  override def types(): Task[List[DictionaryTypeDto]] =
    db.run(Tables.DictionaryType.sortBy(_.code).result).map(_.map { t =>
      DictionaryTypeDto(t.id, t.code, t.displayName, t.displayNameTe, t.tableNameX, t.systemGenerated)
    }.toList)

  override def byTypeCodes(codes: List[String], includeInactive: Boolean): Task[Map[String, List[DictionaryEntry]]] =
    db.run(
      (for {
        t <- Tables.DictionaryType if t.code inSet codes
        d <- Tables.Dictionary if d.dictionaryTypeId === t.id && (d.active || includeInactive)
      } yield (d, t.code)).sortBy { case (d, _) => (d.sortOrder, d.displayName) }.result,
    ).map(rows => codes.map(c => c -> rows.collect { case (d, tc) if tc == c => entry(d, tc) }.toList).toMap)

  override def create(req: DictionaryCreate, session: CSSession): Task[DictionaryEntry] =
    for {
      t     <- db.run(Tables.DictionaryType.filter(_.code === req.typeCode).result.headOption)
                 .someOrFail(CSError.NotFound("Dictionary type"))
      code   = req.code.trim.toUpperCase.replaceAll("[^A-Z0-9_]", "_")
      _     <- ZIO.fail(CSError.Validation("Code and display name are required")).when(code.isEmpty || req.displayName.isBlank)
      id     = UUID.randomUUID()
      table  = t.tableNameX
      _     <- db.tx(
                 sqlu"""INSERT INTO #$table (id, code, description, display_name, display_name_te, sort_order, dictionary_type_id)
                        VALUES ($id, $code, ${req.description.getOrElse(req.displayName)}, ${req.displayName},
                                ${req.displayNameTe}, ${req.sortOrder.getOrElse(100)}, ${t.id})""" >>
                   audit.action(session, "DICTIONARY_CREATE", table, Some(id), io.circe.Json.fromString(code)),
               )
      row   <- db.run(Tables.Dictionary.filter(_.id === id).result.head)
    } yield entry(row, t.code)

  override def update(req: DictionaryUpdate, session: CSSession): Task[Boolean] =
    db.tx(
      Tables.Dictionary.filter(_.id === req.id)
        .map(d => (d.displayName, d.displayNameTe, d.description, d.sortOrder, d.active))
        .update((req.displayName, req.displayNameTe, req.description, req.sortOrder, req.active))
        .flatMap(n => audit.action(session, "DICTIONARY_UPDATE", "dictionary", Some(req.id), io.circe.Json.fromInt(n)).map(_ => n > 0)),
    )
}
