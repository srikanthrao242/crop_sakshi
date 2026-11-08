package com.cropsakshi.api.data.request

import io.circe.Codec
import io.circe.generic.semiauto.deriveCodec

import java.util.UUID

case class LoginRequest(username: String, password: String)

object LoginRequest {
  implicit val codec: Codec[LoginRequest] = deriveCodec
}
