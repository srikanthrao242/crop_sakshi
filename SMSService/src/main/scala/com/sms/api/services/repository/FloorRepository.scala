package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddFloorReq, Floor, GetFloorReq, SMSSession }
import com.sms.api.data.error.SMSError.DatabaseSMSError
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.FloorRepository.FloorService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio._
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import com.sms.api.util.MiscHelper.getDbsCoreSMS

import java.util.UUID.randomUUID

@accessible
object FloorRepository {

  type FloorService = Service

  trait Service {

    def getFloors(
      req: SimpleRequest[GetFloorReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[Floor]]]

    def addFloors(
      req: SimpleRequest[AddFloorReq],
      session: SMSSession,
    ): Task[SimpleResponse[List[Floor]]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield FloorRepositoryImpl(provider, database._1, config)
    }

}

case class FloorRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends FloorService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def getFloors(
    req: SimpleRequest[GetFloorReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[Floor]]] =
    ZIO.fromDBIO(
      session,
      Tables.Floors
        .filter(v => v.active === req.payload.active)
        .filterOpt(req.payload.blockId)((f, id) => f.blockId === id)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => SimpleResponse(v.map(Floor.applyRow).toList))

  override def addFloors(
    req: SimpleRequest[AddFloorReq],
    session: SMSSession,
  ): Task[SimpleResponse[List[Floor]]] = {
    val id  = randomUUID()
    val row = Tables.FloorsRow(
      id = id,
      number = req.payload.number,
      blockId = req.payload.blockId,
      active = Some(req.payload.active),
      createdDate = MiscHelper.sqlTimestampNow(),
    )
    ZIO.fromDBIO(session, Tables.Floors += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap(_ => getFloors(SimpleRequest(GetFloorReq(Some(req.payload.blockId))), session))
  }
}
