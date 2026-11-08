package com.sms.api.services.repository

import HouseRepository.HouseService
import com.sms.api.data.entity.{ AddHouseReq, AddParkingSlotReq, CreateHouseSalesRequest, DeleteHousesById, DeleteParkingSlotReq, GerHousesByBlockId, GerHousesById, GerHousesBySocietyId, GerHousesByUsername, GetAllSalesFilter, GetAllSalesHistoryReq, GetAllTenantsFilter, GetAllTenantsReq, GetParkingSlotReq, House, HouseFilter, HouseSales, HouseTenants, ParkingSlots, SMSSession, UpdateHouseRentalRequest, UpdateHouseReq, UpdateHouseSalesRequest, UpdateHouseStatusReq, UpdateParkingSlotReq, UpdateParkingSlotStatusReq }
import com.sms.api.data.error.SMSError.{ DatabaseSMSError, HouseInsertUpdateFail, HouseNotExistsError, HouseSalesError, HouseTenantsUpdateError, NoParkingSlotError, ParkingSlotError }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio._
import com.sms.api.interop.syntax._
import com.sms.api.table
import com.sms.api.table.Tables
import com.sms.api.util.Constants.{ OCCUPIED_BY_OWNER_FOR_RENT, OCCUPIED_BY_OWNER_FOR_SALE, VACANT_FOR_RENT, VACANT_FOR_SALE }
import com.sms.api.util.{ Constants, MiscHelper }
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import slick.dbio.DBIOAction
import zio.macros.accessible

import java.util.UUID
import java.util.UUID.randomUUID
import scala.concurrent.{ ExecutionContext, Future }

@accessible
object HouseRepository {

  type HouseService = Service

  trait Service {

    def getFilterHouses(
      req: PaginatedFilteredRequest[GerHousesBySocietyId, HouseFilter],
      session: SMSSession,
    ): Task[PaginatedResponse[House]]

    def getHousesByUsername(
      req: SimpleRequest[GerHousesByUsername],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[House]]]

    def getHousesById(
      req: SimpleRequest[GerHousesById],
      session: SMSSession,
    ): Task[SimpleResponse[House]]

