package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddWaterReadingSettingsReq, GetWaterReadingSettingsReq, MonthYear, SMSSession, UpdateWaterReadingSettingsReq, WaterReadingSettings }
import com.sms.api.data.error.SMSError.{ AddWaterReadingSettingsError, DatabaseSMSError, GetWaterReadingSettingsError }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio.{ Task, ULayer, ZIO, ZLayer }
import com.sms.api.interop.syntax._
import com.sms.api.services.repository.WaterReadingSettingsRepository.WaterReadingSettingsService
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import com.sms.api.util.MiscHelper.getDbsCoreSMS

import java.time.LocalDate
import zio.macros.accessible

import java.util.UUID.randomUUID

@accessible
object WaterReadingSettingsRepository {

  type WaterReadingSettingsService = Service

  trait Service {

    def getWaterReadingSettings(
      req: SimpleRequest[GetWaterReadingSettingsReq],
      session: SMSSession,
    ): Task[SimpleResponse[WaterReadingSettings]]

    def addWaterReadingSettings(
      req: SimpleRequest[AddWaterReadingSettingsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateWaterReadingSettings(
      req: SimpleRequest[UpdateWaterReadingSettingsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield WaterReadingSettingsRepositoryImpl(provider, database._1, config)
    }

}

case class WaterReadingSettingsRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends WaterReadingSettingsService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def getWaterReadingSettings(
    req: SimpleRequest[GetWaterReadingSettingsReq],
    session: SMSSession,
  ): Task[SimpleResponse[WaterReadingSettings]] = {
    val previousMonth = req.payload.monthYear
      .map(my => MonthYear(my.month - 1, my.year))
    for {
      prev <- ZIO.fromDBIO(
                session,
                Tables.WaterReadingsSettings.filter(v => v.blockId === req.payload.blockId)
                  .filterOpt(previousMonth)((w, v) => w.month === v.month && w.year === v.year)
                  .result,
              )
                .provideLayer(dbLayer)
                .mapError(err => DatabaseSMSError(err.getMessage))
      curr <- ZIO.fromDBIO(
                session,
                Tables.WaterReadingsSettings.filter(v => v.blockId === req.payload.blockId)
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
          SimpleResponse(WaterReadingSettings.applyRow(v, prev.headOption))
        case _       =>
          throw GetWaterReadingSettingsError()
      }
    }
  }

  override def addWaterReadingSettings(
    req: SimpleRequest[AddWaterReadingSettingsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val id      = randomUUID()
    val payload = req.payload
    val row     = Tables.WaterReadingsSettingsRow(
      id = id,
      blockId = payload.blockId,
      month = payload.monthYear.month,
      year = payload.monthYear.year,
      costPerMl = payload.costPerMl,
      updatedAt = MiscHelper.sqlTimestampNow(),
      createdAt = MiscHelper.sqlTimestampNow(),
    )
    ZIO.fromDBIO(session, Tables.WaterReadingsSettings += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "added row successfully"))
        case _           => ZIO.fail(AddWaterReadingSettingsError())
      }
  }

  override def updateWaterReadingSettings(
    req: SimpleRequest[UpdateWaterReadingSettingsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] =
    ZIO.fromDBIO(
      session,
      Tables.WaterReadingsSettings.filter(v =>
        v.id === req.payload.id && v.blockId === req.payload.blockId,
      )
        .map(v => (v.month, v.year, v.costPerMl))
        .update((req.payload.monthYear.month, req.payload.monthYear.year, req.payload.costPerMl)),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "updated row successfully"))
        case _           => ZIO.fail(AddWaterReadingSettingsError())
      }
}
