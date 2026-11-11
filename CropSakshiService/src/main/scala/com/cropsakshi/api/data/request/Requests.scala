package com.cropsakshi.api.data.request

// Same request envelopes as water_measure: every endpoint is POST with a JSON body.

final case class SimpleRequest[A](payload: A)

final case class SortField(field: String, direction: String)

final case class SortRequest(sorts: List[SortField])

final case class PaginatedRequest[A](payload: A, limit: Int, offset: Int, sort: Option[SortRequest])

final case class PaginatedFilteredRequest[A, B](
  payload: A,
  limit: Int,
  offset: Int,
  sort: Option[SortRequest],
  filter: B,
)

/** For endpoints that need no payload. */
final case class Empty()
