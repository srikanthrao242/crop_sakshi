package com.cropsakshi.api.services.repository

import com.cropsakshi
import com.cropsakshi.api
import com.cropsakshi.api.data.entity.{ Bills, BlockBalanceReq, Expenses, GetAllHousesBillsReq, GetHouseBillsReq, SMSSession, Subscriptions, Transaction }
import com.cropsakshi.api.data.error.SMSError.DatabaseSMSError
import com.cropsakshi.api.data.request.SimpleRequest
import com.cropsakshi.api.data.response.SimpleResponse
import com.cropsakshi.api.table.Tables
import zio._
import com.cropsakshi.api.interop.syntax._
import com.cropsakshi.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.cropsakshi.api.services.repository.CommonRepository.CommonService
import com.cropsakshi.api.table
import com.cropsakshi.api.util.MiscHelper
import com.cropsakshi.api.util.MiscHelper.{ getDbsCoreSMS, sqlDateNow, sqlTimestampNow }
import slick.jdbc.JdbcProfile
import zio.Config.LocalDate
import zio.macros.accessible

import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object CommonRepository {

  type CommonService = Service

  trait Service {

    def getBillsForHouses(
      req: SimpleRequest[GetAllHousesBillsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Bills]]]

    def getBillForHouse(
      req: SimpleRequest[GetHouseBillsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Option[Bills]]]

    def getBlockSubscriptions(
      req: SimpleRequest[BlockBalanceReq],
      session: SMSSession,
    ): Task[Seq[Subscriptions]]

    def getBlockExpenses(
      req: SimpleRequest[BlockBalanceReq],
      session: SMSSession,
    ): Task[Seq[Expenses]]
  }

  val make: ZLayer[SMSProviderService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
      } yield CommonRepositoryImpl(provider, database._1)
    }

}

case class CommonRepositoryImpl(db: SMSProviderService, profile: JdbcProfile)
    extends CommonService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  def getTransactions(
    billingId: UUID,
    session: SMSSession,
  ): ZIO[Any, DatabaseSMSError, Seq[Transaction]] =
    ZIO.fromDBIO(session, Tables.Transaction.filter(_.billingId === billingId).result)
      .provideLayer(dbLayer).mapError(err => DatabaseSMSError(err.getMessage))
      .map(_.map(Transaction.applyRow))

  def getBillsForHouses(
    req: SimpleRequest[GetAllHousesBillsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Bills]]] = {
    for {
      res          <- ZIO.fromDBIO(
                        session,
                        Tables.VHouse.filter(v => v.blockId === req.payload.blockId)
                          .join(Tables.VBilling
                            .filterOpt(req.payload.month)((f, m) => f.month <= m)
                            .filterOpt(req.payload.year)((f, m) => f.month <= m))
                          .on {
                            case (h, b) => h.id === b.houseId
                          }
                          .join(Tables.BillingStatus)
                          .on {
                            case ((_, b), bs) => b.id === bs.billingId
                          }
                          .result,
                      )
                        .provideLayer(dbLayer).mapError(err => DatabaseSMSError(err.getMessage))
      transactions <- ZIO.foreach(res)(v => getTransactions(v._2.billingId, session)).map(_.flatten)
      results       =
        SimpleResponse(res.map(b => Bills.applyRow(b._1._2, b._1._1, Some(b._2), transactions)))
    } yield results
  }

  def billForHouseDBIO(houseId: UUID, blockId: UUID, month: Option[Int], year: Option[Int]) = {
    Tables.VHouse.filter(v => v.id === houseId && v.blockId === blockId)
      .join(Tables.VBilling
        .filterOpt(month)((b, m) => b.month <= m)
        .filterOpt(year)((b, m) => b.year <= m))
      .on {
        case (h, b) => h.id === b.houseId
      }
      .join(Tables.BillingStatus)
      .on {
        case ((_, b), bs) => b.id === bs.billingId
      }
      .result
      .headOption
  }

  def getBillForHouse(
    req: SimpleRequest[GetHouseBillsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Option[Bills]]] = {
    for {
      res          <- ZIO.fromDBIO(
                        session,
                        billForHouseDBIO(
                          req.payload.houseId,
                          req.payload.blockId,
                          req.payload.month,
                          req.payload.year,
                        ),
                      )
                        .provideLayer(dbLayer).mapError(err => DatabaseSMSError(err.getMessage))
      transactions <-
        ZIO.foreach(res.toSeq)(v => getTransactions(v._1._2.id.get, session)).map(_.flatten)
    } yield SimpleResponse(res.map(b => Bills.applyRow(b._1._2, b._1._1, Some(b._2), transactions)))
  }

  def getBlockSubscriptions(
    req: SimpleRequest[BlockBalanceReq],
    session: SMSSession,
  ): Task[Seq[Subscriptions]] = {
    ZIO.fromDBIO(
      session,
      {
        implicit ec: ExecutionContext =>
          val year  = req.payload.year.map(_.toDouble)
          val month = req.payload.month.map(_.toDouble)
          for {
            hhs <-
              Tables.BlockHasSubscriptions.filter(v => v.blockId === req.payload.blockId).result
            sub <-
              Tables.VSubscriptions
                .filter(v =>
                  v.id.inSet(hhs.map(_.subscriptionsId)) &&
                    (
                      (v.startYear < year || (v.startYear === year && v.startMonth <= month)) &&
                        (v.endYear > year || (v.endYear === year && v.endMonth >= month))
                    ),
                ).result
          } yield sub
      },
    )
      .map(_.map(Subscriptions.applyRow))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  def getBlockExpenses(
    req: SimpleRequest[BlockBalanceReq],
    session: SMSSession,
  ): Task[Seq[Expenses]] = {
    ZIO.fromDBIO(
      session,
      Tables.VExpenses
        .filter(v =>
          v.blockId === req.payload.blockId
            && v.appliesToCode === "BLOCK"
            && MiscHelper.extractOptMonthFromDate(profile)(v.spendDate) === req.payload.month
            && MiscHelper.extractOptYearFromDate(profile)(v.spendDate) === req.payload.year
            && v.active,
        )
        .result,
    )
      .map(_.map(Expenses.applyRow))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }
}
