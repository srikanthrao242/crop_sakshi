package com.cropsakshi.api.data.entity

import java.time.Instant
import java.util.UUID

/** One line of a past-season crop record file (e.g. the department's crop booking for Kharif 2025-26).
  * `rowNo` is the line number in the uploaded file, echoed back in problems. `crop` is a crop code or its English /
  * Telugu name as in the CS_CROP dictionary. */
final case class CropRecordRow(
  rowNo: Int,
  seasonCode: String,        // KHARIF / RABI / SUMMER
  agriYear: String,          // 2025-26
  villageCode: String,       // LGD village code
  surveyNumber: String,
  subdivision: Option[String],
  crop: String,
  areaHa: Option[BigDecimal],
  sowingDate: Option[String], // yyyy-mm-dd
  recordedByRole: Option[String],
)
final case class CropRecordImportReq(rows: List[CropRecordRow], sourceReference: String, batchId: Option[UUID])
final case class CropRecordImportResult(
  batchId: UUID,
  recordsAdded: Int,
  recordsUpdated: Int,
  skipped: List[FarmerProblem],
  warnings: List[FarmerProblem],
)
/** One uploaded file (or several calls sharing a batchId), for the list and "withdraw this upload". */
final case class CropRecordBatch(
  batchId: UUID,
  sourceReference: String,
  seasons: List[String],
  records: Int,
  surveyNumbers: Int,
  villages: Int,
  importedBy: Option[String],
  importedAt: Instant,
)
