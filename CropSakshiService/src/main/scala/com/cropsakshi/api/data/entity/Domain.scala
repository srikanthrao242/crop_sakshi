package com.cropsakshi.api.data.entity

import io.circe.Json

import java.time.{ Instant, LocalDate }
import java.util.UUID

// ---------------------------------------------------------------- Dictionaries
final case class DictionaryTypeDto(id: UUID, code: String, displayName: Option[String], displayNameTe: Option[String], tableName: String, systemGenerated: Boolean)
final case class DictionaryEntry(id: UUID, typeCode: String, code: String, displayName: String, displayNameTe: Option[String], description: String, sortOrder: Int, active: Boolean)
final case class DictionaryCreate(typeCode: String, code: String, displayName: String, displayNameTe: Option[String], description: Option[String], sortOrder: Option[Int])
final case class DictionaryUpdate(id: UUID, displayName: String, displayNameTe: Option[String], description: String, sortOrder: Int, active: Boolean)

// ---------------------------------------------------------------- Users
final case class ScopeDto(level: String, districtId: Option[UUID], mandalId: Option[UUID], villageId: Option[UUID], name: Option[String])
final case class UserSummary(
  id: UUID,
  username: String,
  fullName: String,
  fullNameTe: Option[String],
  phone: Option[String],
  email: Option[String],
  groupCode: String,
  groupName: String,
  active: Boolean,
  language: String,
  lastLoginAt: Option[Instant],
  farmerId: Option[UUID],
  scopes: List[ScopeDto],
)
final case class UserFilter(search: Option[String], groupCode: Option[String], active: Option[Boolean])
final case class CreateUserReq(
  username: Option[String],
  fullName: String,
  fullNameTe: Option[String],
  phone: Option[String],
  email: Option[String],
  groupCode: String,
  password: Option[String],
  language: Option[String],
  scopeLevel: String,
  districtId: Option[UUID],
  mandalId: Option[UUID],
  villageId: Option[UUID],
  /** VILLAGE scope over several villages (an AEO cluster). Used instead of villageId when present. */
  villageIds: Option[List[UUID]] = None,
)
/** Replace an officer's area (transfer / change of cluster). */
final case class SetUserScopeReq(userId: UUID, scopeLevel: String, districtId: Option[UUID], mandalId: Option[UUID], villageIds: Option[List[UUID]])
final case class UpdateUserReq(id: UUID, fullName: String, fullNameTe: Option[String], phone: Option[String], email: Option[String], language: String, active: Boolean)
final case class ResetPasswordReq(id: UUID, newPassword: String)
final case class ChangeOwnPasswordReq(currentPassword: String, newPassword: String)
final case class FarmerLinkReq(farmerId: UUID, parcelId: UUID, shareFraction: Option[BigDecimal])

// ---------------------------------------------------------------- Geography
final case class GeoUnit(
  id: UUID,
  name: String,
  nameTe: Option[String],
  lgdCode: Option[String],
  parentId: Option[UUID],
  isDemo: Boolean,
  parcels: Option[Int] = None, // villages only: active survey numbers, so the UI can open on a village that has some
)
final case class Season(id: UUID, seasonCode: String, seasonName: String, seasonNameTe: Option[String], agriYear: String, startDate: LocalDate, endDate: LocalDate, bookingOpen: Boolean, active: Boolean)

// ---------------------------------------------------------------- Parcels
final case class ParcelSummary(
  id: UUID,
  villageId: UUID,
  villageName: String,
  surveyNumber: String,
  subdivision: String,
  areaHa: Option[BigDecimal],
  isDemo: Boolean,
  farmerCropCode: Option[String],
  farmerCropCodes: Option[String],
  predictedCropCode: Option[String],
  predictedConfidence: Option[BigDecimal],
  predictionStatusCode: Option[String],
  predictionIsIllustrative: Option[Boolean],
  farmerVerifiedCropCode: Option[String],
  officerCropCode: Option[String],
  registerCropCode: Option[String],
  registerStatus: String,
  openTaskCount: Long,
  centroidLat: Option[Double],
  centroidLon: Option[Double],
  villageNameTe: Option[String] = None, // Telugu village name (LGD), for the Telugu UI
)
final case class ParcelSearch(seasonId: UUID, villageId: Option[UUID], mandalId: Option[UUID], surveyNumber: Option[String])
final case class ParcelFilter(registerStatus: Option[String], predictionStatusCode: Option[String], cropCode: Option[String])
final case class ParcelMapReq(seasonId: UUID, villageId: UUID)
final case class ParcelSeasonReq(parcelId: UUID, seasonId: UUID)
final case class SeasonReq(seasonId: UUID)

