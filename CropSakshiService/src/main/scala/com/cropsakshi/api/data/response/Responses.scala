package com.cropsakshi.api.data.response

final case class SimpleResponse[A](payload: A, message: String = "")

final case class PaginatedResponse[A](payload: List[A], totalCount: Int, hasNextPage: Boolean)

object PaginatedResponse {

  def apply[A](items: Seq[A], totalCount: Int, offset: Int, limit: Int): PaginatedResponse[A] =
    PaginatedResponse(items.toList, totalCount, totalCount - (offset + limit) > 0)
}
