package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.{ AssignPermissionToPermissionGroup, CreatePermissionGroupReq, GetPermissions, Permission, PermissionGroup, RemovePermissionFromPermissionGroup, SMSSession, UpdatePermissionGroupReq }
import com.cropsakshi.api.data.error.SMSError.{ DatabaseSMSError, PermissionInsertionError }
import com.cropsakshi.api.data.request.SimpleRequest
import com.cropsakshi.api.data.response.SimpleResponse
import com.cropsakshi.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.cropsakshi.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio._
import com.cropsakshi.api.interop.syntax._
import com.cropsakshi.api.services.repository.PermissionRepository.PermissionService
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.Constants
import com.cropsakshi.api.util.MiscHelper.{ getDbsCoreSMS, sqlTimestampNow }
import zio.macros.accessible

import java.util.UUID
import java.util.UUID.randomUUID
import scala.concurrent.ExecutionContext

@accessible
object PermissionRepository {

  type PermissionService = Service

  trait Service {

    def getAllPermissions(
      req: SimpleRequest[GetPermissions],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[PermissionGroup]]]

    def createPermissionGroup(
      req: SimpleRequest[CreatePermissionGroupReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updatePermissionGroup(
      req: SimpleRequest[UpdatePermissionGroupReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def AddPermissionsToGroup(
      req: SimpleRequest[AssignPermissionToPermissionGroup],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def removePermissionsToGroup(
      req: SimpleRequest[RemovePermissionFromPermissionGroup],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

  }

  val make
    : ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, PermissionService] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield PermissionRepositoryImpl(provider, database._1, config)
    }

}

case class PermissionRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends PermissionService {

  import profile.api._

  override def AddPermissionsToGroup(
    req: SimpleRequest[AssignPermissionToPermissionGroup],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {

    val permissionGroupHasPermission = Tables.PermissionGroupHasPermissionRow(
      dictPermissionGroupId = req.payload.permissionGroupId,
      dictPermissionId = req.payload.permissionId,
      startDate = Option(sqlTimestampNow()),
    )

    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          pgp <- Tables.PermissionGroupHasPermission += permissionGroupHasPermission
        } yield pgp).transactionally
      },
    ).provideLayer(ZLayer.succeed(db))
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "Record inserted successfully"))
        case _           => ZIO.fail(PermissionInsertionError())
      }
  }

  override def createPermissionGroup(
    req: SimpleRequest[CreatePermissionGroupReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val permissionGroupUUID = randomUUID
    val reqPayload          = req.payload
    val permissionGroupInfo = Tables.DictPermissionGroupRow(
      id = permissionGroupUUID,
      code = reqPayload.code,
      description = reqPayload.description,
      displayName = reqPayload.displayName,
      dictionaryTypeId = Constants.DictionaryTypes.IDS.PERMISSION_GROUP,
    )
    ZIO.fromDBIO(session, Tables.DictPermissionGroup += permissionGroupInfo)
      .flatMap {
        case i if i >= 1 => ZIO.succeed(SimpleResponse(true, "Record inserted successfully"))
        case _           => ZIO.succeed(SimpleResponse(false, "Record insertion unsuccessfully"))
      }.provideLayer(ZLayer.succeed(db))
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def updatePermissionGroup(
    req: SimpleRequest[UpdatePermissionGroupReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      Tables.DictPermissionGroup
        .filter(v => v.id === req.payload.id)
        .map(v => (v.displayName, v.description, v.active))
        .update((req.payload.displayName, req.payload.description, req.payload.active)),
    )
      .flatMap {
        case i if i >= 1 => ZIO.succeed(SimpleResponse(true, "Record udpated successfully"))
        case _           => ZIO.succeed(SimpleResponse(false, "Record update unsuccessfully"))
      }.provideLayer(ZLayer.succeed(db))
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def getAllPermissions(
    req: SimpleRequest[GetPermissions],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[PermissionGroup]]] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          pg  <- Tables.DictPermissionGroup
                   .filter(v => v.active)
                   .filterOpt(req.payload.code)((f, c) => f.code === c)
                   .filterOpt(req.payload.description)((f, c) =>
                     f.description.toLowerCase.like(s"%${c.toLowerCase}%"),
                   )
                   .filterOpt(req.payload.displayName)((f, c) =>
                     f.displayName.toLowerCase.like(s"%${c.toLowerCase}%"),
                   )
                   .result
          per <- Tables.DictPermission.join(Tables.PermissionGroupHasPermission)
                   .on {
                     case (per, pgp) =>
                       per.id === pgp.dictPermissionId && pgp.dictPermissionGroupId.inSet(
                         pg.map(_.id),
                       )
                   }.result
        } yield {
          pg.map { row =>
            val permissions = per.collect {
              case (p, pgp) if pgp.dictPermissionGroupId == row.id =>
                p
            }
            PermissionGroup.applyRow(row, permissions.toList)
          }
        }
      },
    )
      .map(v => SimpleResponse(v))
      .provideLayer(ZLayer.succeed(db))
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def removePermissionsToGroup(
    req: SimpleRequest[RemovePermissionFromPermissionGroup],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      Tables.PermissionGroupHasPermission.filter(v =>
        v.dictPermissionGroupId === req.payload.permissionGroupId && v.dictPermissionId === req.payload.permissionId,
      ).delete,
    )
      .flatMap {
        case i if i >= 1 => ZIO.succeed(SimpleResponse(true, "Record udpated successfully"))
        case _           => ZIO.succeed(SimpleResponse(false, "Record update unsuccessfully"))
      }.provideLayer(ZLayer.succeed(db))
      .mapError(err => DatabaseSMSError(err.getMessage))
  }
}
