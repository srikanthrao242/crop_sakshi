package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddHouseMaintenanceSettingsReq, GetHouseMaintenanceSettingsReq, HouseMaintenanceSettings, MonthYear, SMSSession, UpdateHouseMaintenanceSettingsReq }
import com.sms.api.data.error.SMSError.{ AddHouseMaintenanceSettingsError, DatabaseSMSError, GetHouseMaintenanceSettingsError }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.HouseMaintenanceSettingsRepository.HouseMaintenanceSettingsService
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio.{ Task, ULayer, ZIO, ZLayer }
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.util.MiscHelper

import java.util.UUID.randomUUID

@accessible
object HouseMaintenanceSettingsRepository {

  type HouseMaintenanceSettingsService = Service

  trait Service {

    def getHouseMaintenanceSettings(
      req: SimpleRequest[GetHouseMaintenanceSettingsReq],
      session: SMSSession,
    ): Task[SimpleResponse[HouseMaintenanceSettings]]

    def addHouseMaintenanceSettings(
      req: SimpleRequest[AddHouseMaintenanceSettingsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateHouseMaintenanceSettings(
      req: SimpleRequest[UpdateHouseMaintenanceSettingsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield HouseMaintenanceSettingsRepositoryImpl(provider, database._1, config)
    }
}

case class HouseMaintenanceSettingsRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends HouseMaintenanceSettingsService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def getHouseMaintenanceSettings(
    req: SimpleRequest[GetHouseMaintenanceSettingsReq],
    session: SMSSession,
  ): Task[SimpleResponse[HouseMaintenanceSettings]] = {
    val previousMonth = req.payload.monthYear
      .map(my => MonthYear(my.month - 1, my.year))
    for {
      prev <- ZIO.fromDBIO(
                session,
                Tables.HouseMaintenanceSettings.filter(v => v.blockId === req.payload.blockId)
                  .filterOpt(previousMonth)((w, v) => w.month === v.month && w.year === v.year)
                  .result,
              )
                .provideLayer(dbLayer)
                .mapError(err => DatabaseSMSError(err.getMessage))
      curr <- ZIO.fromDBIO(
                session,
                Tables.HouseMaintenanceSettings.filter(v => v.blockId === req.payload.blockId)
                  .filterOpt(req.payload.monthYear)((w, v) =>
                    w.month === v.month && w.year === v.year,
                  )
                  .result,
              )
                .provideLayer(dbLayer)
                .mapError(err => DatabaseSMSError(err.getMessage))
    } yield {
      curr.headOption match {
        case Some(v) =>
          SimpleResponse(HouseMaintenanceSettings.applyRow(v, prev.headOption))
        case _       =>
          throw GetHouseMaintenanceSettingsError()
      }
    }
  }

  override def addHouseMaintenanceSettings(
    req: SimpleRequest[AddHouseMaintenanceSettingsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val id      = randomUUID()
    val payload = req.payload
    val row     = Tables.HouseMaintenanceSettingsRow(
      id = id,
      blockId = payload.blockId,
      month = payload.monthYear.month,
      year = payload.monthYear.year,
      cost = payload.cost,
      dictAreaUnitId = payload.dictAreaUnitId,
      updatedAt = MiscHelper.sqlTimestampNow(),
      createdAt = MiscHelper.sqlTimestampNow(),
    )
    ZIO.fromDBIO(session, Tables.HouseMaintenanceSettings += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "added row successfully"))
        case _           => ZIO.fail(AddHouseMaintenanceSettingsError())
      }
  }

  override def updateHouseMaintenanceSettings(
    req: SimpleRequest[UpdateHouseMaintenanceSettingsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      Tables.HouseMaintenanceSettings.filter(v =>
        v.id === req.payload.id && v.blockId === req.payload.blockId,
      )
        .map(v => (v.month, v.year, v.cost, v.dictAreaUnitId))
        .update((
          req.payload.monthYear.month,
          req.payload.monthYear.year,
          req.payload.cost,
          req.payload.dictAreaUnitId,
        )),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "updated row successfully"))
        case _           => ZIO.fail(AddHouseMaintenanceSettingsError())
      }
  }
}
