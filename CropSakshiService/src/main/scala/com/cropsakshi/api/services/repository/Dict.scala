package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PlainSql.given

import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** Dictionary code <-> id helpers. Table names are compile-time constants, never user input. */
object Dict {
  val Crop               = "dict_crop"
  val Irrigation         = "dict_irrigation"
  val PredictionStatus   = "dict_prediction_status"
  val EvidenceSource     = "dict_evidence_source"
  val VerificationDecision = "dict_verification_decision"
  val TaskReason         = "dict_task_reason"
  val TaskStatus         = "dict_task_status"
  val AlertStatus        = "dict_alert_status"
  val PermissionGroup    = "dict_permission_group"
  val GeoLevel           = "dict_geo_level"
  val LinkSource         = "dict_link_source"
  val SatelliteSource    = "dict_satellite_source"
  val JobType            = "dict_job_type"
  val JobStatus          = "dict_job_status"
  val ParcelSource       = "dict_parcel_source"
  val GeometryStatus     = "dict_geometry_status"
  val Tenure             = "dict_tenure"
  val Gender             = "dict_gender"
  val SeasonType         = "dict_season_type"

  def id(table: String, code: String): DBIO[UUID] =
    sql"SELECT id FROM #$table WHERE code = $code AND active".as[UUID].headOption.flatMap {
      case Some(id) => DBIO.successful(id)
      case None     => DBIO.failed(CSError.Validation(s"Unknown code '$code' for ${table.stripPrefix("dict_")}", Some(table.stripPrefix("dict_"))))
    }

  def idOpt(table: String, code: Option[String]): DBIO[Option[UUID]] =
    code.filter(_.nonEmpty).map(c => id(table, c).map(Some(_))).getOrElse(DBIO.successful(None))

  def code(table: String, id: UUID): DBIO[String] =
    sql"SELECT code FROM #$table WHERE id = $id".as[String].head
}
