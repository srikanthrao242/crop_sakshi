package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.util.Time.now
import org.locationtech.jts.geom.Geometry
import io.circe.Json
import io.circe.parser.parse
import zio.*

import java.sql.Timestamp
import java.time.Instant
import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** Data the geo/ML service reads and writes: parcels, scenes, parcel features, labels, model versions, jobs. */
trait MlRepository {
  def parcels(session: CSSession, req: MlParcelReq): Task[List[MlParcel]]
  def upsertObservation(session: CSSession, req: ObservationUpsert): Task[UUID]
  def writeFeatures(session: CSSession, rows: List[FeatureWrite]): Task[FeatureWriteResult]
  def series(session: CSSession, req: FeatureSeriesReq): Task[List[FeaturePoint]]
  def writeStress(session: CSSession, rows: List[StressWrite]): Task[Int]
  def writeAreaStress(session: CSSession, rows: List[AreaStressWrite]): Task[Int]
  def labels(session: CSSession, req: LabelReq): Task[List[TrainingLabel]]
  def sowing(session: CSSession, req: SowingReq): Task[List[SowingDate]]
  def readiness(session: CSSession, req: LabelReq): Task[TrainingReadiness]
  def registerModel(session: CSSession, req: ModelRegister): Task[ModelVersionDto]
  def startJob(session: CSSession, req: JobStart): Task[JobDto]
  def finishJob(session: CSSession, req: JobFinish): Task[JobDto]
  def jobs(req: JobListReq): Task[List[JobDto]]
}

object MlRepository {
  val live: ZLayer[Db & ScopeRepository & AuditRepository, Nothing, MlRepository] = ZLayer.fromFunction(MlRepositoryImpl.apply)

  val MaxFeatureBatch = 5000
  val MaxSeriesParcels = 2000
  // Mirror of phenology.HISTORY_DAYS: how far before the season start the ML service may read imagery (previous season).
  val HistoryDays      = 180
  val DefaultHistory   = 30

  // Mirror of train.py (MIN_PER_CLASS, MIN_VILLAGES, RELEASE_MACRO_F1, RELEASE_MIN_RECALL).
  val MinPerCrop       = 15
  val MinVillages      = 3
  val ReleaseMacroF1   = BigDecimal("0.80")
  val ReleaseMinRecall = BigDecimal("0.60")
}

