package com.cropsakshi.api.data.entity

import io.circe.Json

import java.time.{ Instant, LocalDate }
import java.util.UUID

// Contract between the backend and the Python geo/ML service (CropSakshiML).
// The ML service never touches the database directly; everything goes through these scoped, audited endpoints.

final case class MlParcelReq(villageIds: Option[List[UUID]])
final case class MlParcel(id: UUID, villageId: UUID, surveyNumber: String, areaHa: Option[BigDecimal], isDemo: Boolean, geojson: Json)

final case class ObservationUpsert(
  sourceCode: String,
  sceneId: String,
  acquiredAt: Instant,
  cloudCoverPct: Option[BigDecimal],
  footprint: Option[Json],
  assetUri: Option[String],
  metadata: Option[Json],
)

final case class FeatureWrite(
  parcelId: UUID,
  observationId: UUID,
  validPixels: Int,
  interiorPixels: Option[Int],
  cloudFraction: Option[BigDecimal],
  ndviMean: Option[BigDecimal],
  ndviMedian: Option[BigDecimal],
  ndviP10: Option[BigDecimal],
  ndviP90: Option[BigDecimal],
  ndviStd: Option[BigDecimal],
  ndwiMean: Option[BigDecimal],
  eviMean: Option[BigDecimal],
  extra: Option[Json],
  qualityOk: Boolean,
  vvMeanDb: Option[BigDecimal] = None, // Sentinel-1 rows: mean backscatter over the parcel, dB
  vhMeanDb: Option[BigDecimal] = None,
)
final case class FeatureWriteResult(written: Int)

/** historyDays: imagery before the season start to include (default 30 for charts; the ML service asks for the previous
  * season too, up to MlRepository.HistoryDays). */
final case class FeatureSeriesReq(seasonId: UUID, parcelIds: List[UUID], historyDays: Option[Int] = None)
final case class FeaturePoint(
  parcelId: UUID,
  observationId: UUID,
  sceneId: String,
  acquiredAt: Instant,
  sourceCode: String,
  validPixels: Int,
  interiorPixels: Option[Int],
  cloudFraction: Option[BigDecimal],
  ndviMedian: Option[BigDecimal],
  ndviMean: Option[BigDecimal],
  ndwiMean: Option[BigDecimal],
  eviMean: Option[BigDecimal],
  extra: Option[Json],
  qualityOk: Boolean,
  vvMeanDb: Option[BigDecimal],
  vhMeanDb: Option[BigDecimal],
)

/** Training labels come from field evidence (officer / supervisor), optionally past-season department records
  * (crop_record, source RECORD) and farmer-confirmed crops. Never from predictions. */
final case class LabelReq(seasonIds: Option[List[UUID]], includeFarmerConfirmed: Option[Boolean], includeRecords: Option[Boolean] = None)
/** mandalId: for the stricter "new mandal" validation of early-season models (fields of one mandal look alike). */
final case class TrainingLabel(parcelId: UUID, villageId: UUID, seasonId: UUID, cropCode: String, source: String, mandalId: Option[UUID] = None)

/** Sowing date per parcel and season, so the ML service can measure crop growth in days after sowing instead of days
  * after the season start. From the parcel's current booking (source BOOKING), else an imported past-season record
  * (RECORD). Parcels with neither are left out. */
final case class SowingReq(seasonIds: List[UUID], parcelIds: List[UUID])
final case class SowingDate(parcelId: UUID, seasonId: UUID, sowingDate: LocalDate, source: String)

/** How close the verified labels are to what `train.py` needs. Counts use the same "latest, most trusted decision per
  * parcel and season" rule as ml/labels. Thresholds mirror CropSakshiML/cropsakshi_ml/train.py - keep them in sync. */
final case class CropReadiness(cropCode: String, officerVerified: Int, fromRecords: Int, farmerConfirmed: Int, villages: Int,
                               villagesWithRecords: Int, villagesWithFarmer: Int)
