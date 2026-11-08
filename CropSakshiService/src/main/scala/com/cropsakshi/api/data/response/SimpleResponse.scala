package com.cropsakshi.api.data.response

import io.circe.generic.JsonCodec

@JsonCodec case class SimpleResponse[A](payload: A, message: String = "")
