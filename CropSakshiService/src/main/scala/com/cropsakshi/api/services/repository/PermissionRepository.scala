package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.table.Tables
import zio.*

import scala.concurrent.ExecutionContext.Implicits.global

import java.util.UUID

trait PermissionRepository {

  /** water_measure semantics: a route self-registers the permission codes it declares in route_has_permission
    * (so admins can later add more codes to a route from the DB). Access is granted if the user holds any of the
    * route's permissions.
    */
  def check(session: CSSession, route: String, codes: Seq[String]): Task[Unit]

  def groups(): Task[List[PermissionGroup]]
  def permissions(): Task[List[PermissionInfo]]
  def groupPermissions(groupId: UUID): Task[List[PermissionInfo]]
  def assign(req: GroupPermissionChange, session: CSSession): Task[Boolean]
  def remove(req: GroupPermissionChange, session: CSSession): Task[Boolean]
}

object PermissionRepository {
  val live: ZLayer[Db & AuditRepository, Nothing, PermissionRepository] = ZLayer {
    for {
      db    <- ZIO.service[Db]
      audit <- ZIO.service[AuditRepository]
      reg   <- Ref.make(Set.empty[String])
    } yield PermissionRepositoryImpl(db, audit, reg)
  }
}

final case class PermissionRepositoryImpl(db: Db, audit: AuditRepository, registered: Ref[Set[String]])
    extends PermissionRepository {

  private def register(route: String, codes: Seq[String]): Task[Unit] = {
    val key = s"$route|${codes.sorted.mkString(",")}"
    registered.get.flatMap { done =>
      ZIO.unless(done.contains(key)) {
        db.run(
          Tables.DictPermission.filter(_.code inSet codes).map(_.id).result.flatMap(ids =>
            DBIO.sequence(ids.map(id => Tables.RouteHasPermission.insertOrUpdate(Tables.RouteHasPermissionRow(route, id)))),
          ),
        ) *> registered.update(_ + key)
      }.unit
    }
  }

  override def check(session: CSSession, route: String, codes: Seq[String]): Task[Unit] =
    for {
      _       <- register(route, codes)
      allowed <- db.run(
                   (for {
                     r <- Tables.RouteHasPermission if r.route === route
                     p <- Tables.DictPermission if p.id === r.dictPermissionId && p.active
                   } yield p.code).result,
                 )
      _       <- ZIO.fail(CSError.Forbidden()).unless(allowed.exists(session.permissions.contains))
    } yield ()

  override def groups(): Task[List[PermissionGroup]] =
    db.run(Tables.DictPermissionGroup.filter(_.active).sortBy(_.sortOrder).result)
      .map(_.map(g => PermissionGroup(g.id, g.code, g.displayName, g.displayNameTe, g.description)).toList)

  private def toInfo(p: Tables.DictPermissionRow) = PermissionInfo(p.id, p.code, p.displayName, p.description)

  override def permissions(): Task[List[PermissionInfo]] =
    db.run(Tables.DictPermission.filter(_.active).sortBy(_.sortOrder).result).map(_.map(toInfo).toList)

  override def groupPermissions(groupId: UUID): Task[List[PermissionInfo]] =
    db.run(
      (for {
        gp <- Tables.PermissionGroupHasPermission if gp.dictPermissionGroupId === groupId && gp.endDate.isEmpty
        p  <- Tables.DictPermission if p.id === gp.dictPermissionId
      } yield p).sortBy(_.sortOrder).result,
    ).map(_.map(toInfo).toList)

  override def assign(req: GroupPermissionChange, session: CSSession): Task[Boolean] =
    db.run(
      Tables.PermissionGroupHasPermission.insertOrUpdate(
        Tables.PermissionGroupHasPermissionRow(req.groupId, req.permissionId, Some(com.cropsakshi.api.util.Time.now()), None),
      ),
    ).map(_ > 0) <* audit.log(session, "PERMISSION_ASSIGN", "permission_group", Some(req.groupId), req.permissionId.toString)

  override def remove(req: GroupPermissionChange, session: CSSession): Task[Boolean] =
    db.run(
      Tables.PermissionGroupHasPermission
        .filter(gp => gp.dictPermissionGroupId === req.groupId && gp.dictPermissionId === req.permissionId)
        .delete,
    ).map(_ > 0) <* audit.log(session, "PERMISSION_REMOVE", "permission_group", Some(req.groupId), req.permissionId.toString)
}