final case class ParcelFarmer(
  farmerId: UUID,
  name: String,
  nameTe: Option[String],
  phoneMasked: Option[String],
  linkSource: String,
  shareFraction: Option[BigDecimal],
  tenureCode: Option[String],
)
final case class BookingItemDto(cropCode: String, areaHa: BigDecimal, isIntercrop: Boolean)
final case class BookingDto(
  id: UUID,
  parcelId: UUID,
  seasonId: UUID,
  reportedBy: UUID,
  reportedByName: Option[String],
  farmerId: Option[UUID],   // whose crop this is (the reporter may be an officer booking on the farmer's behalf)
  farmerName: Option[String],
  sowingDate: Option[LocalDate],
  irrigationCode: Option[String],
  notes: Option[String],
  superseded: Boolean,
  items: List[BookingItemDto],
  createdAt: Instant,
)
final case class PredictionDto(
  id: UUID,
  cropCode: Option[String],
  confidence: Option[BigDecimal],
  probabilities: Option[Json],
  statusCode: String,
  statusReason: Option[String],
  evidenceCutoff: LocalDate,
  observationCount: Int,
  validPixelCount: Option[Int],
  isIllustrative: Boolean,
  modelName: String,
  modelVersion: String,
  modelIsExperimental: Boolean,
  createdAt: Instant,
)
final case class VerificationDto(
  id: UUID,
  sourceCode: String,
  decisionCode: String,
  cropCode: String,
  sownAreaHa: Option[BigDecimal],
  verifiedBy: UUID,
  verifiedByName: Option[String],
  notes: Option[String],
  lat: Option[Double],
  lon: Option[Double],
  gpsAccuracyM: Option[BigDecimal],
  capturedAt: Option[Instant],
  uploadedAt: Instant,
  taskId: Option[UUID],
)
final case class ParcelDetail(
  summary: ParcelSummary,
  sourceCode: String,
  geometryStatusCode: String,
  geojson: Option[Json],
  farmers: List[ParcelFarmer],
  bookings: List[BookingDto],
  predictions: List[PredictionDto],
  verifications: List[VerificationDto],
  tasks: List[TaskDto],
  stressAlerts: List[StressAlertDto],
)

// ---------------------------------------------------------------- Booking / verification
final case class CreateBookingReq(
  parcelId: UUID,
  seasonId: UUID,
  sowingDate: Option[LocalDate],
  irrigationCode: Option[String],
  items: List[BookingItemDto],
  notes: Option[String],
  idempotencyKey: String,
  capturedAt: Option[Instant],
  farmerId: Option[UUID] = None, // officers booking on a farmer's behalf: which holder is reporting (ignored for farmer logins)
)
final case class FarmerVerifyReq(
  parcelId: UUID,
  seasonId: UUID,
  predictionId: Option[UUID],
  decisionCode: String, // CONFIRMED | CORRECTED | REPORTED
  cropCode: String,
  sownAreaHa: Option[BigDecimal],
  notes: Option[String],
  lat: Option[Double],
  lon: Option[Double],
  gpsAccuracyM: Option[BigDecimal],
  capturedAt: Option[Instant],
  idempotencyKey: String,
)
final case class InspectionReq(
  taskId: Option[UUID],
  parcelId: UUID,
  seasonId: UUID,
  cropCode: String,
  sownAreaHa: Option[BigDecimal],
  notes: Option[String],
  lat: Option[Double],
  lon: Option[Double],
  gpsAccuracyM: Option[BigDecimal],
  capturedAt: Option[Instant],
  idempotencyKey: String,
)
final case class VerificationResult(verificationId: UUID, taskCreated: Option[UUID], duplicate: Boolean)

