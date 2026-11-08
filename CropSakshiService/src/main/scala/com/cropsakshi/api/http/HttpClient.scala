package com.cropsakshi.api.http

import org.http4s.blaze.client.BlazeClientBuilder
import org.http4s.client.Client
import org.http4s.client.middleware.FollowRedirect
import zio._
import zio.interop.catz._
import zio.macros.accessible

@accessible
object HttpClient {
  type HttpClientService = Service

  trait Service {
    def client: Client[Task]
  }

  def clientManaged: ZIO[Any with Scope, Throwable, Client[Task]] =
    BlazeClientBuilder[Task].resource.toScopedZIO

  val make: ZLayer[Any, Throwable, HttpClientService] =
    ZLayer.scoped(clientManaged.map(x =>
      new Service {
        override def client: Client[Task] = FollowRedirect(2)(x)
      },
    ))
}
