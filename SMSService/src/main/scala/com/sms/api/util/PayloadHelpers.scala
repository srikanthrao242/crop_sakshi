package com.sms.api.util

import com.sms.api.data.error.ClientError
import com.sms.api.data.error.ClientError.mapError
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import zio._

object PayloadHelper {

  implicit class SimpleResponseMethod[R, E, A](private val f: ZIO[R, E, A]) extends AnyVal {

    def toSimpleResponse: ZIO[R, ClientError, SimpleResponse[A]] = for {
      result <- f.mapToClientError
    } yield SimpleResponse(result)
  }

  implicit class SimpleRequestMethod[R, E, A](private val f: ZIO[R, E, A]) extends AnyVal {

    def toSimpleRequest: ZIO[R, ClientError, SimpleRequest[A]] = for {
      result <- f.mapToClientError
    } yield SimpleRequest(result)
  }
}
