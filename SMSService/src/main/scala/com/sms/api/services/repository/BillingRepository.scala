package com.sms.api.services.repository

import com.sms.api.data.entity.{ Bills, BlockBalanceReq, GenerateAllHousesBillsReq, GenerateAllHousesInBlockBillsReq, GenerateHouseBillsReq, GetAllHousesBillsReq, GetHouseBillsReq, HouseBalanceReq, SMSSession }
import com.sms.api.data.error.SMSError.{ DatabaseSMSError, GetHouseBillsError }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.BalanceRepository.{ BalanceService, Service }
import com.sms.api.services.repository.BillingRepository.BillingService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio.{ Task, ULayer, ZIO, ZLayer }
import com.sms.api.interop.syntax._
import com.sms.api.services.repository.CommonRepository.CommonService
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import zio.macros.accessible

import java.time.LocalDate
import java.util.UUID
import java.util.UUID.randomUUID
import scala.concurrent.ExecutionContext

@accessible
object BillingRepository {

  type BillingService = Service

  trait Service {

    def generateBillsForAllHousesInBlock(
      req: SimpleRequest[GenerateAllHousesInBlockBillsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Bills]]]

    def generateBillsForAllHouses(
      req: SimpleRequest[GenerateAllHousesBillsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Bills]]]

    def getBillsForHouses(
      req: SimpleRequest[GetAllHousesBillsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Bills]]]

    def getBillForHouse(
      req: SimpleRequest[GetHouseBillsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Option[Bills]]]

    def generateInvoice(blockId: UUID, month: Int, year: Int, session: SMSSession): Task[Boolean]

    def generateInvoiceForTenant(
      blockId: UUID,
      month: Int,
      year: Int,
      tenantId: UUID,
    ): Task[Boolean]

  }

  val make: ZLayer[
    SMSProviderService with SMSApplicationConfigService with BalanceService with CommonService,
    Nothing,
    Service,
  ] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
        balance              <- ZIO.service[BalanceService]
        commonService        <- ZIO.service[CommonService]
      } yield BillingRepositoryImpl(provider, database._1, config, balance, commonService)
    }
}

