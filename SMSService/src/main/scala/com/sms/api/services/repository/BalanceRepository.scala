package com.sms.api.services.repository

import com.sms.api.data.entity.{ BalanceResponse, Bills, BlockBalanceReq, Expenses, GetAllHousesBillsReq, GetHouseBillsReq, GetWaterReadingsReq, House, HouseBalanceByRangeReq, HouseBalanceByRangeRes, HouseBalanceReq, HouseBalanceResponse, HouseMaintenanceByArea, MonthYear, SMSSession, SocietyBalanceReq, Subscriptions, UserBalanceReq, WaterReadings }
import com.sms.api.data.error.SMSError.{ BlockNotFoundError, DatabaseSMSError, HouseNotExistsError }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.BalanceRepository.BalanceService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio._
import com.sms.api.interop.syntax._
import com.sms.api.services.repository.CommonRepository.CommonService
import com.sms.api.services.repository.WaterReadingsRepository.WaterReadingsService
import com.sms.api.table
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import zio.macros.accessible

import java.sql.Timestamp
import java.time.LocalDate
import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object BalanceRepository {

  type BalanceService = Service

  trait Service {

    def getBalanceForBlock(
      req: SimpleRequest[BlockBalanceReq],
      session: SMSSession,
    ): Task[SimpleResponse[BalanceResponse]]

    def getBalanceForUser(
      req: SimpleRequest[UserBalanceReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[HouseBalanceResponse]]]

    def getBalanceForHouse(
      req: SimpleRequest[HouseBalanceReq],
      session: SMSSession,
    ): Task[SimpleResponse[HouseBalanceResponse]]

    def getBalanceForHouseByRange(
      req: SimpleRequest[HouseBalanceByRangeReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[HouseBalanceByRangeRes]]]

    def getBalanceForSociety(
      req: SimpleRequest[SocietyBalanceReq],
      session: SMSSession,
    ): Task[SimpleResponse[BalanceResponse]]

  }

  val make: ZLayer[
    SMSProviderService
      with SMSApplicationConfigService
      with WaterReadingsService
      with CommonService,
    Nothing,
    Service,
  ] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
        waterService         <- ZIO.service[WaterReadingsService]
        commonService        <- ZIO.service[CommonService]
      } yield BalanceRepositoryImpl(provider, database._1, config, waterService, commonService)
    }

}

