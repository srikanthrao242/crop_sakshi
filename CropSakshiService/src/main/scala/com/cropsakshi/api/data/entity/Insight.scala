package com.cropsakshi.api.data.entity

import io.circe.Json

import java.time.{ Instant, LocalDate }
import java.util.UUID

// ---------------------------------------------------------------- data imports (geography, parcels, statistics, insurance)
final case class GeoImportDistrict(code: String, name: String, nameTe: Option[String], geojson: Option[Json])
final case class GeoImportMandal(code: String, districtCode: String, name: String, nameTe: Option[String], geojson: Option[Json])
final case class GeoImportVillage(code: String, mandalCode: String, name: String, nameTe: Option[String], geojson: Option[Json])
final case class GeoImportReq(districts: List[GeoImportDistrict], mandals: List[GeoImportMandal], villages: List[GeoImportVillage])
final case class GeoImportResult(districts: Int, mandals: Int, villages: Int)

final case class ParcelImportRow(
  villageCode: String,
  surveyNumber: String,
  subdivision: Option[String],
  geojson: Json,
  sourceCode: String,
  sourceReference: String,
  sourceVersion: Option[String],
  recordedAreaHa: Option[BigDecimal],
)
/** parcelIds maps each row's sourceReference to the stored parcel id. */
final case class ParcelImportResult(inserted: Int, updated: Int, outsideVillage: Int, repairedGeometry: Int, parcelIds: Map[String, UUID])

final case class OfficialAreaRow(
  seasonTypeCode: String,
  agriYear: String,
  districtName: String,
  mandalName: String,
  cropName: String,
  cropCode: Option[String],
  districtCode: Option[String],
  mandalCode: Option[String],
  normalAreaHa: Option[BigDecimal],
  actualAreaHa: Option[BigDecimal],
  source: String,
  sourceUrl: Option[String],
)
final case class ImportCount(written: Int)

// ---------------------------------------------------------------- satellite area estimates vs official statistics
final case class AreaEstimateRow(cropCode: String, harvestWeek: Option[LocalDate], estimatedHa: BigDecimal)
final case class AreaEstimateWrite(
  seasonId: UUID,
  mandalCode: String,
  method: String,
  modelName: Option[String],
  modelVersion: Option[String],
  cellsTotal: Int,
  cellsInsufficient: Int,
  cellSizeM: Int,
  jobId: Option[UUID],
  rows: List[AreaEstimateRow],
)
final case class AreaEstimateResult(runId: UUID, written: Int)
final case class AreaComparisonReq(seasonId: Option[UUID])
final case class AreaComparison(
  seasonId: UUID,
  mandalId: UUID,
  mandalName: String,
  districtName: String,
  cropCode: String,
  estimatedHa: BigDecimal,
  officialHa: Option[BigDecimal],
  officialNormalHa: Option[BigDecimal],
  diffPct: Option[BigDecimal],
  officialSource: Option[String],
  cellsTotal: Option[Int],
  cellsInsufficient: Option[Int],
  cellSizeM: Option[Int],
  method: String,
  model: Option[String],
  modelIsExperimental: Boolean,
  createdAt: Instant,
)

// ---------------------------------------------------------------- insurance integrity
final case class InsuranceImportRow(
  seasonId: UUID,
  parcelId: UUID,
  scheme: String,
  externalRef: String,
  insuredName: Option[String],
  cropCode: String,
  insuredAreaHa: BigDecimal,
  sumInsured: Option[BigDecimal],
  declaredOn: LocalDate,
  source: String,
  isSimulated: Boolean,
)
final case class InsuranceCheckReq(seasonId: UUID, cropCheck: Option[String], areaCheck: Option[String], villageId: Option[UUID])
final case class InsuranceCheckRow(
  id: UUID,
  parcelId: UUID,
  scheme: String,
  externalRef: String,
  insuredName: Option[String],
  declaredCropCode: String,
  insuredAreaHa: BigDecimal,
  sumInsured: Option[BigDecimal],
  declaredOn: LocalDate,
  source: String,
  isSimulated: Boolean,
  villageId: UUID,
  villageName: String,
  mandalName: String,
  surveyNumber: String,
  parcelAreaHa: Option[BigDecimal],
  registerCropCode: Option[String],
  registerStatus: Option[String],
  predictedCropCode: Option[String],
  predictionStatusCode: Option[String],
  predictedConfidence: Option[BigDecimal],
  openTaskCount: Long,
  cropCheck: String,
  areaCheck: String,
)
final case class InsuranceCheckResult(rows: List[InsuranceCheckRow], byCropCheck: Map[String, Long], byAreaCheck: Map[String, Long], total: Long)

// ---------------------------------------------------------------- procurement planning
final case class ProcurementReq(seasonId: UUID, cropCode: Option[String])
final case class ProcurementRow(
  basis: String,                  // AREA_ESTIMATE (wall-to-wall satellite) | REGISTER (verified parcels) | MODEL (predicted parcels)
  districtName: String,
  mandalId: UUID,
  mandalName: String,
  cropCode: String,
  produce: String,
  harvestWeek: Option[LocalDate],
  areaHa: BigDecimal,
  tonnes: BigDecimal,
  yieldTPerHa: BigDecimal,
  yieldIsAssumption: Boolean,
)
