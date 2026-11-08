package com.sms.api.services.repository

import com.sms.api.data.entity.{ BlockBalanceReq, BlockBills, BlockResponse, BlockWaterReadings, Blocks, DashboardResponse, GetSocietyDetails, House, HouseBalanceReq, HouseBills, HouseResponse, HouseWaterReadings, SMSSession, Society, SocietyBalanceReq }
import com.sms.api.data.error.SMSError.{ DatabaseSMSError, SocietyNotExistError }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.DashboardRepository.DashboardService
import slick.jdbc.JdbcProfile
import zio._
import com.sms.api.interop.syntax._
import com.sms.api.services.repository.BalanceRepository.BalanceService
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import org.joda.time.LocalDate
import zio.macros.accessible

import java.util.UUID

@accessible
object DashboardRepository {

  type DashboardService = Service

  trait Service {

    def getSocietyDetails(
      req: SimpleRequest[GetSocietyDetails],
      session: SMSSession,
    ): Task[SimpleResponse[DashboardResponse]]

  }

  val make: ZLayer[BalanceService with SMSProviderService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        balance              <- ZIO.service[BalanceService]
      } yield DashboardRepositoryImpl(provider, database._1, balance)
    }

}

case class DashboardRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  balance: BalanceService,
) extends DashboardService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def getSocietyDetails(
    req: SimpleRequest[GetSocietyDetails],
    session: SMSSession,
  ): Task[SimpleResponse[DashboardResponse]] = {
    val societyRow = ZIO.fromDBIO(
      session,
      Tables.VSociety.filter(_.id === req.payload.societyId).result.headOption,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
    val blockRows  = ZIO.fromDBIO(session, Tables.Blocks.result)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => v.map(Blocks.applyRow))

    val houseWaterReadings = (houseId: UUID) =>
      ZIO.fromDBIO(
        session,
        Tables.WaterReadings.filter(_.houseId === houseId).map(v =>
          (v.reading, v.month, v.year),
        ).result,
      )
        .map(_ map {
          case (d, m, y) => (houseId, d.toDouble, m, y)
        })
        .provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))
    val houseBillReadings  = (houseId: UUID) =>
      ZIO.fromDBIO(
        session,
        Tables.VBilling.filter(_.houseId === houseId).map(v =>
          (v.totalBill, v.month, v.year),
        ).result,
      )
        .map(_.collect {
          case (d, Some(m), Some(y)) => (houseId, d, m, y)
        })
        .provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))

    val houseBalance = (house: House) =>
      for {
        h <- balance.getBalanceForHouse(
               SimpleRequest(HouseBalanceReq(
                 houseId = house.id.get,
                 year = Some(LocalDate.now().getYear),
                 month = Some(LocalDate.now().getMonthOfYear),
               )),
               session,
             )
        w <- houseWaterReadings(house.id.get)
        b <- houseBillReadings(house.id.get)
      } yield {
        HouseResponse(
          house = house,
          houseBalance = h.payload.balance,
          houseReadings = w.map {
            case (_, d, m, y) => HouseWaterReadings(d, m, y)
          }.toList,
          houseBills = b.map {
            case (_, d, m, y) => HouseBills(d.getOrElse(BigDecimal(0)), m, y)
          }.toList,
        )
      }

    val blockResp = (block: Blocks) =>
      for {
        houses       <-
          ZIO.fromDBIO(
            session,
            Tables.VHouse
              .filter(v =>
                v.blockId === block.id
                  && (v.occupiedBy === session.userRoleId || v.ownerId === session.userRoleId),
              ).result,
          )
            .provideLayer(dbLayer).mapBoth(
              err => DatabaseSMSError(err.getMessage),
              v => v.map(House.applyRow(_, Seq.empty)),
            )
        hb           <- ZIO.foreach(houses)(houseBalance)
        br            = hb.flatMap(_.houseReadings).groupBy(v => (v.month, v.year)).map {
                          case ((m, y), list) =>
                            BlockWaterReadings(list.foldLeft(BigDecimal(0))((a, v) => a + v.reading), m, y)
                        }.toList
        bb            = hb.flatMap(_.houseBills).groupBy(v => (v.month, v.year)).map {
                          case ((m, y), list) =>
                            BlockBills(list.foldLeft(BigDecimal(0))((a, v) => a + v.reading), m, y)
                        }.toList
        blockBalance <- balance.getBalanceForBlock(
                          SimpleRequest(BlockBalanceReq(
                            blockId = block.id,
                            month = Some(LocalDate.now().getMonthOfYear),
                            year = Some(LocalDate.now().getYear),
                          )),
                          session,
                        )
                          .map(_.payload)
      } yield BlockResponse(
        block = block,
        blocksBalance = blockBalance,
        houses = hb,
        blockReadings = br,
        blockBills = bb,
      )

    val societyBalance = balance.getBalanceForSociety(
      SimpleRequest(SocietyBalanceReq(
        month = Some(LocalDate.now().getMonthOfYear),
        year = Some(LocalDate.now().getYear),
      )),
      session,
    )
      .map(_.payload)

    for {
      societyDetails  <- societyRow
      society          = Society.applyWithRow(societyDetails.getOrElse(throw SocietyNotExistError()))
      blocks          <- blockRows
      blockResponse   <- ZIO.foreach(blocks)(blockResp)
      societyBalances <- societyBalance
    } yield {
      SimpleResponse(
        DashboardResponse(
          society = society,
          blocksCount = blocks.size,
          houseCount = blockResponse.foldLeft(0)((a, v) => a + v.houses.size),
          blocks = blockResponse,
          societyBalance = societyBalances.copy(total =
            societyBalances.total + blockResponse.foldLeft(BigDecimal(0))((a, v) =>
              a + v.blocksBalance.total,
            ),
          ),
        ),
      )
    }
  }
}
