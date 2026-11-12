package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.{ AuditEntry, CSSession, GeoFileImport }
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.Time.*
import io.circe.Json
import zio.*

import scala.concurrent.ExecutionContext.Implicits.global

import java.util.UUID

/** Append-only audit trail for every state-changing action. */
trait AuditRepository {
  def log(session: CSSession, action: String, entity: String, entityId: Option[UUID], detail: String = ""): Task[Unit]
  def action(session: CSSession, action: String, entity: String, entityId: Option[UUID], detail: Json): DBIO[Int]
  def list(entity: Option[String], entityId: Option[UUID], limit: Int, offset: Int): Task[(List[AuditEntry], Int)]
}

object AuditRepository {
  val live: ZLayer[Db, Nothing, AuditRepository] = ZLayer.fromFunction(AuditRepositoryImpl.apply)

  /** The last 200 files an import screen logged under `action` (GEOGRAPHY_FILE_IMPORTED, FARMER_FILE_IMPORTED), newest first. */
  def fileImports(action: String): DBIO[Seq[GeoFileImport]] =
    Tables.AuditLog.filter(_.action === action)
      .joinLeft(Tables.UserRole).on(_.actorId === _.id)
      .joinLeft(Tables.Person).on(_._2.map(_.personId) === _.id)
      .sortBy(_._1._1.occurredAt.desc).take(200)
      .map { case ((a, u), p) => (a.occurredAt, u.map(_.username), p.map(_.fullName), a.detail) }.result
      .map(_.map { case (at, user, name, detail) =>
        val j = detail.getOrElse(Json.obj()).hcursor
        GeoFileImport(
          occurredAt = at.toInstant, username = user, fullName = name,
          level = j.get[String]("level").getOrElse(""), fileName = j.get[String]("fileName").getOrElse(""),
          format = j.get[String]("format").getOrElse(""), rowsRead = j.get[Int]("rowsRead").getOrElse(0),
          imported = j.get[Int]("imported").getOrElse(0), skipped = j.get[Int]("skipped").getOrElse(0),
          withBoundary = j.get[Int]("withBoundary").getOrElse(0), outcome = j.get[String]("outcome").getOrElse(""),
          problems = j.get[List[String]]("problems").getOrElse(Nil),
        )
      })
}

final case class AuditRepositoryImpl(db: Db) extends AuditRepository {

  override def action(session: CSSession, action: String, entity: String, entityId: Option[UUID], detail: Json): DBIO[Int] =
    Tables.AuditLog += Tables.AuditLogRow(UUID.randomUUID(), now(), Some(session.userRoleId), action, entity, entityId, Some(detail), None)

  override def log(session: CSSession, action: String, entity: String, entityId: Option[UUID], detail: String): Task[Unit] =
    db.run(this.action(session, action, entity, entityId, Json.obj("detail" -> Json.fromString(detail)))).unit

  override def list(entity: Option[String], entityId: Option[UUID], limit: Int, offset: Int): Task[(List[AuditEntry], Int)] = {
    val q = (for {
      a <- Tables.AuditLog
      u <- Tables.VUser if u.id === a.actorId
    } yield (a, u.username, u.fullName))
      .filterOpt(entity)(_._1.entity === _)
      .filterOpt(entityId)(_._1.entityId === _)
    db.run(for {
      rows  <- q.sortBy(_._1.occurredAt.desc).drop(offset).take(limit).result
      count <- q.length.result
    } yield (
      rows.map { case (a, username, name) =>
        AuditEntry(a.id, a.occurredAt.instant, a.actorId, username, name, a.action, a.entity, a.entityId, a.detail)
      }.toList,
      count,
    ))
  }
}
