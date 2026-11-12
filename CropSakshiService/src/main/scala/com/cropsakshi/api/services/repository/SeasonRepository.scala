package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.Time.now
import io.circe.Json
import zio.*

import java.sql.{ Date, Timestamp }
import java.time.LocalDate
import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** Seasons (walkthrough step 5): the State Admin creates a season and opens / closes crop booking.
  * Farmers can book a crop only while booking is open (checked in CropRepository.book). */
trait SeasonRepository {
  def list(session: CSSession, includeRetired: Boolean): Task[List[SeasonDetail]]
  def create(session: CSSession, req: SeasonCreateReq): Task[SeasonDetail]
  def update(session: CSSession, req: SeasonUpdateReq): Task[SeasonDetail]
  def setBooking(session: CSSession, req: SeasonBookingReq): Task[SeasonDetail]
}

object SeasonRepository {
  val live: ZLayer[Db & AuditRepository, Nothing, SeasonRepository] = ZLayer.fromFunction(SeasonRepositoryImpl.apply)
  val MaxDays = 300
}

final case class SeasonRepositoryImpl(db: Db, audit: AuditRepository) extends SeasonRepository {

  private def load(session: CSSession, includeRetired: Boolean, id: Option[UUID]): Task[List[SeasonDetail]] = {
    val mine    = ScopeRepository.villageIdsOf(session.userRoleId)
    val parcels = Tables.LandParcel.filter(p => p.active && (p.villageId in mine))
    // Current bookings and predictions on survey numbers in the caller's area, counted per season.
    val booked = (Tables.CropBooking.filter(_.supersededBy.isEmpty) join Tables.LandParcel.filter(_.villageId in mine) on (_.parcelId === _.id))
      .groupBy(_._1.seasonId)
      .map { case (season, g) => (season, g.map(_._1.parcelId).countDistinct, g.map(_._1.farmerId).countDistinct) }
    val predicted = (Tables.CropPrediction join Tables.LandParcel.filter(_.villageId in mine) on (_.parcelId === _.id))
      .groupBy(_._1.seasonId)
      .map { case (season, g) => (season, g.map(_._1.parcelId).countDistinct) }
    val seasons = (Tables.CropSeason join Tables.DictSeasonType on (_.dictSeasonTypeId === _.id))
      .filter { case (s, _) => s.active || includeRetired }
      .filterOpt(id) { case ((s, _), i) => s.id === i }
      .sortBy(_._1.startDate.desc)
    db.run(for {
      area <- parcels.length.result
      bk   <- booked.result.map(_.map { case (s, p, f) => s -> (p, f) }.toMap)
      pr   <- predicted.result.map(_.toMap)
      ss   <- seasons.result
    } yield ss.toList.map { case (s, t) =>
      val (bp, bf) = bk.getOrElse(s.id, (0, 0))
      SeasonDetail(s.id, t.code, t.displayName, t.displayNameTe, s.agriYear, s.startDate.toLocalDate, s.endDate.toLocalDate, s.bookingOpen,
        s.active, s.bookingOpenedAt.map(_.toInstant), s.bookingClosedAt.map(_.toInstant), area, bp, bf, pr.getOrElse(s.id, 0))
    })
  }

  private def one(session: CSSession, id: UUID): Task[SeasonDetail] =
    load(session, includeRetired = true, Some(id)).flatMap(l => ZIO.fromOption(l.headOption).orElseFail(CSError.NotFound("Season")))

  override def list(session: CSSession, includeRetired: Boolean): Task[List[SeasonDetail]] = load(session, includeRetired, None)

  /** "2026-27": the second part is the next year. The season must start inside that agricultural year (Apr – Mar). */
  private def checkDates(agriYear: String, start: LocalDate, end: LocalDate): Task[Unit] = {
    val ok = agriYear.matches("^[0-9]{4}-[0-9]{2}$") && (agriYear.take(4).toInt + 1) % 100 == agriYear.takeRight(2).toInt
    for {
      _ <- ZIO.fail(CSError.Validation("Agricultural year must look like 2026-27", Some("agriYear"))).unless(ok)
      y  = agriYear.take(4).toInt
      _ <- ZIO.fail(CSError.Validation("The end date must be after the start date", Some("endDate"))).unless(end.isAfter(start))
      _ <- ZIO.fail(CSError.Validation(s"A season can last at most ${SeasonRepository.MaxDays} days", Some("endDate")))
             .when(java.time.temporal.ChronoUnit.DAYS.between(start, end) > SeasonRepository.MaxDays)
      _ <- ZIO.fail(CSError.Validation(s"The season must start between 1 Apr $y and 31 Mar ${y + 1} for agricultural year $agriYear", Some("startDate")))
             .when(start.isBefore(LocalDate.of(y, 4, 1)) || start.isAfter(LocalDate.of(y + 1, 3, 31)))
    } yield ()
  }

  override def create(session: CSSession, req: SeasonCreateReq): Task[SeasonDetail] =
    for {
      _      <- checkDates(req.agriYear, req.startDate, req.endDate)
      exists <- db.run((Tables.CropSeason join Tables.DictSeasonType.filter(_.code === req.seasonCode) on (_.dictSeasonTypeId === _.id))
                  .filter(_._1.agriYear === req.agriYear).length.result)
      _      <- ZIO.fail(CSError.Conflict(s"${req.seasonCode} ${req.agriYear} already exists")).when(exists > 0)
      id      = UUID.randomUUID()
      _      <- db.tx(for {
                  typeId <- Dict.id(Dict.SeasonType, req.seasonCode)
                  at      = now()
                  _      <- Tables.CropSeason += Tables.CropSeasonRow(id, typeId, req.agriYear, Date.valueOf(req.startDate), Date.valueOf(req.endDate),
                              bookingOpen = false, active = true, createdAt = at, updatedAt = Some(at))
                  _      <- audit.action(session, "SEASON_CREATE", "crop_season", Some(id), Json.obj(
                              "season" -> Json.fromString(s"${req.seasonCode} ${req.agriYear}"),
                              "from" -> Json.fromString(req.startDate.toString), "to" -> Json.fromString(req.endDate.toString)))
                } yield ())
      out    <- one(session, id)
    } yield out

  override def update(session: CSSession, req: SeasonUpdateReq): Task[SeasonDetail] =
    for {
      cur     <- one(session, req.id)
      _       <- checkDates(cur.agriYear, req.startDate, req.endDate)
      // Bookings carry a sowing date that had to fall inside the season; don't move the season away from them.
      outside <- db.run(Tables.CropBooking.filter(b => b.seasonId === req.id && b.supersededBy.isEmpty &&
                   (b.sowingDate < Date.valueOf(req.startDate) || b.sowingDate > Date.valueOf(req.endDate))).length.result)
      _       <- ZIO.fail(CSError.Conflict(s"$outside crop booking(s) have a sowing date outside the new dates")).when(outside > 0)
      _       <- ZIO.fail(CSError.Conflict("Close booking before retiring the season")).when(!req.active && cur.bookingOpen)
      _       <- db.tx(
                   Tables.CropSeason.filter(_.id === req.id).map(s => (s.startDate, s.endDate, s.active, s.updatedAt))
                     .update((Date.valueOf(req.startDate), Date.valueOf(req.endDate), req.active, Some(now()))) >>
                     audit.action(session, "SEASON_UPDATE", "crop_season", Some(req.id), Json.obj(
                       "from" -> Json.fromString(req.startDate.toString), "to" -> Json.fromString(req.endDate.toString), "active" -> Json.fromBoolean(req.active))),
                 )
      out     <- one(session, req.id)
    } yield out

  override def setBooking(session: CSSession, req: SeasonBookingReq): Task[SeasonDetail] =
    for {
      cur <- one(session, req.id)
      _   <- ZIO.fail(CSError.Conflict("This season is retired; make it active first")).when(req.open && !cur.active)
      _   <- ZIO.fail(CSError.Conflict(s"This season ended on ${cur.endDate}; booking cannot be opened")).when(req.open && cur.endDate.isBefore(LocalDate.now()))
      _   <- db.tx(
               (if (req.open) Tables.CropSeason.filter(_.id === req.id).map(s => (s.bookingOpen, s.bookingOpenedAt, s.updatedAt)).update((true, Some(now()), Some(now())))
                else Tables.CropSeason.filter(_.id === req.id).map(s => (s.bookingOpen, s.bookingClosedAt, s.updatedAt)).update((false, Some(now()), Some(now())))) >>
                 audit.action(session, if (req.open) "SEASON_BOOKING_OPEN" else "SEASON_BOOKING_CLOSE", "crop_season", Some(req.id),
                   Json.obj("season" -> Json.fromString(s"${cur.seasonCode} ${cur.agriYear}"))),
             )
      out <- one(session, req.id)
    } yield out
}
