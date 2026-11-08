package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddWaterReadingsReq, GetAllWaterReadingsReq, GetFilterWaterReadingsReq, GetWaterReadingsByRangeReq, GetWaterReadingsReq, SMSSession, UpdateWaterReadingsReq, WaterReadings }
import com.sms.api.data.error.SMSError.{ AddWaterReadingError, DatabaseSMSError, GetWaterReadingError }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.WaterReadingsRepository.WaterReadingsService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio.{ Task, ULayer, ZIO, ZLayer }
import com.sms.api.interop.syntax._
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import com.sms.api.util.MiscHelper.getDbsCoreSMS

import java.time.LocalDate
import zio.macros.accessible

import java.util.UUID
import java.util.UUID.randomUUID
import scala.concurrent.ExecutionContext

@accessible
object WaterReadingsRepository {

  type WaterReadingsService = Service

  trait Service {

    def getWaterReadingFilter(
      req: PaginatedFilteredRequest[GetAllWaterReadingsReq, GetFilterWaterReadingsReq],
      session: SMSSession,
    ): Task[PaginatedResponse[WaterReadings]]

    def getWaterReadingByRange(
      req: SimpleRequest[GetWaterReadingsByRangeReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[WaterReadings]]]

    def getWaterReading(
      req: SimpleRequest[GetWaterReadingsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Option[WaterReadings]]]

    def addWaterReading(
      req: SimpleRequest[AddWaterReadingsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateWaterReading(
      req: SimpleRequest[UpdateWaterReadingsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield WaterReadingsRepositoryImpl(provider, database._1, config)
    }

}

case class WaterReadingsRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends WaterReadingsService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def addWaterReading(
    req: SimpleRequest[AddWaterReadingsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val id             = randomUUID()
    val payload        = req.payload
    val rowWithReading = Tables.WaterReadingsRow(
      id = id,
      houseId = payload.houseId,
      month = payload.month,
      year = payload.year,
      reading = payload.reading,
      updatedAt = MiscHelper.sqlTimestampNow(),
      createAt = MiscHelper.sqlTimestampNow(),
    )
    val row            = if (req.payload.isOverride) {
      rowWithReading.copy(reading = BigDecimal(0), overrideReading = Some(req.payload.reading))
    } else rowWithReading

    ZIO.fromDBIO(session, Tables.WaterReadings += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "Added water reading successfully"))
        case _           =>
          ZIO.fail(AddWaterReadingError())
      }
  }

  override def updateWaterReading(
    req: SimpleRequest[UpdateWaterReadingsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload
    ZIO.fromDBIO(
      session,
      Tables.WaterReadings.filter(v => v.id === payload.id && v.houseId === payload.houseId)
        .map(v => (v.reading, v.overrideReading, v.month, v.year, v.updatedAt))
        .update(
          if (payload.isOverride) {
            (
              BigDecimal(0),
              Some(payload.reading),
              payload.month,
              payload.year,
              MiscHelper.sqlTimestampNow(),
            )
          } else {
            (payload.reading, None, payload.month, payload.year, MiscHelper.sqlTimestampNow())
          },
        ),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 =>
          ZIO.succeed(SimpleResponse(true, "Added water reading successfully"))
        case _           =>
          ZIO.fail(AddWaterReadingError())
      }

  }

  override def getWaterReading(
    req: SimpleRequest[GetWaterReadingsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Option[WaterReadings]]] =
    ZIO.fromDBIO(
      session,
      Tables.VWaterReadings.filter(v => v.houseId === req.payload.houseId)
        .sortBy(_.createAt.desc)
        .filterOpt(req.payload.monthYear)((w, v) => w.month === v.month && w.year === v.year)
        .result
        .headOption,
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        v => SimpleResponse(v.map(WaterReadings.applyRow)),
      )

  override def getWaterReadingFilter(
    req: PaginatedFilteredRequest[GetAllWaterReadingsReq, GetFilterWaterReadingsReq],
    session: SMSSession,
  ): Task[PaginatedResponse[WaterReadings]] =
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          res   <- Tables.VWaterReadings
                     .filterOpt(req.filter.month)((w, v) => w.month === v)
                     .filterOpt(req.filter.year)((w, v) => w.year === v)
                     .filterOpt(req.filter.blockId)((w, v) => w.blockId === v)
                     .filterOpt(req.filter.houseId)((w, v) => w.houseId === v)
                     .filterOpt(req.filter.houseNumber)((w, v) => w.number === v)
                     .sortBy(_.createAt.desc)
                     .result
          count <- Tables.VWaterReadings.size.result
        } yield (res, count)
      },
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        {
          case (wr, count) =>
            PaginatedResponse(wr.map(WaterReadings.applyRow).toList, count, req.offset, req.limit)
        },
      )

  override def getWaterReadingByRange(
    req: SimpleRequest[GetWaterReadingsByRangeReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[WaterReadings]]] = {
    val fromMonth = req.payload.dateRange.from.getMonthValue
    val fromYear  = req.payload.dateRange.from.getYear
    val toMonth   = req.payload.dateRange.to.getMonthValue
    val toYear    = req.payload.dateRange.to.getYear
    ZIO.fromDBIO(
      session,
      Tables.VWaterReadings.filter(v => {
        v.houseId === req.payload.houseId &&
        ((v.year > fromYear) || (v.year === fromYear && v.month >= fromMonth)) &&
        ((v.year < toYear) || (v.year === toYear && v.month <= toMonth))
      }).sortBy(_.updatedAt.asc)
        .result,
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        wr =>
          SimpleResponse(wr.map(WaterReadings.applyRow)),
      )
  }
}