final case class MlRepositoryImpl(db: Db, scope: ScopeRepository, audit: AuditRepository) extends MlRepository {

  private def json(s: Option[String]): Option[Json] = s.flatMap(parse(_).toOption)
  private def inst(t: Timestamp): Instant          = t.toInstant

  /** Fails unless every parcel lies in a village the caller can access. */
  private def requireParcels(session: CSSession, ids: Set[UUID]): Task[Unit] =
    if (ids.isEmpty) ZIO.unit
    else
      scope.villageIds(session).flatMap { villages =>
        db.run(Tables.LandParcel.filter(p => p.id.inSet(ids) && p.villageId.inSet(villages)).length.result).flatMap { n =>
          ZIO.fail(CSError.OutOfScope("Parcel")).when(n != ids.size).unit
        }
      }

  override def parcels(session: CSSession, req: MlParcelReq): Task[List[MlParcel]] =
    scope.villageIds(session).flatMap { mine =>
      val wanted = req.villageIds.fold(mine)(_.toSet intersect mine)
      db.run(
        Tables.VLandParcel.filter(_.villageId inSet wanted).sortBy(_.surveyNumber)
          .map(p => (p.id, p.villageId, p.surveyNumber, p.areaHa, p.isDemo, p.geojson)).result,
      ).map(_.toList.collect { case (Some(id), Some(v), Some(sn), area, demo, g) =>
        MlParcel(id, v, sn, area, demo.getOrElse(false), json(g).getOrElse(Json.Null))
      })
    }

  /** One row per scene: a re-run updates processed_at / cloud cover and keeps the old metadata when none is sent. */
  override def upsertObservation(session: CSSession, r: ObservationUpsert): Task[UUID] =
    for {
      _  <- ZIO.fail(CSError.Validation("sceneId is required", Some("sceneId"))).when(r.sceneId.isBlank || r.sceneId.length > 200)
      _  <- ZIO.fail(CSError.Validation("cloudCoverPct must be 0-100", Some("cloudCoverPct"))).when(r.cloudCoverPct.exists(c => c < 0 || c > 100))
      at  = Timestamp.from(r.acquiredAt)
      id <- db.tx(for {
              src       <- Dict.id(Dict.SatelliteSource, r.sourceCode)
              // GeoJSON -> MultiPolygon in EPSG:4326, done by PostGIS (ST_Multi(ST_SetSRID(ST_GeomFromGeoJSON(..), 4326))).
              footprint <- r.footprint.fold(DBIO.successful(Option.empty[Geometry])) { fp =>
                             Query(geomFromGeoJSON[String, Geometry](fp.noSpaces.bind).setSRID(4326).multi).result.head.map(Some(_))
                           }
              existing  <- Tables.SatelliteObservation.filter(_.sceneId === r.sceneId).result.headOption
              id        <- existing match {
                             case Some(o) =>
                               Tables.SatelliteObservation.filter(_.id === o.id).map(x => (x.processedAt, x.cloudCoverPct, x.metadata))
                                 .update((Some(now()), r.cloudCoverPct, r.metadata.orElse(o.metadata))).map(_ => o.id)
                             case None    =>
                               val id = UUID.randomUUID()
                               (Tables.SatelliteObservation += Tables.SatelliteObservationRow(id, src, r.sceneId, at, Some(now()), r.cloudCoverPct,
                                 footprint, r.assetUri, r.metadata, now())).map(_ => id)
                           }
            } yield id)
    } yield id

  override def writeFeatures(session: CSSession, rows: List[FeatureWrite]): Task[FeatureWriteResult] =
    for {
      _ <- ZIO.fail(CSError.Validation(s"At most ${MlRepository.MaxFeatureBatch} features per call")).when(rows.size > MlRepository.MaxFeatureBatch)
      _ <- ZIO.foreachDiscard(rows) { f =>
             val idx = List(f.ndviMean, f.ndviMedian, f.ndviP10, f.ndviP90, f.ndwiMean, f.eviMean).flatten
             ZIO.fail(CSError.Validation("validPixels must be >= 0", Some("validPixels"))).when(f.validPixels < 0) *>
               ZIO.fail(CSError.Validation("Index values must be within [-1, 1]", Some("ndvi"))).when(idx.exists(v => v < -1 || v > 1)) *>
               ZIO.fail(CSError.Validation("cloudFraction must be within [0, 1]", Some("cloudFraction"))).when(f.cloudFraction.exists(c => c < 0 || c > 1)) *>
               ZIO.fail(CSError.Validation("Backscatter must be within [-60, 20] dB", Some("vvMeanDb")))
                 .when(List(f.vvMeanDb, f.vhMeanDb).flatten.exists(v => v < -60 || v > 20))
           }
      _ <- requireParcels(session, rows.map(_.parcelId).toSet)
      // One row per parcel and scene: re-processing a scene replaces the numbers (created_at stays).
      n <- db.tx(DBIO.sequence(rows.map { f =>
             val row  = Tables.ParcelFeatureRow(UUID.randomUUID(), f.parcelId, f.observationId, f.validPixels, f.interiorPixels, f.cloudFraction,
               f.ndviMean, f.ndviMedian, f.ndviP10, f.ndviP90, f.ndviStd, f.ndwiMean, f.eviMean, f.vvMeanDb, f.vhMeanDb, f.extra, f.qualityOk, now())
             val same = Tables.ParcelFeature.filter(x => x.parcelId === f.parcelId && x.observationId === f.observationId)
             same.result.headOption.flatMap {
               case Some(old) => same.update(row.copy(id = old.id, createdAt = old.createdAt))
               case None      => Tables.ParcelFeature += row
             }
           }))
    } yield FeatureWriteResult(n.sum)

  /** Feature time series within the season window (plus 30 days before sowing for the pre-season baseline). */
  override def series(session: CSSession, req: FeatureSeriesReq): Task[List[FeaturePoint]] =
    for {
      _      <- ZIO.fail(CSError.Validation(s"At most ${MlRepository.MaxSeriesParcels} parcels per call")).when(req.parcelIds.size > MlRepository.MaxSeriesParcels)
      _      <- ZIO.fail(CSError.Validation(s"historyDays must be 0-${MlRepository.HistoryDays}"))
                  .when(req.historyDays.exists(d => d < 0 || d > MlRepository.HistoryDays))
      _      <- requireParcels(session, req.parcelIds.toSet)
      season <- db.run(Tables.CropSeason.filter(_.id === req.seasonId).map(s => (s.startDate, s.endDate)).result.headOption)
      rows   <- season.fold(ZIO.succeed(Seq.empty)) { case (start, end) =>
                  val back = req.historyDays.getOrElse(MlRepository.DefaultHistory).toLong
                  val from = Timestamp.valueOf(start.toLocalDate.minusDays(back).atStartOfDay)
                  val to   = Timestamp.valueOf(end.toLocalDate.plusDays(1).atStartOfDay)
                  db.run((for {
                    f   <- Tables.ParcelFeature if f.parcelId inSet req.parcelIds
                    o   <- Tables.SatelliteObservation if o.id === f.observationId && o.acquiredAt >= from && o.acquiredAt < to
                    src <- Tables.DictSatelliteSource if src.id === o.dictSatelliteSourceId
                  } yield (f, o.sceneId, o.acquiredAt, src.code)).sortBy(r => (r._1.parcelId, r._3)).result)
                }
    } yield rows.toList.map { case (f, scene, at, src) =>
      FeaturePoint(f.parcelId, f.observationId, scene, at.toInstant, src, f.validPixels, f.interiorPixels, f.cloudFraction, f.ndviMedian,
        f.ndviMean, f.ndwiMean, f.eviMean, f.extra, f.qualityOk, f.vvMeanDb, f.vhMeanDb)
    }

  /** New alerts start as NEW on the Crop stress page; a repeat of the same field, image and metric is ignored. */
  override def writeStress(session: CSSession, rows: List[StressWrite]): Task[Int] =
    for {
      _ <- ZIO.fail(CSError.Validation(s"At most ${MlRepository.MaxFeatureBatch} alerts per call")).when(rows.size > MlRepository.MaxFeatureBatch)
      _ <- ZIO.fail(CSError.Validation("metric must be 1-40 characters")).when(rows.exists(r => r.metric.isBlank || r.metric.length > 40))
      _ <- requireParcels(session, rows.map(_.parcelId).toSet)
      n <- db.tx(for {
             st   <- Dict.id(Dict.AlertStatus, "NEW")
             demo <- Tables.VLandParcel.filter(_.id inSet rows.map(_.parcelId)).map(p => (p.id, p.isDemo)).result
                       .map(_.collect { case (Some(id), d) => id -> d.getOrElse(false) }.toMap)
             ns   <- DBIO.sequence(rows.map { r =>
                       val seen = Tables.CropStressAlert.filter(a => a.parcelId === r.parcelId && a.seasonId === r.seasonId &&
                         a.observationId === r.observationId && a.metric === r.metric).exists.result
                       seen.flatMap {
                         case true  => DBIO.successful(0)
                         case false => Tables.CropStressAlert += Tables.CropStressAlertRow(UUID.randomUUID(), r.parcelId, r.seasonId,
                                         Some(r.observationId), r.metric, r.observedValue, r.expectedValue, r.zScore, r.comparisonBasis.map(_.take(300)),
                                         st, None, demo.getOrElse(r.parcelId, false), now())
                       }
                     })
           } yield ns.sum)
    } yield n

  /** Area-wide drops start as NEW; a repeat of the same village, crop and image date is ignored (as is an unknown crop). */
  override def writeAreaStress(session: CSSession, rows: List[AreaStressWrite]): Task[Int] =
    for {
      _       <- ZIO.fail(CSError.Validation(s"At most ${MlRepository.MaxFeatureBatch} alerts per call")).when(rows.size > MlRepository.MaxFeatureBatch)
      _       <- ZIO.fail(CSError.Validation("observedOn must be yyyy-mm-dd")).when(rows.exists(r => !r.observedOn.matches("\\d{4}-\\d{2}-\\d{2}")))
      _       <- ZIO.fail(CSError.Validation("fieldsDropped must be between 0 and fieldsSeen"))
                   .when(rows.exists(r => r.fieldsSeen <= 0 || r.fieldsDropped < 0 || r.fieldsDropped > r.fieldsSeen))
      mine    <- scope.villageIds(session)
      _       <- ZIO.fail(CSError.OutOfScope("Village")).when(rows.exists(r => !mine.contains(r.villageId)))
      n       <- db.tx(for {
                   st    <- Dict.id(Dict.AlertStatus, "NEW")
                   crops <- Tables.DictCrop.filter(_.code inSet rows.map(_.cropCode)).map(c => (c.code, c.id)).result.map(_.toMap)
                   ns    <- DBIO.sequence(rows.flatMap(r => crops.get(r.cropCode).map(r -> _)).map { case (r, crop) =>
                              val on = java.sql.Date.valueOf(r.observedOn)
                              Tables.CropAreaAlert.filter(a => a.villageId === r.villageId && a.seasonId === r.seasonId &&
                                a.dictCropId === crop && a.observedOn === on).exists.result.flatMap {
                                case true  => DBIO.successful(0)
                                case false => Tables.CropAreaAlert += Tables.CropAreaAlertRow(UUID.randomUUID(), r.villageId, r.seasonId, crop, on,
                                                r.fieldsSeen, r.fieldsDropped, r.medianBefore, r.medianNow, r.comparisonBasis.map(_.take(300)), st,
                                                createdAt = now())
                              }
                            })
                 } yield ns.sum)
    } yield n

  /** Latest decision per parcel and season, preferring supervisor > officer > past record > farmer; farmer evidence only
    * when the farmer CONFIRMED the estimate. A past record counts only when its main crop covers >= 75% of the recorded
    * area (CropRecordRepository.MixedShare), else the field was mixed. */
  override def labels(session: CSSession, req: LabelReq): Task[List[TrainingLabel]] =
    scope.villageIds(session).flatMap { villages =>
      val sources = if (req.includeFarmerConfirmed.getOrElse(false)) Seq("SUPERVISOR", "FIELD_OFFICER", "FARMER") else Seq("SUPERVISOR", "FIELD_OFFICER")
      val fields  = Tables.LandParcel.filter(p => p.active && p.villageId.inSet(villages))
      val evidence = for {
        cv <- Tables.CropVerification.filterOpt(req.seasonIds)(_.seasonId inSet _)
        es <- Tables.DictEvidenceSource if es.id === cv.dictEvidenceSourceId && es.code.inSet(sources)
        dd <- Tables.DictVerificationDecision if dd.id === cv.dictVerificationDecisionId && (es.code =!= "FARMER" || dd.code === "CONFIRMED")
        c  <- Tables.DictCrop if c.id === cv.dictCropId
        p  <- fields if p.id === cv.parcelId
      } yield (cv.parcelId, p.villageId, cv.seasonId, c.code, es.code, cv.createdAt)
      val records = for {
        r <- Tables.CropRecord.filterOpt(req.seasonIds)(_.seasonId inSet _)
        c <- Tables.DictCrop if c.id === r.dictCropId
        p <- fields if p.id === r.parcelId
      } yield (r.parcelId, p.villageId, r.seasonId, c.code, r.sownAreaHa, r.createdAt)
      def rank(src: String) = src match { case "SUPERVISOR" => 0; case "FIELD_OFFICER" => 1; case "RECORD" => 2; case _ => 3 }
      db.run(for {
        ev  <- evidence.result
        rec <- if (req.includeRecords.getOrElse(false)) records.result else DBIO.successful(Seq.empty)
        mnd <- Tables.Village.filter(_.id.inSet((ev.map(_._2) ++ rec.map(_._2)).toSet)).map(v => (v.id, v.mandalId)).result
      } yield (ev, rec, mnd.toMap)).map { case (ev, rec, mandalOf) =>
        val fromRecords = rec.groupBy(r => (r._1, r._3)).values.flatMap { rs =>
          val main  = rs.sortBy(r => (r._5.map(-_), r._4)).head // largest recorded area first (unknown area last), then crop code
          val areas = rs.flatMap(_._5)
          val ok    = rs.size == 1 || (areas.size == rs.size && main._5.exists(_ >= CropRecordRepository.MixedShare * areas.sum))
          Option.when(ok)((main._1, main._2, main._3, main._4, "RECORD", main._6))
        }
        (ev ++ fromRecords).groupBy(e => (e._1, e._3)).values
          .map(_.minBy(e => (rank(e._5), -e._6.getTime)))
          .toList.sortBy(e => (e._1.toString, e._3.toString))
          .map { case (parcel, village, season, crop, src, _) => TrainingLabel(parcel, village, season, crop, src, mandalOf.get(village)) }
      }
    }

  override def sowing(session: CSSession, req: SowingReq): Task[List[SowingDate]] =
    for {
      _    <- ZIO.fail(CSError.Validation(s"At most ${MlRepository.MaxSeriesParcels} parcels per call")).when(req.parcelIds.size > MlRepository.MaxSeriesParcels)
      _    <- requireParcels(session, req.parcelIds.toSet)
      rows <- db.run(for {
                booked <- Tables.CropBooking
                            .filter(b => b.parcelId.inSet(req.parcelIds) && b.seasonId.inSet(req.seasonIds) && b.supersededBy.isEmpty && b.sowingDate.isDefined)
                            .map(b => (b.parcelId, b.seasonId, b.sowingDate))
                            .result
                records <- Tables.CropRecord
                             .filter(r => r.parcelId.inSet(req.parcelIds) && r.seasonId.inSet(req.seasonIds) && r.sowingDate.isDefined)
                             .map(r => (r.parcelId, r.seasonId, r.sowingDate))
                             .result
              } yield (booked, records))
    } yield {
      val (booked, records) = rows
      // A parcel may have several record rows (one per crop): the earliest sowing date is when the field was sown.
      def earliest(rs: Seq[(UUID, UUID, Option[java.sql.Date])], source: String) =
        rs.groupBy(r => (r._1, r._2)).map { case ((p, s), xs) => (p, s) -> SowingDate(p, s, xs.flatMap(_._3).map(_.toLocalDate).min, source) }
      (earliest(records, "RECORD") ++ earliest(booked, "BOOKING")).values.toList.sortBy(d => (d.parcelId.toString, d.seasonId.toString))
    }

  override def readiness(session: CSSession, req: LabelReq): Task[TrainingReadiness] =
    (labels(session, req.copy(includeFarmerConfirmed = Some(true), includeRecords = Some(true))) <*>
      db.run((Tables.CropSeason join Tables.DictSeasonType on (_.dictSeasonTypeId === _.id)).map { case (s, t) => (s.id, t.code) }.result)
    ).map { case (all, seasonTypes) =>
      import MlRepository.*
      // Three tiers, each including the one before: officer/supervisor -> + past records -> + farmer-confirmed.
      def isOfficer(l: TrainingLabel) = l.source == "SUPERVISOR" || l.source == "FIELD_OFFICER"
      val officer     = all.filter(isOfficer)
      val withRecords = all.filter(l => isOfficer(l) || l.source == "RECORD")
      def cropsOf(labels: List[TrainingLabel]) = labels.groupBy(_.cropCode).toList.map { case (crop, ls) =>
        val off = ls.filter(isOfficer)
        val rec = ls.filter(l => isOfficer(l) || l.source == "RECORD")
        CropReadiness(crop, off.size, rec.size - off.size, ls.size - rec.size, off.map(_.villageId).distinct.size,
          rec.map(_.villageId).distinct.size, ls.map(_.villageId).distinct.size)
      }.sortBy(c => (-c.officerVerified, -c.fromRecords, -c.farmerConfirmed, c.cropCode))
      val crops = cropsOf(all)
      val ready     = crops.count(_.officerVerified >= MinPerCrop)
      val readyRec  = crops.count(c => c.officerVerified + c.fromRecords >= MinPerCrop)
      val readyFarm = crops.count(c => c.officerVerified + c.fromRecords + c.farmerConfirmed >= MinPerCrop)
      val villages  = officer.map(_.villageId).distinct.size
      val villagesR = withRecords.map(_.villageId).distinct.size
      val villagesF = all.map(_.villageId).distinct.size
      TrainingReadiness(
        MinPerCrop, MinVillages, ReleaseMacroF1, ReleaseMinRecall, officer.size, withRecords.size - officer.size,
        all.size - withRecords.size, villages, villagesR, villagesF, ready, readyRec, readyFarm,
        ready >= 2 && villages >= MinVillages, readyRec >= 2 && villagesR >= MinVillages, readyFarm >= 2 && villagesF >= MinVillages, crops,
        bySeasonType = {
          val typeOf = seasonTypes.toMap
          all.groupBy(l => typeOf.getOrElse(l.seasonId, "?")).toList.sortBy(_._1).map { case (st, ls) =>
            val off = ls.filter(isOfficer)
            val rec = ls.filter(l => isOfficer(l) || l.source == "RECORD")
            val byCropOff = off.groupBy(_.cropCode).values.count(_.size >= MinPerCrop)
            val byCropRec = rec.groupBy(_.cropCode).values.count(_.size >= MinPerCrop)
            val vRec      = rec.map(_.villageId).distinct.size
            SeasonTypeReadiness(st, off.size, rec.size - off.size, ls.size - rec.size, byCropOff, byCropRec, vRec,
              byCropRec >= 2 && vRec >= MinVillages, cropsOf(ls))
          }
        },
      )
    }

  override def registerModel(session: CSSession, r: ModelRegister): Task[ModelVersionDto] =
    for {
      _       <- ZIO.fail(CSError.Validation("name and version are required")).when(r.name.isBlank || r.version.isBlank)
      // A model names at least two crops; the one exception is the experimental "no model yet" placeholder of a season
      // type without labels (CropSakshiML classify.NoModel), which names none and only writes INSUFFICIENT_DATA.
      _       <- ZIO.fail(CSError.Validation("At least two crop classes are required", Some("cropClasses")))
                   .when(r.cropClasses.distinct.size < 2 && !(r.cropClasses.isEmpty && r.isExperimental))
      known   <- db.run(Tables.DictCrop.filter(_.code inSet r.cropClasses).map(_.code).result)
      unknown  = r.cropClasses.filterNot(known.contains)
      _       <- ZIO.fail(CSError.Validation(s"Unknown crop classes: ${unknown.mkString(",")}", Some("cropClasses"))).when(unknown.nonEmpty)
      existing <- db.run(Tables.ModelVersion.filter(m => m.name === r.name && m.version === r.version).result.headOption)
      row     <- existing match {
                   case Some(m) => ZIO.succeed(m) // versions are immutable: re-registering returns the original
                   case None    =>
                     val row = Tables.ModelVersionRow(
                       id = UUID.randomUUID(), name = r.name, version = r.version, algorithm = r.algorithm, cropClasses = r.cropClasses,
                       trainedAt = Some(Timestamp.from(Instant.now())), trainingData = r.trainingData, metrics = r.metrics,
                       isExperimental = r.isExperimental, artifactUri = r.artifactUri, createdAt = Timestamp.from(Instant.now()),
                     )
                     db.tx(for {
                       _ <- Tables.ModelVersion += row
                       _ <- audit.action(session, "MODEL_REGISTER", "model_version", Some(row.id),
                              Json.obj("name" -> Json.fromString(r.name), "version" -> Json.fromString(r.version),
                                "experimental" -> Json.fromBoolean(r.isExperimental)))
                     } yield row)
                 }
    } yield ModelVersionDto(row.id, row.name, row.version, row.algorithm, row.cropClasses, row.isExperimental, row.metrics, row.trainingData,
      row.createdAt.toInstant)

  private def jobQuery(id: Option[UUID], typeCode: Option[String], limit: Int): DBIO[Seq[JobDto]] =
    Tables.ProcessingJob.filterOpt(id)(_.id === _)
      .join(Tables.DictJobType).on(_.dictJobTypeId === _.id)
      .filterOpt(typeCode)(_._2.code === _)
      .join(Tables.DictJobStatus).on(_._1.dictJobStatusId === _.id)
      .joinLeft(Tables.UserRole).on(_._1._1.createdBy === _.id)
      .sortBy(_._1._1._1.createdAt.desc).take(limit)
      .map { case (((j, t), s), u) => (j, t.code, s.code, u.map(_.username)) }
      .result
      .map(_.map { case (j, t, s, by) =>
        JobDto(j.id, t, s, j.params, j.result, j.error, by, j.createdAt.toInstant, j.startedAt.map(_.toInstant), j.finishedAt.map(_.toInstant))
      })

  private def job(id: UUID): Task[JobDto] = db.run(jobQuery(Some(id), None, 1).map(_.headOption)).someOrFail(CSError.NotFound("Job"))

  override def startJob(session: CSSession, r: JobStart): Task[JobDto] =
    for {
      _    <- ZIO.fail(CSError.Validation("idempotencyKey too long", Some("idempotencyKey"))).when(r.idempotencyKey.exists(_.length > 100))
      prev <- r.idempotencyKey.fold(ZIO.none)(k => db.run(Tables.ProcessingJob.filter(_.idempotencyKey === k).map(_.id).result.headOption))
      id   <- prev match {
                case Some(id) => ZIO.succeed(id)
                case None     =>
                  val id = UUID.randomUUID()
                  db.tx(for {
                    t <- Dict.id(Dict.JobType, r.typeCode)
                    s <- Dict.id(Dict.JobStatus, "RUNNING")
                    _ <- Tables.ProcessingJob += Tables.ProcessingJobRow(id, t, s, params = Some(r.params), idempotencyKey = r.idempotencyKey,
                           createdBy = Some(session.userRoleId), createdAt = now(), startedAt = Some(now()))
                  } yield id)
              }
      dto  <- job(id)
    } yield dto

  override def finishJob(session: CSSession, r: JobFinish): Task[JobDto] =
    for {
      _   <- ZIO.fail(CSError.Validation("statusCode must be SUCCEEDED or FAILED", Some("statusCode")))
               .unless(Set("SUCCEEDED", "FAILED").contains(r.statusCode))
      n   <- db.tx(for {
               s <- Dict.id(Dict.JobStatus, r.statusCode)
               n <- Tables.ProcessingJob.filter(j => j.id === r.jobId && j.finishedAt.isEmpty)
                      .map(j => (j.dictJobStatusId, j.result, j.error, j.finishedAt))
                      .update((s, r.result, r.error.map(_.take(2000)), Some(now())))
               _ <- audit.action(session, s"JOB_${r.statusCode}", "processing_job", Some(r.jobId), r.result.getOrElse(Json.Null))
             } yield n)
      dto <- job(r.jobId)
      _   <- ZIO.fail(CSError.Conflict("Job already finished")).when(n == 0 && dto.finishedAt.isEmpty)
    } yield dto

  override def jobs(req: JobListReq): Task[List[JobDto]] =
    db.run(jobQuery(None, req.typeCode, req.limit.getOrElse(50).max(1).min(200))).map(_.toList)
}