// ---------------------------------------------------------------- Predictions (ML service contract)
final case class PredictionWrite(
  parcelId: UUID,
  seasonId: UUID,
  modelName: String,
  modelVersion: String,
  cropCode: Option[String],
  confidence: Option[BigDecimal],
  probabilities: Option[Json],
  statusCode: String,
  statusReason: Option[String],
  evidenceCutoff: LocalDate,
  observationCount: Int,
  validPixelCount: Option[Int],
  isIllustrative: Boolean,
  expectedHarvestDate: Option[LocalDate] = None,
)
final case class PredictionWriteResult(written: Int, reviewTasksCreated: Int)
final case class ModelVersionDto(id: UUID, name: String, version: String, algorithm: String, cropClasses: List[String], isExperimental: Boolean, metrics: Option[Json], trainingData: Option[String], createdAt: Instant)

// ---------------------------------------------------------------- Tasks
final case class TaskDto(
  id: UUID,
  parcelId: UUID,
  seasonId: UUID,
  surveyNumber: String,
  subdivision: String,
  villageName: String,
  reasonCode: String,
  statusCode: String,
  priority: Int,
  assignedTo: Option[UUID],
  assignedToName: Option[String],
  assignedToNameTe: Option[String],
  dueDate: Option[LocalDate],
  predictedCropCode: Option[String],
  farmerCropCode: Option[String],
  resolutionCropCode: Option[String],
  resolutionNote: Option[String],
  centroidLat: Option[Double],
  centroidLon: Option[Double],
  createdAt: Instant,
  villageNameTe: Option[String] = None, // Telugu village name (LGD), for the Telugu UI
)
final case class TaskQuery(seasonId: UUID, mine: Boolean)
final case class TaskFilter(statusCode: Option[String], reasonCode: Option[String], villageId: Option[UUID])
final case class AssignTaskReq(taskId: UUID, assigneeId: UUID, dueDate: Option[LocalDate])
final case class CreateTaskReq(parcelId: UUID, seasonId: UUID, reasonCode: String, assigneeId: Option[UUID], dueDate: Option[LocalDate], priority: Option[Int])
final case class ResolveTaskReq(taskId: UUID, cropCode: String, note: String)
final case class Assignee(id: UUID, name: String, nameTe: Option[String], openTasks: Int)

// ---------------------------------------------------------------- Stress
final case class StressAlertDto(
  id: UUID,
  parcelId: UUID,
  surveyNumber: String,
  subdivision: String,
  villageName: String,
  metric: String,
  observedValue: Option[BigDecimal],
  expectedValue: Option[BigDecimal],
  zScore: Option[BigDecimal],
  comparisonBasis: Option[String],
  statusCode: String,
  taskId: Option[UUID],
  isIllustrative: Boolean,
  createdAt: Instant,
  villageNameTe: Option[String] = None, // Telugu village name (LGD), for the Telugu UI
)
final case class StressQuery(seasonId: UUID, statusCode: Option[String])
final case class StressAssignReq(alertId: UUID, assigneeId: UUID, dueDate: Option[LocalDate])
final case class StressDismissReq(alertId: UUID, note: String)
/** Area-wide drop shown on the Crop stress page (crop_area_alert). */
final case class AreaStressAlertDto(
  id: UUID,
  villageId: UUID,
  villageName: String,
  mandalName: String,
  cropCode: String,
  observedOn: String,
  fieldsSeen: Int,
  fieldsDropped: Int,
  medianBefore: Option[BigDecimal],
  medianNow: Option[BigDecimal],
  comparisonBasis: Option[String],
  statusCode: String,
  note: Option[String],
  actionedBy: Option[String],
  actionedAt: Option[String],
)
/** NOTED (officer checked; note says what they found) or DISMISSED (not a real crop problem, e.g. haze). */
final case class AreaStressActionReq(alertId: UUID, action: String, note: String)

// ---------------------------------------------------------------- Dashboard
final case class DashboardReq(seasonId: UUID, districtId: Option[UUID], mandalId: Option[UUID], villageId: Option[UUID])
final case class CountByCode(code: String, count: Long)
final case class CropArea(cropCode: String, farmerReportedHa: BigDecimal, predictedHa: BigDecimal, registerHa: BigDecimal)
final case class DashboardSummary(
  totalParcels: Long,
  totalAreaHa: BigDecimal,
  demoParcels: Long,
  parcelsWithBooking: Long,
  parcelsWithPrediction: Long,
  predictionStatus: List[CountByCode],
  registerStatus: List[CountByCode],
  openTasks: Long,
  newStressAlerts: Long,
  cropAreas: List[CropArea],
  illustrativePredictions: Long,
)
