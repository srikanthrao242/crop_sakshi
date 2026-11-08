package com.sms.api.services.repository

import com.sms.api.data.entity.{ ChatMessageGroup, ChatMessages, FetchGroups, FetchMessagesInGroup, SMSSession, SendMessage, User }
import com.sms.api.data.error.SMSError.{ DatabaseSMSError, MessageSendFail }
import com.sms.api.data.request.{ PaginatedFilteredRequest, PaginatedRequest, SimpleRequest }
import com.sms.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.ChatRepository.ChatService
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio.{ Task, ULayer, ZIO, ZLayer }
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.table
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper

import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object ChatRepository {

  type ChatService = Service

  trait Service {

    def sendMessage(
      req: SimpleRequest[SendMessage],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def getAllGroups(
      req: SimpleRequest[FetchGroups],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[ChatMessageGroup]]]

    def fetchMessagesInGroup(
      req: PaginatedRequest[FetchMessagesInGroup],
      session: SMSSession,
    ): Task[PaginatedResponse[ChatMessages]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield ChatRepositoryImpl(provider, database._1, config)
    }

}

case class ChatRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends ChatService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def sendMessage(
    req: SimpleRequest[SendMessage],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val row = Tables.ChatMessagesRow(
      id = UUID.randomUUID(),
      senderId = req.payload.senderId,
      recipientId = req.payload.recipientId,
      groupId = req.payload.groupId,
      replyToId = req.payload.replyToId,
      content = Some(req.payload.content),
      contentType = Some(req.payload.contentType),
      timestamp = Some(MiscHelper.sqlTimestampNow()),
    )
    ZIO.fromDBIO(session, Tables.ChatMessages += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case i if i > 0 => ZIO.succeed(SimpleResponse(true))
        case _          => ZIO.fail(MessageSendFail())
      }
  }

  override def fetchMessagesInGroup(
    req: PaginatedRequest[FetchMessagesInGroup],
    session: SMSSession,
  ): Task[PaginatedResponse[ChatMessages]] = {
    val msgs = ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          group       <- Tables.ChatGroups.filter(_.id === req.payload.groupId).result.headOption
          messages    <- Tables.ChatMessages.filter(_.groupId === req.payload.groupId)
                           .drop(req.offset)
                           .take(req.limit)
                           .result
          count       <- Tables.ChatMessages.filter(_.groupId === req.payload.groupId).size.result
          attachments <- Tables.ChatAttachments.filter(_.messageId.inSet(messages.map(_.id))).result
        } yield (messages, group, attachments, count)
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
    for {
      (messages: Seq[table.Tables.ChatMessagesRow], group, attachments, count) <- msgs
      users                                                                    <-
        ZIO.foreach(messages.flatMap(v => List(v.senderId, v.recipientId).flatten).distinct) {
          ids =>
            ZIO.fromMaster(Tables.VUser.filter(_.userRoleId === ids).result)
              .map(us => us.map(User.applyWithRow))
              .provideLayer(dbLayer)
              .mapError(err => DatabaseSMSError(err.getMessage))
        }.map(_.flatten)
    } yield {
      PaginatedResponse(
        ChatMessages.apply(messages, group, attachments, users).toList,
        count,
        req.offset,
        req.limit,
      )
    }

  }

  override def getAllGroups(
    req: SimpleRequest[FetchGroups],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[ChatMessageGroup]]] =
    ZIO.fromDBIO(session, Tables.ChatGroups.result)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map(v => SimpleResponse(v.map(ChatMessageGroup.apply)))
}
