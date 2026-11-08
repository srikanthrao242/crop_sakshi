package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddBlockSubscriptionReq, AddHouseSubscriptionReq, AddSocietySubscriptions, AddSubscriptionReq, AddSubscriptionToAllBlocksReq, AddSubscriptionToAllHousesInBlockReq, AddSubscriptionToAllHousesInSocietyReq, DeleteBlockSubscriptionReq, DeleteHouseSubscriptionReq, DeleteSocietySubscriptions, DeleteSubscriptionsReq, FilterSubscription, GetAllSubscriptions, GetBlockSubscriptionReq, GetHouseSubscriptionReq, GetSocietySubscriptions, GetSubscriptions, MonthYear, SMSSession, Subscriptions, UpdateSubscriptionsReq }
import com.sms.api.data.error.SMSError.DatabaseSMSError
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio._
import com.sms.api.interop.syntax._
import com.sms.api.services.repository.SubscriptionRepository.SubscriptionService
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import zio.macros.accessible

import java.time.LocalDate
import java.util.UUID.randomUUID
import scala.concurrent.ExecutionContext

@accessible
object SubscriptionRepository {

  type SubscriptionService = Service

  trait Service {

    def getFilterSubscriptions(
      req: PaginatedFilteredRequest[GetAllSubscriptions, FilterSubscription],
      session: SMSSession,
    ): Task[PaginatedResponse[Subscriptions]]

