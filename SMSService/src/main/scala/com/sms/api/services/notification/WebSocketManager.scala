package com.sms.api.services.notification

import zio._
import zio.macros.accessible

import java.util.UUID

// Define WebSocket-related data structure
case class WebSocketConnection(userId: UUID, groupId: UUID, queue: Queue[String])

@accessible
object WebSocketManager {

  type WebSocketService = Service

  // Definition of WebSocketManager as a service
  trait Service {
    def addConnection(groupId: UUID, connection: WebSocketConnection): UIO[Unit]

    def removeConnection(groupId: UUID, userId: UUID): UIO[Unit]

    def broadcastToGroup(groupId: UUID, message: String): UIO[Unit]
  }

  // Live implementation of WebSocketManager
  val live: ZLayer[Any, Nothing, WebSocketService] = {
    ZLayer {
      for {
        ref <- Ref.make(Map.empty[UUID, List[WebSocketConnection]])
      } yield WebSocketManagerImpl(ref)
    }
  }
}

case class WebSocketManagerImpl(connections: Ref[Map[UUID, List[WebSocketConnection]]])
    extends WebSocketManager.Service {

  // Add a connection to the group
  override def addConnection(groupId: UUID, connection: WebSocketConnection): UIO[Unit] =
    connections.update { conns =>
      val groupConns = conns.getOrElse(groupId, List.empty)
      conns.updated(groupId, connection :: groupConns)
    }

  // Remove a connection using groupId and userId
  override def removeConnection(groupId: UUID, userId: UUID): UIO[Unit] =
    connections.update { conns =>
      conns.get(groupId) match {
        case Some(groupConns) =>
          val updatedGroupConns = groupConns.filterNot(_.userId == userId)
          if (updatedGroupConns.isEmpty) conns - groupId
          else conns.updated(groupId, updatedGroupConns)
        case None             => conns
      }
    }

  // Broadcast a message to all users in a group
  override def broadcastToGroup(groupId: UUID, message: String): UIO[Unit] =
    connections.get.flatMap { conns =>
      ZIO.foreach(conns.getOrElse(groupId, List.empty)) { connection =>
        connection.queue.offer(message).unit
      }
    }.unit
}