    def getHousesByBlockId(
      req: SimpleRequest[GerHousesByBlockId],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[House]]]

    def addHousesBySocietyId(
      req: SimpleRequest[AddHouseReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateHousesBySocietyId(
      req: SimpleRequest[UpdateHouseReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def deleteHousesById(
      req: SimpleRequest[DeleteHousesById],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateHouseStatus(
      req: SimpleRequest[UpdateHouseStatusReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def getAllTenantsForHouse(
      req: PaginatedFilteredRequest[GetAllTenantsReq, GetAllTenantsFilter],
      session: SMSSession,
    ): Task[PaginatedResponse[HouseTenants]]

    def updateHouseTenants(
      req: SimpleRequest[UpdateHouseRentalRequest],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def getAllSalesHistoryForHouse(
      req: PaginatedFilteredRequest[GetAllSalesHistoryReq, GetAllSalesFilter],
      session: SMSSession,
    ): Task[PaginatedResponse[HouseSales]]

    def AddHouseSalesDetails(
      req: SimpleRequest[CreateHouseSalesRequest],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def UpdateHouseSalesDetails(
      req: SimpleRequest[UpdateHouseSalesRequest],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def getAllParkingSlot(
      req: SimpleRequest[GetParkingSlotReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[ParkingSlots]]]

    def addParkingSlot(
      req: SimpleRequest[AddParkingSlotReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateParkingSlot(
      req: SimpleRequest[UpdateParkingSlotReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateParkingSlotStatus(
      req: SimpleRequest[UpdateParkingSlotStatusReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def deleteParkingSlot(
      req: SimpleRequest[DeleteParkingSlotReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield HouseRepositoryImpl(provider, database._1, config)
    }

}

case class HouseRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends HouseService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  private def applyHouseFilters(
    query: Query[Tables.VHouse, Tables.VHouseRow, Seq],
    filter: HouseFilter,
  ): Query[Tables.VHouse, Tables.VHouseRow, Seq] = {
    val baseQuery = query
      .filterOpt(filter.id)((h, v) => h.id === v)
      .filterOpt(filter.name)((h, v) => h.name === v)
      .filterOpt(filter.number)((h, v) => h.number === v)
      .filterOpt(filter.blockId)((h, v) => h.blockId === v)
      .filterOpt(filter.blockName)((h, v) => h.blockName === v)

    val userScopedQuery = (filter.occupiedByUser, filter.ownerUser) match {
      case (Some(occupiedByUser), Some(ownerUser)) =>
        baseQuery.filter(h => h.occupiedByUser === occupiedByUser || h.ownerUser === ownerUser)
      case (Some(occupiedByUser), None)            =>
        baseQuery.filter(_.occupiedByUser === occupiedByUser)
      case (None, Some(ownerUser))                 =>
        baseQuery.filter(_.ownerUser === ownerUser)
      case _                                       =>
        baseQuery
    }

    userScopedQuery.filterOpt(filter.floorNumber)((h, v) => h.floorNumber === v)
  }

  override def getFilterHouses(
    req: PaginatedFilteredRequest[GerHousesBySocietyId, HouseFilter],
    session: SMSSession,
  ): Task[PaginatedResponse[House]] = {

    val houses = ZIO.fromDBIO(
      session,
      {
        implicit ec: ExecutionContext =>
          {
            val filteredQuery = applyHouseFilters(Tables.VHouse, req.filter)
            for {
              houses <- filteredQuery
                          .sortBy(_.number)
                          .drop(req.offset)
                          .take(req.limit)
                          .result
              count  <- filteredQuery.length.result
            } yield (houses, count)
          }
      },
    ).provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

    for {
      (houseData, count) <- houses
      parking            <- ZIO.foreach(houseData) { house =>
                              getAllParkingSlot(SimpleRequest(GetParkingSlotReq(house.id.get)), session)
                                .map(_.payload)
                            }.map(_.flatten)
    } yield {
      PaginatedResponse.apply(
        houseData.map(house => House.applyRow(house, parking)).toList,
        count,
        req.offset,
        req.limit,
      )
    }
  }

  override def addHousesBySocietyId(
    req: SimpleRequest[AddHouseReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val id         = randomUUID()
    val payload    = req.payload
    val row        = Tables.HouseRow(
      id = id,
      name = payload.name,
      number = payload.number,
      houseGroup = payload.houseGroup,
      floor = payload.floor,
      area = payload.area,
      areaUnits = payload.areaUnits,
      blockId = payload.blockId,
      occupiedBy = payload.occupiedBy,
      ownerId = payload.ownerId,
      active = payload.active,
      createdDate = MiscHelper.sqlTimestampNow(),
    )
    val rowHistory = Tables.HouseOwnershipHistoryRow(
      id = MiscHelper.randomUUID,
      houseId = id,
      ownerId = payload.ownerId,
      startDate = MiscHelper.sqlTimestampNow(),
      endDate = None,
    )
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          house <- Tables.House += row
          _     <- Tables.HouseOwnershipHistory += rowHistory
        } yield house).transactionally
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows Inserted Successfully"))
        case _           => ZIO.fail(HouseInsertUpdateFail())
      }
  }

  override def updateHousesBySocietyId(
    req: SimpleRequest[UpdateHouseReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          house      <- Tables.House.filter(_.id === payload.id)
                          .map(v =>
                            (
                              v.name,
                              v.number,
                              v.houseGroup,
                              v.floor,
                              v.area,
                              v.areaUnits,
                              v.blockId,
                              v.occupiedBy,
                              v.ownerId,
                              v.active,
                            ),
                          )
                          .update((
                            payload.name,
                            payload.number,
                            payload.houseGroup,
                            payload.floor,
                            payload.area,
                            payload.areaUnits,
                            payload.blockId,
                            payload.occupiedBy,
                            payload.ownerId,
                            payload.active,
                          ))
          historyOpt <- Tables.HouseOwnershipHistory.filter(_.houseId === req.payload.id).sortBy(
                          _.startDate.desc,
                        ).result.headOption
          _          <- historyOpt match {
                          case Some(history) if history.ownerId != payload.ownerId =>
                            val rowHistory = Tables.HouseOwnershipHistoryRow(
                              id = MiscHelper.randomUUID,
                              houseId = payload.id,
                              ownerId = payload.ownerId,
                              startDate = MiscHelper.sqlTimestampNow(),
                              endDate = None,
                            )
                            for {
                              _   <- Tables.HouseOwnershipHistory.filter(_.id === history.id).map(
                                       _.endDate,
                                     ).update(Some(MiscHelper.sqlTimestampNow()))
                              add <- Tables.HouseOwnershipHistory += rowHistory
                            } yield add
                          case Some(_)                                             =>
                            Tables.HouseOwnershipHistory.filter(_.houseId === req.payload.id).sortBy(
                              _.startDate.desc,
                            ).result.headOption
                          case _                                                   =>
                            val rowHistory = Tables.HouseOwnershipHistoryRow(
                              id = MiscHelper.randomUUID,
                              houseId = payload.id,
                              ownerId = payload.ownerId,
                              startDate = MiscHelper.sqlTimestampNow(),
                              endDate = None,
                            )
                            for {
                              add <- Tables.HouseOwnershipHistory += rowHistory
                            } yield add
                        }
        } yield house).transactionally
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows updated Successfully"))
        case _           => ZIO.fail(HouseInsertUpdateFail())
      }
  }

  override def deleteHousesById(
    req: SimpleRequest[DeleteHousesById],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] =
    ZIO.fromDBIO(session, Tables.House.filter(v => v.id === req.payload.id).delete)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows deleted Successfully"))
        case _           => ZIO.fail(HouseInsertUpdateFail())
      }

  override def getHousesById(
    req: SimpleRequest[GerHousesById],
    session: SMSSession,
  ): Task[SimpleResponse[House]] =
    ZIO.fromDBIO(session, Tables.VHouse.filter(v => v.id === req.payload.id).result.headOption)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(value) => ZIO.succeed(SimpleResponse(House.applyRow(value)))
        case _           => ZIO.fail(HouseNotExistsError())
      }

  override def getHousesByBlockId(
    req: SimpleRequest[GerHousesByBlockId],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[House]]] =
    ZIO.fromDBIO(session, Tables.VHouse.filter(_.blockId === req.payload.id).result)
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        v => SimpleResponse(v.map(House.applyRow(_, Seq.empty))),
      )

  override def getHousesByUsername(
    req: SimpleRequest[GerHousesByUsername],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[House]]] = {
    ZIO.fromDBIO(
      session,
      Tables.VUser.filter(v => v.username === req.payload.username)
        .join(Tables.VHouse)
        .on {
          case (u, h) =>
            u.username === req.payload.username && (u.userRoleId === h.occupiedBy || u.userRoleId === h.ownerId)
        }
        .map(_._2)
        .result,
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        v => SimpleResponse(v.map(House.applyRow(_, Seq.empty))),
      )
  }

  override def updateHouseStatus(
    req: SimpleRequest[UpdateHouseStatusReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          status    <-
            Tables.Dictionary.filter(_.id === req.payload.dictHouseStatusId).result.headOption
          rentalRow <-
            Tables.HouseRentalDetails.filter(v =>
              v.houseId === req.payload.houseId && v.availableFrom.isDefined && v.leaseEndDate.isEmpty,
            ).sortBy(_.createdDate.desc).result.headOption
          salesRow  <- Tables.HouseSalesDetails.filter(v =>
                         v.houseId === req.payload.houseId && v.availableFrom.isDefined,
                       ).sortBy(_.createdDate.desc).result.headOption
          _         <-
            (rentalRow, salesRow, status) match {
              case (_, Some(_), Some(st))
                  if List(OCCUPIED_BY_OWNER_FOR_SALE, VACANT_FOR_SALE).contains(st.code) =>
                DBIOAction.from(Future(1))
              case (_, None, Some(st))
                  if List(OCCUPIED_BY_OWNER_FOR_SALE, VACANT_FOR_SALE).contains(st.code) =>
                val row = Tables.HouseSalesDetailsRow(
                  id = MiscHelper.randomUUID,
                  houseId = req.payload.houseId,
                  salePrice = None,
                  buyerId = None,
                  saleDate = None,
                  createdDate = MiscHelper.sqlTimestampNow(),
                  availableFrom = Some(MiscHelper.sqlTimestampNow()),
                )
                Tables.HouseSalesDetails += row
              case (Some(rentRow), _, Some(st))
                  if List(OCCUPIED_BY_OWNER_FOR_RENT, VACANT_FOR_RENT).contains(
                    st.code,
                  ) && rentRow.leaseEndDate.isDefined =>
                req.payload.houseRental match {
                  case Some(houseRental) =>
                    val row = Tables.HouseRentalDetailsRow(
                      id = MiscHelper.randomUUID,
                      houseId = req.payload.houseId,
                      rentalPrice = houseRental.rentalPrice,
                      availableFrom =
                        Some(MiscHelper.localDateToTimeStamp(houseRental.availableFrom)),
                      leaseStartDate =
                        MiscHelper.localDateToTimeStamp(houseRental.leaseStartDate),
                      leaseEndDate = MiscHelper.localDateToTimeStamp(houseRental.leaseEndDate),
                      securityDeposit = houseRental.securityDeposit,
                      tenantId = houseRental.tenantId,
                      createdDate = MiscHelper.sqlTimestampNow(),
                    )
                    Tables.HouseRentalDetails.insertOrUpdate(row)
                  case None              =>
                    DBIOAction.from(Future(1))
                }
              case (Some(rentRow), _, Some(st))
                  if List(OCCUPIED_BY_OWNER_FOR_RENT, VACANT_FOR_RENT).contains(
                    st.code,
                  ) && rentRow.leaseEndDate.isEmpty =>
                req.payload.houseRental match {
                  case Some(houseRental) =>
                    val row = Tables.HouseRentalDetailsRow(
                      id = rentRow.id,
                      houseId = req.payload.houseId,
                      rentalPrice = houseRental.rentalPrice,
                      availableFrom =
                        Some(MiscHelper.localDateToTimeStamp(houseRental.availableFrom)),
                      leaseStartDate =
                        MiscHelper.localDateToTimeStamp(houseRental.leaseStartDate),
                      leaseEndDate = None,
                      securityDeposit = houseRental.securityDeposit,
                      tenantId = houseRental.tenantId,
                      createdDate = MiscHelper.sqlTimestampNow(),
                    )
                    Tables.HouseRentalDetails.insertOrUpdate(row)
                  case None              =>
                    DBIOAction.from(Future(1))
                }
              case (_, _, Some(st))
                  if List(OCCUPIED_BY_OWNER_FOR_RENT, VACANT_FOR_RENT).contains(st.code) =>
                val row = Tables.HouseRentalDetailsRow(
                  id = MiscHelper.randomUUID,
                  houseId = req.payload.houseId,
                  rentalPrice = BigDecimal(0),
                  availableFrom = Some(MiscHelper.sqlTimestampNow()),
                  leaseStartDate = MiscHelper.sqlTimestampNow(),
                  leaseEndDate = None,
                  securityDeposit = None,
                  tenantId = None,
                  createdDate = MiscHelper.sqlTimestampNow(),
                )
                Tables.HouseRentalDetails += row
              case _ => DBIOAction.from(Future(1))
            }
          house     <- Tables.House.filter(_.id === req.payload.houseId).map(
                         _.dictHouseStatusId,
                       ).update(req.payload.dictHouseStatusId)
        } yield house).transactionally
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows updated Successfully"))
        case _           => ZIO.fail(HouseInsertUpdateFail())
      }
  }

  override def getAllTenantsForHouse(
    req: PaginatedFilteredRequest[GetAllTenantsReq, GetAllTenantsFilter],
    session: SMSSession,
  ): Task[PaginatedResponse[HouseTenants]] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          tenants <- Tables.HouseRentalDetails.filter(_.houseId === req.payload.houseId)
                       .joinLeft(Tables.UserRole).on {
                         case (h, u) => h.tenantId === u.id
                       }
                       .drop(req.offset)
                       .take(req.limit)
                       .result
          count   <- Tables.HouseRentalDetails.filter(_.houseId === req.payload.houseId).size.result
        } yield (tenants, count)
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap { case (tenants, count) =>
        ZIO.succeed(PaginatedResponse(
          tenants.map {
            case (h, u) => HouseTenants.applyRow(h, u)
          }.toList,
          count,
          req.offset,
          req.limit,
        ))
      }
  }

  override def updateHouseTenants(
    req: SimpleRequest[UpdateHouseRentalRequest],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          update <- Tables.HouseRentalDetails.filter(_.id === req.payload.id)
                      .map(v =>
                        (
                          v.tenantId,
                          v.availableFrom,
                          v.leaseStartDate,
                          v.leaseEndDate,
                          v.rentalPrice,
                          v.securityDeposit,
                        ),
                      )
                      .update((
                        req.payload.tenantId,
                        Some(MiscHelper.localDateToTimeStamp(req.payload.availableFrom)),
                        MiscHelper.localDateToTimeStamp(req.payload.leaseStartDate),
                        MiscHelper.localDateToTimeStamp(req.payload.leaseEndDate),
                        req.payload.rentalPrice,
                        req.payload.securityDeposit,
                      ))
        } yield update

      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows updated Successfully"))
        case _           => ZIO.fail(HouseTenantsUpdateError())
      }
  }

  override def AddHouseSalesDetails(
    req: SimpleRequest[CreateHouseSalesRequest],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload
    val row     = Tables.HouseSalesDetailsRow(
      id = MiscHelper.randomUUID,
      houseId = payload.houseId,
      salePrice = None,
      buyerId = payload.buyerId,
      saleDate = MiscHelper.localDateToTimeStamp(payload.saleDate),
      createdDate = MiscHelper.sqlTimestampNow(),
      availableFrom = MiscHelper.localDateToTimeStamp(payload.availableFrom),
    )
    ZIO.fromDBIO(session, Tables.HouseSalesDetails += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows updated Successfully"))
        case _           => ZIO.fail(HouseSalesError())
      }
  }

  override def UpdateHouseSalesDetails(
    req: SimpleRequest[UpdateHouseSalesRequest],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      Tables.HouseSalesDetails.filter(_.id === req.payload.id).map(v =>
        (v.availableFrom, v.saleDate, v.buyerId),
      ).update(
        MiscHelper.localDateToTimeStamp(req.payload.availableFrom),
        MiscHelper.localDateToTimeStamp(req.payload.saleDate),
        req.payload.buyerId,
      ),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows updated Successfully"))
        case _           => ZIO.fail(HouseSalesError())
      }
  }

  override def getAllSalesHistoryForHouse(
    req: PaginatedFilteredRequest[GetAllSalesHistoryReq, GetAllSalesFilter],
    session: SMSSession,
  ): Task[PaginatedResponse[HouseSales]] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          tenants <- Tables.HouseSalesDetails.filter(_.houseId === req.payload.houseId)
                       .joinLeft(Tables.UserRole).on {
                         case (h, u) => h.buyerId === u.id
                       }
                       .drop(req.offset)
                       .take(req.limit)
                       .result
          count   <- Tables.HouseSalesDetails.filter(_.houseId === req.payload.houseId).size.result
        } yield (tenants, count)
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap { case (tenants, count) =>
        ZIO.succeed(PaginatedResponse(
          tenants.map {
            case (h, u) => HouseSales.applyRow(h, u)
          }.toList,
          count,
          req.offset,
          req.limit,
        ))
      }
  }

  override def addParkingSlot(
    req: SimpleRequest[AddParkingSlotReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload
    val row     = Tables.ParkingRow(
      id = MiscHelper.randomUUID,
      houseId = payload.houseId,
      parkingSlot = payload.parkingSlot,
      parkingType = payload.parkingType,
      vehicleNumber = payload.vehicleNumber,
      ownerId = payload.ownerId.getOrElse(session.userRoleId),
      occupiedBy = payload.occupiedBy.getOrElse(session.userRoleId),
      status = Some(payload.status.getOrElse(Constants.PARKING_OCCUPIED_BY_OWNER)),
      active = Some(true),
      updatedDate = MiscHelper.sqlTimestampNow(),
      createdDate = MiscHelper.sqlTimestampNow(),
    )

    ZIO.fromDBIO(session, Tables.Parking += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows created Successfully"))
        case _           => ZIO.fail(ParkingSlotError())
      }

  }

  override def updateParkingSlot(
    req: SimpleRequest[UpdateParkingSlotReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload

    ZIO.fromDBIO(
      session,
      {
        implicit ec: ExecutionContext =>
          for {
            existing <- Tables.Parking.filter(_.id === payload.id).result.headOption
            update   <- Tables.Parking.filter(_.id === payload.id)
                          .map(v =>
                            (
                              v.ownerId,
                              v.active,
                              v.occupiedBy,
                              v.parkingSlot,
                              v.parkingType,
                              v.status,
                              v.updatedDate,
                            ),
                          )
                          .update((
                            List(
                              payload.ownerId,
                              existing.map(_.ownerId),
                            ).flatten.headOption.getOrElse(session.userRoleId),
                            Some(payload.active),
                            List(
                              payload.occupiedBy,
                              existing.map(_.occupiedBy),
                            ).flatten.headOption.getOrElse(session.userRoleId),
                            payload.parkingSlot,
                            payload.parkingType,
                            payload.status,
                            MiscHelper.sqlTimestampNow(),
                          ))
          } yield update
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows updated Successfully"))
        case _           => ZIO.fail(ParkingSlotError())
      }
  }

  override def updateParkingSlotStatus(
    req: SimpleRequest[UpdateParkingSlotStatusReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload

    ZIO.fromDBIO(
      session,
      {
        implicit ec: ExecutionContext =>
          for {
            update <- Tables.Parking.filter(_.id === payload.id)
                        .map(v => (v.status, v.updatedDate))
                        .update((Some(payload.status), MiscHelper.sqlTimestampNow()))
          } yield update
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows updated Successfully"))
        case _           => ZIO.fail(ParkingSlotError())
      }
  }

  override def deleteParkingSlot(
    req: SimpleRequest[DeleteParkingSlotReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(session, Tables.Parking.filter(_.id === req.payload.id).delete)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows deleted Successfully"))
        case _           => ZIO.fail(ParkingSlotError())
      }
  }

  override def getAllParkingSlot(
    req: SimpleRequest[GetParkingSlotReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[ParkingSlots]]] = {
    val parkingData = ZIO.fromDBIO(
      session,
      Tables.Parking
        .filter(v => v.houseId === req.payload.houseId && v.active)
        .join(Tables.DictParkingTypes)
        .join(Tables.DictParkingStatus)
        .on {
          case ((p, pt), ps) => p.status === ps.id && p.parkingType === pt.id
        }
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
    val users       = (ids: Seq[UUID]) =>
      ZIO.fromMaster(Tables.VUser.filter(_.userRoleId.inSet(ids)).result)
        .provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))

    for {
      parking   <- parkingData
      userIds    = parking.flatMap(v => Seq(v._1._1.occupiedBy, v._1._1.ownerId)).distinct
      usersData <- users(userIds)
    } yield {
      SimpleResponse(parking.map {
        case ((p, pt), ps) => ParkingSlots.applyRow(p, ps, pt, usersData)
      })
    }
  }
}
