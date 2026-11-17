package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.{ MlRun, WeeklyRunStatus }
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.table.Tables
import com.cropsakshi.config.{ AppConfig, WeeklyRunConfig }
import zio.*

import java.time.temporal.TemporalAdjusters
import java.time.{ LocalDate, ZonedDateTime }

/** The weekly satellite update: "a crop estimate every week of the season" without anyone pressing a button.
  *
  * Every `day` at `hour` (config ml.weekly, off unless CS_ML_WEEKLY_RUN=true), each season whose dates include today
  * gets a satellite update of every village with mapped fields: new imagery, then fresh estimates. In a season's first
  * weeks those are early-season estimates (CropSakshiML early.py); later the full-season model's. Whichever season is
  * in progress is covered: Kharif from June, Rabi from October, Summer from February, with no per-season code.
  *
  * Seasons run one after another because the ML service does one job at a time; each run is audited as
  * ML_RUN_STARTED with trigger "weekly schedule" and no user, and appears on Processing jobs like any other. */
trait WeeklyRunner {
  def status: UIO[WeeklyRunStatus]
  /** Runs forever; started once by the server. */
  def loop: UIO[Nothing]
}

object WeeklyRunner {
  val live: ZLayer[AppConfig & Db & MlServiceRepository, Nothing, WeeklyRunner] =
    ZLayer.fromZIO(for {
      cfg  <- ZIO.service[AppConfig]
      db   <- ZIO.service[Db]
      ml   <- ZIO.service[MlServiceRepository]
      last <- Ref.make(Option.empty[(String, String)])
      busy <- Ref.make(false)
    } yield WeeklyRunnerImpl(cfg.ml.weekly, db, ml, last, busy))

  /** Next run strictly after `now`. */
  def nextRun(c: WeeklyRunConfig, now: ZonedDateTime): ZonedDateTime = {
    val local = now.withZoneSameInstant(c.zone)
    val today = local.toLocalDate.atTime(c.hour, 0).atZone(c.zone).`with`(TemporalAdjusters.nextOrSame(c.day))
    if (today.isAfter(local)) today else today.plusWeeks(1)
  }

  /** Seasons a weekly run updates on `day`: active and in progress (start <= day <= end). */
  def inProgress(seasons: Seq[(java.util.UUID, LocalDate, LocalDate, Boolean)], day: LocalDate): Seq[java.util.UUID] =
    seasons.collect { case (id, start, end, true) if !day.isBefore(start) && !day.isAfter(end) => id }
}

final case class WeeklyRunnerImpl(c: WeeklyRunConfig, db: Db, ml: MlServiceRepository, last: Ref[Option[(String, String)]], busy: Ref[Boolean])
    extends WeeklyRunner {

  override def status: UIO[WeeklyRunStatus] =
    (last.get <*> busy.get).map { case (l, b) =>
      WeeklyRunStatus(c.enabled, c.day.toString, c.hour, c.zone.getId,
        Option.when(c.enabled)(WeeklyRunner.nextRun(c, ZonedDateTime.now(c.zone)).toOffsetDateTime.toString),
        l.map(_._1), l.map(_._2), b)
    }

  /** Waits for the ML service's job to end (it reports RUNNING / STOPPING until then); at most 18 hours. */
  private def await(run: MlRun): Task[String] =
    ml.run(run.id).map(_.state)
      .repeat(Schedule.spaced(1.minute) *> Schedule.recurWhile[String](s => s == "RUNNING" || s == "STOPPING"))
      .timeoutFail(new RuntimeException("still running after 18 h"))(18.hours)

  private def once: UIO[Unit] =
    (for {
      _       <- busy.set(true)
      today    = LocalDate.now(c.zone)
      seasons <- db.run(Tables.CropSeason.map(s => (s.id, s.startDate, s.endDate, s.active)).result)
                   .map(rows => WeeklyRunner.inProgress(rows.map(r => (r._1, r._2.toLocalDate, r._3.toLocalDate, r._4)), today))
      results <- ZIO.foreach(seasons) { sid =>
                   ml.runSeasonSystem(sid).flatMap {
                     case Some(run) => await(run).map(state => s"$sid: $state")
                     case None      => ZIO.succeed(s"$sid: no mapped fields")
                   }.catchAll(e => ZIO.succeed(s"$sid: ${e.getMessage}"))
                 }
      summary  = if (seasons.isEmpty) "no season in progress" else results.mkString("; ")
      _       <- ZIO.logInfo(s"Weekly satellite update: $summary")
      _       <- last.set(Some(ZonedDateTime.now(c.zone).toOffsetDateTime.toString -> summary))
    } yield ()).catchAllCause(cause => ZIO.logErrorCause("Weekly satellite update failed", cause)).ensuring(busy.set(false))

  override def loop: UIO[Nothing] =
    if (!c.enabled) ZIO.logInfo("Weekly satellite update is off (CS_ML_WEEKLY_RUN=true turns it on)") *> ZIO.never
    else
      (for {
        now  <- ZIO.succeed(ZonedDateTime.now(c.zone))
        next  = WeeklyRunner.nextRun(c, now)
        _    <- ZIO.logInfo(s"Weekly satellite update: next run $next")
        _    <- ZIO.sleep(Duration.fromMillis(java.time.Duration.between(now, next).toMillis.max(1000L)))
        _    <- once
      } yield ()).forever
}
