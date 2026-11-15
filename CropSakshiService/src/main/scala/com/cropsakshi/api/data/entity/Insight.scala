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
/** Mandal and district outlines rebuilt as the union of their villages' boundaries. */
final case class GeoBoundaryRebuildReq(districtCodes: List[String], replaceExisting: Option[Boolean])
final case class GeoBoundaryRebuildResult(mandals: Int, districts: Int)
/** A district, mandal or village with what is known about it. Counts: mandals (district only), villages (district, mandal). */
final case class GeoNode(
  id: UUID,
  level: String,
  code: Option[String],
  name: String,
  nameTe: Option[String],
  areaHa: Option[BigDecimal],
  hasBoundary: Boolean,
  boundarySource: Option[String],
  mandals: Option[Int],
  villages: Option[Int],
  villagesWithBoundary: Option[Int],
  parcels: Option[Int],
  createdAt: Instant,
  updatedAt: Option[Instant],
)
/** Nothing: the districts. districtId: that district + its mandals. mandalId: that mandal + its villages. */
final case class GeoBrowseReq(districtId: Option[UUID], mandalId: Option[UUID], villageId: Option[UUID])
final case class GeoBrowseResult(parent: Option[GeoNode], children: List[GeoNode], parcels: List[ParcelNode])
final case class GeoMapReq(districtId: Option[UUID], mandalId: Option[UUID], villageId: Option[UUID])
final case class GeoSearchReq(query: String)
/** path = parent names for display; districtId / mandalId = where to browse to. */
final case class GeoSearchHit(level: String, id: UUID, code: Option[String], name: String, nameTe: Option[String], path: String,
                              districtId: Option[UUID], mandalId: Option[UUID])
/** What the import screen did with one file, kept in the audit log for the import history. */
final case class GeoFileLog(level: String, fileName: String, format: String, rowsRead: Int, imported: Int, skipped: Int, withBoundary: Int,
                            outcome: String, problems: List[String])
final case class GeoFileImport(occurredAt: Instant, username: Option[String], fullName: Option[String], level: String, fileName: String,
                               format: String, rowsRead: Int, imported: Int, skipped: Int, withBoundary: Int, outcome: String, problems: List[String])

final case class ParcelImportRow(
  villageCode: String,
  surveyNumber: String,
  subdivision: Option[String],
  geojson: Option[Json],
  sourceCode: String,
  sourceReference: String,
  sourceVersion: Option[String],
  recordedAreaHa: Option[BigDecimal],
)
/** parcelIds maps each row's sourceReference to the stored parcel id. skipped = rows not stored, with the reason. */
final case class ParcelImportResult(inserted: Int, updated: Int, outsideVillage: Int, repairedGeometry: Int, withoutBoundary: Int,
                                    parcelIds: Map[String, UUID], skipped: List[ParcelSkip])
final case class ParcelSkip(sourceReference: String, reason: String)
/** A survey-number parcel inside a village, for the geography browser. */
final case class ParcelNode(
  id: UUID,
  surveyNumber: String,
  subdivision: String,
  areaHa: Option[BigDecimal],
  recordedAreaHa: Option[BigDecimal],
  sourceCode: String,
  geometryStatus: String,
  insideVillage: Option[Boolean],
  sourceReference: Option[String],
  updatedAt: Instant,
)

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
  basis: String,                  // AREA_ESTIMATE (wall-to-wall satellite) | REGISTER (verified parcels) | EARLY_MODEL (early-season estimate) | MODEL (predicted parcels)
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
  calendarAreaHa: BigDecimal,     // part of areaHa whose harvest week comes from the crop calendar, not the satellite
)

/** One line of an insurance declaration file from the insurer / scheme portal (uploaded on the Insurance page).
  * The survey number is matched like every other import: village LGD code + survey number + subdivision. */
final case class InsuranceFileRow(
  rowNo: Int,
  villageCode: String,
  surveyNumber: String,
  subdivision: Option[String],
  scheme: String,
  policyRef: String,
  insuredName: Option[String],
  crop: String,              // code, English or Telugu name
  insuredAreaHa: BigDecimal,
  sumInsured: Option[BigDecimal],
  declaredOn: String,        // yyyy-mm-dd
)
final case class InsuranceFileReq(seasonId: UUID, rows: List[InsuranceFileRow], source: String, isSimulated: Boolean)
final case class InsuranceFileResult(added: Int, updated: Int, skipped: List[FarmerProblem], warnings: List[FarmerProblem])
