package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PlainSql.{ given, * }
import com.cropsakshi.api.table.Tables
import io.circe.Json
import zio.*

import java.sql.{ Date, Timestamp }
import java.time.LocalDate
import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global
import scala.util.Try

/** Past-season crop records imported as extra training labels (see V202611110005__crop_record_import.sql).
  *
  * Rules: the season must already exist and have ENDED (this season's crops come from booking and inspections, and
  * mixing them in would let the model be graded on what it was trained on); the survey number must be a mapped parcel
  * in the importer's area; the crop must be in the CS_CROP dictionary. Re-importing the same survey number, season and
  * crop updates the earlier row. Nothing here creates predictions, verifications or bookings. */
trait CropRecordRepository {
  def importRows(session: CSSession, req: CropRecordImportReq): Task[CropRecordImportResult]
  def batches(session: CSSession): Task[List[CropRecordBatch]]
  def deleteBatch(session: CSSession, batchId: UUID): Task[Int]
}

object CropRecordRepository {
  val live: ZLayer[Db & ScopeRepository & AuditRepository, Nothing, CropRecordRepository] = ZLayer.fromFunction(CropRecordRepositoryImpl.apply)
  val MaxBatch      = 2000
  val MixedShare    = BigDecimal("0.75") // mirrored in MlRepository.labels: main crop must cover this share to be a label
}

