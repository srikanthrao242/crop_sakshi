package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.util.Time
import com.cropsakshi.api.table.Tables
import io.circe.Json
import zio.*

import java.sql.Date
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
                    (Tables.CropSeason join Tables.DictSeasonType on (_.dictSeasonTypeId === _.id))
                      .map { case (s, t) => (t.code, s.agriYear, s.id, s.startDate, s.endDate) }.result,
                  ).map(_.map { case (c, y, id, a, b) => (c.toUpperCase, y) -> Season(id, a.toLocalDate, b.toLocalDate) }.toMap)
      crops    <- db.run(ParcelRepository.cropIdsByName)
      mine     <- scope.villageIds(session)
      codes     = rows.map(_.villageCode.trim).distinct
      villages <- db.run(Tables.Village.filter(_.lgdCode inSet codes).map(v => (v.lgdCode, v.id)).result)
                    .map(_.collect { case (Some(c), id) => c -> id }.toMap)
      parcels  <- db.run(ParcelRepository.matchKeys(villages.values.filter(mine.contains)))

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
                          // One record per survey number, season and crop: a later file replaces it. Returns true when added.
                          val same = Tables.CropRecord.filter(c => c.parcelId === o.parcelId && c.seasonId === o.seasonId && c.dictCropId === o.cropId)
                          same.exists.result.flatMap {
                            case true  => same.map(c => (c.sownAreaHa, c.sowingDate, c.recordedByRole, c.sourceReference, c.batchId, c.importedBy, c.updatedAt))
                                            .update((o.row.areaHa, sow, by, ref, batchId, session.userRoleId, Some(Time.now()))).map(_ => false)
                            case false => (Tables.CropRecord += Tables.CropRecordRow(UUID.randomUUID(), o.parcelId, o.seasonId, o.cropId, o.row.areaHa,
                                            sow, by, ref, batchId, session.userRoleId, Time.now())).map(_ => true)
                          }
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
        for {
          batches <- (Tables.CropRecord join Tables.LandParcel.filter(_.villageId inSet mine) on (_.parcelId === _.id))
                       .groupBy(_._1.batchId)
                       .map { case (b, g) =>
                         (b, g.map(_._1.sourceReference).max, g.length, g.map(_._1.parcelId).countDistinct, g.map(_._2.villageId).countDistinct,
                          g.map(_._1.createdAt).min)
                       }
                       .sortBy(_._6.desc).take(200).result
          ids      = batches.map(_._1)
          seasons <- (for {
                       r <- Tables.CropRecord if r.batchId inSet ids
                       s <- Tables.CropSeason if s.id === r.seasonId
                       t <- Tables.DictSeasonType if t.id === s.dictSeasonTypeId
                     } yield (r.batchId, t.code, s.agriYear)).distinct.result
          users   <- (Tables.CropRecord.filter(_.batchId inSet ids) join Tables.UserRole on (_.importedBy === _.id))
                       .map { case (r, u) => (r.batchId, u.username) }.distinct.result.map(_.toMap)
        } yield batches.toList.map { case (b, ref, n, sy, v, at) =>
          CropRecordBatch(b, ref.getOrElse(""), seasons.collect { case (`b`, c, y) => s"$c $y" }.toList.sorted, n, sy, v,
            users.get(b), at.map(_.toInstant).getOrElse(java.time.Instant.EPOCH))
        },
      )
    }

  override def deleteBatch(session: CSSession, batchId: UUID): Task[Int] =
    scope.villageIds(session).flatMap { mine =>
      db.tx(for {
        n <- Tables.CropRecord
               .filter(r => r.batchId === batchId && r.parcelId.in(Tables.LandParcel.filter(_.villageId inSet mine).map(_.id)))
               .delete
        _ <- audit.action(session, "CROP_RECORD_WITHDRAW", "crop_record", Some(batchId), Json.obj("deleted" -> Json.fromInt(n)))
      } yield n).flatMap(n => ZIO.fail(CSError.NotFound("Upload")).when(n == 0).as(n))
    }
}
