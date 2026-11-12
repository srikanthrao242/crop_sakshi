package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PlainSql.{ given, * }
import io.circe.Json
import io.circe.parser.parse
import slick.jdbc.GetResult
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
        sql"""SELECT id, village_id, survey_number, area_ha, is_demo, geojson
              FROM v_land_parcel WHERE village_id = ANY(#${uuidArray(wanted)}) ORDER BY survey_number"""
          .as[(UUID, UUID, String, Option[BigDecimal], Boolean, String)],
      ).map(_.toList.map { case (id, v, sn, area, demo, g) => MlParcel(id, v, sn, area, demo, json(Some(g)).getOrElse(Json.Null)) })
    }

  override def upsertObservation(session: CSSession, r: ObservationUpsert): Task[UUID] =
    for {
      _  <- ZIO.fail(CSError.Validation("sceneId is required", Some("sceneId"))).when(r.sceneId.isBlank || r.sceneId.length > 200)
      _  <- ZIO.fail(CSError.Validation("cloudCoverPct must be 0-100", Some("cloudCoverPct"))).when(r.cloudCoverPct.exists(c => c < 0 || c > 100))
      at  = Timestamp.from(r.acquiredAt)
      fp  = r.footprint.map(_.noSpaces)
      md  = r.metadata.map(_.noSpaces)
      id <- db.tx(for {
              src <- Dict.id(Dict.SatelliteSource, r.sourceCode)
              id  <- sql"""INSERT INTO satellite_observation (dict_satellite_source_id, scene_id, acquired_at, processed_at, cloud_cover_pct,
                                                               footprint, asset_uri, metadata)
                           VALUES ($src, ${r.sceneId}, $at, now(), ${r.cloudCoverPct},
                                   ST_Multi(ST_SetSRID(ST_GeomFromGeoJSON($fp), 4326)), ${r.assetUri}, $md::jsonb)
                           ON CONFLICT (scene_id) DO UPDATE SET processed_at = now(), cloud_cover_pct = excluded.cloud_cover_pct,
                                   metadata = coalesce(excluded.metadata, satellite_observation.metadata)
                           RETURNING id""".as[UUID].head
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
      n <- db.tx(DBIO.sequence(rows.map { f =>
             val extra = f.extra.map(_.noSpaces)
             sqlu"""INSERT INTO parcel_feature (parcel_id, observation_id, valid_pixels, interior_pixels, cloud_fraction, ndvi_mean, ndvi_median,
                                                ndvi_p10, ndvi_p90, ndvi_std, ndwi_mean, evi_mean, extra, quality_ok, vv_mean_db, vh_mean_db)
                    VALUES (${f.parcelId}, ${f.observationId}, ${f.validPixels}, ${f.interiorPixels}, ${f.cloudFraction}, ${f.ndviMean},
                            ${f.ndviMedian}, ${f.ndviP10}, ${f.ndviP90}, ${f.ndviStd}, ${f.ndwiMean}, ${f.eviMean}, $extra::jsonb, ${f.qualityOk},
                            ${f.vvMeanDb}, ${f.vhMeanDb})
                    ON CONFLICT (parcel_id, observation_id) DO UPDATE SET
                      valid_pixels = excluded.valid_pixels, interior_pixels = excluded.interior_pixels, cloud_fraction = excluded.cloud_fraction,
                      ndvi_mean = excluded.ndvi_mean, ndvi_median = excluded.ndvi_median, ndvi_p10 = excluded.ndvi_p10,
                      ndvi_p90 = excluded.ndvi_p90, ndvi_std = excluded.ndvi_std, ndwi_mean = excluded.ndwi_mean,
                      evi_mean = excluded.evi_mean, extra = excluded.extra, quality_ok = excluded.quality_ok,
                      vv_mean_db = excluded.vv_mean_db, vh_mean_db = excluded.vh_mean_db"""
           }))
    } yield FeatureWriteResult(n.sum)

  private given GetResult[FeaturePoint] = GetResult { r =>
    FeaturePoint(
      parcelId = UUID.fromString(r.nextString()),
      observationId = UUID.fromString(r.nextString()),
      sceneId = r.nextString(),
      acquiredAt = inst(r.nextTimestamp()),
      sourceCode = r.nextString(),
      validPixels = r.nextInt(),
      interiorPixels = r.nextIntOption(),
      cloudFraction = r.nextBigDecimalOption(),
      ndviMedian = r.nextBigDecimalOption(),
      ndviMean = r.nextBigDecimalOption(),
      ndwiMean = r.nextBigDecimalOption(),
      eviMean = r.nextBigDecimalOption(),
      extra = json(r.nextStringOption()),
      qualityOk = r.nextBoolean(),
      vvMeanDb = r.nextBigDecimalOption(),
      vhMeanDb = r.nextBigDecimalOption(),
    )
  }

  /** Feature time series within the season window (plus 30 days before sowing for the pre-season baseline). */
  override def series(session: CSSession, req: FeatureSeriesReq): Task[List[FeaturePoint]] =
    for {
      _    <- ZIO.fail(CSError.Validation(s"At most ${MlRepository.MaxSeriesParcels} parcels per call")).when(req.parcelIds.size > MlRepository.MaxSeriesParcels)
      _    <- requireParcels(session, req.parcelIds.toSet)
      rows <- db.run(
                sql"""SELECT f.parcel_id, f.observation_id, o.scene_id, o.acquired_at, src.code, f.valid_pixels, f.interior_pixels,
                             f.cloud_fraction, f.ndvi_median, f.ndvi_mean, f.ndwi_mean, f.evi_mean, f.extra::text, f.quality_ok,
                             f.vv_mean_db, f.vh_mean_db
                      FROM parcel_feature f
                      JOIN satellite_observation o ON o.id = f.observation_id
                      JOIN dict_satellite_source src ON src.id = o.dict_satellite_source_id
                      JOIN crop_season s ON s.id = ${req.seasonId}
                      WHERE f.parcel_id = ANY(#${uuidArray(req.parcelIds)})
                        AND o.acquired_at >= s.start_date - interval '30 days' AND o.acquired_at < s.end_date + interval '1 day'
                      ORDER BY f.parcel_id, o.acquired_at""".as[FeaturePoint],
              )
    } yield rows.toList

  /** New alerts start as NEW on the Crop stress page; a repeat of the same field, image and metric is ignored. */
  override def writeStress(session: CSSession, rows: List[StressWrite]): Task[Int] =
    for {
      _ <- ZIO.fail(CSError.Validation(s"At most ${MlRepository.MaxFeatureBatch} alerts per call")).when(rows.size > MlRepository.MaxFeatureBatch)
      _ <- ZIO.fail(CSError.Validation("metric must be 1-40 characters")).when(rows.exists(r => r.metric.isBlank || r.metric.length > 40))
      _ <- requireParcels(session, rows.map(_.parcelId).toSet)
      n <- db.tx(for {
             st <- Dict.id(Dict.AlertStatus, "NEW")
             ns <- DBIO.sequence(rows.map { r =>
                     val basis = r.comparisonBasis.map(_.take(300))
                     sqlu"""INSERT INTO crop_stress_alert (parcel_id, season_id, observation_id, metric, observed_value, expected_value,
                                                           z_score, comparison_basis, dict_alert_status_id, is_illustrative)
                            SELECT ${r.parcelId}, ${r.seasonId}, ${r.observationId}, ${r.metric}, ${r.observedValue}, ${r.expectedValue},
                                   ${r.zScore}, $basis, $st, p.is_demo FROM v_land_parcel p WHERE p.id = ${r.parcelId}
                            ON CONFLICT (parcel_id, season_id, observation_id, metric) WHERE observation_id IS NOT NULL DO NOTHING"""
                   })
           } yield ns.sum)
    } yield n

  /** Area-wide drops start as NEW; a repeat of the same village, crop and image date is ignored. */
  override def writeAreaStress(session: CSSession, rows: List[AreaStressWrite]): Task[Int] =
    for {
      _       <- ZIO.fail(CSError.Validation(s"At most ${MlRepository.MaxFeatureBatch} alerts per call")).when(rows.size > MlRepository.MaxFeatureBatch)
      _       <- ZIO.fail(CSError.Validation("observedOn must be yyyy-mm-dd")).when(rows.exists(r => !r.observedOn.matches("\\d{4}-\\d{2}-\\d{2}")))
      _       <- ZIO.fail(CSError.Validation("fieldsDropped must be between 0 and fieldsSeen"))
                   .when(rows.exists(r => r.fieldsSeen <= 0 || r.fieldsDropped < 0 || r.fieldsDropped > r.fieldsSeen))
      mine    <- scope.villageIds(session)
      _       <- ZIO.fail(CSError.OutOfScope("Village")).when(rows.exists(r => !mine.contains(r.villageId)))
      n       <- db.tx(for {
                   st <- Dict.id(Dict.AlertStatus, "NEW")
                   ns <- DBIO.sequence(rows.map { r =>
                           val basis = r.comparisonBasis.map(_.take(300))
                           sqlu"""INSERT INTO crop_area_alert (village_id, season_id, dict_crop_id, observed_on, fields_seen, fields_dropped,
                                                               median_before, median_now, comparison_basis, dict_alert_status_id)
                                  SELECT ${r.villageId}, ${r.seasonId}, c.id, ${r.observedOn}::date, ${r.fieldsSeen}, ${r.fieldsDropped},
                                         ${r.medianBefore}, ${r.medianNow}, $basis, $st FROM dict_crop c WHERE c.code = ${r.cropCode}
                                  ON CONFLICT (village_id, season_id, dict_crop_id, observed_on) DO NOTHING"""
                         })
                 } yield ns.sum)
    } yield n

  override def labels(session: CSSession, req: LabelReq): Task[List[TrainingLabel]] =
    scope.villageIds(session).flatMap { villages =>
      val seasons = req.seasonIds.fold("TRUE")(ids => s"ev.season_id = ANY(${uuidArray(ids)})")
      val sources = if (req.includeFarmerConfirmed.getOrElse(false)) "('SUPERVISOR','FIELD_OFFICER','FARMER')" else "('SUPERVISOR','FIELD_OFFICER')"
      // Past-season records: one main crop per field, and only when it covers >= 75% of the recorded area (else mixed).
      val records =
        if (!req.includeRecords.getOrElse(false)) ""
        else s"""UNION ALL
                 SELECT parcel_id, season_id, crop, 'RECORD', created_at, 2 FROM (
                   SELECT r.parcel_id, r.season_id, c.code AS crop, r.created_at, r.sown_area_ha,
                          row_number() OVER (PARTITION BY r.parcel_id, r.season_id ORDER BY r.sown_area_ha DESC NULLS LAST, c.code) AS rn,
                          count(*) OVER w AS n, count(r.sown_area_ha) OVER w AS n_area, sum(r.sown_area_ha) OVER w AS total
                   FROM crop_record r JOIN dict_crop c ON c.id = r.dict_crop_id
                   WINDOW w AS (PARTITION BY r.parcel_id, r.season_id)
                 ) x WHERE rn = 1 AND (n = 1 OR (n_area = n AND sown_area_ha >= ${CropRecordRepository.MixedShare} * total))"""
      // Latest decision per parcel/season, preferring supervisor > officer > record > farmer; farmer evidence only when CONFIRMED.
      db.run(
        sql"""WITH ev AS (
                SELECT cv.parcel_id, cv.season_id, c.code AS crop, es.code AS src, cv.created_at,
                       CASE es.code WHEN 'SUPERVISOR' THEN 0 WHEN 'FIELD_OFFICER' THEN 1 ELSE 3 END AS rank
                FROM crop_verification cv
                JOIN dict_evidence_source es ON es.id = cv.dict_evidence_source_id
                JOIN dict_verification_decision dd ON dd.id = cv.dict_verification_decision_id
                JOIN dict_crop c ON c.id = cv.dict_crop_id
                WHERE es.code IN #$sources AND (es.code <> 'FARMER' OR dd.code = 'CONFIRMED')
                #$records
              )
              SELECT DISTINCT ON (ev.parcel_id, ev.season_id) ev.parcel_id, p.village_id, ev.season_id, ev.crop, ev.src
              FROM ev JOIN land_parcel p ON p.id = ev.parcel_id AND p.active
              WHERE p.village_id = ANY(#${uuidArray(villages)}) AND #$seasons
              ORDER BY ev.parcel_id, ev.season_id, ev.rank, ev.created_at DESC"""
          .as[(UUID, UUID, UUID, String, String)],
      ).map(_.toList.map(TrainingLabel.apply))
    }

  override def readiness(session: CSSession, req: LabelReq): Task[TrainingReadiness] =
    labels(session, req.copy(includeFarmerConfirmed = Some(true), includeRecords = Some(true))).map { all =>
      import MlRepository.*
      // Three tiers, each including the one before: officer/supervisor -> + past records -> + farmer-confirmed.
      def isOfficer(l: TrainingLabel) = l.source == "SUPERVISOR" || l.source == "FIELD_OFFICER"
      val officer     = all.filter(isOfficer)
      val withRecords = all.filter(l => isOfficer(l) || l.source == "RECORD")
      val crops = all.groupBy(_.cropCode).toList.map { case (crop, ls) =>
        val off = ls.filter(isOfficer)
        val rec = ls.filter(l => isOfficer(l) || l.source == "RECORD")
        CropReadiness(crop, off.size, rec.size - off.size, ls.size - rec.size, off.map(_.villageId).distinct.size,
          rec.map(_.villageId).distinct.size, ls.map(_.villageId).distinct.size)
      }.sortBy(c => (-c.officerVerified, -c.fromRecords, -c.farmerConfirmed, c.cropCode))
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
      )
    }

  override def registerModel(session: CSSession, r: ModelRegister): Task[ModelVersionDto] =
    for {
      _       <- ZIO.fail(CSError.Validation("name and version are required")).when(r.name.isBlank || r.version.isBlank)
      _       <- ZIO.fail(CSError.Validation("At least two crop classes are required", Some("cropClasses"))).when(r.cropClasses.distinct.size < 2)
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

  private given GetResult[JobDto] = GetResult { r =>
    JobDto(
      id = UUID.fromString(r.nextString()),
      typeCode = r.nextString(),
      statusCode = r.nextString(),
      params = json(r.nextStringOption()),
      result = json(r.nextStringOption()),
      error = r.nextStringOption(),
      createdBy = r.nextStringOption(),
      createdAt = inst(r.nextTimestamp()),
      startedAt = r.nextTimestampOption().map(inst),
      finishedAt = r.nextTimestampOption().map(inst),
    )
  }

  private def jobQuery(where: String, limit: Int) =
    sql"""SELECT j.id, t.code, s.code, j.params::text, j.result::text, j.error, u.username, j.created_at, j.started_at, j.finished_at
          FROM processing_job j
          JOIN dict_job_type t ON t.id = j.dict_job_type_id
          JOIN dict_job_status s ON s.id = j.dict_job_status_id
          LEFT JOIN user_role u ON u.id = j.created_by
          WHERE #$where ORDER BY j.created_at DESC LIMIT #$limit""".as[JobDto]

  private def job(id: UUID): Task[JobDto] = db.run(jobQuery(s"j.id = '$id'", 1).headOption).someOrFail(CSError.NotFound("Job"))

  override def startJob(session: CSSession, r: JobStart): Task[JobDto] =
    for {
      _    <- ZIO.fail(CSError.Validation("idempotencyKey too long", Some("idempotencyKey"))).when(r.idempotencyKey.exists(_.length > 100))
      prev <- r.idempotencyKey.fold(ZIO.none)(k => db.run(Tables.ProcessingJob.filter(_.idempotencyKey === k).map(_.id).result.headOption))
      id   <- prev match {
                case Some(id) => ZIO.succeed(id)
                case None     =>
                  val params = r.params.noSpaces
                  db.tx(for {
                    t  <- Dict.id(Dict.JobType, r.typeCode)
                    s  <- Dict.id(Dict.JobStatus, "RUNNING")
                    id <- sql"""INSERT INTO processing_job (dict_job_type_id, dict_job_status_id, params, idempotency_key, created_by, started_at)
                                VALUES ($t, $s, $params::jsonb, ${r.idempotencyKey}, ${session.userRoleId}, now()) RETURNING id""".as[UUID].head
                  } yield id)
              }
      dto  <- job(id)
    } yield dto

  override def finishJob(session: CSSession, r: JobFinish): Task[JobDto] =
    for {
      _   <- ZIO.fail(CSError.Validation("statusCode must be SUCCEEDED or FAILED", Some("statusCode")))
               .unless(Set("SUCCEEDED", "FAILED").contains(r.statusCode))
      res  = r.result.map(_.noSpaces)
      err  = r.error.map(_.take(2000))
      n   <- db.tx(for {
               s <- Dict.id(Dict.JobStatus, r.statusCode)
               n <- sqlu"""UPDATE processing_job SET dict_job_status_id = $s, result = $res::jsonb, error = $err, finished_at = now()
                           WHERE id = ${r.jobId} AND finished_at IS NULL"""
               _ <- audit.action(session, s"JOB_${r.statusCode}", "processing_job", Some(r.jobId), r.result.getOrElse(Json.Null))
             } yield n)
      dto <- job(r.jobId)
      _   <- ZIO.fail(CSError.Conflict("Job already finished")).when(n == 0 && dto.finishedAt.isEmpty)
    } yield dto

  override def jobs(req: JobListReq): Task[List[JobDto]] = {
    val limit = req.limit.getOrElse(50).max(1).min(200)
    req.typeCode match {
      case Some(code) if code.matches("[A-Z_]{1,40}") => db.run(jobQuery(s"t.code = '$code'", limit)).map(_.toList)
      case Some(_)                                   => ZIO.fail(CSError.Validation("Invalid job type", Some("typeCode")))
      case None                                      => db.run(jobQuery("TRUE", limit)).map(_.toList)
    }
  }
}
