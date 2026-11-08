package com.sms.api.services.repository

import com.sms.api.data.entity.{ GeoShapeRequest, GeoShapeResponse, GetGeoShapeRequest, SMSSession, UpdateGeoShapeRequest }
import com.sms.api.data.error.SMSError.{ DatabaseSMSError, InsertGeoFenceError, UpdateGeoFenceError }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.GeofenceRepository.GeofenceService
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio.{ Task, ULayer, ZIO, ZLayer }
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper

import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object GeofenceRepository {

  type GeofenceService = Service

  trait Service {

    def addGeometry(
      req: SimpleRequest[GeoShapeRequest],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[GeoShapeResponse]]]

    def getGeometry(
      req: SimpleRequest[GetGeoShapeRequest],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[GeoShapeResponse]]]

    def updateGeometry(
      req: SimpleRequest[UpdateGeoShapeRequest],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[GeoShapeResponse]]]
  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield GeofenceRepositoryImpl(provider, database._1, config)
    }

}

case class GeofenceRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends GeofenceService {

  import profile.api._

  import com.sms.api.util.GeoShapeImplicits._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def addGeometry(
    req: SimpleRequest[GeoShapeRequest],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[GeoShapeResponse]]] = {

    val row = Tables.GeoFenceRow(
      id = UUID.randomUUID(),
      createdAt = MiscHelper.sqlTimestampNow(),
      updatedAt = MiscHelper.sqlTimestampNow(),
      createdBy = session.userRoleId,
      updatedBy = session.userRoleId,
      geo = req.payload.geo.toGeometry,
      active = true,
    )

    (ZIO.fromDBIO(session, Tables.GeoFence += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows Inserted Successfully"))
        case _           => ZIO.fail(InsertGeoFenceError())
      }) *> getGeometry(SimpleRequest(GetGeoShapeRequest(None, None, active = Some(true))), session)
  }

  override def getGeometry(
    req: SimpleRequest[GetGeoShapeRequest],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[GeoShapeResponse]]] = {
    ZIO.fromDBIO(
      session,
      Tables.GeoFence
        .filterOpt(req.payload.createdBy)((f, v) => f.createdBy === v)
        .filterOpt(req.payload.updatedBy)((f, v) => f.updatedBy === v)
        .filterOpt(req.payload.active)((f, v) => f.active === v)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => SimpleResponse(v.map(GeoShapeResponse.apply)))
  }

  override def updateGeometry(
    req: SimpleRequest[UpdateGeoShapeRequest],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[GeoShapeResponse]]] = {
    (ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          existingRow  <- Tables.GeoFence.filter(_.id === req.payload.id).result.headOption
          existing      = existingRow.getOrElse(throw UpdateGeoFenceError())
          updatedRow    = Tables.GeoFenceRow(
                            id = existing.id,                         // Keep the existing ID
                            createdAt = existing.createdAt,           // Keep the existing createdAt
                            updatedAt = MiscHelper.sqlTimestampNow(), // Update only this field
                            createdBy = existing.createdBy,           // Keep the existing createdBy
                            updatedBy = session.userRoleId,           // Update this field
                            geo = req.payload.geo.toGeometry,         // Update this field
                            active = req.payload.active,              // Update this field
                          )
          updatedCount <- Tables.GeoFence.insertOrUpdate(updatedRow)
        } yield updatedCount
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows Inserted Successfully"))
        case _           => ZIO.fail(InsertGeoFenceError())
      }) *> getGeometry(SimpleRequest(GetGeoShapeRequest(None, None, active = Some(true))), session)
  }

}
