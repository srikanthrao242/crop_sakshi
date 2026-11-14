package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.table.Tables

import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** One child table of `dictionary` (dict_crop, dict_task_status, ...): every child has the parent's columns, so one
  * typed table class serves them all. `name` is always one of the constants below or dictionary_type.table_name. */
final class DictTable(tag: Tag, name: String) extends Table[Tables.DictionaryRow](tag, name) {
  def * = (id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate).mapTo[Tables.DictionaryRow]
  val id               = column[UUID]("id", O.PrimaryKey)
  val code             = column[String]("code")
  val description      = column[String]("description")
  val displayName      = column[String]("display_name")
  val displayNameTe    = column[Option[String]]("display_name_te")
  val sortOrder        = column[Int]("sort_order")
  val dictionaryTypeId = column[UUID]("dictionary_type_id")
  val active           = column[Boolean]("active")
  val inactivateDate   = column[Option[java.sql.Timestamp]]("inactivate_date")
}

/** Dictionary code <-> id helpers. Table names are compile-time constants, never user input. */
object Dict {
  def table(name: String): TableQuery[DictTable] = TableQuery(tag => new DictTable(tag, name))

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
    Dict.table(table).filter(d => d.code === code && d.active).map(_.id).result.headOption.flatMap {
      case Some(id) => DBIO.successful(id)
      case None     => DBIO.failed(CSError.Validation(s"Unknown code '$code' for ${table.stripPrefix("dict_")}", Some(table.stripPrefix("dict_"))))
    }

  def idOpt(table: String, code: Option[String]): DBIO[Option[UUID]] =
    code.filter(_.nonEmpty).map(c => id(table, c).map(Some(_))).getOrElse(DBIO.successful(None))

  def code(table: String, id: UUID): DBIO[String] =
    Dict.table(table).filter(_.id === id).map(_.code).result.head
}
