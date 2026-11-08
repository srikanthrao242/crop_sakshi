package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddBlocksReq, AddFloorReq, AddParkingReq, AllParkingReq, BlockFilter, Blocks, BlocksBySocietyIdReq, BlocksByUsernameIdReq, DeleteBlockReq, DeleteParkingReq, Floor, ParkingCount, SMSSession, UpdateBlocksReq, UpdateParkingReq }
import com.sms.api.data.error.SMSError.{ DatabaseSMSError, ParkingSlotError }
import com.sms.api.data.request.{ PaginatedFilteredRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.BlockRepository.BlockService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio._
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.services.repository.FloorRepository.FloorService
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import com.sms.api.util.MiscHelper.getDbsCoreSMS

import java.util.UUID
import java.util.UUID.randomUUID
import scala.concurrent.ExecutionContext

@accessible
object BlockRepository {

  type BlockService = Service

  trait Service {

    def getBlocksBySociety(
      req: SimpleRequest[BlocksBySocietyIdReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Blocks]]]

    def getBlocks(
      req: PaginatedFilteredRequest[BlocksBySocietyIdReq, BlockFilter],
      session: SMSSession,
    ): ZIO[Any, DatabaseSMSError, PaginatedResponse[Blocks]]

    def getBlocksByUsername(
      req: SimpleRequest[BlocksByUsernameIdReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Blocks]]]

    def addBlocksToSociety(
      req: SimpleRequest[AddBlocksReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Blocks]]]

    def updateBlocksToSociety(
      req: SimpleRequest[UpdateBlocksReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Blocks]]]

    def deleteBlockFromSociety(
      req: SimpleRequest[DeleteBlockReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Blocks]]]

    def addParkingToBlock(
      req: SimpleRequest[AddParkingReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateParkingToBlock(
      req: SimpleRequest[UpdateParkingReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def deleteParkingToBlock(
      req: SimpleRequest[DeleteParkingReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def allParkingFromBlock(
      req: SimpleRequest[AllParkingReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[ParkingCount]]]

  }

  val make: ZLayer[
    FloorService with SMSProviderService with SMSApplicationConfigService,
    Nothing,
    Service,
  ] =
    ZLayer {
      for {
        floorService         <- ZIO.service[FloorService]
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield BlockRepositoryImpl(floorService, provider, database._1, config)
    }
}

case class BlockRepositoryImpl(
  floorService: FloorService,
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends BlockService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def getBlocksBySociety(
    req: SimpleRequest[BlocksBySocietyIdReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Blocks]]] =
    ZIO.fromDBIO(session, Tables.Blocks.result)
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        v => SimpleResponse(v.map(Blocks.applyRow)),
      )

  override def getBlocks(
    req: PaginatedFilteredRequest[BlocksBySocietyIdReq, BlockFilter],
    session: SMSSession,
  ): ZIO[Any, DatabaseSMSError, PaginatedResponse[Blocks]] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          blocks <- Tables.Blocks
                      .filterOpt(req.filter.id)((f, id) => f.id === id)
                      .filterOpt(req.filter.name)((f, name) =>
                        f.name.toLowerCase.like(s"%${name.toLowerCase}%"),
                      )
                      .sortBy(_.name.asc)
                      .drop(req.offset)
                      .take(req.limit)
                      .result
          count  <- Tables.Blocks.size.result
        } yield PaginatedResponse.apply(
          Blocks.applyRow(blocks.toList),
          count,
          req.offset,
          req.limit,
        )
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def addBlocksToSociety(
    req: SimpleRequest[AddBlocksReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Blocks]]] = {
    val id  = randomUUID()
    val row = Tables.BlocksRow(
      id = id,
      name = req.payload.name,
      numberOfHouses = req.payload.numberOfHouses,
      numberOfFloors = req.payload.numberOfFloors,
      area = req.payload.area,
      areaUnits = req.payload.areaUnits,
      active = req.payload.active,
      createdDate = req.payload.createdDate.map(MiscHelper.localDateTimeToTimeStamp).getOrElse(
        MiscHelper.sqlTimestampNow(),
      ),
    )

    val addFloors: Task[Seq[Floor]] = req.payload.numberOfFloors match {
      case Some(n) =>
        ZIO.foreach((1 to n).toList)(i =>
          floorService.addFloors(SimpleRequest(AddFloorReq(blockId = id, number = i)), session),
        ) map (_.flatMap(_.payload))
      case None    => ZIO.succeed(Seq.empty)
    }

    for {
      res <- {
               ZIO.fromDBIO(session, Tables.Blocks += row)
                 .provideLayer(dbLayer)
                 .mapError(err => DatabaseSMSError(err.getMessage))
             } *> getBlocksBySociety(SimpleRequest(BlocksBySocietyIdReq()), session)
      _   <- addFloors
    } yield res
  }

  override def updateBlocksToSociety(
    req: SimpleRequest[UpdateBlocksReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Blocks]]] = {
    val addFloors: Task[Seq[Floor]] = req.payload.numberOfFloors match {
      case Some(n) =>
        for {
          floorsResult <-
            ZIO.fromDBIO(session, Tables.Floors.filter(v => v.blockId === req.payload.id).result)
              .provideLayer(dbLayer)
              .mapError(err => DatabaseSMSError(err.getMessage))
          maxFloors     = floorsResult.maxBy(_.number)
          ite           = if (maxFloors.number < n) {
                            (maxFloors.number to n).toList match {
                              case _ :: l => l
                              case l      => l
                            }
                          };
                          else List.empty
          floors       <- ZIO.foreach(ite)(i =>
                            floorService.addFloors(
                              SimpleRequest(AddFloorReq(blockId = req.payload.id, number = i)),
                              session,
                            ),
                          ) map (_.flatMap(_.payload))
        } yield floors
      case None    => ZIO.succeed(Seq.empty)
    }

    for {
      res <- {
               ZIO.fromDBIO(
                 session,
                 Tables.Blocks.filter(v => v.id === req.payload.id)
                   .map(v =>
                     (v.name, v.areaUnits, v.area, v.numberOfFloors, v.numberOfHouses, v.active),
                   )
                   .update((
                     req.payload.name,
                     req.payload.areaUnits,
                     req.payload.area,
                     req.payload.numberOfFloors,
                     req.payload.numberOfHouses,
                     req.payload.active,
                   )),
               )
                 .provideLayer(dbLayer)
                 .mapError(err => DatabaseSMSError(err.getMessage))
             } *> getBlocksBySociety(SimpleRequest(BlocksBySocietyIdReq()), session)
      _   <- addFloors
    } yield res

  }

  override def deleteBlockFromSociety(
    req: SimpleRequest[DeleteBlockReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Blocks]]] = {
    ZIO.fromDBIO(session, Tables.Blocks.filter(v => v.id === req.payload.id).delete)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  } *> getBlocksBySociety(SimpleRequest(BlocksBySocietyIdReq()), session)

  override def getBlocksByUsername(
    req: SimpleRequest[BlocksByUsernameIdReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Blocks]]] = {
    ZIO.fromDBIO(
      session,
      Tables.Blocks
        .join(Tables.House)
        .on {
          case (b, h) => b.id === h.blockId
        }
        .join(Tables.VUser)
        .on {
          case ((b, h), u) =>
            b.id === h.blockId && u.username === req.payload.username && (u.userRoleId === h.ownerId || u.userRoleId === h.occupiedBy)
        }
        .map(_._1._1)
        .result,
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        v => SimpleResponse(v.map(Blocks.applyRow)),
      )
  }

  private def getCurrentParkingCount(
    parkingType: UUID,
    session: SMSSession,
  ): ZIO[Any, DatabaseSMSError, Int] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          count <- Tables.Blocks.filter(_.active)
                     .join(Tables.Parking.filter(v => v.active && v.parkingType === parkingType))
                     .join(Tables.House.filter(_.active))
                     .on {
                       case ((b, p), h) => b.id === h.id && p.houseId === h.id
                     }.size.result
        } yield count
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def addParkingToBlock(
    req: SimpleRequest[AddParkingReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val row = Tables.BlockHasParkingRow(
      id = MiscHelper.randomUUID,
      parkingType = req.payload.dictParkingType,
      numberOfParking = req.payload.numberOfParking,
      blockId = req.payload.blockId,
      active = true,
      updatedDate = MiscHelper.sqlTimestampNow(),
      createdDate = MiscHelper.sqlTimestampNow(),
    )

    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          isExist <-
            Tables.BlockHasParking.filter(v =>
              v.blockId === req.payload.blockId && v.parkingType === req.payload.dictParkingType,
            ).result.headOption
          update  <- isExist match {
                       case Some(_) => Tables.BlockHasParking.filter(v =>
                           v.blockId === req.payload.blockId && v.parkingType === req.payload.dictParkingType,
                         )
                           .map(v => v.numberOfParking).update(req.payload.numberOfParking)
                       case None    => Tables.BlockHasParking += row
                     }
        } yield update
      },
    ).provideLayer(dbLayer).mapBoth(
      err => DatabaseSMSError(err.getMessage),
      {
        case v if v > 0 => SimpleResponse(true)
        case _          => throw ParkingSlotError()
      },
    )
  }

  override def updateParkingToBlock(
    req: SimpleRequest[UpdateParkingReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val updateData = ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          update <- Tables.BlockHasParking.filter(v => v.id === req.payload.id)
                      .map(v => v.numberOfParking).update(req.payload.numberOfParking)
        } yield update
      },
    ).provideLayer(dbLayer).mapBoth(
      err => DatabaseSMSError(err.getMessage),
      {
        case v if v > 0 => SimpleResponse(true)
        case _          => throw ParkingSlotError()
      },
    )
    for {
      count: Int <- getCurrentParkingCount(req.payload.dictParkingType, session)
      update     <- if (count <= req.payload.numberOfParking) {
                      ZIO.fail(ParkingSlotError())
                    } else updateData
    } yield update

  }

  override def deleteParkingToBlock(
    req: SimpleRequest[DeleteParkingReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val deleteData = ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          delete <- Tables.BlockHasParking.filter(v => v.id === req.payload.id).delete
        } yield delete
      },
    ).provideLayer(dbLayer).mapBoth(
      err => DatabaseSMSError(err.getMessage),
      {
        case v if v > 0 => SimpleResponse(true)
        case _          => throw ParkingSlotError()
      },
    )
    for {
      count: Int <- getCurrentParkingCount(req.payload.dictParkingType, session)
      delete     <- if (count > 0) {
                      ZIO.fail(ParkingSlotError())
                    } else deleteData
    } yield delete
  }

  override def allParkingFromBlock(
    req: SimpleRequest[AllParkingReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[ParkingCount]]] = {
    ZIO.fromDBIO(
      session,
      Tables.BlockHasParking
        .filter(v => v.blockId === req.payload.blockId && v.active)
        .join(Tables.DictParkingTypes)
        .on {
          case (bp, p) => bp.parkingType === p.id
        }.result,
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        {
          case rows if rows.nonEmpty =>
            SimpleResponse(rows.map { case (bp, p) =>
              ParkingCount(
                id = bp.id,
                blockId = bp.blockId,
                numberOfParking = bp.numberOfParking,
                dictParkingType = bp.parkingType,
                dictParkingTypeDisplayName = p.displayName,
              )
            })
          case _                     => throw ParkingSlotError()
        },
      )
  }
}