final case class CropRecordRepositoryImpl(db: Db, scope: ScopeRepository, audit: AuditRepository) extends CropRecordRepository {

  private def clean(s: Option[String]): Option[String] = s.map(_.trim).filter(_.nonEmpty)
  private def syLabel(sy: String, sub: Option[String]) = sub.fold(sy)(s => s"$sy/$s")
  private val agriYearPattern = "^[0-9]{4}-[0-9]{2}$".r

  private final case class Season(id: UUID, start: LocalDate, end: LocalDate)
  private final case class Ok(row: CropRecordRow, seasonId: UUID, parcelId: UUID, cropId: UUID, sowing: Option[LocalDate])

  override def importRows(session: CSSession, req: CropRecordImportReq): Task[CropRecordImportResult] = {
    val rows    = req.rows
    val ref     = req.sourceReference.trim
    val batchId = req.batchId.getOrElse(UUID.randomUUID())
    for {
      _        <- ZIO.fail(CSError.Validation("Nothing to import")).when(rows.isEmpty)
      _        <- ZIO.fail(CSError.Validation(s"At most ${CropRecordRepository.MaxBatch} rows per call")).when(rows.size > CropRecordRepository.MaxBatch)
      _        <- ZIO.fail(CSError.Validation("Say where the records come from (e.g. 'DAO Nalgonda crop booking Kharif 2025-26, letter no. ...')",
                    Some("sourceReference"))).when(ref.length < 3 || ref.length > 200)
      today     = LocalDate.now()
      seasons  <- db.run(
                    sql"""SELECT t.code, s.agri_year, s.id, s.start_date, s.end_date FROM crop_season s
                          JOIN dict_season_type t ON t.id = s.dict_season_type_id"""
                      .as[(String, String, UUID, Date, Date)],
                  ).map(_.map { case (c, y, id, a, b) => (c.toUpperCase, y) -> Season(id, a.toLocalDate, b.toLocalDate) }.toMap)
      crops    <- db.run(sql"SELECT id, code, display_name, display_name_te FROM dict_crop WHERE active".as[(UUID, String, String, Option[String])])
                    .map(_.flatMap { case (id, code, en, te) =>
                      (List(code, en) ++ te.toList).map(_.trim.toUpperCase -> id)
                    }.toMap)
      mine     <- scope.villageIds(session)
      codes     = rows.map(_.villageCode.trim).distinct
      villages <- db.run(Tables.Village.filter(_.lgdCode inSet codes).map(v => (v.lgdCode, v.id)).result)
                    .map(_.collect { case (Some(c), id) => c -> id }.toMap)
      parcels  <- db.run(
                    sql"""SELECT village_id, upper(trim(survey_number)), upper(coalesce(trim(subdivision), '')), id,
                                 round((ST_Area(geom::geography) / 10000)::numeric, 4)
                          FROM land_parcel WHERE active AND village_id = ANY(#${uuidArray(villages.values.filter(mine.contains))})"""
                      .as[(UUID, String, String, UUID, Option[BigDecimal])],
                  ).map(_.groupBy(r => (r._1, r._2, r._3)))

      checked = rows.map { r =>
                  val sub    = clean(r.subdivision)
                  val sy     = r.surveyNumber.trim
                  val key    = (r.seasonCode.trim.toUpperCase, r.agriYear.trim)
                  val vid    = villages.get(r.villageCode.trim)
                  val sowing = clean(r.sowingDate).map(d => Try(LocalDate.parse(d)).toOption)
                  val season = seasons.get(key)
                  val found  = vid.flatMap(v => parcels.get((v, sy.toUpperCase, sub.map(_.toUpperCase).getOrElse(""))))
                  val err: Option[String] =
                    if (!agriYearPattern.matches(key._2)) Some(s"Agricultural year '${r.agriYear}' must look like 2025-26")
                    else if (season.isEmpty) Some(s"Season ${key._1} ${key._2} does not exist (create it under Seasons first)")
                    else if (!season.get.end.isBefore(today)) Some(s"Season ${key._1} ${key._2} has not ended; its crops come from booking and field inspections")
                    else if (!crops.contains(r.crop.trim.toUpperCase)) Some(s"Crop '${r.crop}' is not in the crop dictionary (add it under Administration → Dictionaries, or use its code)")
                    else if (r.areaHa.exists(a => a <= 0 || a > 1000)) Some("Area must be between 0 and 1000 ha")
                    else if (sowing.exists(_.isEmpty)) Some(s"Sowing date '${r.sowingDate.getOrElse("")}' must be yyyy-mm-dd")
                    else if (sowing.flatten.exists(d => d.isBefore(season.get.start.minusDays(30)) || d.isAfter(season.get.end)))
                      Some(s"Sowing date ${r.sowingDate.getOrElse("")} is outside ${key._1} ${key._2} (${season.get.start} – ${season.get.end})")
                    else if (clean(r.recordedByRole).exists(_.length > 40)) Some("Recorded-by role is too long (max 40 characters)")
                    else if (sy.isEmpty) Some("Survey number is missing")
                    else if (vid.isEmpty) Some(s"Village code ${r.villageCode} is not loaded (import it under Geography first)")
                    else if (!mine.contains(vid.get)) Some(s"Village code ${r.villageCode} is outside your assigned area")
                    else found match {
                      case None                    => Some(s"Survey number ${syLabel(sy, sub)} is not mapped in village ${r.villageCode}")
                      case Some(ps) if ps.size > 1 => Some(s"Survey number ${syLabel(sy, sub)} matches ${ps.size} parcels (several source versions)")
                      case _                       => None
                    }
                  err match {
                    case Some(e) => Left(FarmerProblem(r.rowNo, e))
                    case None    => Right(Ok(r, season.get.id, found.get.head._4, crops(r.crop.trim.toUpperCase), sowing.flatten))
                  }
                }
      bad      = checked.collect { case Left(p) => p }
      seen     = scala.collection.mutable.Map.empty[(UUID, UUID, UUID), Int]
      dups     = scala.collection.mutable.ListBuffer.empty[FarmerProblem]
      good     = checked.collect { case Right(o) => o }.filter { o =>
                   val k = (o.parcelId, o.seasonId, o.cropId)
                   seen.get(k) match {
                     case Some(first) => dups += FarmerProblem(o.row.rowNo, s"Repeats row $first (same survey number, season and crop)"); false
                     case None        => seen(k) = o.row.rowNo; true
                   }
                 }

      // Over-area warnings: crops recorded on one survey number add up to more than the mapped field (+10%).
      area      = parcels.values.flatten.map(p => p._4 -> p._5).toMap
      warnings  = good.groupBy(o => (o.parcelId, o.seasonId)).toList.flatMap { case ((pid, _), os) =>
                    val total = os.flatMap(_.row.areaHa).sum
                    area.get(pid).flatten.filter(m => total > m * BigDecimal("1.1")).map(m =>
                      FarmerProblem(os.head.row.rowNo, s"Sy. ${syLabel(os.head.row.surveyNumber.trim, clean(os.head.row.subdivision))}: crops total $total ha, mapped field is $m ha"),
                    )
                  }
      mixed     = good.groupBy(o => (o.parcelId, o.seasonId)).toList.collect {
                    case (_, os) if os.size > 1 && {
                          val as = os.map(_.row.areaHa)
                          as.exists(_.isEmpty) || as.flatten.max < CropRecordRepository.MixedShare * as.flatten.sum
                        } =>
                      FarmerProblem(os.head.row.rowNo, s"Sy. ${syLabel(os.head.row.surveyNumber.trim, clean(os.head.row.subdivision))} has ${os.size} crops and none covers 75% of the area: stored, but not used for training")
                  }

      res     <- if (good.isEmpty) ZIO.succeed(Vector.empty[Boolean])
                 else db.tx(for {
                   r <- DBIO.sequence(good.map { o =>
                          val sow = o.sowing.map(Date.valueOf)
                          val by  = clean(o.row.recordedByRole)
                          sql"""INSERT INTO crop_record (parcel_id, season_id, dict_crop_id, sown_area_ha, sowing_date, recorded_by_role,
                                                         source_reference, batch_id, imported_by)
                                VALUES (${o.parcelId}, ${o.seasonId}, ${o.cropId}, ${o.row.areaHa}, $sow, $by, $ref, $batchId, ${session.userRoleId})
                                ON CONFLICT (parcel_id, season_id, dict_crop_id) DO UPDATE SET
                                  sown_area_ha = excluded.sown_area_ha, sowing_date = excluded.sowing_date,
                                  recorded_by_role = excluded.recorded_by_role, source_reference = excluded.source_reference,
                                  batch_id = excluded.batch_id, imported_by = excluded.imported_by, updated_at = now()
                                RETURNING (xmax = 0)""".as[Boolean].head
                        }).map(_.toVector)
                   _ <- audit.action(session, "CROP_RECORD_IMPORT", "crop_record", Some(batchId), Json.obj(
                          "sourceReference" -> Json.fromString(ref), "rows" -> Json.fromInt(rows.size),
                          "added" -> Json.fromInt(r.count(identity)), "updated" -> Json.fromInt(r.count(!_)),
                          "skipped" -> Json.fromInt(bad.size + dups.size)))
                 } yield r)
    } yield CropRecordImportResult(batchId, res.count(identity), res.count(!_), (bad ++ dups).sortBy(_.rowNo).toList,
      (warnings ++ mixed).sortBy(_.rowNo))
  }

  override def batches(session: CSSession): Task[List[CropRecordBatch]] =
    scope.villageIds(session).flatMap { mine =>
      db.run(
        sql"""SELECT r.batch_id, max(r.source_reference), string_agg(DISTINCT t.code || ' ' || s.agri_year, ', '),
                     count(*)::int, count(DISTINCT r.parcel_id)::int, count(DISTINCT p.village_id)::int, max(u.username), min(r.created_at)
              FROM crop_record r
              JOIN land_parcel p ON p.id = r.parcel_id
              JOIN crop_season s ON s.id = r.season_id JOIN dict_season_type t ON t.id = s.dict_season_type_id
              LEFT JOIN user_role u ON u.id = r.imported_by
              WHERE p.village_id = ANY(#${uuidArray(mine)})
              GROUP BY r.batch_id ORDER BY min(r.created_at) DESC LIMIT 200"""
          .as[(UUID, String, String, Int, Int, Int, Option[String], Timestamp)],
      ).map(_.toList.map { case (b, ref, ss, n, sy, v, u, at) =>
        CropRecordBatch(b, ref, ss.split(", ").toList.sorted, n, sy, v, u, at.toInstant)
      })
    }

  override def deleteBatch(session: CSSession, batchId: UUID): Task[Int] =
    scope.villageIds(session).flatMap { mine =>
      db.tx(for {
        n <- sqlu"""DELETE FROM crop_record r USING land_parcel p
                    WHERE p.id = r.parcel_id AND r.batch_id = $batchId AND p.village_id = ANY(#${uuidArray(mine)})"""
        _ <- audit.action(session, "CROP_RECORD_WITHDRAW", "crop_record", Some(batchId), Json.obj("deleted" -> Json.fromInt(n)))
      } yield n).flatMap(n => ZIO.fail(CSError.NotFound("Upload")).when(n == 0).as(n))
    }
}
