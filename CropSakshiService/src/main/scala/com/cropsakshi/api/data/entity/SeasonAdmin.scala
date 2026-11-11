package com.cropsakshi.api.data.entity

import java.time.{ Instant, LocalDate }
import java.util.UUID

/** A season with booking progress inside the caller's area (walkthrough step 5). */
final case class SeasonDetail(
  id: UUID,
  seasonCode: String,
  seasonName: String,
  seasonNameTe: Option[String],
  agriYear: String,
  startDate: LocalDate,
  endDate: LocalDate,
  bookingOpen: Boolean,
  active: Boolean,
  bookingOpenedAt: Option[Instant],
  bookingClosedAt: Option[Instant],
  parcelsInArea: Int,
  parcelsBooked: Int,
  farmersBooked: Int,
  parcelsPredicted: Int,
)
final case class SeasonCreateReq(seasonCode: String, agriYear: String, startDate: LocalDate, endDate: LocalDate)
final case class SeasonUpdateReq(id: UUID, startDate: LocalDate, endDate: LocalDate, active: Boolean)
final case class SeasonBookingReq(id: UUID, open: Boolean)