case class BalanceRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
  waterService: WaterReadingsService,
  commonService: CommonService,
) extends BalanceService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  private def getBills(
    houseId: UUID,
    month: Option[Int],
    year: Option[Int],
    session: SMSSession,
  ): ZIO[Any, DatabaseSMSError, Option[table.Tables.VLastBillingRow]] =
    ZIO.fromDBIO(
      session,
      Tables.VLastBilling.filter(_.houseId === houseId)
        .filterOpt(month)((f, m) => f.month === m)
        .filterOpt(year)((f, m) => f.year === m)
        .result.headOption,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  private def addTwoOptional(a: Option[BigDecimal], b: Option[BigDecimal]): Option[BigDecimal] =
    (a, b) match {
      case (Some(x), Some(y)) => Some(x + y)
      case (Some(x), None)    => Some(x)
      case (None, Some(y))    => Some(y)
      case _                  => None
    }

  private def getBlockBills(
    blockId: UUID,
    month: Option[Int],
    year: Option[Int],
    session: SMSSession,
  ) = {
    for {
      houses: Seq[Tables.House#TableElementType] <-
        ZIO.fromDBIO(session, Tables.House.filter(_.blockId === blockId).result).provideLayer(
          dbLayer,
        ).mapError(err => DatabaseSMSError(err.getMessage))
      bills                                      <- ZIO.foreachPar(houses) { house =>
                                                      getBalanceForHouse(SimpleRequest(HouseBalanceReq(house.id, year, month)), session)
                                                    }
    } yield {
      bills.foldLeft(Option.empty[BalanceResponse]) {
        case (Some(left), SimpleResponse(HouseBalanceResponse(_, right), _)) =>
          Some(BalanceResponse(
            id = blockId,
            total = left.total + right.total,
            expenses = left.expenses ++ right.expenses,
            subscriptions = left.subscriptions ++ right.subscriptions,
            consumption = addTwoOptional(left.consumption, right.consumption),
            waterBill = addTwoOptional(left.waterBill, right.waterBill),
            maintenance = addTwoOptional(left.maintenance, right.maintenance),
            pendingBills = left.pendingBills + right.pendingBills,
            totalBillsReceived = left.totalBillsReceived + right.totalBillsReceived,
            savings = left.savings + right.savings,
            houseMaintenanceByArea = left.houseMaintenanceByArea ++ right.houseMaintenanceByArea,
          ))
        case (None, SimpleResponse(HouseBalanceResponse(_, right), _))       => Some(right)
        case (acc, _)                                                        => acc
      }
    }
  }

  private def getSocietyBills(
    month: Option[Int],
    year: Option[Int],
    session: SMSSession,
  ) = {
    for {
      houses: Seq[Tables.House#TableElementType] <-
        ZIO.fromDBIO(session, Tables.House.result).provideLayer(dbLayer).mapError(err =>
          DatabaseSMSError(err.getMessage),
        )
      bills                                      <- ZIO.foreachPar(houses) { house =>
                                                      getBalanceForHouse(SimpleRequest(HouseBalanceReq(house.id, year, month)), session)
                                                    }
    } yield {
      bills.foldLeft(Option.empty[BalanceResponse]) {
        case (Some(left), SimpleResponse(HouseBalanceResponse(_, right), _)) =>
          Some(BalanceResponse(
            id = session.tenantId,
            total = left.total + right.total,
            expenses = left.expenses ++ right.expenses,
            subscriptions = left.subscriptions ++ right.subscriptions,
            consumption = addTwoOptional(left.consumption, right.consumption),
            waterBill = addTwoOptional(left.waterBill, right.waterBill),
            maintenance = addTwoOptional(left.maintenance, right.maintenance),
            pendingBills = left.pendingBills + right.pendingBills,
            totalBillsReceived = left.totalBillsReceived + right.totalBillsReceived,
            savings = left.savings + right.savings,
            houseMaintenanceByArea = left.houseMaintenanceByArea ++ right.houseMaintenanceByArea,
          ))
        case (None, SimpleResponse(HouseBalanceResponse(_, right), _))       => Some(right)
        case (acc, _)                                                        => acc
      }
    }
  }

  private def getHouseSubscriptions(
    req: SimpleRequest[HouseBalanceReq],
    session: SMSSession,
  ): Task[Seq[Subscriptions]] = {

    val year  = req.payload.year.map(_.doubleValue).getOrElse(0.doubleValue)
    val month = req.payload.month.map(_.doubleValue).getOrElse(0.doubleValue)

    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          hhs <- Tables.HouseHasSubscriptions.filter(v => v.houseId === req.payload.houseId).result
          sub <- Tables.VSubscriptions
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

  private def getHouseExpenses(
    req: SimpleRequest[HouseBalanceReq],
    session: SMSSession,
  ): Task[Seq[Expenses]] = {
    ZIO.fromDBIO(
      session,
      Tables.VExpenses
        .filter(v =>
          v.houseId === req.payload.houseId
            && v.appliesToCode === "HOUSE"
            && v.active
            && v.month === req.payload.month.map(_.toDouble)
            && v.year === req.payload.year.map(_.toDouble),
        ).result,
    )
      .map(_.map(Expenses.applyRow))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  private def getSocietyExpenses(
    req: SimpleRequest[SocietyBalanceReq],
    session: SMSSession,
  ): Task[Seq[Expenses]] = {
    ZIO.fromDBIO(
      session,
      Tables.VExpenses
        .filter(v =>
          v.appliesToCode === "SOCIETY" && v.active
            && v.month === req.payload.month.map(_.toDouble)
            && v.year === req.payload.year.map(_.toDouble),
        )
        .result,
    )
      .map(_.map(Expenses.applyRow))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  private def fetchLatestBillingMonthYearAll(session: SMSSession)
    : ZIO[Any, DatabaseSMSError, Option[MonthYear]] = {
    ZIO.fromDBIO(
      session,
      Tables.VBilling.sortBy(v => (v.month.desc, v.year.desc)).result.headOption,
    )
      .mapError(err => DatabaseSMSError(err.getMessage))
      .provideLayer(dbLayer)
      .map {
        case Some(v) if v.month.isDefined && v.year.isDefined =>
          Some(MonthYear(v.month.get, v.year.get))
        case _                                                => None
      }
  }

  override def getBalanceForBlock(
    req: SimpleRequest[BlockBalanceReq],
    session: SMSSession,
  ): Task[SimpleResponse[BalanceResponse]] = {

    for {
      monthYearOpt  <- fetchLatestBillingMonthYearAll(session)
      monthYear      = req.payload match {
                         case BlockBalanceReq(_, Some(month), Some(year)) =>
                           Some(MonthYear(month, year))
                         case _                                           => monthYearOpt
                       }
      request        = req.copy(payload =
                         req.payload.copy(month = monthYear.map(_.month), year = monthYear.map(_.year)),
                       )
      subscriptions <- commonService.getBlockSubscriptions(request, session)
      expenses      <- commonService.getBlockExpenses(request, session)
      balanceOpt    <-
        getBlockBills(request.payload.blockId, request.payload.month, request.payload.year, session)

      sumOfSubscriptionsAmount =
        subscriptions.foldLeft(BigDecimal(0))(_ + _.amount.getOrElse(BigDecimal(0)))
      sumOfExpensesAmount      = expenses.foldLeft(BigDecimal(0))(_ + _.amount.getOrElse(BigDecimal(0)))
      totalWaterBill           = balanceOpt.flatMap(_.waterBill).getOrElse(BigDecimal(0))
      totalExpenses            =
        balanceOpt.map(_.total).getOrElse(
          BigDecimal(0),
        ) + sumOfExpensesAmount + sumOfSubscriptionsAmount

    } yield {
      SimpleResponse(
        BalanceResponse(
          id = req.payload.blockId,
          total = totalExpenses,
          expenses = expenses,
          subscriptions = subscriptions,
          consumption = balanceOpt.flatMap(_.consumption),
          waterBill = Some(totalWaterBill),
          maintenance = balanceOpt.map(_.total),
          totalBillsReceived = balanceOpt.map(_.totalBillsReceived).getOrElse(BigDecimal(0)),
          pendingBills = balanceOpt.map(_.pendingBills).getOrElse(BigDecimal(0)),
          savings = balanceOpt.map(_.savings).getOrElse(BigDecimal(0)),
          houseMaintenanceByArea = balanceOpt.map(_.houseMaintenanceByArea).getOrElse(Seq.empty),
        ),
      )
    }
  }

  private def fetchLatestBillingMonthYear(
    houseId: UUID,
    session: SMSSession,
  ): ZIO[Any, DatabaseSMSError, Option[MonthYear]] = {
    ZIO.fromDBIO(session, Tables.VBilling.filter(_.houseId === houseId).result.headOption)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .provideLayer(dbLayer)
      .map {
        case Some(v) if v.month.isDefined && v.year.isDefined =>
          Some(MonthYear(v.month.get, v.year.get))
        case _                                                => None
      }
  }

  override def getBalanceForHouse(
    req: SimpleRequest[HouseBalanceReq],
    session: SMSSession,
  ): Task[SimpleResponse[HouseBalanceResponse]] = {

    // Parallelize fetching of independent data
    val houseDetailsTask = ZIO
      .fromDBIO(session, Tables.VHouse.filter(v => v.id === req.payload.houseId).result.headOption)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .provideLayer(dbLayer)
      .someOrFail(HouseNotExistsError())

    val subscriptionsTask = getHouseSubscriptions(req, session)
    val expensesTask      = getHouseExpenses(req, session)

    // Call fetchLatestBillingMonthYear as a ZIO effect
    val monthYearTask: ZIO[Any, DatabaseSMSError, MonthYear] = req.payload match {
      case HouseBalanceReq(_, Some(0), Some(0))        =>
        fetchLatestBillingMonthYear(req.payload.houseId, session).map(_.getOrElse {
          // Fallback to current MonthYear if not found
          val current = LocalDate.now()
          MonthYear(current.getMonthValue, current.getYear)
        })
      case HouseBalanceReq(_, Some(year), Some(month)) => ZIO.succeed(MonthYear(month, year))
      case _                                           =>
        val current = LocalDate.now()
        ZIO.succeed(MonthYear(current.getMonthValue, current.getYear))
    }

    val waterBillTask = monthYearTask.flatMap { monthYear =>
      waterService.getWaterReading(
        SimpleRequest(GetWaterReadingsReq(
          houseId = req.payload.houseId,
          monthYear = Some(monthYear),
        )),
        session,
      )
    }

    val maintenanceTask = monthYearTask.flatMap { monthYear =>
      ZIO
        .fromDBIO(
          session,
          Tables.VHouseMaintenance
            .filter(v =>
              v.houseId === req.payload.houseId && v.month === monthYear.month && v.year === monthYear.year,
            )
            .result,
        )
        .provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))
    }

    val billsTask = monthYearTask.flatMap { monthYear =>
      getBills(req.payload.houseId, Some(monthYear.month), Some(monthYear.year), session)
    }

    for {
      house <- houseDetailsTask
      _     <- ZIO.fail(BlockNotFoundError()).unless(house.blockId.isDefined)

      // Parallel execution of queries
      (subscriptions, expenses, waterBill, maintenanceByArea, billings) <-
        (subscriptionsTask <&> expensesTask <&> waterBillTask <&> maintenanceTask <&> billsTask).fork
          .flatMap(_.join)

      // Sum up subscription and expense amounts
      sumOfSubscriptionsAmount                                           = subscriptions.map(_.amount.getOrElse(BigDecimal(0))).sum
      sumOfExpensesAmount                                                = expenses.map(_.amount.getOrElse(BigDecimal(0))).sum
      totalMaintenanceCost                                               =
        maintenanceByArea.map(_.totalCost.map(BigDecimal.valueOf).getOrElse(BigDecimal(0))).sum
      waterBillAmount                                                    = waterBill.payload.map(_.waterBill).getOrElse(BigDecimal(0))

      // Calculate total expenses
      totalExpenses     =
        sumOfSubscriptionsAmount + sumOfExpensesAmount + waterBillAmount + totalMaintenanceCost

      // Calculate bills data
      totalBillReceived = billings.flatMap(_.totalReceivedPayment).getOrElse(BigDecimal(0))
      pendingBills      = billings.flatMap(_.remainingPayment).getOrElse(BigDecimal(0))
      totalBill         = totalBillReceived + pendingBills
      savings           = totalBill - pendingBills

    } yield {
      SimpleResponse(
        HouseBalanceResponse(
          house = House.applyRow(house),
          balance = BalanceResponse(
            id = billings.flatMap(_.id).getOrElse(req.payload.houseId),
            total = totalExpenses,
            expenses = expenses,
            subscriptions = subscriptions,
            waterBill = waterBill.payload.map(_.waterBill),
            consumption = waterBill.payload.map(_.consumption),
            maintenance = Some(totalMaintenanceCost),
            totalBillsReceived = totalBillReceived,
            pendingBills = pendingBills,
            savings = savings,
            houseMaintenanceByArea = maintenanceByArea.map(HouseMaintenanceByArea.applyRow),
          ),
        ),
      )
    }
  }

  override def getBalanceForSociety(
    req: SimpleRequest[SocietyBalanceReq],
    session: SMSSession,
  ): Task[SimpleResponse[BalanceResponse]] = {
    for {
      monthYearOpt <- fetchLatestBillingMonthYearAll(session)
      monthYear     = req.payload match {
                        case SocietyBalanceReq(Some(month), Some(year)) =>
                          Some(MonthYear(month, year))
                        case _                                          => monthYearOpt
                      }
      request       = req.copy(payload =
                        req.payload.copy(month = monthYear.map(_.month), year = monthYear.map(_.year)),
                      )
      expenses     <- getSocietyExpenses(request, session)
      balanceOpt   <- getSocietyBills(request.payload.month, request.payload.year, session)

      sumOfExpensesAmount = expenses.foldLeft(BigDecimal(0))(_ + _.amount.getOrElse(BigDecimal(0)))

      totalWaterBill = balanceOpt.flatMap(_.waterBill).getOrElse(BigDecimal(0))
      totalExpenses  = balanceOpt.map(_.total).getOrElse(BigDecimal(0)) + sumOfExpensesAmount

    } yield {
      SimpleResponse(
        BalanceResponse(
          id = session.tenantId,
          total = totalExpenses,
          expenses = expenses,
          subscriptions = Seq.empty,
          consumption = balanceOpt.flatMap(_.consumption),
          waterBill = Some(totalWaterBill),
          maintenance = balanceOpt.flatMap(_.maintenance),
          totalBillsReceived = balanceOpt.map(_.totalBillsReceived).getOrElse(BigDecimal(0)),
          pendingBills = balanceOpt.map(_.pendingBills).getOrElse(BigDecimal(0)),
          savings = balanceOpt.map(_.savings).getOrElse(BigDecimal(0)),
          houseMaintenanceByArea = balanceOpt.map(_.houseMaintenanceByArea).getOrElse(Seq.empty),
        ),
      )
    }
  }

  override def getBalanceForUser(
    req: SimpleRequest[UserBalanceReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[HouseBalanceResponse]]] =
    for {
      houses: Seq[Tables.HouseRow] <-
        ZIO.fromDBIO(
          session,
          Tables.House.filter(v =>
            v.ownerId === req.payload.userRoleId || v.occupiedBy === req.payload.userRoleId,
          ).result,
        )
          .provideLayer(dbLayer).mapError(err => DatabaseSMSError(err.getMessage))
      balances                     <- ZIO.foreach(houses) { h =>
                                        getBalanceForHouse(
                                          SimpleRequest(HouseBalanceReq(
                                            h.id,
                                            Some(req.payload.monthYear.year),
                                            Some(req.payload.monthYear.month),
                                          )),
                                          session,
                                        )
                                      }
    } yield SimpleResponse(balances.map(_.payload))

  override def getBalanceForHouseByRange(
    req: SimpleRequest[HouseBalanceByRangeReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[HouseBalanceByRangeRes]]] = {
    ZIO.fromDBIO(
      session,
      Tables.VLastBilling.filter(v =>
        v.houseId === req.payload.houseId &&
          (
            (v.year > req.payload.from.year || (v.year === req.payload.from.year && v.month >= req.payload.from.month)) &&
              (v.year < req.payload.to.year || (v.year === req.payload.to.year && v.month <= req.payload.to.year))
          ),
      )
        .result,
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        {
          v =>
            SimpleResponse(v.map { billings =>
              val totalBill          = billings.totalBill.getOrElse(BigDecimal(0))
              val totalBillsReceived =
                billings.totalReceivedPayment.getOrElse(BigDecimal(0))
              val pendingBills       = billings.remainingPayment.getOrElse(BigDecimal(0))
              val savings            = totalBill - pendingBills
              HouseBalanceByRangeRes(
                req.payload.houseId,
                MonthYear(billings.month.get, billings.year.get),
                pendingBills,
                totalBill,
                totalBillsReceived,
                savings,
              )
            })
        },
      )
  }
}