case class BillingRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
  balance: BalanceService,
  commonService: CommonService,
) extends BillingService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  private def runDbio[R](session: Either[SMSSession, UUID], dbio: => DBIO[R]): Task[R] =
    ZIO.fromDBIO(session, dbio).provideLayer(dbLayer).mapError(err =>
      DatabaseSMSError(err.getMessage),
    )

  private def runDbio[R](session: Either[SMSSession, UUID], f: ExecutionContext => DBIO[R]): Task[R] =
    ZIO.fromDBIO(session, f).provideLayer(dbLayer).mapError(err => DatabaseSMSError(err.getMessage))

  private def sumOptionalAmounts(amounts: Seq[Option[BigDecimal]]): BigDecimal =
    amounts.foldLeft(BigDecimal(0))((total, amount) => total + amount.getOrElse(BigDecimal(0)))

  private def sumAmounts(amounts: Seq[BigDecimal]): BigDecimal =
    amounts.foldLeft(BigDecimal(0))(_ + _)

  private def fetchPreviousRemainingAmount(
    blockId: UUID,
    month: Int,
    year: Int,
    session: Either[SMSSession, UUID],
  ): Task[BigDecimal] = {
    val previousMonthDate = MiscHelper.sqlDateToLocalDate(MiscHelper.sqlDateFor(month, year)).minusMonths(1)

    runDbio(
      session,
      Tables.Invoices.filter(v =>
        v.blockId === blockId &&
          v.month === previousMonthDate.getMonthValue &&
          v.year === previousMonthDate.getYear,
      ).sortBy(_.dateTime.desc).result.headOption,
    ).map(_.map(_.remainingAmount).getOrElse(BigDecimal(0)))
  }

  private def fetchCurrentMonthBillAmount(
    blockId: UUID,
    month: Int,
    year: Int,
    session: Either[SMSSession, UUID],
  ): Task[BigDecimal] =
    runDbio(
      session,
      Tables.VBilling
        .filter(v => v.month === month && v.year === year)
        .join(Tables.House.filter(_.blockId === blockId))
        .on { case (billing, house) => billing.houseId === house.id }
        .map(_._1.totalBill)
        .result,
    ).map(amounts => sumOptionalAmounts(amounts))

  private def fetchCurrentMonthReceivedAmount(
    blockId: UUID,
    month: Int,
    year: Int,
    session: Either[SMSSession, UUID],
  ): Task[BigDecimal] =
    runDbio(
      session,
      Tables.Transaction
        .filter(v =>
          v.status === "captured" &&
            MiscHelper.extractMonth(profile)(v.dateTime) === month &&
            MiscHelper.extractYear(profile)(v.dateTime) === year,
        )
        .join(Tables.Billing)
        .on(_.billingId === _.id)
        .join(Tables.House.filter(_.blockId === blockId))
        .on { case ((_, billing), house) => billing.houseId === house.id }
        .map(_._1._1.received)
        .result,
    ).map(amounts => sumAmounts(amounts))

  private def fetchBlockSubscriptionAmount(
    blockId: UUID,
    month: Int,
    year: Int,
    session: Either[SMSSession, UUID],
  ): Task[BigDecimal] =
    runDbio(session, { implicit ec: ExecutionContext =>
      val yearValue: Option[Double]  = Option(year.toDouble)
      val monthValue: Option[Double] = Option(month.toDouble)

      for {
        blockSubscriptions <- Tables.BlockHasSubscriptions.filter(_.blockId === blockId).result
        subscriptionAmount <- Tables.VSubscriptions
                                .filter(v =>
                                  v.id.inSet(blockSubscriptions.map(_.subscriptionsId)) &&
                                    (
                                      (v.startYear < yearValue || (v.startYear === yearValue && v.startMonth <= monthValue)) &&
                                        (v.endYear > yearValue || (v.endYear === yearValue && v.endMonth >= monthValue))
                                    ),
                                )
                                .map(_.amount)
                                .result
      } yield subscriptionAmount
    }).map(amounts => sumOptionalAmounts(amounts))

  private def fetchBlockExpenseAmount(
    blockId: UUID,
    month: Int,
    year: Int,
    session: Either[SMSSession, UUID],
  ): Task[BigDecimal] =
    runDbio(
      session,
      Tables.VExpenses
        .filter(v =>
          v.blockId === blockId &&
            v.appliesToCode === "BLOCK" &&
            MiscHelper.extractOptMonthFromDate(profile)(v.spendDate) === Option(month) &&
            MiscHelper.extractOptYearFromDate(profile)(v.spendDate) === Option(year) &&
            v.active,
        )
        .map(_.amount)
        .result,
    ).map(amounts => sumOptionalAmounts(amounts))

  private def generateInvoiceInternal(
    blockId: UUID,
    month: Int,
    year: Int,
    session: Either[SMSSession, UUID],
  ): Task[Boolean] =
    for {
      _ <- runDbio(
             session,
             Tables.Invoices.filter(v =>
               v.blockId === blockId &&
                 v.month === month &&
                 v.year === year,
             ).map(_.active).update(false),
           )

      previousRemainingAmount <- fetchPreviousRemainingAmount(blockId, month, year, session)

      currentMonthTotalBillTask    = fetchCurrentMonthBillAmount(blockId, month, year, session)
      currentMonthReceivedTask     = fetchCurrentMonthReceivedAmount(blockId, month, year, session)
      totalSubscriptionsAmountTask = fetchBlockSubscriptionAmount(blockId, month, year, session)
      totalExpensesAmountTask      = fetchBlockExpenseAmount(blockId, month, year, session)

      (currentMonthTotalBill, currentMonthReceivedAmount, totalSubscriptionsAmount, totalExpensesAmount) <-
        (currentMonthTotalBillTask <&> currentMonthReceivedTask <&> totalSubscriptionsAmountTask <&> totalExpensesAmountTask).fork
          .flatMap(_.join)

      newInvoiceRow = Tables.InvoicesRow(
                        id = randomUUID(),
                        totalMonthlyBill = currentMonthTotalBill,
                        totalMonthlyExpenses = totalSubscriptionsAmount + totalExpensesAmount,
                        lastReceivedAmount = currentMonthReceivedAmount,
                        year = year,
                        month = month,
                        remainingAmount =
                          previousRemainingAmount + currentMonthTotalBill - currentMonthReceivedAmount,
                        blockId = blockId,
                        dateTime = MiscHelper.sqlTimestampNow(),
                        active = true,
                      )

      insertResult <- runDbio(session, Tables.Invoices += newInvoiceRow)
    } yield insertResult >= 1

  override def generateInvoice(
    blockId: UUID,
    month: Int,
    year: Int,
    session: SMSSession,
  ): Task[Boolean] =
    generateInvoiceInternal(blockId, month, year, Left(session))

  override def generateInvoiceForTenant(
    blockId: UUID,
    month: Int,
    year: Int,
    tenantId: UUID,
  ): Task[Boolean] =
    generateInvoiceInternal(blockId, month, year, Right(tenantId))

  private def generateBillForHouse(
    req: SimpleRequest[GenerateHouseBillsReq],
    session: SMSSession,
  ): Task[Bills] = {
    balance
      .getBalanceForHouse(
        SimpleRequest(HouseBalanceReq(
          houseId = req.payload.houseId,
          year = Some(req.payload.year),
          month = Some(req.payload.month),
        )),
        session,
      )
      .flatMap { res =>
        val id       = randomUUID()
        val statusId = randomUUID()
        val row      = Tables.BillingRow(
          id = id,
          description = req.payload.description,
          houseId = req.payload.houseId,
          totalBill = res.payload.balance.total,
          year = req.payload.year,
          month = req.payload.month,
          dateTime = MiscHelper.sqlTimestampNow(),
        )

        val statusRow = Tables.BillingStatusRow(
          id = statusId,
          billingId = id,
          description = req.payload.description,
          remainingPayment = res.payload.balance.total,
          lastReceivedPayment = BigDecimal(0),
          totalReceivedPayment = BigDecimal(0),
          updatedDateTime = MiscHelper.sqlTimestampNow(),
        )

        val previousDate =
          LocalDate.now().withMonth(req.payload.month).withYear(req.payload.year).minusMonths(1)

        def dbAction(implicit ec: ExecutionContext) = for {
          _                <- Tables.Billing += row
          receivedPayments <- Tables.Transaction.filter(v =>
                                v.status === "captured" &&
                                  MiscHelper.extractMonth(profile)(
                                    v.dateTime,
                                  ) === req.payload.month && MiscHelper.extractYear(profile)(
                                    v.dateTime,
                                  ) === req.payload.year,
                              )
                                .join(Tables.Billing).on((t, b) =>
                                  t.billingId === b.id && b.houseId === req.payload.houseId,
                                )
                                .map(_._1)
                                .map(_.received)
                                .sum
                                .result
          lastReceived     <- Tables.Transaction.filter(v =>
                                v.status === "captured" &&
                                  MiscHelper.extractMonth(profile)(
                                    v.dateTime,
                                  ) === req.payload.month && MiscHelper.extractYear(profile)(
                                    v.dateTime,
                                  ) === req.payload.year,
                              )
                                .join(Tables.Billing).on((t, b) =>
                                  t.billingId === b.id && b.houseId === req.payload.houseId,
                                )
                                .map(_._1)
                                .sortBy(_.dateTime.desc)
                                .map(_.received)
                                .result
                                .headOption
          preBill          <-
            Tables.VBilling
              .filter(v =>
                v.houseId === req.payload.houseId && v.month === previousDate.getMonthValue && v.year === previousDate.getYear,
              )
              .joinLeft(Tables.BillingStatus).on((v, bs) => v.id === bs.billingId)
              .result
              .headOption

          billStatus        = preBill.flatMap(_._2)
          currentMonthPaid  = receivedPayments.getOrElse(BigDecimal(0))
          updatedStatusRow = statusRow.copy(
                               remainingPayment =
                                 billStatus.map(_.remainingPayment).getOrElse(
                                   BigDecimal(0),
                                 ) + res.payload.balance.total - currentMonthPaid,
                               lastReceivedPayment = lastReceived.orElse(
                                 billStatus.map(_.lastReceivedPayment),
                               ).getOrElse(BigDecimal(0)),
                               totalReceivedPayment =
                                 billStatus.map(_.totalReceivedPayment).getOrElse(
                                   BigDecimal(0),
                                 ) + currentMonthPaid,
                             )

          statusInsertResult <- Tables.BillingStatus += updatedStatusRow
        } yield statusInsertResult

        ZIO
          .fromDBIO(session, { implicit ec: ExecutionContext => dbAction(ec).transactionally })
          .provideLayer(dbLayer)
          .mapError(err => DatabaseSMSError(err.getMessage))
          .flatMap {
            case r if r > 0 =>
              // Fetch the generated bill and join with house info
              ZIO.fromDBIO(
                session,
                Tables.VBilling
                  .filter(_.id === id)
                  .join(Tables.VHouse).on { case (b, h) => b.houseId === h.id }
                  .result
                  .headOption,
              )
                .provideLayer(dbLayer)
                .mapError(err => DatabaseSMSError(err.getMessage))
                .flatMap {
                  case Some((billingRow, houseRow)) =>
                    ZIO.succeed(Bills.applyRow(billingRow, houseRow, None, Seq.empty))
                  case None                         =>
                    ZIO.fail(GetHouseBillsError())
                }

            case _ => ZIO.fail(GetHouseBillsError())
          }
      }
  }

  private def fetchHousesByBlock(
    blockId: UUID,
    session: SMSSession,
  ): Task[Seq[Tables.House#TableElementType]] = {
    ZIO.fromDBIO(session, Tables.House.filter(_.blockId === blockId).result)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  private def fetchAllHouses(session: SMSSession): Task[Seq[Tables.House#TableElementType]] = {
    ZIO.fromDBIO(session, Tables.House.result)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  private def fetchAllBlocks(session: SMSSession): Task[Seq[Tables.Blocks#TableElementType]] = {
    ZIO.fromDBIO(session, Tables.Blocks.result)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  private def generateBillsForHouses(
    houses: Seq[Tables.House#TableElementType],
    description: String,
    year: Int,
    month: Int,
    session: SMSSession,
  ): Task[Seq[Bills]] = {
    ZIO.foreachPar(houses) { house =>
      val request = SimpleRequest(GenerateHouseBillsReq(
        houseId = house.id,
        description = description,
        year = year,
        month = month,
      ))
      generateBillForHouse(request, session)
    }
  }

  override def generateBillsForAllHousesInBlock(
    req: SimpleRequest[GenerateAllHousesInBlockBillsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Bills]]] = {
    for {
      houses <- fetchHousesByBlock(req.payload.blockId, session)
      bills  <- generateBillsForHouses(
                  houses,
                  req.payload.description,
                  req.payload.year,
                  req.payload.month,
                  session,
                )
      _      <- generateInvoice(req.payload.blockId, req.payload.month, req.payload.year, session)
    } yield SimpleResponse(bills)
  }

  override def generateBillsForAllHouses(
    req: SimpleRequest[GenerateAllHousesBillsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Bills]]] = {
    for {
      houses <- fetchAllHouses(session)
      bills  <- generateBillsForHouses(
                  houses,
                  req.payload.description,
                  req.payload.year,
                  req.payload.month,
                  session,
                )
      blocks <- fetchAllBlocks(session)
      _      <- ZIO.foreachParDiscard(blocks)(block =>
                  generateInvoice(block.id, req.payload.month, req.payload.year, session),
                )
    } yield SimpleResponse(bills)
  }

  override def getBillsForHouses(
    req: SimpleRequest[GetAllHousesBillsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Bills]]] =
    commonService.getBillsForHouses(req, session)

  override def getBillForHouse(
    req: SimpleRequest[GetHouseBillsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Option[Bills]]] =
    commonService.getBillForHouse(req, session)
}