    def getSubscriptionsForMonth(
      req: SimpleRequest[GetSubscriptions],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def addSubscriptions(
      req: SimpleRequest[AddSubscriptionReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def updateSubscriptions(
      req: SimpleRequest[UpdateSubscriptionsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def deleteSubscriptions(
      req: SimpleRequest[DeleteSubscriptionsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def addSubscriptionToBlock(
      req: SimpleRequest[AddBlockSubscriptionReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def addSubscriptionToAllBlock(
      req: SimpleRequest[AddSubscriptionToAllBlocksReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def addSubscriptionToAllHousesInBlock(
      req: SimpleRequest[AddSubscriptionToAllHousesInBlockReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def addSubscriptionToAllHousesInSociety(
      req: SimpleRequest[AddSubscriptionToAllHousesInSocietyReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def getSubscriptionToBlock(
      req: SimpleRequest[GetBlockSubscriptionReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def deleteSubscriptionToBlock(
      req: SimpleRequest[DeleteBlockSubscriptionReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def addSubscriptionToHouse(
      req: SimpleRequest[AddHouseSubscriptionReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def getSubscriptionToHouse(
      req: SimpleRequest[GetHouseSubscriptionReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]

    def deleteSubscriptionToHouse(
      req: SimpleRequest[DeleteHouseSubscriptionReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Subscriptions]]]
  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield SubscriptionRepositoryImpl(provider, database._1, config)
    }

}

case class SubscriptionRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends SubscriptionService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def getSubscriptionsForMonth(
    req: SimpleRequest[GetSubscriptions],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] =
    ZIO.fromDBIO(
      session,
      Tables.VSubscriptions.filter(v =>
        v.validStart <= MiscHelper.localDateToSqlDate(req.payload.date) &&
          v.validEnd >= MiscHelper.localDateToSqlDate(req.payload.date),
      )
        .sortBy(_.validStart.desc)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => SimpleResponse(v.map(Subscriptions.applyRow)))

  override def addSubscriptions(
    req: SimpleRequest[AddSubscriptionReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] = {
    val id      = randomUUID()
    val payload = req.payload
    val row     = Tables.SubscriptionsRow(
      id = id,
      displayName = payload.displayName,
      description = payload.description,
      subscriptionCategory = payload.subscriptionsCategory,
      subscriptionType = payload.subscriptionsType,
      amount = payload.amount,
      active = payload.active,
      validStart = MiscHelper.localDateToSqlDate(payload.validStart),
      validEnd = MiscHelper.localDateToSqlDate(payload.validEnd),
      createdDate = MiscHelper.sqlTimestampNow(),
    )

    {
      ZIO.fromDBIO(session, Tables.Subscriptions += row)
        .provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))
    } *> getSubscriptionsForMonth(SimpleRequest(GetSubscriptions(LocalDate.now())), session)
  }

  override def updateSubscriptions(
    req: SimpleRequest[UpdateSubscriptionsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] = {
    ZIO.fromDBIO(
      session,
      Tables.Subscriptions
        .filter(_.id === req.payload.id)
        .map(v =>
          (
            v.displayName,
            v.description,
            v.subscriptionCategory,
            v.subscriptionType,
            v.amount,
            v.active,
            v.validStart,
            v.validEnd,
          ),
        )
        .update((
          req.payload.displayName,
          req.payload.description,
          req.payload.subscriptionsCategory,
          req.payload.subscriptionsType,
          req.payload.amount,
          req.payload.active,
          MiscHelper.localDateToDate(req.payload.validStart),
          MiscHelper.localDateToDate(req.payload.validEnd),
        )),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getSubscriptionsForMonth(SimpleRequest(GetSubscriptions(LocalDate.now())), session)

  override def deleteSubscriptions(
    req: SimpleRequest[DeleteSubscriptionsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] = {
    ZIO.fromDBIO(session, Tables.VSubscriptions.filter(v => v.id === req.payload.id).delete)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getSubscriptionsForMonth(SimpleRequest(GetSubscriptions(LocalDate.now())), session)

  override def addSubscriptionToBlock(
    req: SimpleRequest[AddBlockSubscriptionReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] = {
    val row             = Tables.BlockHasSubscriptionsRow(
      subscriptionsId = req.payload.subscriptionId,
      blockId = req.payload.blockId,
      distribute = req.payload.distribute.getOrElse(false),
    )
    val addSubscription = ZIO.fromDBIO(session, Tables.BlockHasSubscriptions += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
    val subscriptions   = ZIO.fromDBIO(
      session,
      Tables.VSubscriptions
        .join(Tables.BlockHasSubscriptions)
        .on {
          case (s, bs) => s.id === bs.subscriptionsId && bs.blockId === req.payload.blockId
        }
        .map(_._1)
        .sortBy(_.validStart.desc)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => SimpleResponse(v.map(Subscriptions.applyRow)))
    for {
      _    <- addSubscription
      subs <- subscriptions
    } yield subs
  }

  override def addSubscriptionToHouse(
    req: SimpleRequest[AddHouseSubscriptionReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] = {
    val row             = Tables.HouseHasSubscriptionsRow(
      subscriptionsId = req.payload.subscriptionId,
      houseId = req.payload.houseId,
    )
    val addSubscription = ZIO.fromDBIO(session, Tables.HouseHasSubscriptions += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
    val subscriptions   = ZIO.fromDBIO(
      session,
      Tables.VSubscriptions
        .join(Tables.HouseHasSubscriptions)
        .on {
          case (s, bs) => s.id === bs.subscriptionsId && bs.houseId === req.payload.houseId
        }
        .map(_._1)
        .sortBy(_.validStart.desc)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => SimpleResponse(v.map(Subscriptions.applyRow)))
    for {
      _    <- addSubscription
      subs <- subscriptions
    } yield subs
  }

  override def deleteSubscriptionToBlock(
    req: SimpleRequest[DeleteBlockSubscriptionReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] = {
    val deleteSubscription = ZIO.fromDBIO(
      session,
      Tables.BlockHasSubscriptions.filter(v =>
        v.subscriptionsId === req.payload.subscriptionId && v.blockId === req.payload.blockId,
      ).delete,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
    val subscriptions      = ZIO.fromDBIO(
      session,
      Tables.VSubscriptions
        .join(Tables.BlockHasSubscriptions)
        .on {
          case (s, bs) => s.id === bs.subscriptionsId && bs.blockId === req.payload.blockId
        }
        .map(_._1)
        .sortBy(_.validStart.desc)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => SimpleResponse(v.map(Subscriptions.applyRow)))
    for {
      _    <- deleteSubscription
      subs <- subscriptions
    } yield subs
  }

  override def deleteSubscriptionToHouse(
    req: SimpleRequest[DeleteHouseSubscriptionReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] = {
    val deleteSubscription = ZIO.fromDBIO(
      session,
      Tables.HouseHasSubscriptions.filter(v =>
        v.subscriptionsId === req.payload.subscriptionId && v.houseId === req.payload.houseId,
      ).delete,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
    val subscriptions      = ZIO.fromDBIO(
      session,
      Tables.VSubscriptions
        .join(Tables.HouseHasSubscriptions)
        .on {
          case (s, bs) => s.id === bs.subscriptionsId && bs.houseId === req.payload.houseId
        }
        .map(_._1)
        .sortBy(_.validStart.desc)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => SimpleResponse(v.map(Subscriptions.applyRow)))
    for {
      _    <- deleteSubscription
      subs <- subscriptions
    } yield subs
  }

  override def getSubscriptionToBlock(
    req: SimpleRequest[GetBlockSubscriptionReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] = {
    val subscriptions = ZIO.fromDBIO(
      session,
      Tables.VSubscriptions
        .join(Tables.BlockHasSubscriptions)
        .on {
          case (s, bs) => s.id === bs.subscriptionsId && bs.blockId === req.payload.blockId
        }
        .map(_._1)
        .filterOpt(req.payload.subscriptionId)((sub, v) => sub.id === v)
        .sortBy(_.validStart.desc)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => SimpleResponse(v.map(Subscriptions.applyRow)))
    for {
      subs <- subscriptions
    } yield subs
  }

  override def getSubscriptionToHouse(
    req: SimpleRequest[GetHouseSubscriptionReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] = {
    val subscriptions = ZIO.fromDBIO(
      session,
      Tables.VSubscriptions
        .join(Tables.HouseHasSubscriptions)
        .on {
          case (s, bs) => s.id === bs.subscriptionsId && bs.houseId === req.payload.houseId
        }
        .map(_._1)
        .filterOpt(req.payload.subscriptionId)((sub, v) => sub.id === v)
        .sortBy(_.validStart.desc)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => SimpleResponse(v.map(Subscriptions.applyRow)))
    for {
      subs <- subscriptions
    } yield subs
  }

  override def getFilterSubscriptions(
    req: PaginatedFilteredRequest[GetAllSubscriptions, FilterSubscription],
    session: SMSSession,
  ): Task[PaginatedResponse[Subscriptions]] = {
    val monthYear = (req.filter.month, req.filter.year) match {
      case (Some(m), Some(y)) => Some(MonthYear(m, y))
      case _                  => None
    }
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          res   <-
            Tables.VSubscriptions
              .filterOpt(req.filter.id)((f, v) => f.id === v)
              .filterOpt(req.filter.active)((f, v) => f.active === v)
              .filterOpt(monthYear) {
                case (v, MonthYear(m, y)) =>
                  val month = m.toDouble
                  val year  = y.toDouble
                  (v.startYear < year || (v.startYear === year && v.startMonth <= month)) &&
                  (v.endYear > year || (v.endYear === year && v.endMonth >= month))
              }
              .filterOpt(req.filter.displayName)((f, name) =>
                f.displayName.toLowerCase.like(s"%${name.toLowerCase}%"),
              )
              .filterOpt(req.filter.subscriptionsCategoryDisplayName)((f, name) =>
                f.dictSubscriptionCategoryTypeDisplayName.toLowerCase.like(
                  s"%${name.toLowerCase}%",
                ),
              )
              .filterOpt(req.filter.subscriptionsTypeDisplayName)((f, name) =>
                f.dictSubscriptionTypeDisplayName.toLowerCase.like(s"%${name.toLowerCase}%"),
              )
              .filterOpt(req.filter.amount)((f, amount) =>
                f.amount >= amount.from && f.amount <= amount.to,
              )
              .sortBy(_.validStart.desc)
              .result
          count <- Tables.VSubscriptions.size.result
        } yield (res, count)
      },
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        {
          case (res, count) =>
            PaginatedResponse(res.map(Subscriptions.applyRow).toList, count, req.offset, req.limit)
        },
      )
  }

  override def addSubscriptionToAllBlock(
    req: SimpleRequest[AddSubscriptionToAllBlocksReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] =
    for {
      blocks: Seq[Tables.BlocksRow] <-
        ZIO.fromDBIO(session, Tables.Blocks.result).provideLayer(dbLayer)
      addSub                        <- ZIO.foreach(blocks)(b =>
                                         addSubscriptionToBlock(
                                           SimpleRequest(AddBlockSubscriptionReq(req.payload.subscriptionId, b.id)),
                                           session,
                                         ),
                                       )
    } yield SimpleResponse(addSub.flatMap(_.payload))

  override def addSubscriptionToAllHousesInBlock(
    req: SimpleRequest[AddSubscriptionToAllHousesInBlockReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] = {
    for {
      houses: Seq[Tables.HouseRow] <-
        ZIO.fromDBIO(
          session,
          Tables.House.filter(_.blockId === req.payload.blockId).result,
        ).provideLayer(dbLayer)
      addSub                       <- ZIO.foreach(houses)(h =>
                                        addSubscriptionToHouse(
                                          SimpleRequest(AddHouseSubscriptionReq(req.payload.subscriptionId, h.id)),
                                          session,
                                        ),
                                      )
    } yield SimpleResponse(addSub.flatMap(_.payload))
  }

  override def addSubscriptionToAllHousesInSociety(
    req: SimpleRequest[AddSubscriptionToAllHousesInSocietyReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Subscriptions]]] =
    for {
      houses: Seq[Tables.HouseRow] <-
        ZIO.fromDBIO(session, Tables.House.result).provideLayer(dbLayer)
      addSub                       <- ZIO.foreach(houses)(h =>
                                        addSubscriptionToHouse(
                                          SimpleRequest(AddHouseSubscriptionReq(req.payload.subscriptionId, h.id)),
                                          session,
                                        ),
                                      )
    } yield SimpleResponse(addSub.flatMap(_.payload))
}
