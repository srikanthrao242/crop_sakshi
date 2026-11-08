package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddExpensesReq, DeleteExpensesReq, Expenses, GetExpenses, GetExpensesByMonth, GetExpensesFilter, SMSSession, UpdateExpensesReq }
import com.sms.api.data.error.SMSError.DatabaseSMSError
import com.sms.api.data.request.{ PaginatedFilteredRequest, PaginatedRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.ExpensesRepository.{ ExpensesService, make }
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio._
import io.circe._
import io.circe.generic.JsonCodec
import io.circe.syntax._
import com.sms.api.interop.syntax._
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import zio.macros.accessible

import java.time.LocalDate
import java.util.UUID
import java.util.UUID.randomUUID
import scala.concurrent.ExecutionContext

@accessible
object ExpensesRepository {

  type ExpensesService = Service

  trait Service {

    def getExpenses(
      req: PaginatedFilteredRequest[GetExpenses, GetExpensesFilter],
      session: SMSSession,
    ): Task[PaginatedResponse[Expenses]]

    def getExpensesForMonth(
      req: SimpleRequest[GetExpensesByMonth],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Expenses]]]

    def addExpenses(
      req: SimpleRequest[AddExpensesReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Expenses]]]

    def updateExpenses(
      req: SimpleRequest[UpdateExpensesReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Expenses]]]

    def deleteExpenses(
      req: SimpleRequest[DeleteExpensesReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Expenses]]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield ExpensesRepositoryImpl(provider, database._1, config)
    }

}

case class ExpensesRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends ExpensesService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def getExpensesForMonth(
    req: SimpleRequest[GetExpensesByMonth],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Expenses]]] =
    ZIO.fromDBIO(session, Tables.VExpenses.result)
      .map(_.filter(v =>
        req.payload.month match {
          case Some(_) => v.spendDate.map(d =>
              MiscHelper.sqlDateToLocalDate(d).getMonth.getValue,
            ) == req.payload.month
          case None    => true
        },
      ))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => SimpleResponse(v.map(Expenses.applyRow)))

  override def addExpenses(
    req: SimpleRequest[AddExpensesReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Expenses]]] = {
    val id      = randomUUID()
    val payload = req.payload
    val row     = Tables.ExpensesRow(
      id = id,
      description = payload.description,
      expensesCategory = payload.expensesCategory,
      expensesType = payload.expensesType,
      appliesTo = payload.appliesTo,
      blockId = payload.blockId,
      houseId = payload.houseId,
      amount = payload.amount,
      active = payload.active,
      spendDate = MiscHelper.localDateToSqlDate(payload.spendDate),
      createdDate = MiscHelper.sqlTimestampNow(),
    )

    {
      ZIO.fromDBIO(session, Tables.Expenses += row)
        .provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))
    } *> getExpensesForMonth(
      SimpleRequest(GetExpensesByMonth(Some(payload.spendDate.getMonthValue))),
      session,
    )
  }

  override def updateExpenses(
    req: SimpleRequest[UpdateExpensesReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Expenses]]] = {
    ZIO.fromDBIO(
      session,
      Tables.Expenses
        .filter(_.id === req.payload.id)
        .map(v =>
          (
            v.description,
            v.expensesCategory,
            v.expensesType,
            v.appliesTo,
            v.blockId,
            v.houseId,
            v.amount,
            v.active,
            v.spendDate,
          ),
        )
        .update((
          req.payload.description,
          req.payload.expensesCategory,
          req.payload.expensesType,
          req.payload.appliesTo,
          req.payload.blockId,
          req.payload.houseId,
          req.payload.amount,
          req.payload.active,
          MiscHelper.localDateToDate(Some(req.payload.spendDate)).get,
        )),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getExpensesForMonth(
    SimpleRequest(GetExpensesByMonth(Some(req.payload.spendDate.getMonthValue))),
    session,
  )

  override def deleteExpenses(
    req: SimpleRequest[DeleteExpensesReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Expenses]]] = {
    ZIO.fromDBIO(session, Tables.Expenses.filter(v => v.id === req.payload.id).delete)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getExpensesForMonth(SimpleRequest(GetExpensesByMonth()), session)

  override def getExpenses(
    req: PaginatedFilteredRequest[GetExpenses, GetExpensesFilter],
    session: SMSSession,
  ): Task[PaginatedResponse[Expenses]] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          expenses <-
            Tables.VExpenses
              .filterOpt(req.filter.month)((e, f) => e.month === f.toDouble)
              .filterOpt(req.filter.year)((e, f) => e.year === f.toDouble)
              .filterOpt(req.filter.description)((e, f) =>
                e.description.toLowerCase.like(s"%${f.toLowerCase}%"),
              )
              .filterOpt(req.filter.dictExpensesCategoryTypeCode)((e, f) =>
                e.dictExpensesCategoryTypeCode.toLowerCase.like(s"%${f.toLowerCase}%"),
              )
              .filterOpt(req.filter.dictExpensesCategoryTypeDescription)((e, f) =>
                e.dictExpensesCategoryTypeDescription.toLowerCase.like(s"%${f.toLowerCase}%"),
              )
              .filterOpt(req.filter.dictExpensesCategoryTypeDisplayName)((e, f) =>
                e.dictExpensesCategoryTypeDisplayName.toLowerCase.like(s"%${f.toLowerCase}%"),
              )
              .filterOpt(req.filter.dictExpensesTypeCode)((e, f) =>
                e.dictExpensesTypeCode.toLowerCase.like(s"%${f.toLowerCase}%"),
              )
              .filterOpt(req.filter.dictExpensesTypeDescription)((e, f) =>
                e.dictExpensesTypeDescription.toLowerCase.like(s"%${f.toLowerCase}%"),
              )
              .filterOpt(req.filter.dictExpensesTypeDisplayName)((e, f) =>
                e.dictExpensesTypeDisplayName.toLowerCase.like(s"%${f.toLowerCase}%"),
              )
              .sortBy(_.spendDate)
              .drop(req.offset)
              .take(req.limit)
              .result
          count    <- Tables.VExpenses.size.result
        } yield (expenses, count)
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map {
        case (e, c) => PaginatedResponse(e.map(Expenses.applyRow).toList, c, req.offset, req.limit)
      }
  }
}
