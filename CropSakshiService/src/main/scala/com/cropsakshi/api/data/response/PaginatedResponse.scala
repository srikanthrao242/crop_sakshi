package com.cropsakshi.api.data.response

import io.circe.generic.JsonCodec

@JsonCodec sealed case class PaginatedResponse[A](
  payload: List[A],
  totalCount: Int,
  hasNextPage: Boolean,
)

object PaginatedResponse {

  def apply[A](items: List[A], totalCount: Int, offset: Int, limit: Int): PaginatedResponse[A] =
    PaginatedResponse[A](
      items,
      totalCount,
      totalCount - (offset + limit) > 0,
    )

  def applyWithFn[A, B](
    items: List[B],
    totalCount: Int,
    offset: Int,
    limit: Int,
    fn: B => A,
  ): PaginatedResponse[A] =
    PaginatedResponse[A](
      items.map(fn),
      totalCount,
      totalCount - (offset + limit) > 0,
    )

}
