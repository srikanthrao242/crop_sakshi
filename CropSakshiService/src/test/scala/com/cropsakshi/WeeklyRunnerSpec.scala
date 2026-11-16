package com.cropsakshi

import com.cropsakshi.api.services.repository.WeeklyRunner
import com.cropsakshi.config.WeeklyRunConfig
import zio.test.*

import java.time.{ DayOfWeek, LocalDate, ZoneId, ZonedDateTime }
import java.util.UUID

object WeeklyRunnerSpec extends ZIOSpecDefault {
  private val ist = ZoneId.of("Asia/Kolkata")
  private val cfg = WeeklyRunConfig(enabled = true, day = DayOfWeek.MONDAY, hour = 6, zone = ist)
  private def at(d: String, h: Int, m: Int = 0) = LocalDate.parse(d).atTime(h, m).atZone(ist)

  def spec = suite("WeeklyRunner")(
    test("next run is the coming Monday 06:00 IST") {
      // 2026-11-15 is a Sunday.
      assertTrue(WeeklyRunner.nextRun(cfg, at("2026-11-15", 18)) == at("2026-11-16", 6))
    },
    test("on Monday before 06:00 it runs the same morning, after 06:00 a week later") {
      assertTrue(
        WeeklyRunner.nextRun(cfg, at("2026-11-16", 5, 59)) == at("2026-11-16", 6),
        WeeklyRunner.nextRun(cfg, at("2026-11-16", 6)) == at("2026-11-23", 6),
      )
    },
    test("a time given in another zone is converted to IST first") {
      val utcSundayNight = ZonedDateTime.of(2026, 11, 16, 0, 15, 0, 0, ZoneId.of("UTC")) // = Monday 05:45 IST
      assertTrue(WeeklyRunner.nextRun(cfg, utcSundayNight) == at("2026-11-16", 6))
    },
    test("only active seasons whose dates include the day are updated, whatever the season type") {
      val kharif = UUID.randomUUID(); val rabi = UUID.randomUUID(); val old = UUID.randomUUID(); val retired = UUID.randomUUID()
      val seasons = Seq(
        (kharif, LocalDate.parse("2026-06-01"), LocalDate.parse("2026-11-30"), true),
        (rabi, LocalDate.parse("2026-10-01"), LocalDate.parse("2027-03-31"), true),
        (old, LocalDate.parse("2023-06-01"), LocalDate.parse("2023-11-30"), true),
        (retired, LocalDate.parse("2026-10-01"), LocalDate.parse("2027-03-31"), false),
      )
      assertTrue(
        WeeklyRunner.inProgress(seasons, LocalDate.parse("2026-11-16")).toSet == Set(kharif, rabi),
        WeeklyRunner.inProgress(seasons, LocalDate.parse("2026-12-07")) == Seq(rabi),
        WeeklyRunner.inProgress(seasons, LocalDate.parse("2026-11-30")).toSet == Set(kharif, rabi), // last day counts
      )
    },
  )
}
