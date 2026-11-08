package com.cropsakshi.api.util

import java.sql.{ Date, Timestamp }
import java.time.{ Instant, LocalDate }

object Time {
  def now(): Timestamp = Timestamp.from(Instant.now())

  extension (t: Timestamp) def instant: Instant = t.toInstant
  extension (i: Instant) def ts: Timestamp      = Timestamp.from(i)
  extension (d: Date) def local: LocalDate      = d.toLocalDate
  extension (d: LocalDate) def sql: Date        = Date.valueOf(d)
}