final case class TrainingReadiness(
  minPerCrop: Int,
  minVillages: Int,
  releaseMacroF1: BigDecimal,
  releaseMinRecall: BigDecimal,
  officerVerified: Int,       // fields verified by an AEO or supervisor
  fromRecords: Int,           // fields labelled only by an imported past-season record (usable with --include-records)
  farmerConfirmed: Int,       // fields only the farmer confirmed (usable with --include-farmer-confirmed)
  villages: Int,
  villagesWithRecords: Int,   // officer + records
  villagesWithFarmer: Int,    // officer + records + farmer
  cropsReady: Int,
  cropsReadyWithRecords: Int,
  cropsReadyWithFarmer: Int,
  ready: Boolean,
  readyWithRecords: Boolean,
  readyWithFarmer: Boolean,
  crops: List[CropReadiness],
  bySeasonType: List[SeasonTypeReadiness] = Nil,   // models are trained per season type (Kharif / Rabi / Summer)
)

/** Training readiness of one season type: crops with >= minPerCrop labels and villages, per evidence tier. */
final case class SeasonTypeReadiness(
  seasonType: String,
  officerVerified: Int,
  fromRecords: Int,
  farmerConfirmed: Int,
  cropsReady: Int,
  cropsReadyWithRecords: Int,
  villagesWithRecords: Int,
  readyWithRecords: Boolean,
  crops: List[CropReadiness] = Nil,   // per crop, so the app can show which crops a season's model can learn next
)

final case class ModelRegister(
  name: String,
  version: String,
  algorithm: String,
  cropClasses: List[String],
  trainingData: Option[String],
  metrics: Option[Json],
  isExperimental: Boolean,
  artifactUri: Option[String],
)

final case class JobStart(typeCode: String, params: Json, idempotencyKey: Option[String])
final case class JobFinish(jobId: UUID, statusCode: String, result: Option[Json], error: Option[String])
final case class JobListReq(typeCode: Option[String], limit: Option[Int])
final case class JobDto(
  id: UUID,
  typeCode: String,
  statusCode: String,
  params: Option[Json],
  result: Option[Json],
  error: Option[String],
  createdBy: Option[String],
  createdAt: Instant,
  startedAt: Option[Instant],
  finishedAt: Option[Instant],
)

/** Starting ML work from the web: the backend forwards to the geo/ML service (CropSakshiML `serve`). */
final case class MlServiceStatus(configured: Boolean, reachable: Boolean, busy: Boolean, message: String, runId: Option[String] = None)
/** The weekly satellite update (WeeklyRunner) as shown on Processing jobs. */
final case class WeeklyRunStatus(enabled: Boolean, day: String, hour: Int, zone: String, nextRunAt: Option[String],
                                 lastRunAt: Option[String], lastRunSummary: Option[String], running: Boolean)
final case class SeasonRunReq(seasonId: UUID, villageIds: Option[List[UUID]], reprocess: Option[Boolean], predict: Option[Boolean])
/** Wall-to-wall crop area of one mandal for Area vs official (cell size in metres: 50, 100 or 200; default 100). */
final case class AreaRunReq(seasonId: UUID, mandalId: UUID, cellM: Option[Int])
final case class TrainRunReq(seasonIds: Option[List[UUID]], includeRecords: Option[Boolean], includeFarmerConfirmed: Option[Boolean])
/** In-memory progress of one run in the ML service (lost if it restarts; the durable record is processing_job). */
final case class MlRun(id: String, kind: String, state: String, startedAt: Option[String], finishedAt: Option[String],
                       error: Option[String], result: Option[Json], progress: Option[Json] = None)

/** One stress alert from the ML service (see CropSakshiML stress.py). */
/** One area-wide drop from the ML service: most growing fields of one crop in a village fell on the same image. */
final case class AreaStressWrite(villageId: UUID, seasonId: UUID, cropCode: String, observedOn: String, fieldsSeen: Int, fieldsDropped: Int,
                                 medianBefore: Option[BigDecimal], medianNow: Option[BigDecimal], comparisonBasis: Option[String])

final case class StressWrite(parcelId: UUID, seasonId: UUID, observationId: UUID, metric: String, observedValue: Option[BigDecimal],
                             expectedValue: Option[BigDecimal], zScore: Option[BigDecimal], comparisonBasis: Option[String])
