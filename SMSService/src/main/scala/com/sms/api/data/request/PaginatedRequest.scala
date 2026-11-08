package com.sms.api.data.request

import com.sms.api.data.entity.SortRequest
import io.circe.generic.JsonCodec

@JsonCodec case class PaginatedRequest[A](
  payload: A,
  limit: Int,
  offset: Int,
  sort: Option[SortRequest],
)

@JsonCodec case class PaginatedFilteredRequest[A, B](
  payload: A,
  limit: Int,
  offset: Int,
  sort: Option[SortRequest],
  filter: B,
)
