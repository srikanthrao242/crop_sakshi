package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PlainSql.{ given, * }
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

  private type Row = (UUID, String, String, Option[String], String, Date, Date, Boolean, Boolean, Option[Timestamp], Option[Timestamp], Int, Int, Int, Int)

  private def load(session: CSSession, includeRetired: Boolean, id: Option[UUID]): Task[List[SeasonDetail]] =
    db.run(
      sql"""WITH vs AS (SELECT village_id FROM cs_user_village_ids(${session.userRoleId})),
                 area AS (SELECT count(*)::int n FROM land_parcel WHERE active AND village_id IN (SELECT village_id FROM vs)),
                 bk AS (SELECT b.season_id, count(DISTINCT b.parcel_id)::int parcels, count(DISTINCT b.farmer_id)::int farmers
                        FROM crop_booking b JOIN land_parcel lp ON lp.id = b.parcel_id
                        WHERE b.superseded_by IS NULL AND lp.village_id IN (SELECT village_id FROM vs) GROUP BY b.season_id),
                 pr AS (SELECT p.season_id, count(DISTINCT p.parcel_id)::int parcels
                        FROM crop_prediction p JOIN land_parcel lp ON lp.id = p.parcel_id
                        WHERE lp.village_id IN (SELECT village_id FROM vs) GROUP BY p.season_id)
            SELECT s.id, t.code, t.display_name, t.display_name_te, s.agri_year, s.start_date, s.end_date, s.booking_open, s.active,
                   s.booking_opened_at, s.booking_closed_at, (SELECT n FROM area), coalesce(bk.parcels, 0), coalesce(bk.farmers, 0), coalesce(pr.parcels, 0)
            FROM crop_season s
            JOIN dict_season_type t ON t.id = s.dict_season_type_id
            LEFT JOIN bk ON bk.season_id = s.id
            LEFT JOIN pr ON pr.season_id = s.id
            WHERE (s.active OR ${includeRetired}) AND (${id}::uuid IS NULL OR s.id = ${id})
            ORDER BY s.start_date DESC""".as[Row],
    ).map(_.toList.map(r =>
      SeasonDetail(r._1, r._2, r._3, r._4, r._5, r._6.toLocalDate, r._7.toLocalDate, r._8, r._9, r._10.map(_.toInstant), r._11.map(_.toInstant),
        r._12, r._13, r._14, r._15),
    ))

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
      exists <- db.run(sql"""SELECT count(*) FROM crop_season s JOIN dict_season_type t ON t.id = s.dict_season_type_id
                             WHERE t.code = ${req.seasonCode} AND s.agri_year = ${req.agriYear}""".as[Int].head)
      _      <- ZIO.fail(CSError.Conflict(s"${req.seasonCode} ${req.agriYear} already exists")).when(exists > 0)
      id      = UUID.randomUUID()
      _      <- db.tx(for {
                  typeId <- Dict.id(Dict.SeasonType, req.seasonCode)
                  _      <- sqlu"""INSERT INTO crop_season (id, dict_season_type_id, agri_year, start_date, end_date, booking_open, active, updated_at)
                                   VALUES ($id, $typeId, ${req.agriYear}, ${Date.valueOf(req.startDate)}, ${Date.valueOf(req.endDate)}, false, true, now())"""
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
      outside <- db.run(sql"""SELECT count(*)::int FROM crop_booking WHERE season_id = ${req.id} AND superseded_by IS NULL AND sowing_date IS NOT NULL
                              AND (sowing_date < ${Date.valueOf(req.startDate)} OR sowing_date > ${Date.valueOf(req.endDate)})""".as[Int].head)
      _       <- ZIO.fail(CSError.Conflict(s"$outside crop booking(s) have a sowing date outside the new dates")).when(outside > 0)
      _       <- ZIO.fail(CSError.Conflict("Close booking before retiring the season")).when(!req.active && cur.bookingOpen)
      _       <- db.tx(
                   sqlu"""UPDATE crop_season SET start_date = ${Date.valueOf(req.startDate)}, end_date = ${Date.valueOf(req.endDate)},
                            active = ${req.active}, updated_at = now() WHERE id = ${req.id}""" >>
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
               (if (req.open) sqlu"UPDATE crop_season SET booking_open = true, booking_opened_at = now(), updated_at = now() WHERE id = ${req.id}"
                else sqlu"UPDATE crop_season SET booking_open = false, booking_closed_at = now(), updated_at = now() WHERE id = ${req.id}") >>
                 audit.action(session, if (req.open) "SEASON_BOOKING_OPEN" else "SEASON_BOOKING_CLOSE", "crop_season", Some(req.id),
                   Json.obj("season" -> Json.fromString(s"${cur.seasonCode} ${cur.agriYear}"))),
             )
      out <- one(session, req.id)
    } yield out
}
