package com.cropsakshi.api.data.entity

import java.time.Instant
import java.util.UUID

/** One row of a Revenue farmer-registry file: who holds which survey number, and how.
  * `rowNo` is the line number in the uploaded file, echoed back in problems. */
final case class FarmerImportRow(
  rowNo: Int,
  villageCode: String,
  surveyNumber: String,
  subdivision: Option[String],
  fullName: String,
  fullNameTe: Option[String],
  phone: String,
  passbookNumber: Option[String],
  aadhaarLast4: Option[String],
  genderCode: Option[String],
  tenureCode: String,
  areaHeldHa: Option[BigDecimal],
  shareFraction: Option[BigDecimal],
  sourceReference: Option[String],
)
final case class FarmerImportReq(rows: List[FarmerImportRow], sourceReference: Option[String])
final case class FarmerProblem(rowNo: Int, message: String)
final case class FarmerImportResult(
  farmersCreated: Int,
  farmersUpdated: Int,
  landsLinked: Int,
  landsUpdated: Int,
  skipped: List[FarmerProblem],
  warnings: List[FarmerProblem],
)

final case class FarmerFilter(districtId: Option[UUID], mandalId: Option[UUID], villageId: Option[UUID], search: Option[String])

final case class FarmerLand(
  linkId: UUID,
  parcelId: UUID,
  villageId: UUID,
  villageName: String,
  surveyNumber: String,
  subdivision: Option[String],
  tenureCode: Option[String],
  areaHeldHa: Option[BigDecimal],
  shareFraction: Option[BigDecimal],
  mapAreaHa: Option[BigDecimal],
  linkSourceCode: String,
  validFrom: String,
)
final case class FarmerSummary(
  id: UUID,
  userRoleId: Option[UUID],
  fullName: String,
  fullNameTe: Option[String],
  phone: Option[String],
  passbookNumber: Option[String],
  aadhaarLast4: Option[String],
  genderCode: Option[String],
  language: String,
  villageId: Option[UUID],
  villageName: Option[String],
  mandalName: Option[String],
  districtName: Option[String],
  mandalId: Option[UUID],
  districtId: Option[UUID],
  active: Boolean,
  lastLoginAt: Option[Instant],
  sourceReference: Option[String],
  lands: List[FarmerLand],
)

final case class FarmerSaveReq(
  id: Option[UUID],
  fullName: String,
  fullNameTe: Option[String],
  phone: String,
  passbookNumber: Option[String],
  aadhaarLast4: Option[String],
  genderCode: Option[String],
  language: Option[String],
  villageId: UUID,
  active: Option[Boolean],
)
final case class FarmerLandSaveReq(farmerId: UUID, parcelId: UUID, tenureCode: String, areaHeldHa: Option[BigDecimal], shareFraction: Option[BigDecimal])
final case class FarmerLandEndReq(linkId: UUID)
