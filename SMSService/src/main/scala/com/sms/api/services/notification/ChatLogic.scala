package com.sms.api.services.notification

import zio._
import zio.stream._
import fs2.Stream
import zio.stream.interop.fs2z.zStreamSyntax

object ChatLogic {

  // Create the WebSocket logic using ZIO and FS2 Streams
  def chatLogic(hub: Hub[String])
    : ZIO[Any, Nothing, (Stream[Task, String], Stream[Task, String])] = {

    // Receive stream (dummy example)
    val receiveStream: ZStream[Any, Throwable, String] = ZStream.empty

    // Send stream
    val sendStream: ZStream[Any, Throwable, String] =
      ZStream.fromHub(hub)

    ZIO.succeed((receiveStream.toFs2Stream, sendStream.toFs2Stream))
  }
}
