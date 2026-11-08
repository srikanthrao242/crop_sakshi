package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.{ AuditEntry, CSSession }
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
