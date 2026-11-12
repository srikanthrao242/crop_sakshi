package com.cropsakshi.api.table
import com.cropsakshi.api.util.QueryExtender
// AUTO-GENERATED Slick data model by CropSakshiGenerators/schema.SchemaGenerator. Do not edit.
object Tables extends Tables {
  override val profile: com.cropsakshi.api.services.persistence.MyPostgresDriver.type = com.cropsakshi.api.services.persistence.MyPostgresDriver
}

trait Tables {
  val profile: com.cropsakshi.api.services.persistence.MyPostgresDriver.type
  import profile.api.*
  import slick.model.ForeignKeyAction
  import slick.collection.heterogeneous._
  import slick.collection.heterogeneous.syntax._

  /** DDL for all tables. Call .create to execute. */
  lazy val schema: profile.SchemaDescription = Array(AreaEstimate.schema, AuditLog.schema, Consent.schema, CropAreaAlert.schema, CropBooking.schema, CropBookingItem.schema, CropPrediction.schema, CropRecord.schema, CropSeason.schema, CropStressAlert.schema, CropVerification.schema, CropYieldNorm.schema, DictAlertStatus.schema, DictConsentPurpose.schema, DictCrop.schema, DictEvidenceSource.schema, DictGender.schema, DictGeoLevel.schema, DictGeometryStatus.schema, Dictionary.schema, DictionaryType.schema, DictIrrigation.schema, DictJobStatus.schema, DictJobType.schema, DictLanguage.schema, DictLinkSource.schema, DictParcelSource.schema, DictPermission.schema, DictPermissionGroup.schema, DictPredictionStatus.schema, DictSatelliteSource.schema, DictSeasonType.schema, DictTaskReason.schema, DictTaskStatus.schema, DictTenure.schema, DictVerificationDecision.schema, District.schema, Farmer.schema, FarmerLandLink.schema, FieldPhoto.schema, InspectionTask.schema, InsuranceDeclaration.schema, LandParcel.schema, Mandal.schema, ModelVersion.schema, OfficialCropArea.schema, ParcelFeature.schema, PermissionGroupHasPermission.schema, Person.schema, ProcessingJob.schema, RouteHasPermission.schema, SatelliteObservation.schema, SessionAudit.schema, UserGeoScope.schema, UserOtp.schema, UserRole.schema, UserRoleSession.schema, VAreaComparison.schema, Village.schema, VInsuranceCheck.schema, VLandParcel.schema, VLatestBooking.schema, VLatestPrediction.schema, VLatestVerification.schema, VParcelSeasonStatus.schema, VUser.schema).reduceLeft(_ ++ _)

  /** Entity class storing rows of table AreaEstimate
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param seasonId Database column season_id SqlType(uuid)
   *  @param mandalId Database column mandal_id SqlType(uuid)
   *  @param dictCropId Database column dict_crop_id SqlType(uuid)
   *  @param harvestWeek Database column harvest_week SqlType(date), Default(None)
   *  @param estimatedHa Database column estimated_ha SqlType(numeric)
   *  @param cellsTotal Database column cells_total SqlType(int4), Default(None)
   *  @param cellsInsufficient Database column cells_insufficient SqlType(int4), Default(None)
   *  @param cellSizeM Database column cell_size_m SqlType(int4), Default(None)
   *  @param method Database column method SqlType(varchar)
   *  @param modelVersionId Database column model_version_id SqlType(uuid), Default(None)
   *  @param runId Database column run_id SqlType(uuid)
   *  @param jobId Database column job_id SqlType(uuid), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class AreaEstimateRow(id: java.util.UUID, seasonId: java.util.UUID, mandalId: java.util.UUID, dictCropId: java.util.UUID, harvestWeek: Option[java.sql.Date] = None, estimatedHa: scala.math.BigDecimal, cellsTotal: Option[Int] = None, cellsInsufficient: Option[Int] = None, cellSizeM: Option[Int] = None, method: String, modelVersionId: Option[java.util.UUID] = None, runId: java.util.UUID, jobId: Option[java.util.UUID] = None, createdAt: java.sql.Timestamp)
  /** Table description of table area_estimate. Objects of this class serve as prototypes for rows in queries. */
  class AreaEstimate(_tableTag: Tag) extends profile.api.Table[AreaEstimateRow](_tableTag, "area_estimate") {
    def * = ((id, seasonId, mandalId, dictCropId, harvestWeek, estimatedHa, cellsTotal, cellsInsufficient, cellSizeM, method, modelVersionId, runId, jobId, createdAt)).mapTo[AreaEstimateRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(seasonId), Rep.Some(mandalId), Rep.Some(dictCropId), harvestWeek, Rep.Some(estimatedHa), cellsTotal, cellsInsufficient, cellSizeM, Rep.Some(method), modelVersionId, Rep.Some(runId), jobId, Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (AreaEstimateRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7, _8, _9, _10.get, _11, _12.get, _13, _14.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column season_id SqlType(uuid) */
    val seasonId: Rep[java.util.UUID] = column[java.util.UUID]("season_id")
    /** Database column mandal_id SqlType(uuid) */
    val mandalId: Rep[java.util.UUID] = column[java.util.UUID]("mandal_id")
    /** Database column dict_crop_id SqlType(uuid) */
    val dictCropId: Rep[java.util.UUID] = column[java.util.UUID]("dict_crop_id")
    /** Database column harvest_week SqlType(date), Default(None) */
    val harvestWeek: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("harvest_week", O.Default(None))
    /** Database column estimated_ha SqlType(numeric) */
    val estimatedHa: Rep[scala.math.BigDecimal] = column[scala.math.BigDecimal]("estimated_ha")
    /** Database column cells_total SqlType(int4), Default(None) */
    val cellsTotal: Rep[Option[Int]] = column[Option[Int]]("cells_total", O.Default(None))
    /** Database column cells_insufficient SqlType(int4), Default(None) */
    val cellsInsufficient: Rep[Option[Int]] = column[Option[Int]]("cells_insufficient", O.Default(None))
    /** Database column cell_size_m SqlType(int4), Default(None) */
    val cellSizeM: Rep[Option[Int]] = column[Option[Int]]("cell_size_m", O.Default(None))
    /** Database column method SqlType(varchar) */
    val method: Rep[String] = column[String]("method")
    /** Database column model_version_id SqlType(uuid), Default(None) */
    val modelVersionId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("model_version_id", O.Default(None))
    /** Database column run_id SqlType(uuid) */
    val runId: Rep[java.util.UUID] = column[java.util.UUID]("run_id")
    /** Database column job_id SqlType(uuid), Default(None) */
    val jobId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("job_id", O.Default(None))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing CropSeason (database name area_estimate_season_id_fkey) */
    lazy val cropSeasonFk = foreignKey("area_estimate_season_id_fkey", seasonId, CropSeason)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictCrop (database name area_estimate_dict_crop_id_fkey) */
    lazy val dictCropFk = foreignKey("area_estimate_dict_crop_id_fkey", dictCropId, DictCrop)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing Mandal (database name area_estimate_mandal_id_fkey) */
    lazy val mandalFk = foreignKey("area_estimate_mandal_id_fkey", mandalId, Mandal)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing ModelVersion (database name area_estimate_model_version_id_fkey) */
    lazy val modelVersionFk = foreignKey("area_estimate_model_version_id_fkey", modelVersionId, ModelVersion)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing ProcessingJob (database name area_estimate_job_id_fkey) */
    lazy val processingJobFk = foreignKey("area_estimate_job_id_fkey", jobId, ProcessingJob)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (seasonId,mandalId,createdAt) (database name idx_area_estimate_lookup) */
    val index1 = index("idx_area_estimate_lookup", (seasonId, mandalId, createdAt))
  }
  /** Collection-like TableQuery object for table AreaEstimate */
  lazy val AreaEstimate = new TableQuery(tag => new AreaEstimate(tag))

  /** Entity class storing rows of table AuditLog
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param occurredAt Database column occurred_at SqlType(timestamptz)
   *  @param actorId Database column actor_id SqlType(uuid), Default(None)
   *  @param action Database column action SqlType(varchar)
   *  @param entity Database column entity SqlType(varchar)
   *  @param entityId Database column entity_id SqlType(uuid), Default(None)
   *  @param detail Database column detail SqlType(jsonb), Default(None)
   *  @param correlationId Database column correlation_id SqlType(varchar), Default(None) */
  case class AuditLogRow(id: java.util.UUID, occurredAt: java.sql.Timestamp, actorId: Option[java.util.UUID] = None, action: String, entity: String, entityId: Option[java.util.UUID] = None, detail: Option[io.circe.Json] = None, correlationId: Option[String] = None)
  /** Table description of table audit_log. Objects of this class serve as prototypes for rows in queries. */
  class AuditLog(_tableTag: Tag) extends profile.api.Table[AuditLogRow](_tableTag, "audit_log") {
    def * = ((id, occurredAt, actorId, action, entity, entityId, detail, correlationId)).mapTo[AuditLogRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(occurredAt), actorId, Rep.Some(action), Rep.Some(entity), entityId, detail, correlationId)).shaped.<>({r=>import r._; _1.map(_=> (AuditLogRow.apply _).tupled((_1.get, _2.get, _3, _4.get, _5.get, _6, _7, _8)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column occurred_at SqlType(timestamptz) */
    val occurredAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("occurred_at")
    /** Database column actor_id SqlType(uuid), Default(None) */
    val actorId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("actor_id", O.Default(None))
    /** Database column action SqlType(varchar) */
    val action: Rep[String] = column[String]("action")
    /** Database column entity SqlType(varchar) */
    val entity: Rep[String] = column[String]("entity")
    /** Database column entity_id SqlType(uuid), Default(None) */
    val entityId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("entity_id", O.Default(None))
    /** Database column detail SqlType(jsonb), Default(None) */
    val detail: Rep[Option[io.circe.Json]] = column[Option[io.circe.Json]]("detail", O.Default(None))
    /** Database column correlation_id SqlType(varchar), Default(None) */
    val correlationId: Rep[Option[String]] = column[Option[String]]("correlation_id", O.Default(None))

    /** Foreign key referencing UserRole (database name audit_log_actor_id_fkey) */
    lazy val userRoleFk = foreignKey("audit_log_actor_id_fkey", actorId, UserRole)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (entity,entityId) (database name idx_audit_log_entity) */
    val index1 = index("idx_audit_log_entity", (entity, entityId))
    /** Index over (occurredAt) (database name idx_audit_log_time) */
    val index2 = index("idx_audit_log_time", occurredAt)
  }
  /** Collection-like TableQuery object for table AuditLog */
  lazy val AuditLog = new TableQuery(tag => new AuditLog(tag))

  /** Entity class storing rows of table Consent
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param personId Database column person_id SqlType(uuid)
   *  @param dictConsentPurposeId Database column dict_consent_purpose_id SqlType(uuid)
   *  @param noticeVersion Database column notice_version SqlType(varchar)
   *  @param grantedAt Database column granted_at SqlType(timestamptz)
   *  @param revokedAt Database column revoked_at SqlType(timestamptz), Default(None) */
  case class ConsentRow(id: java.util.UUID, personId: java.util.UUID, dictConsentPurposeId: java.util.UUID, noticeVersion: String, grantedAt: java.sql.Timestamp, revokedAt: Option[java.sql.Timestamp] = None)
  /** Table description of table consent. Objects of this class serve as prototypes for rows in queries. */
  class Consent(_tableTag: Tag) extends profile.api.Table[ConsentRow](_tableTag, "consent") {
    def * = ((id, personId, dictConsentPurposeId, noticeVersion, grantedAt, revokedAt)).mapTo[ConsentRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(personId), Rep.Some(dictConsentPurposeId), Rep.Some(noticeVersion), Rep.Some(grantedAt), revokedAt)).shaped.<>({r=>import r._; _1.map(_=> (ConsentRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column person_id SqlType(uuid) */
    val personId: Rep[java.util.UUID] = column[java.util.UUID]("person_id")
    /** Database column dict_consent_purpose_id SqlType(uuid) */
    val dictConsentPurposeId: Rep[java.util.UUID] = column[java.util.UUID]("dict_consent_purpose_id")
    /** Database column notice_version SqlType(varchar) */
    val noticeVersion: Rep[String] = column[String]("notice_version")
    /** Database column granted_at SqlType(timestamptz) */
    val grantedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("granted_at")
    /** Database column revoked_at SqlType(timestamptz), Default(None) */
    val revokedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("revoked_at", O.Default(None))

    /** Foreign key referencing DictConsentPurpose (database name consent_dict_consent_purpose_id_fkey) */
    lazy val dictConsentPurposeFk = foreignKey("consent_dict_consent_purpose_id_fkey", dictConsentPurposeId, DictConsentPurpose)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing Person (database name consent_person_id_fkey) */
    lazy val personFk = foreignKey("consent_person_id_fkey", personId, Person)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
  }
  /** Collection-like TableQuery object for table Consent */
  lazy val Consent = new TableQuery(tag => new Consent(tag))

  /** Entity class storing rows of table CropAreaAlert
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param villageId Database column village_id SqlType(uuid)
   *  @param seasonId Database column season_id SqlType(uuid)
   *  @param dictCropId Database column dict_crop_id SqlType(uuid)
   *  @param observedOn Database column observed_on SqlType(date)
   *  @param fieldsSeen Database column fields_seen SqlType(int4)
   *  @param fieldsDropped Database column fields_dropped SqlType(int4)
   *  @param medianBefore Database column median_before SqlType(numeric), Default(None)
   *  @param medianNow Database column median_now SqlType(numeric), Default(None)
   *  @param comparisonBasis Database column comparison_basis SqlType(varchar), Length(300,true), Default(None)
   *  @param dictAlertStatusId Database column dict_alert_status_id SqlType(uuid)
   *  @param note Database column note SqlType(varchar), Length(500,true), Default(None)
   *  @param actionedBy Database column actioned_by SqlType(uuid), Default(None)
   *  @param actionedAt Database column actioned_at SqlType(timestamptz), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class CropAreaAlertRow(id: java.util.UUID, villageId: java.util.UUID, seasonId: java.util.UUID, dictCropId: java.util.UUID, observedOn: java.sql.Date, fieldsSeen: Int, fieldsDropped: Int, medianBefore: Option[scala.math.BigDecimal] = None, medianNow: Option[scala.math.BigDecimal] = None, comparisonBasis: Option[String] = None, dictAlertStatusId: java.util.UUID, note: Option[String] = None, actionedBy: Option[java.util.UUID] = None, actionedAt: Option[java.sql.Timestamp] = None, createdAt: java.sql.Timestamp)
  /** Table description of table crop_area_alert. Objects of this class serve as prototypes for rows in queries. */
  class CropAreaAlert(_tableTag: Tag) extends profile.api.Table[CropAreaAlertRow](_tableTag, "crop_area_alert") {
    def * = ((id, villageId, seasonId, dictCropId, observedOn, fieldsSeen, fieldsDropped, medianBefore, medianNow, comparisonBasis, dictAlertStatusId, note, actionedBy, actionedAt, createdAt)).mapTo[CropAreaAlertRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(villageId), Rep.Some(seasonId), Rep.Some(dictCropId), Rep.Some(observedOn), Rep.Some(fieldsSeen), Rep.Some(fieldsDropped), medianBefore, medianNow, comparisonBasis, Rep.Some(dictAlertStatusId), note, actionedBy, actionedAt, Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (CropAreaAlertRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7.get, _8, _9, _10, _11.get, _12, _13, _14, _15.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column village_id SqlType(uuid) */
    val villageId: Rep[java.util.UUID] = column[java.util.UUID]("village_id")
    /** Database column season_id SqlType(uuid) */
    val seasonId: Rep[java.util.UUID] = column[java.util.UUID]("season_id")
    /** Database column dict_crop_id SqlType(uuid) */
    val dictCropId: Rep[java.util.UUID] = column[java.util.UUID]("dict_crop_id")
    /** Database column observed_on SqlType(date) */
    val observedOn: Rep[java.sql.Date] = column[java.sql.Date]("observed_on")
    /** Database column fields_seen SqlType(int4) */
    val fieldsSeen: Rep[Int] = column[Int]("fields_seen")
    /** Database column fields_dropped SqlType(int4) */
    val fieldsDropped: Rep[Int] = column[Int]("fields_dropped")
    /** Database column median_before SqlType(numeric), Default(None) */
    val medianBefore: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("median_before", O.Default(None))
    /** Database column median_now SqlType(numeric), Default(None) */
    val medianNow: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("median_now", O.Default(None))
    /** Database column comparison_basis SqlType(varchar), Length(300,true), Default(None) */
    val comparisonBasis: Rep[Option[String]] = column[Option[String]]("comparison_basis", O.Length(300,varying=true), O.Default(None))
    /** Database column dict_alert_status_id SqlType(uuid) */
    val dictAlertStatusId: Rep[java.util.UUID] = column[java.util.UUID]("dict_alert_status_id")
    /** Database column note SqlType(varchar), Length(500,true), Default(None) */
    val note: Rep[Option[String]] = column[Option[String]]("note", O.Length(500,varying=true), O.Default(None))
    /** Database column actioned_by SqlType(uuid), Default(None) */
    val actionedBy: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("actioned_by", O.Default(None))
    /** Database column actioned_at SqlType(timestamptz), Default(None) */
    val actionedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("actioned_at", O.Default(None))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing CropSeason (database name crop_area_alert_season_id_fkey) */
    lazy val cropSeasonFk = foreignKey("crop_area_alert_season_id_fkey", seasonId, CropSeason)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictAlertStatus (database name crop_area_alert_dict_alert_status_id_fkey) */
    lazy val dictAlertStatusFk = foreignKey("crop_area_alert_dict_alert_status_id_fkey", dictAlertStatusId, DictAlertStatus)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictCrop (database name crop_area_alert_dict_crop_id_fkey) */
    lazy val dictCropFk = foreignKey("crop_area_alert_dict_crop_id_fkey", dictCropId, DictCrop)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name crop_area_alert_actioned_by_fkey) */
    lazy val userRoleFk = foreignKey("crop_area_alert_actioned_by_fkey", actionedBy, UserRole)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing Village (database name crop_area_alert_village_id_fkey) */
    lazy val villageFk = foreignKey("crop_area_alert_village_id_fkey", villageId, Village)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (seasonId,villageId) (database name idx_crop_area_alert_season) */
    val index1 = index("idx_crop_area_alert_season", (seasonId, villageId))
    /** Uniqueness Index over (villageId,seasonId,dictCropId,observedOn) (database name unq_crop_area_alert) */
    val index2 = index("unq_crop_area_alert", (villageId, seasonId, dictCropId, observedOn), unique=true)
  }
  /** Collection-like TableQuery object for table CropAreaAlert */
  lazy val CropAreaAlert = new TableQuery(tag => new CropAreaAlert(tag))

  /** Entity class storing rows of table CropBooking
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param parcelId Database column parcel_id SqlType(uuid)
   *  @param seasonId Database column season_id SqlType(uuid)
   *  @param farmerId Database column farmer_id SqlType(uuid), Default(None)
   *  @param reportedBy Database column reported_by SqlType(uuid)
   *  @param sowingDate Database column sowing_date SqlType(date), Default(None)
   *  @param dictIrrigationId Database column dict_irrigation_id SqlType(uuid), Default(None)
   *  @param notes Database column notes SqlType(varchar), Default(None)
   *  @param supersededBy Database column superseded_by SqlType(uuid), Default(None)
   *  @param idempotencyKey Database column idempotency_key SqlType(varchar), Default(None)
   *  @param clientCapturedAt Database column client_captured_at SqlType(timestamptz), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class CropBookingRow(id: java.util.UUID, parcelId: java.util.UUID, seasonId: java.util.UUID, farmerId: Option[java.util.UUID] = None, reportedBy: java.util.UUID, sowingDate: Option[java.sql.Date] = None, dictIrrigationId: Option[java.util.UUID] = None, notes: Option[String] = None, supersededBy: Option[java.util.UUID] = None, idempotencyKey: Option[String] = None, clientCapturedAt: Option[java.sql.Timestamp] = None, createdAt: java.sql.Timestamp)
  /** Table description of table crop_booking. Objects of this class serve as prototypes for rows in queries. */
  class CropBooking(_tableTag: Tag) extends profile.api.Table[CropBookingRow](_tableTag, "crop_booking") {
    def * = ((id, parcelId, seasonId, farmerId, reportedBy, sowingDate, dictIrrigationId, notes, supersededBy, idempotencyKey, clientCapturedAt, createdAt)).mapTo[CropBookingRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(parcelId), Rep.Some(seasonId), farmerId, Rep.Some(reportedBy), sowingDate, dictIrrigationId, notes, supersededBy, idempotencyKey, clientCapturedAt, Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (CropBookingRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5.get, _6, _7, _8, _9, _10, _11, _12.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column parcel_id SqlType(uuid) */
    val parcelId: Rep[java.util.UUID] = column[java.util.UUID]("parcel_id")
    /** Database column season_id SqlType(uuid) */
    val seasonId: Rep[java.util.UUID] = column[java.util.UUID]("season_id")
    /** Database column farmer_id SqlType(uuid), Default(None) */
    val farmerId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("farmer_id", O.Default(None))
    /** Database column reported_by SqlType(uuid) */
    val reportedBy: Rep[java.util.UUID] = column[java.util.UUID]("reported_by")
    /** Database column sowing_date SqlType(date), Default(None) */
    val sowingDate: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("sowing_date", O.Default(None))
    /** Database column dict_irrigation_id SqlType(uuid), Default(None) */
    val dictIrrigationId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("dict_irrigation_id", O.Default(None))
    /** Database column notes SqlType(varchar), Default(None) */
    val notes: Rep[Option[String]] = column[Option[String]]("notes", O.Default(None))
    /** Database column superseded_by SqlType(uuid), Default(None) */
    val supersededBy: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("superseded_by", O.Default(None))
    /** Database column idempotency_key SqlType(varchar), Default(None) */
    val idempotencyKey: Rep[Option[String]] = column[Option[String]]("idempotency_key", O.Default(None))
    /** Database column client_captured_at SqlType(timestamptz), Default(None) */
    val clientCapturedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("client_captured_at", O.Default(None))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing CropBooking (database name crop_booking_superseded_by_fkey) */
    lazy val cropBookingFk = foreignKey("crop_booking_superseded_by_fkey", supersededBy, CropBooking)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing CropSeason (database name crop_booking_season_id_fkey) */
    lazy val cropSeasonFk = foreignKey("crop_booking_season_id_fkey", seasonId, CropSeason)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictIrrigation (database name crop_booking_dict_irrigation_id_fkey) */
    lazy val dictIrrigationFk = foreignKey("crop_booking_dict_irrigation_id_fkey", dictIrrigationId, DictIrrigation)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing Farmer (database name crop_booking_farmer_id_fkey) */
    lazy val farmerFk = foreignKey("crop_booking_farmer_id_fkey", farmerId, Farmer)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing LandParcel (database name crop_booking_parcel_id_fkey) */
    lazy val landParcelFk = foreignKey("crop_booking_parcel_id_fkey", parcelId, LandParcel)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name crop_booking_reported_by_fkey) */
    lazy val userRoleFk = foreignKey("crop_booking_reported_by_fkey", reportedBy, UserRole)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (idempotencyKey) (database name crop_booking_idempotency_key_key) */
    val index1 = index("crop_booking_idempotency_key_key", idempotencyKey, unique=true)
    /** Index over (parcelId,seasonId) (database name idx_crop_booking_parcel_season) */
    val index2 = index("idx_crop_booking_parcel_season", (parcelId, seasonId))
  }
  /** Collection-like TableQuery object for table CropBooking */
  lazy val CropBooking = new TableQuery(tag => new CropBooking(tag))

  /** Entity class storing rows of table CropBookingItem
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param cropBookingId Database column crop_booking_id SqlType(uuid)
   *  @param dictCropId Database column dict_crop_id SqlType(uuid)
   *  @param areaHa Database column area_ha SqlType(numeric)
   *  @param isIntercrop Database column is_intercrop SqlType(bool), Default(false) */
  case class CropBookingItemRow(id: java.util.UUID, cropBookingId: java.util.UUID, dictCropId: java.util.UUID, areaHa: scala.math.BigDecimal, isIntercrop: Boolean = false)
  /** Table description of table crop_booking_item. Objects of this class serve as prototypes for rows in queries. */
  class CropBookingItem(_tableTag: Tag) extends profile.api.Table[CropBookingItemRow](_tableTag, "crop_booking_item") {
    def * = ((id, cropBookingId, dictCropId, areaHa, isIntercrop)).mapTo[CropBookingItemRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(cropBookingId), Rep.Some(dictCropId), Rep.Some(areaHa), Rep.Some(isIntercrop))).shaped.<>({r=>import r._; _1.map(_=> (CropBookingItemRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column crop_booking_id SqlType(uuid) */
    val cropBookingId: Rep[java.util.UUID] = column[java.util.UUID]("crop_booking_id")
    /** Database column dict_crop_id SqlType(uuid) */
    val dictCropId: Rep[java.util.UUID] = column[java.util.UUID]("dict_crop_id")
    /** Database column area_ha SqlType(numeric) */
    val areaHa: Rep[scala.math.BigDecimal] = column[scala.math.BigDecimal]("area_ha")
    /** Database column is_intercrop SqlType(bool), Default(false) */
    val isIntercrop: Rep[Boolean] = column[Boolean]("is_intercrop", O.Default(false))

    /** Foreign key referencing CropBooking (database name crop_booking_item_crop_booking_id_fkey) */
    lazy val cropBookingFk = foreignKey("crop_booking_item_crop_booking_id_fkey", cropBookingId, CropBooking)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictCrop (database name crop_booking_item_dict_crop_id_fkey) */
    lazy val dictCropFk = foreignKey("crop_booking_item_dict_crop_id_fkey", dictCropId, DictCrop)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
  }
  /** Collection-like TableQuery object for table CropBookingItem */
  lazy val CropBookingItem = new TableQuery(tag => new CropBookingItem(tag))

  /** Entity class storing rows of table CropPrediction
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param parcelId Database column parcel_id SqlType(uuid)
   *  @param seasonId Database column season_id SqlType(uuid)
   *  @param modelVersionId Database column model_version_id SqlType(uuid)
   *  @param dictCropId Database column dict_crop_id SqlType(uuid), Default(None)
   *  @param confidence Database column confidence SqlType(numeric), Default(None)
   *  @param probabilities Database column probabilities SqlType(jsonb), Default(None)
   *  @param dictPredictionStatusId Database column dict_prediction_status_id SqlType(uuid)
   *  @param statusReason Database column status_reason SqlType(varchar), Default(None)
   *  @param evidenceCutoff Database column evidence_cutoff SqlType(date)
   *  @param observationCount Database column observation_count SqlType(int4), Default(0)
   *  @param validPixelCount Database column valid_pixel_count SqlType(int4), Default(None)
   *  @param isIllustrative Database column is_illustrative SqlType(bool), Default(false)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param expectedHarvestDate Database column expected_harvest_date SqlType(date), Default(None) */
  case class CropPredictionRow(id: java.util.UUID, parcelId: java.util.UUID, seasonId: java.util.UUID, modelVersionId: java.util.UUID, dictCropId: Option[java.util.UUID] = None, confidence: Option[scala.math.BigDecimal] = None, probabilities: Option[io.circe.Json] = None, dictPredictionStatusId: java.util.UUID, statusReason: Option[String] = None, evidenceCutoff: java.sql.Date, observationCount: Int = 0, validPixelCount: Option[Int] = None, isIllustrative: Boolean = false, createdAt: java.sql.Timestamp, expectedHarvestDate: Option[java.sql.Date] = None)
  /** Table description of table crop_prediction. Objects of this class serve as prototypes for rows in queries. */
  class CropPrediction(_tableTag: Tag) extends profile.api.Table[CropPredictionRow](_tableTag, "crop_prediction") {
    def * = ((id, parcelId, seasonId, modelVersionId, dictCropId, confidence, probabilities, dictPredictionStatusId, statusReason, evidenceCutoff, observationCount, validPixelCount, isIllustrative, createdAt, expectedHarvestDate)).mapTo[CropPredictionRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(parcelId), Rep.Some(seasonId), Rep.Some(modelVersionId), dictCropId, confidence, probabilities, Rep.Some(dictPredictionStatusId), statusReason, Rep.Some(evidenceCutoff), Rep.Some(observationCount), validPixelCount, Rep.Some(isIllustrative), Rep.Some(createdAt), expectedHarvestDate)).shaped.<>({r=>import r._; _1.map(_=> (CropPredictionRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6, _7, _8.get, _9, _10.get, _11.get, _12, _13.get, _14.get, _15)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column parcel_id SqlType(uuid) */
    val parcelId: Rep[java.util.UUID] = column[java.util.UUID]("parcel_id")
    /** Database column season_id SqlType(uuid) */
    val seasonId: Rep[java.util.UUID] = column[java.util.UUID]("season_id")
    /** Database column model_version_id SqlType(uuid) */
    val modelVersionId: Rep[java.util.UUID] = column[java.util.UUID]("model_version_id")
    /** Database column dict_crop_id SqlType(uuid), Default(None) */
    val dictCropId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("dict_crop_id", O.Default(None))
    /** Database column confidence SqlType(numeric), Default(None) */
    val confidence: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("confidence", O.Default(None))
    /** Database column probabilities SqlType(jsonb), Default(None) */
    val probabilities: Rep[Option[io.circe.Json]] = column[Option[io.circe.Json]]("probabilities", O.Default(None))
    /** Database column dict_prediction_status_id SqlType(uuid) */
    val dictPredictionStatusId: Rep[java.util.UUID] = column[java.util.UUID]("dict_prediction_status_id")
    /** Database column status_reason SqlType(varchar), Default(None) */
    val statusReason: Rep[Option[String]] = column[Option[String]]("status_reason", O.Default(None))
    /** Database column evidence_cutoff SqlType(date) */
    val evidenceCutoff: Rep[java.sql.Date] = column[java.sql.Date]("evidence_cutoff")
    /** Database column observation_count SqlType(int4), Default(0) */
    val observationCount: Rep[Int] = column[Int]("observation_count", O.Default(0))
    /** Database column valid_pixel_count SqlType(int4), Default(None) */
    val validPixelCount: Rep[Option[Int]] = column[Option[Int]]("valid_pixel_count", O.Default(None))
    /** Database column is_illustrative SqlType(bool), Default(false) */
    val isIllustrative: Rep[Boolean] = column[Boolean]("is_illustrative", O.Default(false))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column expected_harvest_date SqlType(date), Default(None) */
    val expectedHarvestDate: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("expected_harvest_date", O.Default(None))

    /** Foreign key referencing CropSeason (database name crop_prediction_season_id_fkey) */
    lazy val cropSeasonFk = foreignKey("crop_prediction_season_id_fkey", seasonId, CropSeason)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictCrop (database name crop_prediction_dict_crop_id_fkey) */
    lazy val dictCropFk = foreignKey("crop_prediction_dict_crop_id_fkey", dictCropId, DictCrop)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictPredictionStatus (database name crop_prediction_dict_prediction_status_id_fkey) */
    lazy val dictPredictionStatusFk = foreignKey("crop_prediction_dict_prediction_status_id_fkey", dictPredictionStatusId, DictPredictionStatus)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing LandParcel (database name crop_prediction_parcel_id_fkey) */
    lazy val landParcelFk = foreignKey("crop_prediction_parcel_id_fkey", parcelId, LandParcel)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing ModelVersion (database name crop_prediction_model_version_id_fkey) */
    lazy val modelVersionFk = foreignKey("crop_prediction_model_version_id_fkey", modelVersionId, ModelVersion)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (parcelId,seasonId,createdAt) (database name idx_crop_prediction_parcel_season) */
    val index1 = index("idx_crop_prediction_parcel_season", (parcelId, seasonId, createdAt))
  }
  /** Collection-like TableQuery object for table CropPrediction */
  lazy val CropPrediction = new TableQuery(tag => new CropPrediction(tag))

  /** Entity class storing rows of table CropRecord
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param parcelId Database column parcel_id SqlType(uuid)
   *  @param seasonId Database column season_id SqlType(uuid)
   *  @param dictCropId Database column dict_crop_id SqlType(uuid)
   *  @param sownAreaHa Database column sown_area_ha SqlType(numeric), Default(None)
   *  @param sowingDate Database column sowing_date SqlType(date), Default(None)
   *  @param recordedByRole Database column recorded_by_role SqlType(varchar), Length(40,true), Default(None)
   *  @param sourceReference Database column source_reference SqlType(varchar), Length(200,true)
   *  @param batchId Database column batch_id SqlType(uuid)
   *  @param importedBy Database column imported_by SqlType(uuid)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param updatedAt Database column updated_at SqlType(timestamptz), Default(None) */
  case class CropRecordRow(id: java.util.UUID, parcelId: java.util.UUID, seasonId: java.util.UUID, dictCropId: java.util.UUID, sownAreaHa: Option[scala.math.BigDecimal] = None, sowingDate: Option[java.sql.Date] = None, recordedByRole: Option[String] = None, sourceReference: String, batchId: java.util.UUID, importedBy: java.util.UUID, createdAt: java.sql.Timestamp, updatedAt: Option[java.sql.Timestamp] = None)
  /** Table description of table crop_record. Objects of this class serve as prototypes for rows in queries. */
  class CropRecord(_tableTag: Tag) extends profile.api.Table[CropRecordRow](_tableTag, "crop_record") {
    def * = ((id, parcelId, seasonId, dictCropId, sownAreaHa, sowingDate, recordedByRole, sourceReference, batchId, importedBy, createdAt, updatedAt)).mapTo[CropRecordRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(parcelId), Rep.Some(seasonId), Rep.Some(dictCropId), sownAreaHa, sowingDate, recordedByRole, Rep.Some(sourceReference), Rep.Some(batchId), Rep.Some(importedBy), Rep.Some(createdAt), updatedAt)).shaped.<>({r=>import r._; _1.map(_=> (CropRecordRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6, _7, _8.get, _9.get, _10.get, _11.get, _12)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column parcel_id SqlType(uuid) */
    val parcelId: Rep[java.util.UUID] = column[java.util.UUID]("parcel_id")
    /** Database column season_id SqlType(uuid) */
    val seasonId: Rep[java.util.UUID] = column[java.util.UUID]("season_id")
    /** Database column dict_crop_id SqlType(uuid) */
    val dictCropId: Rep[java.util.UUID] = column[java.util.UUID]("dict_crop_id")
    /** Database column sown_area_ha SqlType(numeric), Default(None) */
    val sownAreaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("sown_area_ha", O.Default(None))
    /** Database column sowing_date SqlType(date), Default(None) */
    val sowingDate: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("sowing_date", O.Default(None))
    /** Database column recorded_by_role SqlType(varchar), Length(40,true), Default(None) */
    val recordedByRole: Rep[Option[String]] = column[Option[String]]("recorded_by_role", O.Length(40,varying=true), O.Default(None))
    /** Database column source_reference SqlType(varchar), Length(200,true) */
    val sourceReference: Rep[String] = column[String]("source_reference", O.Length(200,varying=true))
    /** Database column batch_id SqlType(uuid) */
    val batchId: Rep[java.util.UUID] = column[java.util.UUID]("batch_id")
    /** Database column imported_by SqlType(uuid) */
    val importedBy: Rep[java.util.UUID] = column[java.util.UUID]("imported_by")
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column updated_at SqlType(timestamptz), Default(None) */
    val updatedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("updated_at", O.Default(None))

    /** Foreign key referencing CropSeason (database name crop_record_season_id_fkey) */
    lazy val cropSeasonFk = foreignKey("crop_record_season_id_fkey", seasonId, CropSeason)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictCrop (database name crop_record_dict_crop_id_fkey) */
    lazy val dictCropFk = foreignKey("crop_record_dict_crop_id_fkey", dictCropId, DictCrop)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing LandParcel (database name crop_record_parcel_id_fkey) */
    lazy val landParcelFk = foreignKey("crop_record_parcel_id_fkey", parcelId, LandParcel)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name crop_record_imported_by_fkey) */
    lazy val userRoleFk = foreignKey("crop_record_imported_by_fkey", importedBy, UserRole)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (batchId) (database name idx_crop_record_batch) */
    val index1 = index("idx_crop_record_batch", batchId)
    /** Uniqueness Index over (parcelId,seasonId,dictCropId) (database name unq_crop_record) */
    val index2 = index("unq_crop_record", (parcelId, seasonId, dictCropId), unique=true)
  }
  /** Collection-like TableQuery object for table CropRecord */
  lazy val CropRecord = new TableQuery(tag => new CropRecord(tag))

  /** Entity class storing rows of table CropSeason
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param dictSeasonTypeId Database column dict_season_type_id SqlType(uuid)
   *  @param agriYear Database column agri_year SqlType(varchar)
   *  @param startDate Database column start_date SqlType(date)
   *  @param endDate Database column end_date SqlType(date)
   *  @param bookingOpen Database column booking_open SqlType(bool), Default(false)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param bookingOpenedAt Database column booking_opened_at SqlType(timestamptz), Default(None)
   *  @param bookingClosedAt Database column booking_closed_at SqlType(timestamptz), Default(None)
   *  @param updatedAt Database column updated_at SqlType(timestamptz), Default(None) */
  case class CropSeasonRow(id: java.util.UUID, dictSeasonTypeId: java.util.UUID, agriYear: String, startDate: java.sql.Date, endDate: java.sql.Date, bookingOpen: Boolean = false, active: Boolean = true, createdAt: java.sql.Timestamp, bookingOpenedAt: Option[java.sql.Timestamp] = None, bookingClosedAt: Option[java.sql.Timestamp] = None, updatedAt: Option[java.sql.Timestamp] = None)
  /** Table description of table crop_season. Objects of this class serve as prototypes for rows in queries. */
  class CropSeason(_tableTag: Tag) extends profile.api.Table[CropSeasonRow](_tableTag, "crop_season") {
    def * = ((id, dictSeasonTypeId, agriYear, startDate, endDate, bookingOpen, active, createdAt, bookingOpenedAt, bookingClosedAt, updatedAt)).mapTo[CropSeasonRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(dictSeasonTypeId), Rep.Some(agriYear), Rep.Some(startDate), Rep.Some(endDate), Rep.Some(bookingOpen), Rep.Some(active), Rep.Some(createdAt), bookingOpenedAt, bookingClosedAt, updatedAt)).shaped.<>({r=>import r._; _1.map(_=> (CropSeasonRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7.get, _8.get, _9, _10, _11)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column dict_season_type_id SqlType(uuid) */
    val dictSeasonTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dict_season_type_id")
    /** Database column agri_year SqlType(varchar) */
    val agriYear: Rep[String] = column[String]("agri_year")
    /** Database column start_date SqlType(date) */
    val startDate: Rep[java.sql.Date] = column[java.sql.Date]("start_date")
    /** Database column end_date SqlType(date) */
    val endDate: Rep[java.sql.Date] = column[java.sql.Date]("end_date")
    /** Database column booking_open SqlType(bool), Default(false) */
    val bookingOpen: Rep[Boolean] = column[Boolean]("booking_open", O.Default(false))
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column booking_opened_at SqlType(timestamptz), Default(None) */
    val bookingOpenedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("booking_opened_at", O.Default(None))
    /** Database column booking_closed_at SqlType(timestamptz), Default(None) */
    val bookingClosedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("booking_closed_at", O.Default(None))
    /** Database column updated_at SqlType(timestamptz), Default(None) */
    val updatedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("updated_at", O.Default(None))

    /** Foreign key referencing DictSeasonType (database name crop_season_dict_season_type_id_fkey) */
    lazy val dictSeasonTypeFk = foreignKey("crop_season_dict_season_type_id_fkey", dictSeasonTypeId, DictSeasonType)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (dictSeasonTypeId,agriYear) (database name unq_crop_season) */
    val index1 = index("unq_crop_season", (dictSeasonTypeId, agriYear), unique=true)
  }
  /** Collection-like TableQuery object for table CropSeason */
  lazy val CropSeason = new TableQuery(tag => new CropSeason(tag))

  /** Entity class storing rows of table CropStressAlert
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param parcelId Database column parcel_id SqlType(uuid)
   *  @param seasonId Database column season_id SqlType(uuid)
   *  @param observationId Database column observation_id SqlType(uuid), Default(None)
   *  @param metric Database column metric SqlType(varchar)
   *  @param observedValue Database column observed_value SqlType(numeric), Default(None)
   *  @param expectedValue Database column expected_value SqlType(numeric), Default(None)
   *  @param zScore Database column z_score SqlType(numeric), Default(None)
   *  @param comparisonBasis Database column comparison_basis SqlType(varchar), Default(None)
   *  @param dictAlertStatusId Database column dict_alert_status_id SqlType(uuid)
   *  @param taskId Database column task_id SqlType(uuid), Default(None)
   *  @param isIllustrative Database column is_illustrative SqlType(bool), Default(false)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class CropStressAlertRow(id: java.util.UUID, parcelId: java.util.UUID, seasonId: java.util.UUID, observationId: Option[java.util.UUID] = None, metric: String, observedValue: Option[scala.math.BigDecimal] = None, expectedValue: Option[scala.math.BigDecimal] = None, zScore: Option[scala.math.BigDecimal] = None, comparisonBasis: Option[String] = None, dictAlertStatusId: java.util.UUID, taskId: Option[java.util.UUID] = None, isIllustrative: Boolean = false, createdAt: java.sql.Timestamp)
  /** Table description of table crop_stress_alert. Objects of this class serve as prototypes for rows in queries. */
  class CropStressAlert(_tableTag: Tag) extends profile.api.Table[CropStressAlertRow](_tableTag, "crop_stress_alert") {
    def * = ((id, parcelId, seasonId, observationId, metric, observedValue, expectedValue, zScore, comparisonBasis, dictAlertStatusId, taskId, isIllustrative, createdAt)).mapTo[CropStressAlertRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(parcelId), Rep.Some(seasonId), observationId, Rep.Some(metric), observedValue, expectedValue, zScore, comparisonBasis, Rep.Some(dictAlertStatusId), taskId, Rep.Some(isIllustrative), Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (CropStressAlertRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5.get, _6, _7, _8, _9, _10.get, _11, _12.get, _13.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column parcel_id SqlType(uuid) */
    val parcelId: Rep[java.util.UUID] = column[java.util.UUID]("parcel_id")
    /** Database column season_id SqlType(uuid) */
    val seasonId: Rep[java.util.UUID] = column[java.util.UUID]("season_id")
    /** Database column observation_id SqlType(uuid), Default(None) */
    val observationId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("observation_id", O.Default(None))
    /** Database column metric SqlType(varchar) */
    val metric: Rep[String] = column[String]("metric")
    /** Database column observed_value SqlType(numeric), Default(None) */
    val observedValue: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("observed_value", O.Default(None))
    /** Database column expected_value SqlType(numeric), Default(None) */
    val expectedValue: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("expected_value", O.Default(None))
    /** Database column z_score SqlType(numeric), Default(None) */
    val zScore: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("z_score", O.Default(None))
    /** Database column comparison_basis SqlType(varchar), Default(None) */
    val comparisonBasis: Rep[Option[String]] = column[Option[String]]("comparison_basis", O.Default(None))
    /** Database column dict_alert_status_id SqlType(uuid) */
    val dictAlertStatusId: Rep[java.util.UUID] = column[java.util.UUID]("dict_alert_status_id")
    /** Database column task_id SqlType(uuid), Default(None) */
    val taskId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("task_id", O.Default(None))
    /** Database column is_illustrative SqlType(bool), Default(false) */
    val isIllustrative: Rep[Boolean] = column[Boolean]("is_illustrative", O.Default(false))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing CropSeason (database name crop_stress_alert_season_id_fkey) */
    lazy val cropSeasonFk = foreignKey("crop_stress_alert_season_id_fkey", seasonId, CropSeason)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictAlertStatus (database name crop_stress_alert_dict_alert_status_id_fkey) */
    lazy val dictAlertStatusFk = foreignKey("crop_stress_alert_dict_alert_status_id_fkey", dictAlertStatusId, DictAlertStatus)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing InspectionTask (database name crop_stress_alert_task_id_fkey) */
    lazy val inspectionTaskFk = foreignKey("crop_stress_alert_task_id_fkey", taskId, InspectionTask)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing LandParcel (database name crop_stress_alert_parcel_id_fkey) */
    lazy val landParcelFk = foreignKey("crop_stress_alert_parcel_id_fkey", parcelId, LandParcel)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing SatelliteObservation (database name crop_stress_alert_observation_id_fkey) */
    lazy val satelliteObservationFk = foreignKey("crop_stress_alert_observation_id_fkey", observationId, SatelliteObservation)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (parcelId,seasonId) (database name idx_crop_stress_alert_parcel) */
    val index1 = index("idx_crop_stress_alert_parcel", (parcelId, seasonId))
    /** Uniqueness Index over (parcelId,seasonId,observationId,metric) (database name unq_crop_stress_alert_obs) */
    val index2 = index("unq_crop_stress_alert_obs", (parcelId, seasonId, observationId, metric), unique=true)
  }
  /** Collection-like TableQuery object for table CropStressAlert */
  lazy val CropStressAlert = new TableQuery(tag => new CropStressAlert(tag))

  /** Entity class storing rows of table CropVerification
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param parcelId Database column parcel_id SqlType(uuid)
   *  @param seasonId Database column season_id SqlType(uuid)
   *  @param predictionId Database column prediction_id SqlType(uuid), Default(None)
   *  @param taskId Database column task_id SqlType(uuid), Default(None)
   *  @param dictEvidenceSourceId Database column dict_evidence_source_id SqlType(uuid)
   *  @param dictVerificationDecisionId Database column dict_verification_decision_id SqlType(uuid)
   *  @param dictCropId Database column dict_crop_id SqlType(uuid)
   *  @param sownAreaHa Database column sown_area_ha SqlType(numeric), Default(None)
   *  @param verifiedBy Database column verified_by SqlType(uuid)
   *  @param notes Database column notes SqlType(varchar), Default(None)
   *  @param location Database column location SqlType(geometry), Default(None)
   *  @param gpsAccuracyM Database column gps_accuracy_m SqlType(numeric), Default(None)
   *  @param capturedAt Database column captured_at SqlType(timestamptz), Default(None)
   *  @param uploadedAt Database column uploaded_at SqlType(timestamptz)
   *  @param idempotencyKey Database column idempotency_key SqlType(varchar), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class CropVerificationRow(id: java.util.UUID, parcelId: java.util.UUID, seasonId: java.util.UUID, predictionId: Option[java.util.UUID] = None, taskId: Option[java.util.UUID] = None, dictEvidenceSourceId: java.util.UUID, dictVerificationDecisionId: java.util.UUID, dictCropId: java.util.UUID, sownAreaHa: Option[scala.math.BigDecimal] = None, verifiedBy: java.util.UUID, notes: Option[String] = None, location: Option[org.locationtech.jts.geom.Geometry] = None, gpsAccuracyM: Option[scala.math.BigDecimal] = None, capturedAt: Option[java.sql.Timestamp] = None, uploadedAt: java.sql.Timestamp, idempotencyKey: Option[String] = None, createdAt: java.sql.Timestamp)
  /** Table description of table crop_verification. Objects of this class serve as prototypes for rows in queries. */
  class CropVerification(_tableTag: Tag) extends profile.api.Table[CropVerificationRow](_tableTag, "crop_verification") {
    def * = ((id, parcelId, seasonId, predictionId, taskId, dictEvidenceSourceId, dictVerificationDecisionId, dictCropId, sownAreaHa, verifiedBy, notes, location, gpsAccuracyM, capturedAt, uploadedAt, idempotencyKey, createdAt)).mapTo[CropVerificationRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(parcelId), Rep.Some(seasonId), predictionId, taskId, Rep.Some(dictEvidenceSourceId), Rep.Some(dictVerificationDecisionId), Rep.Some(dictCropId), sownAreaHa, Rep.Some(verifiedBy), notes, location, gpsAccuracyM, capturedAt, Rep.Some(uploadedAt), idempotencyKey, Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (CropVerificationRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5, _6.get, _7.get, _8.get, _9, _10.get, _11, _12, _13, _14, _15.get, _16, _17.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column parcel_id SqlType(uuid) */
    val parcelId: Rep[java.util.UUID] = column[java.util.UUID]("parcel_id")
    /** Database column season_id SqlType(uuid) */
    val seasonId: Rep[java.util.UUID] = column[java.util.UUID]("season_id")
    /** Database column prediction_id SqlType(uuid), Default(None) */
    val predictionId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("prediction_id", O.Default(None))
    /** Database column task_id SqlType(uuid), Default(None) */
    val taskId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("task_id", O.Default(None))
    /** Database column dict_evidence_source_id SqlType(uuid) */
    val dictEvidenceSourceId: Rep[java.util.UUID] = column[java.util.UUID]("dict_evidence_source_id")
    /** Database column dict_verification_decision_id SqlType(uuid) */
    val dictVerificationDecisionId: Rep[java.util.UUID] = column[java.util.UUID]("dict_verification_decision_id")
    /** Database column dict_crop_id SqlType(uuid) */
    val dictCropId: Rep[java.util.UUID] = column[java.util.UUID]("dict_crop_id")
    /** Database column sown_area_ha SqlType(numeric), Default(None) */
    val sownAreaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("sown_area_ha", O.Default(None))
    /** Database column verified_by SqlType(uuid) */
    val verifiedBy: Rep[java.util.UUID] = column[java.util.UUID]("verified_by")
    /** Database column notes SqlType(varchar), Default(None) */
    val notes: Rep[Option[String]] = column[Option[String]]("notes", O.Default(None))
    /** Database column location SqlType(geometry), Default(None) */
    val location: Rep[Option[org.locationtech.jts.geom.Geometry]] = column[Option[org.locationtech.jts.geom.Geometry]]("location", O.Default(None))
    /** Database column gps_accuracy_m SqlType(numeric), Default(None) */
    val gpsAccuracyM: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("gps_accuracy_m", O.Default(None))
    /** Database column captured_at SqlType(timestamptz), Default(None) */
    val capturedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("captured_at", O.Default(None))
    /** Database column uploaded_at SqlType(timestamptz) */
    val uploadedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("uploaded_at")
    /** Database column idempotency_key SqlType(varchar), Default(None) */
    val idempotencyKey: Rep[Option[String]] = column[Option[String]]("idempotency_key", O.Default(None))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing CropPrediction (database name crop_verification_prediction_id_fkey) */
    lazy val cropPredictionFk = foreignKey("crop_verification_prediction_id_fkey", predictionId, CropPrediction)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing CropSeason (database name crop_verification_season_id_fkey) */
    lazy val cropSeasonFk = foreignKey("crop_verification_season_id_fkey", seasonId, CropSeason)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictCrop (database name crop_verification_dict_crop_id_fkey) */
    lazy val dictCropFk = foreignKey("crop_verification_dict_crop_id_fkey", dictCropId, DictCrop)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictEvidenceSource (database name crop_verification_dict_evidence_source_id_fkey) */
    lazy val dictEvidenceSourceFk = foreignKey("crop_verification_dict_evidence_source_id_fkey", dictEvidenceSourceId, DictEvidenceSource)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictVerificationDecision (database name crop_verification_dict_verification_decision_id_fkey) */
    lazy val dictVerificationDecisionFk = foreignKey("crop_verification_dict_verification_decision_id_fkey", dictVerificationDecisionId, DictVerificationDecision)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing InspectionTask (database name fk_crop_verification_task) */
    lazy val inspectionTaskFk = foreignKey("fk_crop_verification_task", taskId, InspectionTask)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing LandParcel (database name crop_verification_parcel_id_fkey) */
    lazy val landParcelFk = foreignKey("crop_verification_parcel_id_fkey", parcelId, LandParcel)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name crop_verification_verified_by_fkey) */
    lazy val userRoleFk = foreignKey("crop_verification_verified_by_fkey", verifiedBy, UserRole)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (idempotencyKey) (database name crop_verification_idempotency_key_key) */
    val index1 = index("crop_verification_idempotency_key_key", idempotencyKey, unique=true)
    /** Index over (parcelId,seasonId,createdAt) (database name idx_crop_verification_parcel_season) */
    val index2 = index("idx_crop_verification_parcel_season", (parcelId, seasonId, createdAt))
  }
  /** Collection-like TableQuery object for table CropVerification */
  lazy val CropVerification = new TableQuery(tag => new CropVerification(tag))

  /** Entity class storing rows of table CropYieldNorm
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param districtId Database column district_id SqlType(uuid), Default(None)
   *  @param dictCropId Database column dict_crop_id SqlType(uuid)
   *  @param dictSeasonTypeId Database column dict_season_type_id SqlType(uuid)
   *  @param yieldTPerHa Database column yield_t_per_ha SqlType(numeric)
   *  @param produce Database column produce SqlType(varchar)
   *  @param source Database column source SqlType(varchar)
   *  @param isAssumption Database column is_assumption SqlType(bool), Default(true)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param harvestEarliestDay Database column harvest_earliest_day SqlType(int4), Default(None)
   *  @param harvestTypicalDay Database column harvest_typical_day SqlType(int4), Default(None)
   *  @param harvestLatestDay Database column harvest_latest_day SqlType(int4), Default(None) */
  case class CropYieldNormRow(id: java.util.UUID, districtId: Option[java.util.UUID] = None, dictCropId: java.util.UUID, dictSeasonTypeId: java.util.UUID, yieldTPerHa: scala.math.BigDecimal, produce: String, source: String, isAssumption: Boolean = true, createdAt: java.sql.Timestamp, harvestEarliestDay: Option[Int] = None, harvestTypicalDay: Option[Int] = None, harvestLatestDay: Option[Int] = None)
  /** Table description of table crop_yield_norm. Objects of this class serve as prototypes for rows in queries. */
  class CropYieldNorm(_tableTag: Tag) extends profile.api.Table[CropYieldNormRow](_tableTag, "crop_yield_norm") {
    def * = ((id, districtId, dictCropId, dictSeasonTypeId, yieldTPerHa, produce, source, isAssumption, createdAt, harvestEarliestDay, harvestTypicalDay, harvestLatestDay)).mapTo[CropYieldNormRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), districtId, Rep.Some(dictCropId), Rep.Some(dictSeasonTypeId), Rep.Some(yieldTPerHa), Rep.Some(produce), Rep.Some(source), Rep.Some(isAssumption), Rep.Some(createdAt), harvestEarliestDay, harvestTypicalDay, harvestLatestDay)).shaped.<>({r=>import r._; _1.map(_=> (CropYieldNormRow.apply _).tupled((_1.get, _2, _3.get, _4.get, _5.get, _6.get, _7.get, _8.get, _9.get, _10, _11, _12)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column district_id SqlType(uuid), Default(None) */
    val districtId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("district_id", O.Default(None))
    /** Database column dict_crop_id SqlType(uuid) */
    val dictCropId: Rep[java.util.UUID] = column[java.util.UUID]("dict_crop_id")
    /** Database column dict_season_type_id SqlType(uuid) */
    val dictSeasonTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dict_season_type_id")
    /** Database column yield_t_per_ha SqlType(numeric) */
    val yieldTPerHa: Rep[scala.math.BigDecimal] = column[scala.math.BigDecimal]("yield_t_per_ha")
    /** Database column produce SqlType(varchar) */
    val produce: Rep[String] = column[String]("produce")
    /** Database column source SqlType(varchar) */
    val source: Rep[String] = column[String]("source")
    /** Database column is_assumption SqlType(bool), Default(true) */
    val isAssumption: Rep[Boolean] = column[Boolean]("is_assumption", O.Default(true))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column harvest_earliest_day SqlType(int4), Default(None) */
    val harvestEarliestDay: Rep[Option[Int]] = column[Option[Int]]("harvest_earliest_day", O.Default(None))
    /** Database column harvest_typical_day SqlType(int4), Default(None) */
    val harvestTypicalDay: Rep[Option[Int]] = column[Option[Int]]("harvest_typical_day", O.Default(None))
    /** Database column harvest_latest_day SqlType(int4), Default(None) */
    val harvestLatestDay: Rep[Option[Int]] = column[Option[Int]]("harvest_latest_day", O.Default(None))

    /** Foreign key referencing DictCrop (database name crop_yield_norm_dict_crop_id_fkey) */
    lazy val dictCropFk = foreignKey("crop_yield_norm_dict_crop_id_fkey", dictCropId, DictCrop)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictSeasonType (database name crop_yield_norm_dict_season_type_id_fkey) */
    lazy val dictSeasonTypeFk = foreignKey("crop_yield_norm_dict_season_type_id_fkey", dictSeasonTypeId, DictSeasonType)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing District (database name crop_yield_norm_district_id_fkey) */
    lazy val districtFk = foreignKey("crop_yield_norm_district_id_fkey", districtId, District)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
  }
  /** Collection-like TableQuery object for table CropYieldNorm */
  lazy val CropYieldNorm = new TableQuery(tag => new CropYieldNorm(tag))

  /** Entity class storing rows of table DictAlertStatus
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictAlertStatusRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_alert_status. Objects of this class serve as prototypes for rows in queries. */
  class DictAlertStatus(_tableTag: Tag) extends profile.api.Table[DictAlertStatusRow](_tableTag, "dict_alert_status") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictAlertStatusRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictAlertStatusRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_alert_status_code) */
    val index1 = index("unq_dict_alert_status_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictAlertStatus */
  lazy val DictAlertStatus = new TableQuery(tag => new DictAlertStatus(tag))

  /** Entity class storing rows of table DictConsentPurpose
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictConsentPurposeRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_consent_purpose. Objects of this class serve as prototypes for rows in queries. */
  class DictConsentPurpose(_tableTag: Tag) extends profile.api.Table[DictConsentPurposeRow](_tableTag, "dict_consent_purpose") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictConsentPurposeRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictConsentPurposeRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_consent_purpose_code) */
    val index1 = index("unq_dict_consent_purpose_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictConsentPurpose */
  lazy val DictConsentPurpose = new TableQuery(tag => new DictConsentPurpose(tag))

  /** Entity class storing rows of table DictCrop
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictCropRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_crop. Objects of this class serve as prototypes for rows in queries. */
  class DictCrop(_tableTag: Tag) extends profile.api.Table[DictCropRow](_tableTag, "dict_crop") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictCropRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictCropRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_crop_code) */
    val index1 = index("unq_dict_crop_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictCrop */
  lazy val DictCrop = new TableQuery(tag => new DictCrop(tag))

  /** Entity class storing rows of table DictEvidenceSource
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictEvidenceSourceRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_evidence_source. Objects of this class serve as prototypes for rows in queries. */
  class DictEvidenceSource(_tableTag: Tag) extends profile.api.Table[DictEvidenceSourceRow](_tableTag, "dict_evidence_source") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictEvidenceSourceRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictEvidenceSourceRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_evidence_source_code) */
    val index1 = index("unq_dict_evidence_source_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictEvidenceSource */
  lazy val DictEvidenceSource = new TableQuery(tag => new DictEvidenceSource(tag))

  /** Entity class storing rows of table DictGender
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictGenderRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_gender. Objects of this class serve as prototypes for rows in queries. */
  class DictGender(_tableTag: Tag) extends profile.api.Table[DictGenderRow](_tableTag, "dict_gender") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictGenderRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictGenderRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_gender_code) */
    val index1 = index("unq_dict_gender_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictGender */
  lazy val DictGender = new TableQuery(tag => new DictGender(tag))

  /** Entity class storing rows of table DictGeoLevel
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictGeoLevelRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_geo_level. Objects of this class serve as prototypes for rows in queries. */
  class DictGeoLevel(_tableTag: Tag) extends profile.api.Table[DictGeoLevelRow](_tableTag, "dict_geo_level") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictGeoLevelRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictGeoLevelRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_geo_level_code) */
    val index1 = index("unq_dict_geo_level_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictGeoLevel */
  lazy val DictGeoLevel = new TableQuery(tag => new DictGeoLevel(tag))

  /** Entity class storing rows of table DictGeometryStatus
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictGeometryStatusRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_geometry_status. Objects of this class serve as prototypes for rows in queries. */
  class DictGeometryStatus(_tableTag: Tag) extends profile.api.Table[DictGeometryStatusRow](_tableTag, "dict_geometry_status") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictGeometryStatusRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictGeometryStatusRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_geometry_status_code) */
    val index1 = index("unq_dict_geometry_status_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictGeometryStatus */
  lazy val DictGeometryStatus = new TableQuery(tag => new DictGeometryStatus(tag))

  /** Entity class storing rows of table Dictionary
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictionaryRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dictionary. Objects of this class serve as prototypes for rows in queries. */
  class Dictionary(_tableTag: Tag) extends profile.api.Table[DictionaryRow](_tableTag, "dictionary") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictionaryRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictionaryRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Foreign key referencing DictionaryType (database name dictionary_dictionary_type_id_fkey) */
    lazy val dictionaryTypeFk = foreignKey("dictionary_dictionary_type_id_fkey", dictionaryTypeId, DictionaryType)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (dictionaryTypeId,code) (database name unq_code_type) */
    val index1 = index("unq_code_type", (dictionaryTypeId, code), unique=true)
  }
  /** Collection-like TableQuery object for table Dictionary */
  lazy val Dictionary = new TableQuery(tag => new Dictionary(tag))

  /** Entity class storing rows of table DictionaryType
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar), Default(None)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param createdDate Database column created_date SqlType(timestamp)
   *  @param systemGenerated Database column system_generated SqlType(bool)
   *  @param startDate Database column start_date SqlType(date)
   *  @param endDate Database column end_date SqlType(date), Default(None)
   *  @param tableNameX Database column table_name SqlType(varchar) */
  case class DictionaryTypeRow(id: java.util.UUID, code: String, description: String, displayName: Option[String] = None, displayNameTe: Option[String] = None, createdDate: java.sql.Timestamp, systemGenerated: Boolean, startDate: Option[java.sql.Date], endDate: Option[java.sql.Date] = None, tableNameX: String)
  /** Table description of table dictionary_type. Objects of this class serve as prototypes for rows in queries.
   *  NOTE: The following names collided with Scala method names and were disambiguated: tableName */
  class DictionaryType(_tableTag: Tag) extends profile.api.Table[DictionaryTypeRow](_tableTag, "dictionary_type") {
    def * = ((id, code, description, displayName, displayNameTe, createdDate, systemGenerated, startDate, endDate, tableNameX)).mapTo[DictionaryTypeRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), displayName, displayNameTe, Rep.Some(createdDate), Rep.Some(systemGenerated), startDate, endDate, Rep.Some(tableNameX))).shaped.<>({r=>import r._; _1.map(_=> (DictionaryTypeRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5, _6.get, _7.get, _8, _9, _10.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar), Default(None) */
    val displayName: Rep[Option[String]] = column[Option[String]]("display_name", O.Default(None))
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column created_date SqlType(timestamp) */
    val createdDate: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_date")
    /** Database column system_generated SqlType(bool) */
    val systemGenerated: Rep[Boolean] = column[Boolean]("system_generated")
    /** Database column start_date SqlType(date) */
    val startDate: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("start_date")
    /** Database column end_date SqlType(date), Default(None) */
    val endDate: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("end_date", O.Default(None))
    /** Database column table_name SqlType(varchar)
     *  NOTE: The name was disambiguated because it collided with Slick's method Table#tableName. */
    val tableNameX: Rep[String] = column[String]("table_name")

    /** Uniqueness Index over (code) (database name dictionary_type_code_key) */
    val index1 = index("dictionary_type_code_key", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictionaryType */
  lazy val DictionaryType = new TableQuery(tag => new DictionaryType(tag))

  /** Entity class storing rows of table DictIrrigation
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictIrrigationRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_irrigation. Objects of this class serve as prototypes for rows in queries. */
  class DictIrrigation(_tableTag: Tag) extends profile.api.Table[DictIrrigationRow](_tableTag, "dict_irrigation") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictIrrigationRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictIrrigationRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_irrigation_code) */
    val index1 = index("unq_dict_irrigation_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictIrrigation */
  lazy val DictIrrigation = new TableQuery(tag => new DictIrrigation(tag))

  /** Entity class storing rows of table DictJobStatus
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictJobStatusRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_job_status. Objects of this class serve as prototypes for rows in queries. */
  class DictJobStatus(_tableTag: Tag) extends profile.api.Table[DictJobStatusRow](_tableTag, "dict_job_status") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictJobStatusRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictJobStatusRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_job_status_code) */
    val index1 = index("unq_dict_job_status_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictJobStatus */
  lazy val DictJobStatus = new TableQuery(tag => new DictJobStatus(tag))

  /** Entity class storing rows of table DictJobType
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictJobTypeRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_job_type. Objects of this class serve as prototypes for rows in queries. */
  class DictJobType(_tableTag: Tag) extends profile.api.Table[DictJobTypeRow](_tableTag, "dict_job_type") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictJobTypeRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictJobTypeRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_job_type_code) */
    val index1 = index("unq_dict_job_type_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictJobType */
  lazy val DictJobType = new TableQuery(tag => new DictJobType(tag))

  /** Entity class storing rows of table DictLanguage
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictLanguageRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_language. Objects of this class serve as prototypes for rows in queries. */
  class DictLanguage(_tableTag: Tag) extends profile.api.Table[DictLanguageRow](_tableTag, "dict_language") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictLanguageRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictLanguageRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_language_code) */
    val index1 = index("unq_dict_language_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictLanguage */
  lazy val DictLanguage = new TableQuery(tag => new DictLanguage(tag))

  /** Entity class storing rows of table DictLinkSource
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictLinkSourceRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_link_source. Objects of this class serve as prototypes for rows in queries. */
  class DictLinkSource(_tableTag: Tag) extends profile.api.Table[DictLinkSourceRow](_tableTag, "dict_link_source") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictLinkSourceRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictLinkSourceRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_link_source_code) */
    val index1 = index("unq_dict_link_source_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictLinkSource */
  lazy val DictLinkSource = new TableQuery(tag => new DictLinkSource(tag))

  /** Entity class storing rows of table DictParcelSource
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictParcelSourceRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_parcel_source. Objects of this class serve as prototypes for rows in queries. */
  class DictParcelSource(_tableTag: Tag) extends profile.api.Table[DictParcelSourceRow](_tableTag, "dict_parcel_source") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictParcelSourceRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictParcelSourceRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_parcel_source_code) */
    val index1 = index("unq_dict_parcel_source_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictParcelSource */
  lazy val DictParcelSource = new TableQuery(tag => new DictParcelSource(tag))

  /** Entity class storing rows of table DictPermission
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictPermissionRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_permission. Objects of this class serve as prototypes for rows in queries. */
  class DictPermission(_tableTag: Tag) extends profile.api.Table[DictPermissionRow](_tableTag, "dict_permission") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictPermissionRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictPermissionRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_permission_code) */
    val index1 = index("unq_dict_permission_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictPermission */
  lazy val DictPermission = new TableQuery(tag => new DictPermission(tag))

  /** Entity class storing rows of table DictPermissionGroup
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictPermissionGroupRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_permission_group. Objects of this class serve as prototypes for rows in queries. */
  class DictPermissionGroup(_tableTag: Tag) extends profile.api.Table[DictPermissionGroupRow](_tableTag, "dict_permission_group") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictPermissionGroupRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictPermissionGroupRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_permission_group_code) */
    val index1 = index("unq_dict_permission_group_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictPermissionGroup */
  lazy val DictPermissionGroup = new TableQuery(tag => new DictPermissionGroup(tag))

  /** Entity class storing rows of table DictPredictionStatus
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictPredictionStatusRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_prediction_status. Objects of this class serve as prototypes for rows in queries. */
  class DictPredictionStatus(_tableTag: Tag) extends profile.api.Table[DictPredictionStatusRow](_tableTag, "dict_prediction_status") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictPredictionStatusRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictPredictionStatusRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_prediction_status_code) */
    val index1 = index("unq_dict_prediction_status_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictPredictionStatus */
  lazy val DictPredictionStatus = new TableQuery(tag => new DictPredictionStatus(tag))

  /** Entity class storing rows of table DictSatelliteSource
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictSatelliteSourceRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_satellite_source. Objects of this class serve as prototypes for rows in queries. */
  class DictSatelliteSource(_tableTag: Tag) extends profile.api.Table[DictSatelliteSourceRow](_tableTag, "dict_satellite_source") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictSatelliteSourceRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictSatelliteSourceRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_satellite_source_code) */
    val index1 = index("unq_dict_satellite_source_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictSatelliteSource */
  lazy val DictSatelliteSource = new TableQuery(tag => new DictSatelliteSource(tag))

  /** Entity class storing rows of table DictSeasonType
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictSeasonTypeRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_season_type. Objects of this class serve as prototypes for rows in queries. */
  class DictSeasonType(_tableTag: Tag) extends profile.api.Table[DictSeasonTypeRow](_tableTag, "dict_season_type") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictSeasonTypeRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictSeasonTypeRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_season_type_code) */
    val index1 = index("unq_dict_season_type_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictSeasonType */
  lazy val DictSeasonType = new TableQuery(tag => new DictSeasonType(tag))

  /** Entity class storing rows of table DictTaskReason
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictTaskReasonRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_task_reason. Objects of this class serve as prototypes for rows in queries. */
  class DictTaskReason(_tableTag: Tag) extends profile.api.Table[DictTaskReasonRow](_tableTag, "dict_task_reason") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictTaskReasonRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictTaskReasonRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_task_reason_code) */
    val index1 = index("unq_dict_task_reason_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictTaskReason */
  lazy val DictTaskReason = new TableQuery(tag => new DictTaskReason(tag))

  /** Entity class storing rows of table DictTaskStatus
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictTaskStatusRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_task_status. Objects of this class serve as prototypes for rows in queries. */
  class DictTaskStatus(_tableTag: Tag) extends profile.api.Table[DictTaskStatusRow](_tableTag, "dict_task_status") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictTaskStatusRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictTaskStatusRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_task_status_code) */
    val index1 = index("unq_dict_task_status_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictTaskStatus */
  lazy val DictTaskStatus = new TableQuery(tag => new DictTaskStatus(tag))

  /** Entity class storing rows of table DictTenure
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictTenureRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_tenure. Objects of this class serve as prototypes for rows in queries. */
  class DictTenure(_tableTag: Tag) extends profile.api.Table[DictTenureRow](_tableTag, "dict_tenure") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictTenureRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictTenureRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_tenure_code) */
    val index1 = index("unq_dict_tenure_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictTenure */
  lazy val DictTenure = new TableQuery(tag => new DictTenure(tag))

  /** Entity class storing rows of table DictVerificationDecision
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param code Database column code SqlType(varchar)
   *  @param description Database column description SqlType(varchar)
   *  @param displayName Database column display_name SqlType(varchar)
   *  @param displayNameTe Database column display_name_te SqlType(varchar), Default(None)
   *  @param sortOrder Database column sort_order SqlType(int4), Default(0)
   *  @param dictionaryTypeId Database column dictionary_type_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param inactivateDate Database column inactivate_date SqlType(timestamp), Default(None) */
  case class DictVerificationDecisionRow(id: java.util.UUID, code: String, description: String, displayName: String, displayNameTe: Option[String] = None, sortOrder: Int = 0, dictionaryTypeId: java.util.UUID, active: Boolean = true, inactivateDate: Option[java.sql.Timestamp] = None)
  /** Table description of table dict_verification_decision. Objects of this class serve as prototypes for rows in queries. */
  class DictVerificationDecision(_tableTag: Tag) extends profile.api.Table[DictVerificationDecisionRow](_tableTag, "dict_verification_decision") {
    def * = ((id, code, description, displayName, displayNameTe, sortOrder, dictionaryTypeId, active, inactivateDate)).mapTo[DictVerificationDecisionRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(code), Rep.Some(description), Rep.Some(displayName), displayNameTe, Rep.Some(sortOrder), Rep.Some(dictionaryTypeId), Rep.Some(active), inactivateDate)).shaped.<>({r=>import r._; _1.map(_=> (DictVerificationDecisionRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6.get, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column code SqlType(varchar) */
    val code: Rep[String] = column[String]("code")
    /** Database column description SqlType(varchar) */
    val description: Rep[String] = column[String]("description")
    /** Database column display_name SqlType(varchar) */
    val displayName: Rep[String] = column[String]("display_name")
    /** Database column display_name_te SqlType(varchar), Default(None) */
    val displayNameTe: Rep[Option[String]] = column[Option[String]]("display_name_te", O.Default(None))
    /** Database column sort_order SqlType(int4), Default(0) */
    val sortOrder: Rep[Int] = column[Int]("sort_order", O.Default(0))
    /** Database column dictionary_type_id SqlType(uuid) */
    val dictionaryTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dictionary_type_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column inactivate_date SqlType(timestamp), Default(None) */
    val inactivateDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("inactivate_date", O.Default(None))

    /** Uniqueness Index over (code) (database name unq_dict_verification_decision_code) */
    val index1 = index("unq_dict_verification_decision_code", code, unique=true)
  }
  /** Collection-like TableQuery object for table DictVerificationDecision */
  lazy val DictVerificationDecision = new TableQuery(tag => new DictVerificationDecision(tag))

  /** Entity class storing rows of table District
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param lgdCode Database column lgd_code SqlType(varchar), Default(None)
   *  @param name Database column name SqlType(varchar)
   *  @param nameTe Database column name_te SqlType(varchar), Default(None)
   *  @param geom Database column geom SqlType(geometry), Default(None)
   *  @param isDemo Database column is_demo SqlType(bool), Default(false)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param boundarySource Database column boundary_source SqlType(varchar), Default(None)
   *  @param updatedAt Database column updated_at SqlType(timestamptz), Default(None) */
  case class DistrictRow(id: java.util.UUID, lgdCode: Option[String] = None, name: String, nameTe: Option[String] = None, geom: Option[org.locationtech.jts.geom.Geometry] = None, isDemo: Boolean = false, createdAt: java.sql.Timestamp, boundarySource: Option[String] = None, updatedAt: Option[java.sql.Timestamp] = None)
  /** Table description of table district. Objects of this class serve as prototypes for rows in queries. */
  class District(_tableTag: Tag) extends profile.api.Table[DistrictRow](_tableTag, "district") {
    def * = ((id, lgdCode, name, nameTe, geom, isDemo, createdAt, boundarySource, updatedAt)).mapTo[DistrictRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), lgdCode, Rep.Some(name), nameTe, geom, Rep.Some(isDemo), Rep.Some(createdAt), boundarySource, updatedAt)).shaped.<>({r=>import r._; _1.map(_=> (DistrictRow.apply _).tupled((_1.get, _2, _3.get, _4, _5, _6.get, _7.get, _8, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column lgd_code SqlType(varchar), Default(None) */
    val lgdCode: Rep[Option[String]] = column[Option[String]]("lgd_code", O.Default(None))
    /** Database column name SqlType(varchar) */
    val name: Rep[String] = column[String]("name")
    /** Database column name_te SqlType(varchar), Default(None) */
    val nameTe: Rep[Option[String]] = column[Option[String]]("name_te", O.Default(None))
    /** Database column geom SqlType(geometry), Default(None) */
    val geom: Rep[Option[org.locationtech.jts.geom.Geometry]] = column[Option[org.locationtech.jts.geom.Geometry]]("geom", O.Default(None))
    /** Database column is_demo SqlType(bool), Default(false) */
    val isDemo: Rep[Boolean] = column[Boolean]("is_demo", O.Default(false))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column boundary_source SqlType(varchar), Default(None) */
    val boundarySource: Rep[Option[String]] = column[Option[String]]("boundary_source", O.Default(None))
    /** Database column updated_at SqlType(timestamptz), Default(None) */
    val updatedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("updated_at", O.Default(None))

    /** Uniqueness Index over (lgdCode) (database name district_lgd_code_key) */
    val index1 = index("district_lgd_code_key", lgdCode, unique=true)
  }
  /** Collection-like TableQuery object for table District */
  lazy val District = new TableQuery(tag => new District(tag))

  /** Entity class storing rows of table Farmer
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param personId Database column person_id SqlType(uuid)
   *  @param userRoleId Database column user_role_id SqlType(uuid), Default(None)
   *  @param villageId Database column village_id SqlType(uuid), Default(None)
   *  @param isDemo Database column is_demo SqlType(bool), Default(false)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param passbookNumber Database column passbook_number SqlType(varchar), Length(40,true), Default(None)
   *  @param aadhaarLast4 Database column aadhaar_last4 SqlType(bpchar), Length(4,false), Default(None)
   *  @param sourceReference Database column source_reference SqlType(varchar), Length(200,true), Default(None)
   *  @param updatedAt Database column updated_at SqlType(timestamptz), Default(None) */
  case class FarmerRow(id: java.util.UUID, personId: java.util.UUID, userRoleId: Option[java.util.UUID] = None, villageId: Option[java.util.UUID] = None, isDemo: Boolean = false, createdAt: java.sql.Timestamp, passbookNumber: Option[String] = None, aadhaarLast4: Option[String] = None, sourceReference: Option[String] = None, updatedAt: Option[java.sql.Timestamp] = None)
  /** Table description of table farmer. Objects of this class serve as prototypes for rows in queries. */
  class Farmer(_tableTag: Tag) extends profile.api.Table[FarmerRow](_tableTag, "farmer") {
    def * = ((id, personId, userRoleId, villageId, isDemo, createdAt, passbookNumber, aadhaarLast4, sourceReference, updatedAt)).mapTo[FarmerRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(personId), userRoleId, villageId, Rep.Some(isDemo), Rep.Some(createdAt), passbookNumber, aadhaarLast4, sourceReference, updatedAt)).shaped.<>({r=>import r._; _1.map(_=> (FarmerRow.apply _).tupled((_1.get, _2.get, _3, _4, _5.get, _6.get, _7, _8, _9, _10)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column person_id SqlType(uuid) */
    val personId: Rep[java.util.UUID] = column[java.util.UUID]("person_id")
    /** Database column user_role_id SqlType(uuid), Default(None) */
    val userRoleId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("user_role_id", O.Default(None))
    /** Database column village_id SqlType(uuid), Default(None) */
    val villageId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("village_id", O.Default(None))
    /** Database column is_demo SqlType(bool), Default(false) */
    val isDemo: Rep[Boolean] = column[Boolean]("is_demo", O.Default(false))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column passbook_number SqlType(varchar), Length(40,true), Default(None) */
    val passbookNumber: Rep[Option[String]] = column[Option[String]]("passbook_number", O.Length(40,varying=true), O.Default(None))
    /** Database column aadhaar_last4 SqlType(bpchar), Length(4,false), Default(None) */
    val aadhaarLast4: Rep[Option[String]] = column[Option[String]]("aadhaar_last4", O.Length(4,varying=false), O.Default(None))
    /** Database column source_reference SqlType(varchar), Length(200,true), Default(None) */
    val sourceReference: Rep[Option[String]] = column[Option[String]]("source_reference", O.Length(200,varying=true), O.Default(None))
    /** Database column updated_at SqlType(timestamptz), Default(None) */
    val updatedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("updated_at", O.Default(None))

    /** Foreign key referencing Person (database name farmer_person_id_fkey) */
    lazy val personFk = foreignKey("farmer_person_id_fkey", personId, Person)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name farmer_user_role_id_fkey) */
    lazy val userRoleFk = foreignKey("farmer_user_role_id_fkey", userRoleId, UserRole)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing Village (database name farmer_village_id_fkey) */
    lazy val villageFk = foreignKey("farmer_village_id_fkey", villageId, Village)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (personId) (database name farmer_person_id_key) */
    val index1 = index("farmer_person_id_key", personId, unique=true)
    /** Uniqueness Index over (userRoleId) (database name farmer_user_role_id_key) */
    val index2 = index("farmer_user_role_id_key", userRoleId, unique=true)
  }
  /** Collection-like TableQuery object for table Farmer */
  lazy val Farmer = new TableQuery(tag => new Farmer(tag))

  /** Entity class storing rows of table FarmerLandLink
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param farmerId Database column farmer_id SqlType(uuid)
   *  @param parcelId Database column parcel_id SqlType(uuid)
   *  @param dictLinkSourceId Database column dict_link_source_id SqlType(uuid)
   *  @param shareFraction Database column share_fraction SqlType(numeric), Default(None)
   *  @param verifiedBy Database column verified_by SqlType(uuid), Default(None)
   *  @param validFrom Database column valid_from SqlType(date)
   *  @param validTo Database column valid_to SqlType(date), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param dictTenureId Database column dict_tenure_id SqlType(uuid), Default(None)
   *  @param areaHeldHa Database column area_held_ha SqlType(numeric), Default(None)
   *  @param sourceReference Database column source_reference SqlType(varchar), Length(200,true), Default(None)
   *  @param updatedAt Database column updated_at SqlType(timestamptz), Default(None) */
  case class FarmerLandLinkRow(id: java.util.UUID, farmerId: java.util.UUID, parcelId: java.util.UUID, dictLinkSourceId: java.util.UUID, shareFraction: Option[scala.math.BigDecimal] = None, verifiedBy: Option[java.util.UUID] = None, validFrom: java.sql.Date, validTo: Option[java.sql.Date] = None, createdAt: java.sql.Timestamp, dictTenureId: Option[java.util.UUID] = None, areaHeldHa: Option[scala.math.BigDecimal] = None, sourceReference: Option[String] = None, updatedAt: Option[java.sql.Timestamp] = None)
  /** Table description of table farmer_land_link. Objects of this class serve as prototypes for rows in queries. */
  class FarmerLandLink(_tableTag: Tag) extends profile.api.Table[FarmerLandLinkRow](_tableTag, "farmer_land_link") {
    def * = ((id, farmerId, parcelId, dictLinkSourceId, shareFraction, verifiedBy, validFrom, validTo, createdAt, dictTenureId, areaHeldHa, sourceReference, updatedAt)).mapTo[FarmerLandLinkRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(farmerId), Rep.Some(parcelId), Rep.Some(dictLinkSourceId), shareFraction, verifiedBy, Rep.Some(validFrom), validTo, Rep.Some(createdAt), dictTenureId, areaHeldHa, sourceReference, updatedAt)).shaped.<>({r=>import r._; _1.map(_=> (FarmerLandLinkRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6, _7.get, _8, _9.get, _10, _11, _12, _13)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column farmer_id SqlType(uuid) */
    val farmerId: Rep[java.util.UUID] = column[java.util.UUID]("farmer_id")
    /** Database column parcel_id SqlType(uuid) */
    val parcelId: Rep[java.util.UUID] = column[java.util.UUID]("parcel_id")
    /** Database column dict_link_source_id SqlType(uuid) */
    val dictLinkSourceId: Rep[java.util.UUID] = column[java.util.UUID]("dict_link_source_id")
    /** Database column share_fraction SqlType(numeric), Default(None) */
    val shareFraction: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("share_fraction", O.Default(None))
    /** Database column verified_by SqlType(uuid), Default(None) */
    val verifiedBy: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("verified_by", O.Default(None))
    /** Database column valid_from SqlType(date) */
    val validFrom: Rep[java.sql.Date] = column[java.sql.Date]("valid_from")
    /** Database column valid_to SqlType(date), Default(None) */
    val validTo: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("valid_to", O.Default(None))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column dict_tenure_id SqlType(uuid), Default(None) */
    val dictTenureId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("dict_tenure_id", O.Default(None))
    /** Database column area_held_ha SqlType(numeric), Default(None) */
    val areaHeldHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("area_held_ha", O.Default(None))
    /** Database column source_reference SqlType(varchar), Length(200,true), Default(None) */
    val sourceReference: Rep[Option[String]] = column[Option[String]]("source_reference", O.Length(200,varying=true), O.Default(None))
    /** Database column updated_at SqlType(timestamptz), Default(None) */
    val updatedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("updated_at", O.Default(None))

    /** Foreign key referencing DictLinkSource (database name farmer_land_link_dict_link_source_id_fkey) */
    lazy val dictLinkSourceFk = foreignKey("farmer_land_link_dict_link_source_id_fkey", dictLinkSourceId, DictLinkSource)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictTenure (database name farmer_land_link_dict_tenure_id_fkey) */
    lazy val dictTenureFk = foreignKey("farmer_land_link_dict_tenure_id_fkey", dictTenureId, DictTenure)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing Farmer (database name farmer_land_link_farmer_id_fkey) */
    lazy val farmerFk = foreignKey("farmer_land_link_farmer_id_fkey", farmerId, Farmer)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing LandParcel (database name farmer_land_link_parcel_id_fkey) */
    lazy val landParcelFk = foreignKey("farmer_land_link_parcel_id_fkey", parcelId, LandParcel)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name farmer_land_link_verified_by_fkey) */
    lazy val userRoleFk = foreignKey("farmer_land_link_verified_by_fkey", verifiedBy, UserRole)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (farmerId,parcelId) (database name unq_farmer_land_link_current) */
    val index1 = index("unq_farmer_land_link_current", (farmerId, parcelId), unique=true)
  }
  /** Collection-like TableQuery object for table FarmerLandLink */
  lazy val FarmerLandLink = new TableQuery(tag => new FarmerLandLink(tag))

  /** Entity class storing rows of table FieldPhoto
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param verificationId Database column verification_id SqlType(uuid), Default(None)
   *  @param parcelId Database column parcel_id SqlType(uuid)
   *  @param objectKey Database column object_key SqlType(varchar)
   *  @param contentType Database column content_type SqlType(varchar)
   *  @param sizeBytes Database column size_bytes SqlType(int8), Default(None)
   *  @param sha256 Database column sha256 SqlType(varchar), Default(None)
   *  @param location Database column location SqlType(geometry), Default(None)
   *  @param gpsAccuracyM Database column gps_accuracy_m SqlType(numeric), Default(None)
   *  @param capturedAt Database column captured_at SqlType(timestamptz), Default(None)
   *  @param uploadedBy Database column uploaded_by SqlType(uuid)
   *  @param consentId Database column consent_id SqlType(uuid), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class FieldPhotoRow(id: java.util.UUID, verificationId: Option[java.util.UUID] = None, parcelId: java.util.UUID, objectKey: String, contentType: String, sizeBytes: Option[Long] = None, sha256: Option[String] = None, location: Option[org.locationtech.jts.geom.Geometry] = None, gpsAccuracyM: Option[scala.math.BigDecimal] = None, capturedAt: Option[java.sql.Timestamp] = None, uploadedBy: java.util.UUID, consentId: Option[java.util.UUID] = None, createdAt: java.sql.Timestamp)
  /** Table description of table field_photo. Objects of this class serve as prototypes for rows in queries. */
  class FieldPhoto(_tableTag: Tag) extends profile.api.Table[FieldPhotoRow](_tableTag, "field_photo") {
    def * = ((id, verificationId, parcelId, objectKey, contentType, sizeBytes, sha256, location, gpsAccuracyM, capturedAt, uploadedBy, consentId, createdAt)).mapTo[FieldPhotoRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), verificationId, Rep.Some(parcelId), Rep.Some(objectKey), Rep.Some(contentType), sizeBytes, sha256, location, gpsAccuracyM, capturedAt, Rep.Some(uploadedBy), consentId, Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (FieldPhotoRow.apply _).tupled((_1.get, _2, _3.get, _4.get, _5.get, _6, _7, _8, _9, _10, _11.get, _12, _13.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column verification_id SqlType(uuid), Default(None) */
    val verificationId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("verification_id", O.Default(None))
    /** Database column parcel_id SqlType(uuid) */
    val parcelId: Rep[java.util.UUID] = column[java.util.UUID]("parcel_id")
    /** Database column object_key SqlType(varchar) */
    val objectKey: Rep[String] = column[String]("object_key")
    /** Database column content_type SqlType(varchar) */
    val contentType: Rep[String] = column[String]("content_type")
    /** Database column size_bytes SqlType(int8), Default(None) */
    val sizeBytes: Rep[Option[Long]] = column[Option[Long]]("size_bytes", O.Default(None))
    /** Database column sha256 SqlType(varchar), Default(None) */
    val sha256: Rep[Option[String]] = column[Option[String]]("sha256", O.Default(None))
    /** Database column location SqlType(geometry), Default(None) */
    val location: Rep[Option[org.locationtech.jts.geom.Geometry]] = column[Option[org.locationtech.jts.geom.Geometry]]("location", O.Default(None))
    /** Database column gps_accuracy_m SqlType(numeric), Default(None) */
    val gpsAccuracyM: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("gps_accuracy_m", O.Default(None))
    /** Database column captured_at SqlType(timestamptz), Default(None) */
    val capturedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("captured_at", O.Default(None))
    /** Database column uploaded_by SqlType(uuid) */
    val uploadedBy: Rep[java.util.UUID] = column[java.util.UUID]("uploaded_by")
    /** Database column consent_id SqlType(uuid), Default(None) */
    val consentId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("consent_id", O.Default(None))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing Consent (database name field_photo_consent_id_fkey) */
    lazy val consentFk = foreignKey("field_photo_consent_id_fkey", consentId, Consent)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing CropVerification (database name field_photo_verification_id_fkey) */
    lazy val cropVerificationFk = foreignKey("field_photo_verification_id_fkey", verificationId, CropVerification)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing LandParcel (database name field_photo_parcel_id_fkey) */
    lazy val landParcelFk = foreignKey("field_photo_parcel_id_fkey", parcelId, LandParcel)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name field_photo_uploaded_by_fkey) */
    lazy val userRoleFk = foreignKey("field_photo_uploaded_by_fkey", uploadedBy, UserRole)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (objectKey) (database name field_photo_object_key_key) */
    val index1 = index("field_photo_object_key_key", objectKey, unique=true)
  }
  /** Collection-like TableQuery object for table FieldPhoto */
  lazy val FieldPhoto = new TableQuery(tag => new FieldPhoto(tag))

  /** Entity class storing rows of table InspectionTask
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param parcelId Database column parcel_id SqlType(uuid)
   *  @param seasonId Database column season_id SqlType(uuid)
   *  @param dictTaskReasonId Database column dict_task_reason_id SqlType(uuid)
   *  @param dictTaskStatusId Database column dict_task_status_id SqlType(uuid)
   *  @param predictionId Database column prediction_id SqlType(uuid), Default(None)
   *  @param triggerVerificationId Database column trigger_verification_id SqlType(uuid), Default(None)
   *  @param assignedTo Database column assigned_to SqlType(uuid), Default(None)
   *  @param assignedBy Database column assigned_by SqlType(uuid), Default(None)
   *  @param dueDate Database column due_date SqlType(date), Default(None)
   *  @param priority Database column priority SqlType(int4), Default(3)
   *  @param resolutionCropId Database column resolution_crop_id SqlType(uuid), Default(None)
   *  @param resolutionNote Database column resolution_note SqlType(varchar), Default(None)
   *  @param resolvedBy Database column resolved_by SqlType(uuid), Default(None)
   *  @param resolvedAt Database column resolved_at SqlType(timestamptz), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param updatedAt Database column updated_at SqlType(timestamptz) */
  case class InspectionTaskRow(id: java.util.UUID, parcelId: java.util.UUID, seasonId: java.util.UUID, dictTaskReasonId: java.util.UUID, dictTaskStatusId: java.util.UUID, predictionId: Option[java.util.UUID] = None, triggerVerificationId: Option[java.util.UUID] = None, assignedTo: Option[java.util.UUID] = None, assignedBy: Option[java.util.UUID] = None, dueDate: Option[java.sql.Date] = None, priority: Int = 3, resolutionCropId: Option[java.util.UUID] = None, resolutionNote: Option[String] = None, resolvedBy: Option[java.util.UUID] = None, resolvedAt: Option[java.sql.Timestamp] = None, createdAt: java.sql.Timestamp, updatedAt: java.sql.Timestamp)
  /** Table description of table inspection_task. Objects of this class serve as prototypes for rows in queries. */
  class InspectionTask(_tableTag: Tag) extends profile.api.Table[InspectionTaskRow](_tableTag, "inspection_task") {
    def * = ((id, parcelId, seasonId, dictTaskReasonId, dictTaskStatusId, predictionId, triggerVerificationId, assignedTo, assignedBy, dueDate, priority, resolutionCropId, resolutionNote, resolvedBy, resolvedAt, createdAt, updatedAt)).mapTo[InspectionTaskRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(parcelId), Rep.Some(seasonId), Rep.Some(dictTaskReasonId), Rep.Some(dictTaskStatusId), predictionId, triggerVerificationId, assignedTo, assignedBy, dueDate, Rep.Some(priority), resolutionCropId, resolutionNote, resolvedBy, resolvedAt, Rep.Some(createdAt), Rep.Some(updatedAt))).shaped.<>({r=>import r._; _1.map(_=> (InspectionTaskRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6, _7, _8, _9, _10, _11.get, _12, _13, _14, _15, _16.get, _17.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column parcel_id SqlType(uuid) */
    val parcelId: Rep[java.util.UUID] = column[java.util.UUID]("parcel_id")
    /** Database column season_id SqlType(uuid) */
    val seasonId: Rep[java.util.UUID] = column[java.util.UUID]("season_id")
    /** Database column dict_task_reason_id SqlType(uuid) */
    val dictTaskReasonId: Rep[java.util.UUID] = column[java.util.UUID]("dict_task_reason_id")
    /** Database column dict_task_status_id SqlType(uuid) */
    val dictTaskStatusId: Rep[java.util.UUID] = column[java.util.UUID]("dict_task_status_id")
    /** Database column prediction_id SqlType(uuid), Default(None) */
    val predictionId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("prediction_id", O.Default(None))
    /** Database column trigger_verification_id SqlType(uuid), Default(None) */
    val triggerVerificationId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("trigger_verification_id", O.Default(None))
    /** Database column assigned_to SqlType(uuid), Default(None) */
    val assignedTo: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("assigned_to", O.Default(None))
    /** Database column assigned_by SqlType(uuid), Default(None) */
    val assignedBy: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("assigned_by", O.Default(None))
    /** Database column due_date SqlType(date), Default(None) */
    val dueDate: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("due_date", O.Default(None))
    /** Database column priority SqlType(int4), Default(3) */
    val priority: Rep[Int] = column[Int]("priority", O.Default(3))
    /** Database column resolution_crop_id SqlType(uuid), Default(None) */
    val resolutionCropId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("resolution_crop_id", O.Default(None))
    /** Database column resolution_note SqlType(varchar), Default(None) */
    val resolutionNote: Rep[Option[String]] = column[Option[String]]("resolution_note", O.Default(None))
    /** Database column resolved_by SqlType(uuid), Default(None) */
    val resolvedBy: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("resolved_by", O.Default(None))
    /** Database column resolved_at SqlType(timestamptz), Default(None) */
    val resolvedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("resolved_at", O.Default(None))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column updated_at SqlType(timestamptz) */
    val updatedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_at")

    /** Foreign key referencing CropPrediction (database name inspection_task_prediction_id_fkey) */
    lazy val cropPredictionFk = foreignKey("inspection_task_prediction_id_fkey", predictionId, CropPrediction)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing CropSeason (database name inspection_task_season_id_fkey) */
    lazy val cropSeasonFk = foreignKey("inspection_task_season_id_fkey", seasonId, CropSeason)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing CropVerification (database name inspection_task_trigger_verification_id_fkey) */
    lazy val cropVerificationFk = foreignKey("inspection_task_trigger_verification_id_fkey", triggerVerificationId, CropVerification)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictCrop (database name inspection_task_resolution_crop_id_fkey) */
    lazy val dictCropFk = foreignKey("inspection_task_resolution_crop_id_fkey", resolutionCropId, DictCrop)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictTaskReason (database name inspection_task_dict_task_reason_id_fkey) */
    lazy val dictTaskReasonFk = foreignKey("inspection_task_dict_task_reason_id_fkey", dictTaskReasonId, DictTaskReason)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictTaskStatus (database name inspection_task_dict_task_status_id_fkey) */
    lazy val dictTaskStatusFk = foreignKey("inspection_task_dict_task_status_id_fkey", dictTaskStatusId, DictTaskStatus)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing LandParcel (database name inspection_task_parcel_id_fkey) */
    lazy val landParcelFk = foreignKey("inspection_task_parcel_id_fkey", parcelId, LandParcel)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name inspection_task_assigned_by_fkey) */
    lazy val userRoleFk8 = foreignKey("inspection_task_assigned_by_fkey", assignedBy, UserRole)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name inspection_task_assigned_to_fkey) */
    lazy val userRoleFk9 = foreignKey("inspection_task_assigned_to_fkey", assignedTo, UserRole)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name inspection_task_resolved_by_fkey) */
    lazy val userRoleFk10 = foreignKey("inspection_task_resolved_by_fkey", resolvedBy, UserRole)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (assignedTo,dictTaskStatusId) (database name idx_inspection_task_assigned) */
    val index1 = index("idx_inspection_task_assigned", (assignedTo, dictTaskStatusId))
    /** Index over (parcelId,seasonId) (database name idx_inspection_task_parcel) */
    val index2 = index("idx_inspection_task_parcel", (parcelId, seasonId))
    /** Uniqueness Index over (parcelId,seasonId,dictTaskReasonId) (database name unq_open_task) */
    val index3 = index("unq_open_task", (parcelId, seasonId, dictTaskReasonId), unique=true)
  }
  /** Collection-like TableQuery object for table InspectionTask */
  lazy val InspectionTask = new TableQuery(tag => new InspectionTask(tag))

  /** Entity class storing rows of table InsuranceDeclaration
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param seasonId Database column season_id SqlType(uuid)
   *  @param parcelId Database column parcel_id SqlType(uuid)
   *  @param scheme Database column scheme SqlType(varchar)
   *  @param externalRef Database column external_ref SqlType(varchar)
   *  @param insuredName Database column insured_name SqlType(varchar), Default(None)
   *  @param dictCropId Database column dict_crop_id SqlType(uuid)
   *  @param insuredAreaHa Database column insured_area_ha SqlType(numeric)
   *  @param sumInsured Database column sum_insured SqlType(numeric), Default(None)
   *  @param declaredOn Database column declared_on SqlType(date)
   *  @param source Database column source SqlType(varchar)
   *  @param isSimulated Database column is_simulated SqlType(bool), Default(false)
   *  @param importedAt Database column imported_at SqlType(timestamptz) */
  case class InsuranceDeclarationRow(id: java.util.UUID, seasonId: java.util.UUID, parcelId: java.util.UUID, scheme: String, externalRef: String, insuredName: Option[String] = None, dictCropId: java.util.UUID, insuredAreaHa: scala.math.BigDecimal, sumInsured: Option[scala.math.BigDecimal] = None, declaredOn: java.sql.Date, source: String, isSimulated: Boolean = false, importedAt: java.sql.Timestamp)
  /** Table description of table insurance_declaration. Objects of this class serve as prototypes for rows in queries. */
  class InsuranceDeclaration(_tableTag: Tag) extends profile.api.Table[InsuranceDeclarationRow](_tableTag, "insurance_declaration") {
    def * = ((id, seasonId, parcelId, scheme, externalRef, insuredName, dictCropId, insuredAreaHa, sumInsured, declaredOn, source, isSimulated, importedAt)).mapTo[InsuranceDeclarationRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(seasonId), Rep.Some(parcelId), Rep.Some(scheme), Rep.Some(externalRef), insuredName, Rep.Some(dictCropId), Rep.Some(insuredAreaHa), sumInsured, Rep.Some(declaredOn), Rep.Some(source), Rep.Some(isSimulated), Rep.Some(importedAt))).shaped.<>({r=>import r._; _1.map(_=> (InsuranceDeclarationRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6, _7.get, _8.get, _9, _10.get, _11.get, _12.get, _13.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column season_id SqlType(uuid) */
    val seasonId: Rep[java.util.UUID] = column[java.util.UUID]("season_id")
    /** Database column parcel_id SqlType(uuid) */
    val parcelId: Rep[java.util.UUID] = column[java.util.UUID]("parcel_id")
    /** Database column scheme SqlType(varchar) */
    val scheme: Rep[String] = column[String]("scheme")
    /** Database column external_ref SqlType(varchar) */
    val externalRef: Rep[String] = column[String]("external_ref")
    /** Database column insured_name SqlType(varchar), Default(None) */
    val insuredName: Rep[Option[String]] = column[Option[String]]("insured_name", O.Default(None))
    /** Database column dict_crop_id SqlType(uuid) */
    val dictCropId: Rep[java.util.UUID] = column[java.util.UUID]("dict_crop_id")
    /** Database column insured_area_ha SqlType(numeric) */
    val insuredAreaHa: Rep[scala.math.BigDecimal] = column[scala.math.BigDecimal]("insured_area_ha")
    /** Database column sum_insured SqlType(numeric), Default(None) */
    val sumInsured: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("sum_insured", O.Default(None))
    /** Database column declared_on SqlType(date) */
    val declaredOn: Rep[java.sql.Date] = column[java.sql.Date]("declared_on")
    /** Database column source SqlType(varchar) */
    val source: Rep[String] = column[String]("source")
    /** Database column is_simulated SqlType(bool), Default(false) */
    val isSimulated: Rep[Boolean] = column[Boolean]("is_simulated", O.Default(false))
    /** Database column imported_at SqlType(timestamptz) */
    val importedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("imported_at")

    /** Foreign key referencing CropSeason (database name insurance_declaration_season_id_fkey) */
    lazy val cropSeasonFk = foreignKey("insurance_declaration_season_id_fkey", seasonId, CropSeason)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictCrop (database name insurance_declaration_dict_crop_id_fkey) */
    lazy val dictCropFk = foreignKey("insurance_declaration_dict_crop_id_fkey", dictCropId, DictCrop)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing LandParcel (database name insurance_declaration_parcel_id_fkey) */
    lazy val landParcelFk = foreignKey("insurance_declaration_parcel_id_fkey", parcelId, LandParcel)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (parcelId,seasonId) (database name idx_insurance_declaration_parcel) */
    val index1 = index("idx_insurance_declaration_parcel", (parcelId, seasonId))
    /** Uniqueness Index over (externalRef) (database name insurance_declaration_external_ref_key) */
    val index2 = index("insurance_declaration_external_ref_key", externalRef, unique=true)
  }
  /** Collection-like TableQuery object for table InsuranceDeclaration */
  lazy val InsuranceDeclaration = new TableQuery(tag => new InsuranceDeclaration(tag))

  /** Entity class storing rows of table LandParcel
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param villageId Database column village_id SqlType(uuid)
   *  @param surveyNumber Database column survey_number SqlType(varchar)
   *  @param subdivision Database column subdivision SqlType(varchar), Default()
   *  @param geom Database column geom SqlType(geometry), Default(None)
   *  @param areaHa Database column area_ha SqlType(numeric), Default(None)
   *  @param recordedAreaHa Database column recorded_area_ha SqlType(numeric), Default(None)
   *  @param dictParcelSourceId Database column dict_parcel_source_id SqlType(uuid)
   *  @param dictGeometryStatusId Database column dict_geometry_status_id SqlType(uuid)
   *  @param sourceReference Database column source_reference SqlType(varchar), Default(None)
   *  @param sourceVersion Database column source_version SqlType(varchar), Default(v1)
   *  @param importedAt Database column imported_at SqlType(timestamptz)
   *  @param importJobId Database column import_job_id SqlType(uuid), Default(None)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param updatedAt Database column updated_at SqlType(timestamptz) */
  case class LandParcelRow(id: java.util.UUID, villageId: java.util.UUID, surveyNumber: String, subdivision: String = "", geom: Option[org.locationtech.jts.geom.Geometry] = None, areaHa: Option[scala.math.BigDecimal] = None, recordedAreaHa: Option[scala.math.BigDecimal] = None, dictParcelSourceId: java.util.UUID, dictGeometryStatusId: java.util.UUID, sourceReference: Option[String] = None, sourceVersion: String = "v1", importedAt: java.sql.Timestamp, importJobId: Option[java.util.UUID] = None, active: Boolean = true, createdAt: java.sql.Timestamp, updatedAt: java.sql.Timestamp)
  /** Table description of table land_parcel. Objects of this class serve as prototypes for rows in queries. */
  class LandParcel(_tableTag: Tag) extends profile.api.Table[LandParcelRow](_tableTag, "land_parcel") {
    def * = ((id, villageId, surveyNumber, subdivision, geom, areaHa, recordedAreaHa, dictParcelSourceId, dictGeometryStatusId, sourceReference, sourceVersion, importedAt, importJobId, active, createdAt, updatedAt)).mapTo[LandParcelRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(villageId), Rep.Some(surveyNumber), Rep.Some(subdivision), geom, areaHa, recordedAreaHa, Rep.Some(dictParcelSourceId), Rep.Some(dictGeometryStatusId), sourceReference, Rep.Some(sourceVersion), Rep.Some(importedAt), importJobId, Rep.Some(active), Rep.Some(createdAt), Rep.Some(updatedAt))).shaped.<>({r=>import r._; _1.map(_=> (LandParcelRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6, _7, _8.get, _9.get, _10, _11.get, _12.get, _13, _14.get, _15.get, _16.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column village_id SqlType(uuid) */
    val villageId: Rep[java.util.UUID] = column[java.util.UUID]("village_id")
    /** Database column survey_number SqlType(varchar) */
    val surveyNumber: Rep[String] = column[String]("survey_number")
    /** Database column subdivision SqlType(varchar), Default() */
    val subdivision: Rep[String] = column[String]("subdivision", O.Default(""))
    /** Database column geom SqlType(geometry), Default(None) */
    val geom: Rep[Option[org.locationtech.jts.geom.Geometry]] = column[Option[org.locationtech.jts.geom.Geometry]]("geom", O.Default(None))
    /** Database column area_ha SqlType(numeric), Default(None) */
    val areaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("area_ha", O.Default(None))
    /** Database column recorded_area_ha SqlType(numeric), Default(None) */
    val recordedAreaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("recorded_area_ha", O.Default(None))
    /** Database column dict_parcel_source_id SqlType(uuid) */
    val dictParcelSourceId: Rep[java.util.UUID] = column[java.util.UUID]("dict_parcel_source_id")
    /** Database column dict_geometry_status_id SqlType(uuid) */
    val dictGeometryStatusId: Rep[java.util.UUID] = column[java.util.UUID]("dict_geometry_status_id")
    /** Database column source_reference SqlType(varchar), Default(None) */
    val sourceReference: Rep[Option[String]] = column[Option[String]]("source_reference", O.Default(None))
    /** Database column source_version SqlType(varchar), Default(v1) */
    val sourceVersion: Rep[String] = column[String]("source_version", O.Default("v1"))
    /** Database column imported_at SqlType(timestamptz) */
    val importedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("imported_at")
    /** Database column import_job_id SqlType(uuid), Default(None) */
    val importJobId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("import_job_id", O.Default(None))
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column updated_at SqlType(timestamptz) */
    val updatedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_at")

    /** Foreign key referencing DictGeometryStatus (database name land_parcel_dict_geometry_status_id_fkey) */
    lazy val dictGeometryStatusFk = foreignKey("land_parcel_dict_geometry_status_id_fkey", dictGeometryStatusId, DictGeometryStatus)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictParcelSource (database name land_parcel_dict_parcel_source_id_fkey) */
    lazy val dictParcelSourceFk = foreignKey("land_parcel_dict_parcel_source_id_fkey", dictParcelSourceId, DictParcelSource)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing ProcessingJob (database name fk_land_parcel_import_job) */
    lazy val processingJobFk = foreignKey("fk_land_parcel_import_job", importJobId, ProcessingJob)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing Village (database name land_parcel_village_id_fkey) */
    lazy val villageFk = foreignKey("land_parcel_village_id_fkey", villageId, Village)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (geom) (database name idx_land_parcel_geom) */
    val index1 = index("idx_land_parcel_geom", geom)
    /** Index over (villageId,surveyNumber) (database name idx_land_parcel_village_survey) */
    val index2 = index("idx_land_parcel_village_survey", (villageId, surveyNumber))
    /** Uniqueness Index over (villageId,surveyNumber,subdivision,sourceVersion) (database name unq_parcel_identity) */
    val index3 = index("unq_parcel_identity", (villageId, surveyNumber, subdivision, sourceVersion), unique=true)
  }
  /** Collection-like TableQuery object for table LandParcel */
  lazy val LandParcel = new TableQuery(tag => new LandParcel(tag))

  /** Entity class storing rows of table Mandal
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param districtId Database column district_id SqlType(uuid)
   *  @param lgdCode Database column lgd_code SqlType(varchar), Default(None)
   *  @param name Database column name SqlType(varchar)
   *  @param nameTe Database column name_te SqlType(varchar), Default(None)
   *  @param geom Database column geom SqlType(geometry), Default(None)
   *  @param isDemo Database column is_demo SqlType(bool), Default(false)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param boundarySource Database column boundary_source SqlType(varchar), Default(None)
   *  @param updatedAt Database column updated_at SqlType(timestamptz), Default(None) */
  case class MandalRow(id: java.util.UUID, districtId: java.util.UUID, lgdCode: Option[String] = None, name: String, nameTe: Option[String] = None, geom: Option[org.locationtech.jts.geom.Geometry] = None, isDemo: Boolean = false, createdAt: java.sql.Timestamp, boundarySource: Option[String] = None, updatedAt: Option[java.sql.Timestamp] = None)
  /** Table description of table mandal. Objects of this class serve as prototypes for rows in queries. */
  class Mandal(_tableTag: Tag) extends profile.api.Table[MandalRow](_tableTag, "mandal") {
    def * = ((id, districtId, lgdCode, name, nameTe, geom, isDemo, createdAt, boundarySource, updatedAt)).mapTo[MandalRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(districtId), lgdCode, Rep.Some(name), nameTe, geom, Rep.Some(isDemo), Rep.Some(createdAt), boundarySource, updatedAt)).shaped.<>({r=>import r._; _1.map(_=> (MandalRow.apply _).tupled((_1.get, _2.get, _3, _4.get, _5, _6, _7.get, _8.get, _9, _10)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column district_id SqlType(uuid) */
    val districtId: Rep[java.util.UUID] = column[java.util.UUID]("district_id")
    /** Database column lgd_code SqlType(varchar), Default(None) */
    val lgdCode: Rep[Option[String]] = column[Option[String]]("lgd_code", O.Default(None))
    /** Database column name SqlType(varchar) */
    val name: Rep[String] = column[String]("name")
    /** Database column name_te SqlType(varchar), Default(None) */
    val nameTe: Rep[Option[String]] = column[Option[String]]("name_te", O.Default(None))
    /** Database column geom SqlType(geometry), Default(None) */
    val geom: Rep[Option[org.locationtech.jts.geom.Geometry]] = column[Option[org.locationtech.jts.geom.Geometry]]("geom", O.Default(None))
    /** Database column is_demo SqlType(bool), Default(false) */
    val isDemo: Rep[Boolean] = column[Boolean]("is_demo", O.Default(false))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column boundary_source SqlType(varchar), Default(None) */
    val boundarySource: Rep[Option[String]] = column[Option[String]]("boundary_source", O.Default(None))
    /** Database column updated_at SqlType(timestamptz), Default(None) */
    val updatedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("updated_at", O.Default(None))

    /** Foreign key referencing District (database name mandal_district_id_fkey) */
    lazy val districtFk = foreignKey("mandal_district_id_fkey", districtId, District)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (lgdCode) (database name mandal_lgd_code_key) */
    val index1 = index("mandal_lgd_code_key", lgdCode, unique=true)
  }
  /** Collection-like TableQuery object for table Mandal */
  lazy val Mandal = new TableQuery(tag => new Mandal(tag))

  /** Entity class storing rows of table ModelVersion
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param name Database column name SqlType(varchar)
   *  @param version Database column version SqlType(varchar)
   *  @param algorithm Database column algorithm SqlType(varchar)
   *  @param cropClasses Database column crop_classes SqlType(_varchar), Length(2147483647,false)
   *  @param trainedAt Database column trained_at SqlType(timestamptz), Default(None)
   *  @param trainingData Database column training_data SqlType(varchar), Default(None)
   *  @param metrics Database column metrics SqlType(jsonb), Default(None)
   *  @param isExperimental Database column is_experimental SqlType(bool), Default(true)
   *  @param artifactUri Database column artifact_uri SqlType(varchar), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class ModelVersionRow(id: java.util.UUID, name: String, version: String, algorithm: String, cropClasses: List[String], trainedAt: Option[java.sql.Timestamp] = None, trainingData: Option[String] = None, metrics: Option[io.circe.Json] = None, isExperimental: Boolean = true, artifactUri: Option[String] = None, createdAt: java.sql.Timestamp)
  /** Table description of table model_version. Objects of this class serve as prototypes for rows in queries. */
  class ModelVersion(_tableTag: Tag) extends profile.api.Table[ModelVersionRow](_tableTag, "model_version") {
    def * = ((id, name, version, algorithm, cropClasses, trainedAt, trainingData, metrics, isExperimental, artifactUri, createdAt)).mapTo[ModelVersionRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(name), Rep.Some(version), Rep.Some(algorithm), Rep.Some(cropClasses), trainedAt, trainingData, metrics, Rep.Some(isExperimental), artifactUri, Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (ModelVersionRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6, _7, _8, _9.get, _10, _11.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column name SqlType(varchar) */
    val name: Rep[String] = column[String]("name")
    /** Database column version SqlType(varchar) */
    val version: Rep[String] = column[String]("version")
    /** Database column algorithm SqlType(varchar) */
    val algorithm: Rep[String] = column[String]("algorithm")
    /** Database column crop_classes SqlType(_varchar), Length(2147483647,false) */
    val cropClasses: Rep[List[String]] = column[List[String]]("crop_classes", O.Length(2147483647,varying=false))
    /** Database column trained_at SqlType(timestamptz), Default(None) */
    val trainedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("trained_at", O.Default(None))
    /** Database column training_data SqlType(varchar), Default(None) */
    val trainingData: Rep[Option[String]] = column[Option[String]]("training_data", O.Default(None))
    /** Database column metrics SqlType(jsonb), Default(None) */
    val metrics: Rep[Option[io.circe.Json]] = column[Option[io.circe.Json]]("metrics", O.Default(None))
    /** Database column is_experimental SqlType(bool), Default(true) */
    val isExperimental: Rep[Boolean] = column[Boolean]("is_experimental", O.Default(true))
    /** Database column artifact_uri SqlType(varchar), Default(None) */
    val artifactUri: Rep[Option[String]] = column[Option[String]]("artifact_uri", O.Default(None))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Uniqueness Index over (name,version) (database name unq_model_version) */
    val index1 = index("unq_model_version", (name, version), unique=true)
  }
  /** Collection-like TableQuery object for table ModelVersion */
  lazy val ModelVersion = new TableQuery(tag => new ModelVersion(tag))

  /** Entity class storing rows of table OfficialCropArea
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param dictSeasonTypeId Database column dict_season_type_id SqlType(uuid)
   *  @param agriYear Database column agri_year SqlType(varchar)
   *  @param districtId Database column district_id SqlType(uuid), Default(None)
   *  @param mandalId Database column mandal_id SqlType(uuid), Default(None)
   *  @param districtName Database column district_name SqlType(varchar)
   *  @param mandalName Database column mandal_name SqlType(varchar)
   *  @param cropName Database column crop_name SqlType(varchar)
   *  @param dictCropId Database column dict_crop_id SqlType(uuid), Default(None)
   *  @param normalAreaHa Database column normal_area_ha SqlType(numeric), Default(None)
   *  @param actualAreaHa Database column actual_area_ha SqlType(numeric), Default(None)
   *  @param source Database column source SqlType(varchar)
   *  @param sourceUrl Database column source_url SqlType(varchar), Default(None)
   *  @param importedAt Database column imported_at SqlType(timestamptz) */
  case class OfficialCropAreaRow(id: java.util.UUID, dictSeasonTypeId: java.util.UUID, agriYear: String, districtId: Option[java.util.UUID] = None, mandalId: Option[java.util.UUID] = None, districtName: String, mandalName: String, cropName: String, dictCropId: Option[java.util.UUID] = None, normalAreaHa: Option[scala.math.BigDecimal] = None, actualAreaHa: Option[scala.math.BigDecimal] = None, source: String, sourceUrl: Option[String] = None, importedAt: java.sql.Timestamp)
  /** Table description of table official_crop_area. Objects of this class serve as prototypes for rows in queries. */
  class OfficialCropArea(_tableTag: Tag) extends profile.api.Table[OfficialCropAreaRow](_tableTag, "official_crop_area") {
    def * = ((id, dictSeasonTypeId, agriYear, districtId, mandalId, districtName, mandalName, cropName, dictCropId, normalAreaHa, actualAreaHa, source, sourceUrl, importedAt)).mapTo[OfficialCropAreaRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(dictSeasonTypeId), Rep.Some(agriYear), districtId, mandalId, Rep.Some(districtName), Rep.Some(mandalName), Rep.Some(cropName), dictCropId, normalAreaHa, actualAreaHa, Rep.Some(source), sourceUrl, Rep.Some(importedAt))).shaped.<>({r=>import r._; _1.map(_=> (OfficialCropAreaRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5, _6.get, _7.get, _8.get, _9, _10, _11, _12.get, _13, _14.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column dict_season_type_id SqlType(uuid) */
    val dictSeasonTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dict_season_type_id")
    /** Database column agri_year SqlType(varchar) */
    val agriYear: Rep[String] = column[String]("agri_year")
    /** Database column district_id SqlType(uuid), Default(None) */
    val districtId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("district_id", O.Default(None))
    /** Database column mandal_id SqlType(uuid), Default(None) */
    val mandalId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("mandal_id", O.Default(None))
    /** Database column district_name SqlType(varchar) */
    val districtName: Rep[String] = column[String]("district_name")
    /** Database column mandal_name SqlType(varchar) */
    val mandalName: Rep[String] = column[String]("mandal_name")
    /** Database column crop_name SqlType(varchar) */
    val cropName: Rep[String] = column[String]("crop_name")
    /** Database column dict_crop_id SqlType(uuid), Default(None) */
    val dictCropId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("dict_crop_id", O.Default(None))
    /** Database column normal_area_ha SqlType(numeric), Default(None) */
    val normalAreaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("normal_area_ha", O.Default(None))
    /** Database column actual_area_ha SqlType(numeric), Default(None) */
    val actualAreaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("actual_area_ha", O.Default(None))
    /** Database column source SqlType(varchar) */
    val source: Rep[String] = column[String]("source")
    /** Database column source_url SqlType(varchar), Default(None) */
    val sourceUrl: Rep[Option[String]] = column[Option[String]]("source_url", O.Default(None))
    /** Database column imported_at SqlType(timestamptz) */
    val importedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("imported_at")

    /** Foreign key referencing DictCrop (database name official_crop_area_dict_crop_id_fkey) */
    lazy val dictCropFk = foreignKey("official_crop_area_dict_crop_id_fkey", dictCropId, DictCrop)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictSeasonType (database name official_crop_area_dict_season_type_id_fkey) */
    lazy val dictSeasonTypeFk = foreignKey("official_crop_area_dict_season_type_id_fkey", dictSeasonTypeId, DictSeasonType)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing District (database name official_crop_area_district_id_fkey) */
    lazy val districtFk = foreignKey("official_crop_area_district_id_fkey", districtId, District)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing Mandal (database name official_crop_area_mandal_id_fkey) */
    lazy val mandalFk = foreignKey("official_crop_area_mandal_id_fkey", mandalId, Mandal)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (dictSeasonTypeId,agriYear,districtName,mandalName,cropName) (database name unq_official_crop_area) */
    val index1 = index("unq_official_crop_area", (dictSeasonTypeId, agriYear, districtName, mandalName, cropName), unique=true)
  }
  /** Collection-like TableQuery object for table OfficialCropArea */
  lazy val OfficialCropArea = new TableQuery(tag => new OfficialCropArea(tag))

  /** Entity class storing rows of table ParcelFeature
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param parcelId Database column parcel_id SqlType(uuid)
   *  @param observationId Database column observation_id SqlType(uuid)
   *  @param validPixels Database column valid_pixels SqlType(int4)
   *  @param interiorPixels Database column interior_pixels SqlType(int4), Default(None)
   *  @param cloudFraction Database column cloud_fraction SqlType(numeric), Default(None)
   *  @param ndviMean Database column ndvi_mean SqlType(numeric), Default(None)
   *  @param ndviMedian Database column ndvi_median SqlType(numeric), Default(None)
   *  @param ndviP10 Database column ndvi_p10 SqlType(numeric), Default(None)
   *  @param ndviP90 Database column ndvi_p90 SqlType(numeric), Default(None)
   *  @param ndviStd Database column ndvi_std SqlType(numeric), Default(None)
   *  @param ndwiMean Database column ndwi_mean SqlType(numeric), Default(None)
   *  @param eviMean Database column evi_mean SqlType(numeric), Default(None)
   *  @param vvMeanDb Database column vv_mean_db SqlType(numeric), Default(None)
   *  @param vhMeanDb Database column vh_mean_db SqlType(numeric), Default(None)
   *  @param extra Database column extra SqlType(jsonb), Default(None)
   *  @param qualityOk Database column quality_ok SqlType(bool)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class ParcelFeatureRow(id: java.util.UUID, parcelId: java.util.UUID, observationId: java.util.UUID, validPixels: Int, interiorPixels: Option[Int] = None, cloudFraction: Option[scala.math.BigDecimal] = None, ndviMean: Option[scala.math.BigDecimal] = None, ndviMedian: Option[scala.math.BigDecimal] = None, ndviP10: Option[scala.math.BigDecimal] = None, ndviP90: Option[scala.math.BigDecimal] = None, ndviStd: Option[scala.math.BigDecimal] = None, ndwiMean: Option[scala.math.BigDecimal] = None, eviMean: Option[scala.math.BigDecimal] = None, vvMeanDb: Option[scala.math.BigDecimal] = None, vhMeanDb: Option[scala.math.BigDecimal] = None, extra: Option[io.circe.Json] = None, qualityOk: Boolean, createdAt: java.sql.Timestamp)
  /** Table description of table parcel_feature. Objects of this class serve as prototypes for rows in queries. */
  class ParcelFeature(_tableTag: Tag) extends profile.api.Table[ParcelFeatureRow](_tableTag, "parcel_feature") {
    def * = ((id, parcelId, observationId, validPixels, interiorPixels, cloudFraction, ndviMean, ndviMedian, ndviP10, ndviP90, ndviStd, ndwiMean, eviMean, vvMeanDb, vhMeanDb, extra, qualityOk, createdAt)).mapTo[ParcelFeatureRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(parcelId), Rep.Some(observationId), Rep.Some(validPixels), interiorPixels, cloudFraction, ndviMean, ndviMedian, ndviP10, ndviP90, ndviStd, ndwiMean, eviMean, vvMeanDb, vhMeanDb, extra, Rep.Some(qualityOk), Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (ParcelFeatureRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6, _7, _8, _9, _10, _11, _12, _13, _14, _15, _16, _17.get, _18.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column parcel_id SqlType(uuid) */
    val parcelId: Rep[java.util.UUID] = column[java.util.UUID]("parcel_id")
    /** Database column observation_id SqlType(uuid) */
    val observationId: Rep[java.util.UUID] = column[java.util.UUID]("observation_id")
    /** Database column valid_pixels SqlType(int4) */
    val validPixels: Rep[Int] = column[Int]("valid_pixels")
    /** Database column interior_pixels SqlType(int4), Default(None) */
    val interiorPixels: Rep[Option[Int]] = column[Option[Int]]("interior_pixels", O.Default(None))
    /** Database column cloud_fraction SqlType(numeric), Default(None) */
    val cloudFraction: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("cloud_fraction", O.Default(None))
    /** Database column ndvi_mean SqlType(numeric), Default(None) */
    val ndviMean: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("ndvi_mean", O.Default(None))
    /** Database column ndvi_median SqlType(numeric), Default(None) */
    val ndviMedian: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("ndvi_median", O.Default(None))
    /** Database column ndvi_p10 SqlType(numeric), Default(None) */
    val ndviP10: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("ndvi_p10", O.Default(None))
    /** Database column ndvi_p90 SqlType(numeric), Default(None) */
    val ndviP90: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("ndvi_p90", O.Default(None))
    /** Database column ndvi_std SqlType(numeric), Default(None) */
    val ndviStd: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("ndvi_std", O.Default(None))
    /** Database column ndwi_mean SqlType(numeric), Default(None) */
    val ndwiMean: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("ndwi_mean", O.Default(None))
    /** Database column evi_mean SqlType(numeric), Default(None) */
    val eviMean: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("evi_mean", O.Default(None))
    /** Database column vv_mean_db SqlType(numeric), Default(None) */
    val vvMeanDb: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("vv_mean_db", O.Default(None))
    /** Database column vh_mean_db SqlType(numeric), Default(None) */
    val vhMeanDb: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("vh_mean_db", O.Default(None))
    /** Database column extra SqlType(jsonb), Default(None) */
    val extra: Rep[Option[io.circe.Json]] = column[Option[io.circe.Json]]("extra", O.Default(None))
    /** Database column quality_ok SqlType(bool) */
    val qualityOk: Rep[Boolean] = column[Boolean]("quality_ok")
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing LandParcel (database name parcel_feature_parcel_id_fkey) */
    lazy val landParcelFk = foreignKey("parcel_feature_parcel_id_fkey", parcelId, LandParcel)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing SatelliteObservation (database name parcel_feature_observation_id_fkey) */
    lazy val satelliteObservationFk = foreignKey("parcel_feature_observation_id_fkey", observationId, SatelliteObservation)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (parcelId,observationId) (database name unq_parcel_feature) */
    val index1 = index("unq_parcel_feature", (parcelId, observationId), unique=true)
  }
  /** Collection-like TableQuery object for table ParcelFeature */
  lazy val ParcelFeature = new TableQuery(tag => new ParcelFeature(tag))

  /** Entity class storing rows of table PermissionGroupHasPermission
   *  @param dictPermissionGroupId Database column dict_permission_group_id SqlType(uuid)
   *  @param dictPermissionId Database column dict_permission_id SqlType(uuid)
   *  @param startDate Database column start_date SqlType(timestamp)
   *  @param endDate Database column end_date SqlType(timestamp), Default(None) */
  case class PermissionGroupHasPermissionRow(dictPermissionGroupId: java.util.UUID, dictPermissionId: java.util.UUID, startDate: Option[java.sql.Timestamp], endDate: Option[java.sql.Timestamp] = None)
  /** Table description of table permission_group_has_permission. Objects of this class serve as prototypes for rows in queries. */
  class PermissionGroupHasPermission(_tableTag: Tag) extends profile.api.Table[PermissionGroupHasPermissionRow](_tableTag, "permission_group_has_permission") {
    def * = ((dictPermissionGroupId, dictPermissionId, startDate, endDate)).mapTo[PermissionGroupHasPermissionRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(dictPermissionGroupId), Rep.Some(dictPermissionId), startDate, endDate)).shaped.<>({r=>import r._; _1.map(_=> (PermissionGroupHasPermissionRow.apply _).tupled((_1.get, _2.get, _3, _4)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column dict_permission_group_id SqlType(uuid) */
    val dictPermissionGroupId: Rep[java.util.UUID] = column[java.util.UUID]("dict_permission_group_id")
    /** Database column dict_permission_id SqlType(uuid) */
    val dictPermissionId: Rep[java.util.UUID] = column[java.util.UUID]("dict_permission_id")
    /** Database column start_date SqlType(timestamp) */
    val startDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("start_date")
    /** Database column end_date SqlType(timestamp), Default(None) */
    val endDate: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("end_date", O.Default(None))

    /** Primary key of PermissionGroupHasPermission (database name pk_permission_group_has_permission) */
    val pk = primaryKey("pk_permission_group_has_permission", (dictPermissionGroupId, dictPermissionId))

    /** Foreign key referencing DictPermission (database name permission_group_has_permission_dict_permission_id_fkey) */
    lazy val dictPermissionFk = foreignKey("permission_group_has_permission_dict_permission_id_fkey", dictPermissionId, DictPermission)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictPermissionGroup (database name permission_group_has_permission_dict_permission_group_id_fkey) */
    lazy val dictPermissionGroupFk = foreignKey("permission_group_has_permission_dict_permission_group_id_fkey", dictPermissionGroupId, DictPermissionGroup)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
  }
  /** Collection-like TableQuery object for table PermissionGroupHasPermission */
  lazy val PermissionGroupHasPermission = new TableQuery(tag => new PermissionGroupHasPermission(tag))

  /** Entity class storing rows of table Person
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param fullName Database column full_name SqlType(varchar)
   *  @param fullNameTe Database column full_name_te SqlType(varchar), Default(None)
   *  @param phone Database column phone SqlType(varchar), Default(None)
   *  @param email Database column email SqlType(varchar), Default(None)
   *  @param dictGenderId Database column dict_gender_id SqlType(uuid), Default(None)
   *  @param preferredLanguage Database column preferred_language SqlType(varchar), Default(te)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param updatedAt Database column updated_at SqlType(timestamptz) */
  case class PersonRow(id: java.util.UUID, fullName: String, fullNameTe: Option[String] = None, phone: Option[String] = None, email: Option[String] = None, dictGenderId: Option[java.util.UUID] = None, preferredLanguage: String = "te", createdAt: java.sql.Timestamp, updatedAt: java.sql.Timestamp)
  /** Table description of table person. Objects of this class serve as prototypes for rows in queries. */
  class Person(_tableTag: Tag) extends profile.api.Table[PersonRow](_tableTag, "person") {
    def * = ((id, fullName, fullNameTe, phone, email, dictGenderId, preferredLanguage, createdAt, updatedAt)).mapTo[PersonRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(fullName), fullNameTe, phone, email, dictGenderId, Rep.Some(preferredLanguage), Rep.Some(createdAt), Rep.Some(updatedAt))).shaped.<>({r=>import r._; _1.map(_=> (PersonRow.apply _).tupled((_1.get, _2.get, _3, _4, _5, _6, _7.get, _8.get, _9.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column full_name SqlType(varchar) */
    val fullName: Rep[String] = column[String]("full_name")
    /** Database column full_name_te SqlType(varchar), Default(None) */
    val fullNameTe: Rep[Option[String]] = column[Option[String]]("full_name_te", O.Default(None))
    /** Database column phone SqlType(varchar), Default(None) */
    val phone: Rep[Option[String]] = column[Option[String]]("phone", O.Default(None))
    /** Database column email SqlType(varchar), Default(None) */
    val email: Rep[Option[String]] = column[Option[String]]("email", O.Default(None))
    /** Database column dict_gender_id SqlType(uuid), Default(None) */
    val dictGenderId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("dict_gender_id", O.Default(None))
    /** Database column preferred_language SqlType(varchar), Default(te) */
    val preferredLanguage: Rep[String] = column[String]("preferred_language", O.Default("te"))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column updated_at SqlType(timestamptz) */
    val updatedAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("updated_at")

    /** Foreign key referencing DictGender (database name person_dict_gender_id_fkey) */
    lazy val dictGenderFk = foreignKey("person_dict_gender_id_fkey", dictGenderId, DictGender)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (phone) (database name person_phone_key) */
    val index1 = index("person_phone_key", phone, unique=true)
  }
  /** Collection-like TableQuery object for table Person */
  lazy val Person = new TableQuery(tag => new Person(tag))

  /** Entity class storing rows of table ProcessingJob
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param dictJobTypeId Database column dict_job_type_id SqlType(uuid)
   *  @param dictJobStatusId Database column dict_job_status_id SqlType(uuid)
   *  @param params Database column params SqlType(jsonb), Default(None)
   *  @param result Database column result SqlType(jsonb), Default(None)
   *  @param error Database column error SqlType(varchar), Default(None)
   *  @param idempotencyKey Database column idempotency_key SqlType(varchar), Default(None)
   *  @param createdBy Database column created_by SqlType(uuid), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param startedAt Database column started_at SqlType(timestamptz), Default(None)
   *  @param finishedAt Database column finished_at SqlType(timestamptz), Default(None) */
  case class ProcessingJobRow(id: java.util.UUID, dictJobTypeId: java.util.UUID, dictJobStatusId: java.util.UUID, params: Option[io.circe.Json] = None, result: Option[io.circe.Json] = None, error: Option[String] = None, idempotencyKey: Option[String] = None, createdBy: Option[java.util.UUID] = None, createdAt: java.sql.Timestamp, startedAt: Option[java.sql.Timestamp] = None, finishedAt: Option[java.sql.Timestamp] = None)
  /** Table description of table processing_job. Objects of this class serve as prototypes for rows in queries. */
  class ProcessingJob(_tableTag: Tag) extends profile.api.Table[ProcessingJobRow](_tableTag, "processing_job") {
    def * = ((id, dictJobTypeId, dictJobStatusId, params, result, error, idempotencyKey, createdBy, createdAt, startedAt, finishedAt)).mapTo[ProcessingJobRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(dictJobTypeId), Rep.Some(dictJobStatusId), params, result, error, idempotencyKey, createdBy, Rep.Some(createdAt), startedAt, finishedAt)).shaped.<>({r=>import r._; _1.map(_=> (ProcessingJobRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5, _6, _7, _8, _9.get, _10, _11)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column dict_job_type_id SqlType(uuid) */
    val dictJobTypeId: Rep[java.util.UUID] = column[java.util.UUID]("dict_job_type_id")
    /** Database column dict_job_status_id SqlType(uuid) */
    val dictJobStatusId: Rep[java.util.UUID] = column[java.util.UUID]("dict_job_status_id")
    /** Database column params SqlType(jsonb), Default(None) */
    val params: Rep[Option[io.circe.Json]] = column[Option[io.circe.Json]]("params", O.Default(None))
    /** Database column result SqlType(jsonb), Default(None) */
    val result: Rep[Option[io.circe.Json]] = column[Option[io.circe.Json]]("result", O.Default(None))
    /** Database column error SqlType(varchar), Default(None) */
    val error: Rep[Option[String]] = column[Option[String]]("error", O.Default(None))
    /** Database column idempotency_key SqlType(varchar), Default(None) */
    val idempotencyKey: Rep[Option[String]] = column[Option[String]]("idempotency_key", O.Default(None))
    /** Database column created_by SqlType(uuid), Default(None) */
    val createdBy: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("created_by", O.Default(None))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column started_at SqlType(timestamptz), Default(None) */
    val startedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("started_at", O.Default(None))
    /** Database column finished_at SqlType(timestamptz), Default(None) */
    val finishedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("finished_at", O.Default(None))

    /** Foreign key referencing DictJobStatus (database name processing_job_dict_job_status_id_fkey) */
    lazy val dictJobStatusFk = foreignKey("processing_job_dict_job_status_id_fkey", dictJobStatusId, DictJobStatus)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing DictJobType (database name processing_job_dict_job_type_id_fkey) */
    lazy val dictJobTypeFk = foreignKey("processing_job_dict_job_type_id_fkey", dictJobTypeId, DictJobType)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name processing_job_created_by_fkey) */
    lazy val userRoleFk = foreignKey("processing_job_created_by_fkey", createdBy, UserRole)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (idempotencyKey) (database name processing_job_idempotency_key_key) */
    val index1 = index("processing_job_idempotency_key_key", idempotencyKey, unique=true)
  }
  /** Collection-like TableQuery object for table ProcessingJob */
  lazy val ProcessingJob = new TableQuery(tag => new ProcessingJob(tag))

  /** Entity class storing rows of table RouteHasPermission
   *  @param route Database column route SqlType(varchar)
   *  @param dictPermissionId Database column dict_permission_id SqlType(uuid) */
  case class RouteHasPermissionRow(route: String, dictPermissionId: java.util.UUID)
  /** Table description of table route_has_permission. Objects of this class serve as prototypes for rows in queries. */
  class RouteHasPermission(_tableTag: Tag) extends profile.api.Table[RouteHasPermissionRow](_tableTag, "route_has_permission") {
    def * = ((route, dictPermissionId)).mapTo[RouteHasPermissionRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(route), Rep.Some(dictPermissionId))).shaped.<>({r=>import r._; _1.map(_=> (RouteHasPermissionRow.apply _).tupled((_1.get, _2.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column route SqlType(varchar) */
    val route: Rep[String] = column[String]("route")
    /** Database column dict_permission_id SqlType(uuid) */
    val dictPermissionId: Rep[java.util.UUID] = column[java.util.UUID]("dict_permission_id")

    /** Primary key of RouteHasPermission (database name pk_route_has_permission) */
    val pk = primaryKey("pk_route_has_permission", (route, dictPermissionId))

    /** Foreign key referencing DictPermission (database name route_has_permission_dict_permission_id_fkey) */
    lazy val dictPermissionFk = foreignKey("route_has_permission_dict_permission_id_fkey", dictPermissionId, DictPermission)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
  }
  /** Collection-like TableQuery object for table RouteHasPermission */
  lazy val RouteHasPermission = new TableQuery(tag => new RouteHasPermission(tag))

  /** Entity class storing rows of table SatelliteObservation
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param dictSatelliteSourceId Database column dict_satellite_source_id SqlType(uuid)
   *  @param sceneId Database column scene_id SqlType(varchar)
   *  @param acquiredAt Database column acquired_at SqlType(timestamptz)
   *  @param processedAt Database column processed_at SqlType(timestamptz), Default(None)
   *  @param cloudCoverPct Database column cloud_cover_pct SqlType(numeric), Default(None)
   *  @param footprint Database column footprint SqlType(geometry), Default(None)
   *  @param assetUri Database column asset_uri SqlType(varchar), Default(None)
   *  @param metadata Database column metadata SqlType(jsonb), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class SatelliteObservationRow(id: java.util.UUID, dictSatelliteSourceId: java.util.UUID, sceneId: String, acquiredAt: java.sql.Timestamp, processedAt: Option[java.sql.Timestamp] = None, cloudCoverPct: Option[scala.math.BigDecimal] = None, footprint: Option[org.locationtech.jts.geom.Geometry] = None, assetUri: Option[String] = None, metadata: Option[io.circe.Json] = None, createdAt: java.sql.Timestamp)
  /** Table description of table satellite_observation. Objects of this class serve as prototypes for rows in queries. */
  class SatelliteObservation(_tableTag: Tag) extends profile.api.Table[SatelliteObservationRow](_tableTag, "satellite_observation") {
    def * = ((id, dictSatelliteSourceId, sceneId, acquiredAt, processedAt, cloudCoverPct, footprint, assetUri, metadata, createdAt)).mapTo[SatelliteObservationRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(dictSatelliteSourceId), Rep.Some(sceneId), Rep.Some(acquiredAt), processedAt, cloudCoverPct, footprint, assetUri, metadata, Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (SatelliteObservationRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5, _6, _7, _8, _9, _10.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column dict_satellite_source_id SqlType(uuid) */
    val dictSatelliteSourceId: Rep[java.util.UUID] = column[java.util.UUID]("dict_satellite_source_id")
    /** Database column scene_id SqlType(varchar) */
    val sceneId: Rep[String] = column[String]("scene_id")
    /** Database column acquired_at SqlType(timestamptz) */
    val acquiredAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("acquired_at")
    /** Database column processed_at SqlType(timestamptz), Default(None) */
    val processedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("processed_at", O.Default(None))
    /** Database column cloud_cover_pct SqlType(numeric), Default(None) */
    val cloudCoverPct: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("cloud_cover_pct", O.Default(None))
    /** Database column footprint SqlType(geometry), Default(None) */
    val footprint: Rep[Option[org.locationtech.jts.geom.Geometry]] = column[Option[org.locationtech.jts.geom.Geometry]]("footprint", O.Default(None))
    /** Database column asset_uri SqlType(varchar), Default(None) */
    val assetUri: Rep[Option[String]] = column[Option[String]]("asset_uri", O.Default(None))
    /** Database column metadata SqlType(jsonb), Default(None) */
    val metadata: Rep[Option[io.circe.Json]] = column[Option[io.circe.Json]]("metadata", O.Default(None))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing DictSatelliteSource (database name satellite_observation_dict_satellite_source_id_fkey) */
    lazy val dictSatelliteSourceFk = foreignKey("satellite_observation_dict_satellite_source_id_fkey", dictSatelliteSourceId, DictSatelliteSource)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (acquiredAt) (database name idx_satellite_observation_acquired) */
    val index1 = index("idx_satellite_observation_acquired", acquiredAt)
    /** Index over (footprint) (database name idx_satellite_observation_footprint) */
    val index2 = index("idx_satellite_observation_footprint", footprint)
    /** Uniqueness Index over (sceneId) (database name satellite_observation_scene_id_key) */
    val index3 = index("satellite_observation_scene_id_key", sceneId, unique=true)
  }
  /** Collection-like TableQuery object for table SatelliteObservation */
  lazy val SatelliteObservation = new TableQuery(tag => new SatelliteObservation(tag))

  /** Entity class storing rows of table SessionAudit
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param userRoleId Database column user_role_id SqlType(uuid), Default(None)
   *  @param username Database column username SqlType(varchar), Default(None)
   *  @param event Database column event SqlType(varchar)
   *  @param detail Database column detail SqlType(varchar), Default(None)
   *  @param occurredAt Database column occurred_at SqlType(timestamptz) */
  case class SessionAuditRow(id: java.util.UUID, userRoleId: Option[java.util.UUID] = None, username: Option[String] = None, event: String, detail: Option[String] = None, occurredAt: java.sql.Timestamp)
  /** Table description of table session_audit. Objects of this class serve as prototypes for rows in queries. */
  class SessionAudit(_tableTag: Tag) extends profile.api.Table[SessionAuditRow](_tableTag, "session_audit") {
    def * = ((id, userRoleId, username, event, detail, occurredAt)).mapTo[SessionAuditRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), userRoleId, username, Rep.Some(event), detail, Rep.Some(occurredAt))).shaped.<>({r=>import r._; _1.map(_=> (SessionAuditRow.apply _).tupled((_1.get, _2, _3, _4.get, _5, _6.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column user_role_id SqlType(uuid), Default(None) */
    val userRoleId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("user_role_id", O.Default(None))
    /** Database column username SqlType(varchar), Default(None) */
    val username: Rep[Option[String]] = column[Option[String]]("username", O.Default(None))
    /** Database column event SqlType(varchar) */
    val event: Rep[String] = column[String]("event")
    /** Database column detail SqlType(varchar), Default(None) */
    val detail: Rep[Option[String]] = column[Option[String]]("detail", O.Default(None))
    /** Database column occurred_at SqlType(timestamptz) */
    val occurredAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("occurred_at")

    /** Foreign key referencing UserRole (database name session_audit_user_role_id_fkey) */
    lazy val userRoleFk = foreignKey("session_audit_user_role_id_fkey", userRoleId, UserRole)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
  }
  /** Collection-like TableQuery object for table SessionAudit */
  lazy val SessionAudit = new TableQuery(tag => new SessionAudit(tag))

  /** Entity class storing rows of table UserGeoScope
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param userRoleId Database column user_role_id SqlType(uuid)
   *  @param dictGeoLevelId Database column dict_geo_level_id SqlType(uuid)
   *  @param districtId Database column district_id SqlType(uuid), Default(None)
   *  @param mandalId Database column mandal_id SqlType(uuid), Default(None)
   *  @param villageId Database column village_id SqlType(uuid), Default(None) */
  case class UserGeoScopeRow(id: java.util.UUID, userRoleId: java.util.UUID, dictGeoLevelId: java.util.UUID, districtId: Option[java.util.UUID] = None, mandalId: Option[java.util.UUID] = None, villageId: Option[java.util.UUID] = None)
  /** Table description of table user_geo_scope. Objects of this class serve as prototypes for rows in queries. */
  class UserGeoScope(_tableTag: Tag) extends profile.api.Table[UserGeoScopeRow](_tableTag, "user_geo_scope") {
    def * = ((id, userRoleId, dictGeoLevelId, districtId, mandalId, villageId)).mapTo[UserGeoScopeRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(userRoleId), Rep.Some(dictGeoLevelId), districtId, mandalId, villageId)).shaped.<>({r=>import r._; _1.map(_=> (UserGeoScopeRow.apply _).tupled((_1.get, _2.get, _3.get, _4, _5, _6)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column user_role_id SqlType(uuid) */
    val userRoleId: Rep[java.util.UUID] = column[java.util.UUID]("user_role_id")
    /** Database column dict_geo_level_id SqlType(uuid) */
    val dictGeoLevelId: Rep[java.util.UUID] = column[java.util.UUID]("dict_geo_level_id")
    /** Database column district_id SqlType(uuid), Default(None) */
    val districtId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("district_id", O.Default(None))
    /** Database column mandal_id SqlType(uuid), Default(None) */
    val mandalId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("mandal_id", O.Default(None))
    /** Database column village_id SqlType(uuid), Default(None) */
    val villageId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("village_id", O.Default(None))

    /** Foreign key referencing DictGeoLevel (database name user_geo_scope_dict_geo_level_id_fkey) */
    lazy val dictGeoLevelFk = foreignKey("user_geo_scope_dict_geo_level_id_fkey", dictGeoLevelId, DictGeoLevel)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing District (database name user_geo_scope_district_id_fkey) */
    lazy val districtFk = foreignKey("user_geo_scope_district_id_fkey", districtId, District)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing Mandal (database name user_geo_scope_mandal_id_fkey) */
    lazy val mandalFk = foreignKey("user_geo_scope_mandal_id_fkey", mandalId, Mandal)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing UserRole (database name user_geo_scope_user_role_id_fkey) */
    lazy val userRoleFk = foreignKey("user_geo_scope_user_role_id_fkey", userRoleId, UserRole)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing Village (database name user_geo_scope_village_id_fkey) */
    lazy val villageFk = foreignKey("user_geo_scope_village_id_fkey", villageId, Village)(r => Rep.Some(r.id), onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
  }
  /** Collection-like TableQuery object for table UserGeoScope */
  lazy val UserGeoScope = new TableQuery(tag => new UserGeoScope(tag))

  /** Entity class storing rows of table UserOtp
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param phone Database column phone SqlType(varchar)
   *  @param codeHash Database column code_hash SqlType(varchar)
   *  @param expiresAt Database column expires_at SqlType(timestamptz)
   *  @param attempts Database column attempts SqlType(int4), Default(0)
   *  @param consumed Database column consumed SqlType(bool), Default(false)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class UserOtpRow(id: java.util.UUID, phone: String, codeHash: String, expiresAt: java.sql.Timestamp, attempts: Int = 0, consumed: Boolean = false, createdAt: java.sql.Timestamp)
  /** Table description of table user_otp. Objects of this class serve as prototypes for rows in queries. */
  class UserOtp(_tableTag: Tag) extends profile.api.Table[UserOtpRow](_tableTag, "user_otp") {
    def * = ((id, phone, codeHash, expiresAt, attempts, consumed, createdAt)).mapTo[UserOtpRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(phone), Rep.Some(codeHash), Rep.Some(expiresAt), Rep.Some(attempts), Rep.Some(consumed), Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (UserOtpRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column phone SqlType(varchar) */
    val phone: Rep[String] = column[String]("phone")
    /** Database column code_hash SqlType(varchar) */
    val codeHash: Rep[String] = column[String]("code_hash")
    /** Database column expires_at SqlType(timestamptz) */
    val expiresAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("expires_at")
    /** Database column attempts SqlType(int4), Default(0) */
    val attempts: Rep[Int] = column[Int]("attempts", O.Default(0))
    /** Database column consumed SqlType(bool), Default(false) */
    val consumed: Rep[Boolean] = column[Boolean]("consumed", O.Default(false))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Index over (phone,createdAt) (database name idx_user_otp_phone) */
    val index1 = index("idx_user_otp_phone", (phone, createdAt))
  }
  /** Collection-like TableQuery object for table UserOtp */
  lazy val UserOtp = new TableQuery(tag => new UserOtp(tag))

  /** Entity class storing rows of table UserRole
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param username Database column username SqlType(varchar)
   *  @param passwordHash Database column password_hash SqlType(varchar), Default(None)
   *  @param dictPermissionGroupId Database column dict_permission_group_id SqlType(uuid)
   *  @param personId Database column person_id SqlType(uuid)
   *  @param active Database column active SqlType(bool), Default(true)
   *  @param lastLoginAt Database column last_login_at SqlType(timestamptz), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class UserRoleRow(id: java.util.UUID, username: String, passwordHash: Option[String] = None, dictPermissionGroupId: java.util.UUID, personId: java.util.UUID, active: Boolean = true, lastLoginAt: Option[java.sql.Timestamp] = None, createdAt: java.sql.Timestamp)
  /** Table description of table user_role. Objects of this class serve as prototypes for rows in queries. */
  class UserRole(_tableTag: Tag) extends profile.api.Table[UserRoleRow](_tableTag, "user_role") {
    def * = ((id, username, passwordHash, dictPermissionGroupId, personId, active, lastLoginAt, createdAt)).mapTo[UserRoleRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(username), passwordHash, Rep.Some(dictPermissionGroupId), Rep.Some(personId), Rep.Some(active), lastLoginAt, Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (UserRoleRow.apply _).tupled((_1.get, _2.get, _3, _4.get, _5.get, _6.get, _7, _8.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column username SqlType(varchar) */
    val username: Rep[String] = column[String]("username")
    /** Database column password_hash SqlType(varchar), Default(None) */
    val passwordHash: Rep[Option[String]] = column[Option[String]]("password_hash", O.Default(None))
    /** Database column dict_permission_group_id SqlType(uuid) */
    val dictPermissionGroupId: Rep[java.util.UUID] = column[java.util.UUID]("dict_permission_group_id")
    /** Database column person_id SqlType(uuid) */
    val personId: Rep[java.util.UUID] = column[java.util.UUID]("person_id")
    /** Database column active SqlType(bool), Default(true) */
    val active: Rep[Boolean] = column[Boolean]("active", O.Default(true))
    /** Database column last_login_at SqlType(timestamptz), Default(None) */
    val lastLoginAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("last_login_at", O.Default(None))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing DictPermissionGroup (database name user_role_dict_permission_group_id_fkey) */
    lazy val dictPermissionGroupFk = foreignKey("user_role_dict_permission_group_id_fkey", dictPermissionGroupId, DictPermissionGroup)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)
    /** Foreign key referencing Person (database name user_role_person_id_fkey) */
    lazy val personFk = foreignKey("user_role_person_id_fkey", personId, Person)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Uniqueness Index over (username) (database name user_role_username_key) */
    val index1 = index("user_role_username_key", username, unique=true)
  }
  /** Collection-like TableQuery object for table UserRole */
  lazy val UserRole = new TableQuery(tag => new UserRole(tag))

  /** Entity class storing rows of table UserRoleSession
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param userRoleId Database column user_role_id SqlType(uuid)
   *  @param sessionToken Database column session_token SqlType(varchar)
   *  @param refreshToken Database column refresh_token SqlType(varchar)
   *  @param sessionExpires Database column session_expires SqlType(timestamptz)
   *  @param refreshExpires Database column refresh_expires SqlType(timestamptz)
   *  @param client Database column client SqlType(varchar), Default(None)
   *  @param valid Database column valid SqlType(bool), Default(true)
   *  @param createdAt Database column created_at SqlType(timestamptz) */
  case class UserRoleSessionRow(id: java.util.UUID, userRoleId: java.util.UUID, sessionToken: String, refreshToken: String, sessionExpires: java.sql.Timestamp, refreshExpires: java.sql.Timestamp, client: Option[String] = None, valid: Boolean = true, createdAt: java.sql.Timestamp)
  /** Table description of table user_role_session. Objects of this class serve as prototypes for rows in queries. */
  class UserRoleSession(_tableTag: Tag) extends profile.api.Table[UserRoleSessionRow](_tableTag, "user_role_session") {
    def * = ((id, userRoleId, sessionToken, refreshToken, sessionExpires, refreshExpires, client, valid, createdAt)).mapTo[UserRoleSessionRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(userRoleId), Rep.Some(sessionToken), Rep.Some(refreshToken), Rep.Some(sessionExpires), Rep.Some(refreshExpires), client, Rep.Some(valid), Rep.Some(createdAt))).shaped.<>({r=>import r._; _1.map(_=> (UserRoleSessionRow.apply _).tupled((_1.get, _2.get, _3.get, _4.get, _5.get, _6.get, _7, _8.get, _9.get)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column user_role_id SqlType(uuid) */
    val userRoleId: Rep[java.util.UUID] = column[java.util.UUID]("user_role_id")
    /** Database column session_token SqlType(varchar) */
    val sessionToken: Rep[String] = column[String]("session_token")
    /** Database column refresh_token SqlType(varchar) */
    val refreshToken: Rep[String] = column[String]("refresh_token")
    /** Database column session_expires SqlType(timestamptz) */
    val sessionExpires: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("session_expires")
    /** Database column refresh_expires SqlType(timestamptz) */
    val refreshExpires: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("refresh_expires")
    /** Database column client SqlType(varchar), Default(None) */
    val client: Rep[Option[String]] = column[Option[String]]("client", O.Default(None))
    /** Database column valid SqlType(bool), Default(true) */
    val valid: Rep[Boolean] = column[Boolean]("valid", O.Default(true))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")

    /** Foreign key referencing UserRole (database name user_role_session_user_role_id_fkey) */
    lazy val userRoleFk = foreignKey("user_role_session_user_role_id_fkey", userRoleId, UserRole)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (refreshToken) (database name idx_user_role_session_refresh) */
    val index1 = index("idx_user_role_session_refresh", refreshToken)
    /** Index over (sessionToken) (database name idx_user_role_session_token) */
    val index2 = index("idx_user_role_session_token", sessionToken)
  }
  /** Collection-like TableQuery object for table UserRoleSession */
  lazy val UserRoleSession = new TableQuery(tag => new UserRoleSession(tag))

  /** Entity class storing rows of table VAreaComparison
   *  @param seasonId Database column season_id SqlType(uuid), Default(None)
   *  @param mandalId Database column mandal_id SqlType(uuid), Default(None)
   *  @param mandalName Database column mandal_name SqlType(varchar), Default(None)
   *  @param districtId Database column district_id SqlType(uuid), Default(None)
   *  @param districtName Database column district_name SqlType(varchar), Default(None)
   *  @param cropCode Database column crop_code SqlType(varchar), Default(None)
   *  @param estimatedHa Database column estimated_ha SqlType(numeric), Default(None)
   *  @param officialHa Database column official_ha SqlType(numeric), Default(None)
   *  @param officialNormalHa Database column official_normal_ha SqlType(numeric), Default(None)
   *  @param diffPct Database column diff_pct SqlType(numeric), Default(None)
   *  @param officialSource Database column official_source SqlType(text), Default(None)
   *  @param cellsTotal Database column cells_total SqlType(int4), Default(None)
   *  @param cellsInsufficient Database column cells_insufficient SqlType(int4), Default(None)
   *  @param cellSizeM Database column cell_size_m SqlType(int4), Default(None)
   *  @param method Database column method SqlType(varchar), Default(None)
   *  @param model Database column model SqlType(text), Default(None)
   *  @param modelIsExperimental Database column model_is_experimental SqlType(bool), Default(None)
   *  @param runId Database column run_id SqlType(uuid), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz), Default(None) */
  case class VAreaComparisonRow(seasonId: Option[java.util.UUID] = None, mandalId: Option[java.util.UUID] = None, mandalName: Option[String] = None, districtId: Option[java.util.UUID] = None, districtName: Option[String] = None, cropCode: Option[String] = None, estimatedHa: Option[scala.math.BigDecimal] = None, officialHa: Option[scala.math.BigDecimal] = None, officialNormalHa: Option[scala.math.BigDecimal] = None, diffPct: Option[scala.math.BigDecimal] = None, officialSource: Option[String] = None, cellsTotal: Option[Int] = None, cellsInsufficient: Option[Int] = None, cellSizeM: Option[Int] = None, method: Option[String] = None, model: Option[String] = None, modelIsExperimental: Option[Boolean] = None, runId: Option[java.util.UUID] = None, createdAt: Option[java.sql.Timestamp] = None)
  /** Table description of table v_area_comparison. Objects of this class serve as prototypes for rows in queries. */
  class VAreaComparison(_tableTag: Tag) extends profile.api.Table[VAreaComparisonRow](_tableTag, "v_area_comparison") with QueryExtender.HasSortColumns {
    def * = ((seasonId, mandalId, mandalName, districtId, districtName, cropCode, estimatedHa, officialHa, officialNormalHa, diffPct, officialSource, cellsTotal, cellsInsufficient, cellSizeM, method, model, modelIsExperimental, runId, createdAt)).mapTo[VAreaComparisonRow]

    /** Database column season_id SqlType(uuid), Default(None) */
    val seasonId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("season_id", O.Default(None))
    /** Database column mandal_id SqlType(uuid), Default(None) */
    val mandalId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("mandal_id", O.Default(None))
    /** Database column mandal_name SqlType(varchar), Default(None) */
    val mandalName: Rep[Option[String]] = column[Option[String]]("mandal_name", O.Default(None))
    /** Database column district_id SqlType(uuid), Default(None) */
    val districtId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("district_id", O.Default(None))
    /** Database column district_name SqlType(varchar), Default(None) */
    val districtName: Rep[Option[String]] = column[Option[String]]("district_name", O.Default(None))
    /** Database column crop_code SqlType(varchar), Default(None) */
    val cropCode: Rep[Option[String]] = column[Option[String]]("crop_code", O.Default(None))
    /** Database column estimated_ha SqlType(numeric), Default(None) */
    val estimatedHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("estimated_ha", O.Default(None))
    /** Database column official_ha SqlType(numeric), Default(None) */
    val officialHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("official_ha", O.Default(None))
    /** Database column official_normal_ha SqlType(numeric), Default(None) */
    val officialNormalHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("official_normal_ha", O.Default(None))
    /** Database column diff_pct SqlType(numeric), Default(None) */
    val diffPct: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("diff_pct", O.Default(None))
    /** Database column official_source SqlType(text), Default(None) */
    val officialSource: Rep[Option[String]] = column[Option[String]]("official_source", O.Default(None))
    /** Database column cells_total SqlType(int4), Default(None) */
    val cellsTotal: Rep[Option[Int]] = column[Option[Int]]("cells_total", O.Default(None))
    /** Database column cells_insufficient SqlType(int4), Default(None) */
    val cellsInsufficient: Rep[Option[Int]] = column[Option[Int]]("cells_insufficient", O.Default(None))
    /** Database column cell_size_m SqlType(int4), Default(None) */
    val cellSizeM: Rep[Option[Int]] = column[Option[Int]]("cell_size_m", O.Default(None))
    /** Database column method SqlType(varchar), Default(None) */
    val method: Rep[Option[String]] = column[Option[String]]("method", O.Default(None))
    /** Database column model SqlType(text), Default(None) */
    val model: Rep[Option[String]] = column[Option[String]]("model", O.Default(None))
    /** Database column model_is_experimental SqlType(bool), Default(None) */
    val modelIsExperimental: Rep[Option[Boolean]] = column[Option[Boolean]]("model_is_experimental", O.Default(None))
    /** Database column run_id SqlType(uuid), Default(None) */
    val runId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("run_id", O.Default(None))
    /** Database column created_at SqlType(timestamptz), Default(None) */
    val createdAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("created_at", O.Default(None))


    override val sortColumns: Map[String, Rep[?]] = Map(


    "seasonId" -> this.seasonId,
    "mandalId" -> this.mandalId,
    "mandalName" -> this.mandalName,
    "districtId" -> this.districtId,
    "districtName" -> this.districtName,
    "cropCode" -> this.cropCode,
    "estimatedHa" -> this.estimatedHa,
    "officialHa" -> this.officialHa,
    "officialNormalHa" -> this.officialNormalHa,
    "diffPct" -> this.diffPct,
    "officialSource" -> this.officialSource,
    "cellsTotal" -> this.cellsTotal,
    "cellsInsufficient" -> this.cellsInsufficient,
    "cellSizeM" -> this.cellSizeM,
    "method" -> this.method,
    "model" -> this.model,
    "modelIsExperimental" -> this.modelIsExperimental,
    "runId" -> this.runId,
    "createdAt" -> this.createdAt,
    )
  }
  /** Collection-like TableQuery object for table VAreaComparison */
  lazy val VAreaComparison = new TableQuery(tag => new VAreaComparison(tag))

  /** Entity class storing rows of table Village
   *  @param id Database column id SqlType(uuid), PrimaryKey
   *  @param mandalId Database column mandal_id SqlType(uuid)
   *  @param lgdCode Database column lgd_code SqlType(varchar), Default(None)
   *  @param name Database column name SqlType(varchar)
   *  @param nameTe Database column name_te SqlType(varchar), Default(None)
   *  @param geom Database column geom SqlType(geometry), Default(None)
   *  @param isDemo Database column is_demo SqlType(bool), Default(false)
   *  @param createdAt Database column created_at SqlType(timestamptz)
   *  @param updatedAt Database column updated_at SqlType(timestamptz), Default(None) */
  case class VillageRow(id: java.util.UUID, mandalId: java.util.UUID, lgdCode: Option[String] = None, name: String, nameTe: Option[String] = None, geom: Option[org.locationtech.jts.geom.Geometry] = None, isDemo: Boolean = false, createdAt: java.sql.Timestamp, updatedAt: Option[java.sql.Timestamp] = None)
  /** Table description of table village. Objects of this class serve as prototypes for rows in queries. */
  class Village(_tableTag: Tag) extends profile.api.Table[VillageRow](_tableTag, "village") {
    def * = ((id, mandalId, lgdCode, name, nameTe, geom, isDemo, createdAt, updatedAt)).mapTo[VillageRow]
    /** Maps whole row to an option. Useful for outer joins. */
    def ? = ((Rep.Some(id), Rep.Some(mandalId), lgdCode, Rep.Some(name), nameTe, geom, Rep.Some(isDemo), Rep.Some(createdAt), updatedAt)).shaped.<>({r=>import r._; _1.map(_=> (VillageRow.apply _).tupled((_1.get, _2.get, _3, _4.get, _5, _6, _7.get, _8.get, _9)))}, (_:Any) => throw new Exception("Inserting into ? projection not supported."))

    /** Database column id SqlType(uuid), PrimaryKey */
    val id: Rep[java.util.UUID] = column[java.util.UUID]("id", O.PrimaryKey)
    /** Database column mandal_id SqlType(uuid) */
    val mandalId: Rep[java.util.UUID] = column[java.util.UUID]("mandal_id")
    /** Database column lgd_code SqlType(varchar), Default(None) */
    val lgdCode: Rep[Option[String]] = column[Option[String]]("lgd_code", O.Default(None))
    /** Database column name SqlType(varchar) */
    val name: Rep[String] = column[String]("name")
    /** Database column name_te SqlType(varchar), Default(None) */
    val nameTe: Rep[Option[String]] = column[Option[String]]("name_te", O.Default(None))
    /** Database column geom SqlType(geometry), Default(None) */
    val geom: Rep[Option[org.locationtech.jts.geom.Geometry]] = column[Option[org.locationtech.jts.geom.Geometry]]("geom", O.Default(None))
    /** Database column is_demo SqlType(bool), Default(false) */
    val isDemo: Rep[Boolean] = column[Boolean]("is_demo", O.Default(false))
    /** Database column created_at SqlType(timestamptz) */
    val createdAt: Rep[java.sql.Timestamp] = column[java.sql.Timestamp]("created_at")
    /** Database column updated_at SqlType(timestamptz), Default(None) */
    val updatedAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("updated_at", O.Default(None))

    /** Foreign key referencing Mandal (database name village_mandal_id_fkey) */
    lazy val mandalFk = foreignKey("village_mandal_id_fkey", mandalId, Mandal)(r => r.id, onUpdate=ForeignKeyAction.NoAction, onDelete=ForeignKeyAction.NoAction)

    /** Index over (geom) (database name idx_village_geom) */
    val index1 = index("idx_village_geom", geom)
    /** Uniqueness Index over (lgdCode) (database name village_lgd_code_key) */
    val index2 = index("village_lgd_code_key", lgdCode, unique=true)
  }
  /** Collection-like TableQuery object for table Village */
  lazy val Village = new TableQuery(tag => new Village(tag))

  /** Entity class storing rows of table VInsuranceCheck
   *  @param id Database column id SqlType(uuid), Default(None)
   *  @param seasonId Database column season_id SqlType(uuid), Default(None)
   *  @param parcelId Database column parcel_id SqlType(uuid), Default(None)
   *  @param scheme Database column scheme SqlType(varchar), Default(None)
   *  @param externalRef Database column external_ref SqlType(varchar), Default(None)
   *  @param insuredName Database column insured_name SqlType(varchar), Default(None)
   *  @param declaredCropCode Database column declared_crop_code SqlType(varchar), Default(None)
   *  @param insuredAreaHa Database column insured_area_ha SqlType(numeric), Default(None)
   *  @param sumInsured Database column sum_insured SqlType(numeric), Default(None)
   *  @param declaredOn Database column declared_on SqlType(date), Default(None)
   *  @param source Database column source SqlType(varchar), Default(None)
   *  @param isSimulated Database column is_simulated SqlType(bool), Default(None)
   *  @param villageId Database column village_id SqlType(uuid), Default(None)
   *  @param villageName Database column village_name SqlType(varchar), Default(None)
   *  @param mandalId Database column mandal_id SqlType(uuid), Default(None)
   *  @param mandalName Database column mandal_name SqlType(varchar), Default(None)
   *  @param districtId Database column district_id SqlType(uuid), Default(None)
   *  @param surveyNumber Database column survey_number SqlType(varchar), Default(None)
   *  @param parcelAreaHa Database column parcel_area_ha SqlType(numeric), Default(None)
   *  @param registerCropCode Database column register_crop_code SqlType(varchar), Default(None)
   *  @param registerStatus Database column register_status SqlType(text), Default(None)
   *  @param predictedCropCode Database column predicted_crop_code SqlType(varchar), Default(None)
   *  @param predictionStatusCode Database column prediction_status_code SqlType(varchar), Default(None)
   *  @param predictedConfidence Database column predicted_confidence SqlType(numeric), Default(None)
   *  @param openTaskCount Database column open_task_count SqlType(int8), Default(None)
   *  @param cropCheck Database column crop_check SqlType(text), Default(None)
   *  @param areaCheck Database column area_check SqlType(text), Default(None) */
  case class VInsuranceCheckRow(id: Option[java.util.UUID] = None, seasonId: Option[java.util.UUID] = None, parcelId: Option[java.util.UUID] = None, scheme: Option[String] = None, externalRef: Option[String] = None, insuredName: Option[String] = None, declaredCropCode: Option[String] = None, insuredAreaHa: Option[scala.math.BigDecimal] = None, sumInsured: Option[scala.math.BigDecimal] = None, declaredOn: Option[java.sql.Date] = None, source: Option[String] = None, isSimulated: Option[Boolean] = None, villageId: Option[java.util.UUID] = None, villageName: Option[String] = None, mandalId: Option[java.util.UUID] = None, mandalName: Option[String] = None, districtId: Option[java.util.UUID] = None, surveyNumber: Option[String] = None, parcelAreaHa: Option[scala.math.BigDecimal] = None, registerCropCode: Option[String] = None, registerStatus: Option[String] = None, predictedCropCode: Option[String] = None, predictionStatusCode: Option[String] = None, predictedConfidence: Option[scala.math.BigDecimal] = None, openTaskCount: Option[Long] = None, cropCheck: Option[String] = None, areaCheck: Option[String] = None)
  /** Table description of table v_insurance_check. Objects of this class serve as prototypes for rows in queries. */
  class VInsuranceCheck(_tableTag: Tag) extends profile.api.Table[VInsuranceCheckRow](_tableTag, "v_insurance_check") with QueryExtender.HasSortColumns {
    def * = (id :: seasonId :: parcelId :: scheme :: externalRef :: insuredName :: declaredCropCode :: insuredAreaHa :: sumInsured :: declaredOn :: source :: isSimulated :: villageId :: villageName :: mandalId :: mandalName :: districtId :: surveyNumber :: parcelAreaHa :: registerCropCode :: registerStatus :: predictedCropCode :: predictionStatusCode :: predictedConfidence :: openTaskCount :: cropCheck :: areaCheck :: HNil).mapTo[VInsuranceCheckRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))
    /** Database column season_id SqlType(uuid), Default(None) */
    val seasonId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("season_id", O.Default(None))
    /** Database column parcel_id SqlType(uuid), Default(None) */
    val parcelId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("parcel_id", O.Default(None))
    /** Database column scheme SqlType(varchar), Default(None) */
    val scheme: Rep[Option[String]] = column[Option[String]]("scheme", O.Default(None))
    /** Database column external_ref SqlType(varchar), Default(None) */
    val externalRef: Rep[Option[String]] = column[Option[String]]("external_ref", O.Default(None))
    /** Database column insured_name SqlType(varchar), Default(None) */
    val insuredName: Rep[Option[String]] = column[Option[String]]("insured_name", O.Default(None))
    /** Database column declared_crop_code SqlType(varchar), Default(None) */
    val declaredCropCode: Rep[Option[String]] = column[Option[String]]("declared_crop_code", O.Default(None))
    /** Database column insured_area_ha SqlType(numeric), Default(None) */
    val insuredAreaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("insured_area_ha", O.Default(None))
    /** Database column sum_insured SqlType(numeric), Default(None) */
    val sumInsured: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("sum_insured", O.Default(None))
    /** Database column declared_on SqlType(date), Default(None) */
    val declaredOn: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("declared_on", O.Default(None))
    /** Database column source SqlType(varchar), Default(None) */
    val source: Rep[Option[String]] = column[Option[String]]("source", O.Default(None))
    /** Database column is_simulated SqlType(bool), Default(None) */
    val isSimulated: Rep[Option[Boolean]] = column[Option[Boolean]]("is_simulated", O.Default(None))
    /** Database column village_id SqlType(uuid), Default(None) */
    val villageId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("village_id", O.Default(None))
    /** Database column village_name SqlType(varchar), Default(None) */
    val villageName: Rep[Option[String]] = column[Option[String]]("village_name", O.Default(None))
    /** Database column mandal_id SqlType(uuid), Default(None) */
    val mandalId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("mandal_id", O.Default(None))
    /** Database column mandal_name SqlType(varchar), Default(None) */
    val mandalName: Rep[Option[String]] = column[Option[String]]("mandal_name", O.Default(None))
    /** Database column district_id SqlType(uuid), Default(None) */
    val districtId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("district_id", O.Default(None))
    /** Database column survey_number SqlType(varchar), Default(None) */
    val surveyNumber: Rep[Option[String]] = column[Option[String]]("survey_number", O.Default(None))
    /** Database column parcel_area_ha SqlType(numeric), Default(None) */
    val parcelAreaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("parcel_area_ha", O.Default(None))
    /** Database column register_crop_code SqlType(varchar), Default(None) */
    val registerCropCode: Rep[Option[String]] = column[Option[String]]("register_crop_code", O.Default(None))
    /** Database column register_status SqlType(text), Default(None) */
    val registerStatus: Rep[Option[String]] = column[Option[String]]("register_status", O.Default(None))
    /** Database column predicted_crop_code SqlType(varchar), Default(None) */
    val predictedCropCode: Rep[Option[String]] = column[Option[String]]("predicted_crop_code", O.Default(None))
    /** Database column prediction_status_code SqlType(varchar), Default(None) */
    val predictionStatusCode: Rep[Option[String]] = column[Option[String]]("prediction_status_code", O.Default(None))
    /** Database column predicted_confidence SqlType(numeric), Default(None) */
    val predictedConfidence: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("predicted_confidence", O.Default(None))
    /** Database column open_task_count SqlType(int8), Default(None) */
    val openTaskCount: Rep[Option[Long]] = column[Option[Long]]("open_task_count", O.Default(None))
    /** Database column crop_check SqlType(text), Default(None) */
    val cropCheck: Rep[Option[String]] = column[Option[String]]("crop_check", O.Default(None))
    /** Database column area_check SqlType(text), Default(None) */
    val areaCheck: Rep[Option[String]] = column[Option[String]]("area_check", O.Default(None))


    override val sortColumns: Map[String, Rep[?]] = Map(


    "id" -> this.id,
    "seasonId" -> this.seasonId,
    "parcelId" -> this.parcelId,
    "scheme" -> this.scheme,
    "externalRef" -> this.externalRef,
    "insuredName" -> this.insuredName,
    "declaredCropCode" -> this.declaredCropCode,
    "insuredAreaHa" -> this.insuredAreaHa,
    "sumInsured" -> this.sumInsured,
    "declaredOn" -> this.declaredOn,
    "source" -> this.source,
    "isSimulated" -> this.isSimulated,
    "villageId" -> this.villageId,
    "villageName" -> this.villageName,
    "mandalId" -> this.mandalId,
    "mandalName" -> this.mandalName,
    "districtId" -> this.districtId,
    "surveyNumber" -> this.surveyNumber,
    "parcelAreaHa" -> this.parcelAreaHa,
    "registerCropCode" -> this.registerCropCode,
    "registerStatus" -> this.registerStatus,
    "predictedCropCode" -> this.predictedCropCode,
    "predictionStatusCode" -> this.predictionStatusCode,
    "predictedConfidence" -> this.predictedConfidence,
    "openTaskCount" -> this.openTaskCount,
    "cropCheck" -> this.cropCheck,
    "areaCheck" -> this.areaCheck,
    )
  }
  /** Collection-like TableQuery object for table VInsuranceCheck */
  lazy val VInsuranceCheck = new TableQuery(tag => new VInsuranceCheck(tag))

  /** Entity class storing rows of table VLandParcel
   *  @param id Database column id SqlType(uuid), Default(None)
   *  @param villageId Database column village_id SqlType(uuid), Default(None)
   *  @param villageName Database column village_name SqlType(varchar), Default(None)
   *  @param villageNameTe Database column village_name_te SqlType(varchar), Default(None)
   *  @param mandalId Database column mandal_id SqlType(uuid), Default(None)
   *  @param mandalName Database column mandal_name SqlType(varchar), Default(None)
   *  @param districtId Database column district_id SqlType(uuid), Default(None)
   *  @param districtName Database column district_name SqlType(varchar), Default(None)
   *  @param surveyNumber Database column survey_number SqlType(varchar), Default(None)
   *  @param subdivision Database column subdivision SqlType(varchar), Default(None)
   *  @param areaHa Database column area_ha SqlType(numeric), Default(None)
   *  @param recordedAreaHa Database column recorded_area_ha SqlType(numeric), Default(None)
   *  @param sourceCode Database column source_code SqlType(varchar), Default(None)
   *  @param geometryStatusCode Database column geometry_status_code SqlType(varchar), Default(None)
   *  @param sourceVersion Database column source_version SqlType(varchar), Default(None)
   *  @param isDemo Database column is_demo SqlType(bool), Default(None)
   *  @param geojson Database column geojson SqlType(text), Default(None)
   *  @param centroidLat Database column centroid_lat SqlType(float8), Default(None)
   *  @param centroidLon Database column centroid_lon SqlType(float8), Default(None) */
  case class VLandParcelRow(id: Option[java.util.UUID] = None, villageId: Option[java.util.UUID] = None, villageName: Option[String] = None, villageNameTe: Option[String] = None, mandalId: Option[java.util.UUID] = None, mandalName: Option[String] = None, districtId: Option[java.util.UUID] = None, districtName: Option[String] = None, surveyNumber: Option[String] = None, subdivision: Option[String] = None, areaHa: Option[scala.math.BigDecimal] = None, recordedAreaHa: Option[scala.math.BigDecimal] = None, sourceCode: Option[String] = None, geometryStatusCode: Option[String] = None, sourceVersion: Option[String] = None, isDemo: Option[Boolean] = None, geojson: Option[String] = None, centroidLat: Option[Double] = None, centroidLon: Option[Double] = None)
  /** Table description of table v_land_parcel. Objects of this class serve as prototypes for rows in queries. */
  class VLandParcel(_tableTag: Tag) extends profile.api.Table[VLandParcelRow](_tableTag, "v_land_parcel") with QueryExtender.HasSortColumns {
    def * = ((id, villageId, villageName, villageNameTe, mandalId, mandalName, districtId, districtName, surveyNumber, subdivision, areaHa, recordedAreaHa, sourceCode, geometryStatusCode, sourceVersion, isDemo, geojson, centroidLat, centroidLon)).mapTo[VLandParcelRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))
    /** Database column village_id SqlType(uuid), Default(None) */
    val villageId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("village_id", O.Default(None))
    /** Database column village_name SqlType(varchar), Default(None) */
    val villageName: Rep[Option[String]] = column[Option[String]]("village_name", O.Default(None))
    /** Database column village_name_te SqlType(varchar), Default(None) */
    val villageNameTe: Rep[Option[String]] = column[Option[String]]("village_name_te", O.Default(None))
    /** Database column mandal_id SqlType(uuid), Default(None) */
    val mandalId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("mandal_id", O.Default(None))
    /** Database column mandal_name SqlType(varchar), Default(None) */
    val mandalName: Rep[Option[String]] = column[Option[String]]("mandal_name", O.Default(None))
    /** Database column district_id SqlType(uuid), Default(None) */
    val districtId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("district_id", O.Default(None))
    /** Database column district_name SqlType(varchar), Default(None) */
    val districtName: Rep[Option[String]] = column[Option[String]]("district_name", O.Default(None))
    /** Database column survey_number SqlType(varchar), Default(None) */
    val surveyNumber: Rep[Option[String]] = column[Option[String]]("survey_number", O.Default(None))
    /** Database column subdivision SqlType(varchar), Default(None) */
    val subdivision: Rep[Option[String]] = column[Option[String]]("subdivision", O.Default(None))
    /** Database column area_ha SqlType(numeric), Default(None) */
    val areaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("area_ha", O.Default(None))
    /** Database column recorded_area_ha SqlType(numeric), Default(None) */
    val recordedAreaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("recorded_area_ha", O.Default(None))
    /** Database column source_code SqlType(varchar), Default(None) */
    val sourceCode: Rep[Option[String]] = column[Option[String]]("source_code", O.Default(None))
    /** Database column geometry_status_code SqlType(varchar), Default(None) */
    val geometryStatusCode: Rep[Option[String]] = column[Option[String]]("geometry_status_code", O.Default(None))
    /** Database column source_version SqlType(varchar), Default(None) */
    val sourceVersion: Rep[Option[String]] = column[Option[String]]("source_version", O.Default(None))
    /** Database column is_demo SqlType(bool), Default(None) */
    val isDemo: Rep[Option[Boolean]] = column[Option[Boolean]]("is_demo", O.Default(None))
    /** Database column geojson SqlType(text), Default(None) */
    val geojson: Rep[Option[String]] = column[Option[String]]("geojson", O.Default(None))
    /** Database column centroid_lat SqlType(float8), Default(None) */
    val centroidLat: Rep[Option[Double]] = column[Option[Double]]("centroid_lat", O.Default(None))
    /** Database column centroid_lon SqlType(float8), Default(None) */
    val centroidLon: Rep[Option[Double]] = column[Option[Double]]("centroid_lon", O.Default(None))


    override val sortColumns: Map[String, Rep[?]] = Map(


    "id" -> this.id,
    "villageId" -> this.villageId,
    "villageName" -> this.villageName,
    "villageNameTe" -> this.villageNameTe,
    "mandalId" -> this.mandalId,
    "mandalName" -> this.mandalName,
    "districtId" -> this.districtId,
    "districtName" -> this.districtName,
    "surveyNumber" -> this.surveyNumber,
    "subdivision" -> this.subdivision,
    "areaHa" -> this.areaHa,
    "recordedAreaHa" -> this.recordedAreaHa,
    "sourceCode" -> this.sourceCode,
    "geometryStatusCode" -> this.geometryStatusCode,
    "sourceVersion" -> this.sourceVersion,
    "isDemo" -> this.isDemo,
    "geojson" -> this.geojson,
    "centroidLat" -> this.centroidLat,
    "centroidLon" -> this.centroidLon,
    )
  }
  /** Collection-like TableQuery object for table VLandParcel */
  lazy val VLandParcel = new TableQuery(tag => new VLandParcel(tag))

  /** Entity class storing rows of table VLatestBooking
   *  @param id Database column id SqlType(uuid), Default(None)
   *  @param parcelId Database column parcel_id SqlType(uuid), Default(None)
   *  @param seasonId Database column season_id SqlType(uuid), Default(None)
   *  @param farmerId Database column farmer_id SqlType(uuid), Default(None)
   *  @param sowingDate Database column sowing_date SqlType(date), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz), Default(None)
   *  @param cropCodes Database column crop_codes SqlType(text), Default(None)
   *  @param mainCropCode Database column main_crop_code SqlType(varchar), Default(None)
   *  @param totalAreaHa Database column total_area_ha SqlType(numeric), Default(None) */
  case class VLatestBookingRow(id: Option[java.util.UUID] = None, parcelId: Option[java.util.UUID] = None, seasonId: Option[java.util.UUID] = None, farmerId: Option[java.util.UUID] = None, sowingDate: Option[java.sql.Date] = None, createdAt: Option[java.sql.Timestamp] = None, cropCodes: Option[String] = None, mainCropCode: Option[String] = None, totalAreaHa: Option[scala.math.BigDecimal] = None)
  /** Table description of table v_latest_booking. Objects of this class serve as prototypes for rows in queries. */
  class VLatestBooking(_tableTag: Tag) extends profile.api.Table[VLatestBookingRow](_tableTag, "v_latest_booking") with QueryExtender.HasSortColumns {
    def * = ((id, parcelId, seasonId, farmerId, sowingDate, createdAt, cropCodes, mainCropCode, totalAreaHa)).mapTo[VLatestBookingRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))
    /** Database column parcel_id SqlType(uuid), Default(None) */
    val parcelId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("parcel_id", O.Default(None))
    /** Database column season_id SqlType(uuid), Default(None) */
    val seasonId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("season_id", O.Default(None))
    /** Database column farmer_id SqlType(uuid), Default(None) */
    val farmerId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("farmer_id", O.Default(None))
    /** Database column sowing_date SqlType(date), Default(None) */
    val sowingDate: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("sowing_date", O.Default(None))
    /** Database column created_at SqlType(timestamptz), Default(None) */
    val createdAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("created_at", O.Default(None))
    /** Database column crop_codes SqlType(text), Default(None) */
    val cropCodes: Rep[Option[String]] = column[Option[String]]("crop_codes", O.Default(None))
    /** Database column main_crop_code SqlType(varchar), Default(None) */
    val mainCropCode: Rep[Option[String]] = column[Option[String]]("main_crop_code", O.Default(None))
    /** Database column total_area_ha SqlType(numeric), Default(None) */
    val totalAreaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("total_area_ha", O.Default(None))


    override val sortColumns: Map[String, Rep[?]] = Map(


    "id" -> this.id,
    "parcelId" -> this.parcelId,
    "seasonId" -> this.seasonId,
    "farmerId" -> this.farmerId,
    "sowingDate" -> this.sowingDate,
    "createdAt" -> this.createdAt,
    "cropCodes" -> this.cropCodes,
    "mainCropCode" -> this.mainCropCode,
    "totalAreaHa" -> this.totalAreaHa,
    )
  }
  /** Collection-like TableQuery object for table VLatestBooking */
  lazy val VLatestBooking = new TableQuery(tag => new VLatestBooking(tag))

  /** Entity class storing rows of table VLatestPrediction
   *  @param id Database column id SqlType(uuid), Default(None)
   *  @param parcelId Database column parcel_id SqlType(uuid), Default(None)
   *  @param seasonId Database column season_id SqlType(uuid), Default(None)
   *  @param cropCode Database column crop_code SqlType(varchar), Default(None)
   *  @param cropName Database column crop_name SqlType(varchar), Default(None)
   *  @param cropNameTe Database column crop_name_te SqlType(varchar), Default(None)
   *  @param confidence Database column confidence SqlType(numeric), Default(None)
   *  @param statusCode Database column status_code SqlType(varchar), Default(None)
   *  @param statusReason Database column status_reason SqlType(varchar), Default(None)
   *  @param evidenceCutoff Database column evidence_cutoff SqlType(date), Default(None)
   *  @param observationCount Database column observation_count SqlType(int4), Default(None)
   *  @param isIllustrative Database column is_illustrative SqlType(bool), Default(None)
   *  @param modelName Database column model_name SqlType(varchar), Default(None)
   *  @param modelVersion Database column model_version SqlType(varchar), Default(None)
   *  @param isExperimental Database column is_experimental SqlType(bool), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz), Default(None)
   *  @param expectedHarvestDate Database column expected_harvest_date SqlType(date), Default(None) */
  case class VLatestPredictionRow(id: Option[java.util.UUID] = None, parcelId: Option[java.util.UUID] = None, seasonId: Option[java.util.UUID] = None, cropCode: Option[String] = None, cropName: Option[String] = None, cropNameTe: Option[String] = None, confidence: Option[scala.math.BigDecimal] = None, statusCode: Option[String] = None, statusReason: Option[String] = None, evidenceCutoff: Option[java.sql.Date] = None, observationCount: Option[Int] = None, isIllustrative: Option[Boolean] = None, modelName: Option[String] = None, modelVersion: Option[String] = None, isExperimental: Option[Boolean] = None, createdAt: Option[java.sql.Timestamp] = None, expectedHarvestDate: Option[java.sql.Date] = None)
  /** Table description of table v_latest_prediction. Objects of this class serve as prototypes for rows in queries. */
  class VLatestPrediction(_tableTag: Tag) extends profile.api.Table[VLatestPredictionRow](_tableTag, "v_latest_prediction") with QueryExtender.HasSortColumns {
    def * = ((id, parcelId, seasonId, cropCode, cropName, cropNameTe, confidence, statusCode, statusReason, evidenceCutoff, observationCount, isIllustrative, modelName, modelVersion, isExperimental, createdAt, expectedHarvestDate)).mapTo[VLatestPredictionRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))
    /** Database column parcel_id SqlType(uuid), Default(None) */
    val parcelId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("parcel_id", O.Default(None))
    /** Database column season_id SqlType(uuid), Default(None) */
    val seasonId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("season_id", O.Default(None))
    /** Database column crop_code SqlType(varchar), Default(None) */
    val cropCode: Rep[Option[String]] = column[Option[String]]("crop_code", O.Default(None))
    /** Database column crop_name SqlType(varchar), Default(None) */
    val cropName: Rep[Option[String]] = column[Option[String]]("crop_name", O.Default(None))
    /** Database column crop_name_te SqlType(varchar), Default(None) */
    val cropNameTe: Rep[Option[String]] = column[Option[String]]("crop_name_te", O.Default(None))
    /** Database column confidence SqlType(numeric), Default(None) */
    val confidence: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("confidence", O.Default(None))
    /** Database column status_code SqlType(varchar), Default(None) */
    val statusCode: Rep[Option[String]] = column[Option[String]]("status_code", O.Default(None))
    /** Database column status_reason SqlType(varchar), Default(None) */
    val statusReason: Rep[Option[String]] = column[Option[String]]("status_reason", O.Default(None))
    /** Database column evidence_cutoff SqlType(date), Default(None) */
    val evidenceCutoff: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("evidence_cutoff", O.Default(None))
    /** Database column observation_count SqlType(int4), Default(None) */
    val observationCount: Rep[Option[Int]] = column[Option[Int]]("observation_count", O.Default(None))
    /** Database column is_illustrative SqlType(bool), Default(None) */
    val isIllustrative: Rep[Option[Boolean]] = column[Option[Boolean]]("is_illustrative", O.Default(None))
    /** Database column model_name SqlType(varchar), Default(None) */
    val modelName: Rep[Option[String]] = column[Option[String]]("model_name", O.Default(None))
    /** Database column model_version SqlType(varchar), Default(None) */
    val modelVersion: Rep[Option[String]] = column[Option[String]]("model_version", O.Default(None))
    /** Database column is_experimental SqlType(bool), Default(None) */
    val isExperimental: Rep[Option[Boolean]] = column[Option[Boolean]]("is_experimental", O.Default(None))
    /** Database column created_at SqlType(timestamptz), Default(None) */
    val createdAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("created_at", O.Default(None))
    /** Database column expected_harvest_date SqlType(date), Default(None) */
    val expectedHarvestDate: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("expected_harvest_date", O.Default(None))


    override val sortColumns: Map[String, Rep[?]] = Map(


    "id" -> this.id,
    "parcelId" -> this.parcelId,
    "seasonId" -> this.seasonId,
    "cropCode" -> this.cropCode,
    "cropName" -> this.cropName,
    "cropNameTe" -> this.cropNameTe,
    "confidence" -> this.confidence,
    "statusCode" -> this.statusCode,
    "statusReason" -> this.statusReason,
    "evidenceCutoff" -> this.evidenceCutoff,
    "observationCount" -> this.observationCount,
    "isIllustrative" -> this.isIllustrative,
    "modelName" -> this.modelName,
    "modelVersion" -> this.modelVersion,
    "isExperimental" -> this.isExperimental,
    "createdAt" -> this.createdAt,
    "expectedHarvestDate" -> this.expectedHarvestDate,
    )
  }
  /** Collection-like TableQuery object for table VLatestPrediction */
  lazy val VLatestPrediction = new TableQuery(tag => new VLatestPrediction(tag))

  /** Entity class storing rows of table VLatestVerification
   *  @param id Database column id SqlType(uuid), Default(None)
   *  @param parcelId Database column parcel_id SqlType(uuid), Default(None)
   *  @param seasonId Database column season_id SqlType(uuid), Default(None)
   *  @param sourceCode Database column source_code SqlType(varchar), Default(None)
   *  @param decisionCode Database column decision_code SqlType(varchar), Default(None)
   *  @param cropCode Database column crop_code SqlType(varchar), Default(None)
   *  @param verifiedBy Database column verified_by SqlType(uuid), Default(None)
   *  @param createdAt Database column created_at SqlType(timestamptz), Default(None) */
  case class VLatestVerificationRow(id: Option[java.util.UUID] = None, parcelId: Option[java.util.UUID] = None, seasonId: Option[java.util.UUID] = None, sourceCode: Option[String] = None, decisionCode: Option[String] = None, cropCode: Option[String] = None, verifiedBy: Option[java.util.UUID] = None, createdAt: Option[java.sql.Timestamp] = None)
  /** Table description of table v_latest_verification. Objects of this class serve as prototypes for rows in queries. */
  class VLatestVerification(_tableTag: Tag) extends profile.api.Table[VLatestVerificationRow](_tableTag, "v_latest_verification") with QueryExtender.HasSortColumns {
    def * = ((id, parcelId, seasonId, sourceCode, decisionCode, cropCode, verifiedBy, createdAt)).mapTo[VLatestVerificationRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))
    /** Database column parcel_id SqlType(uuid), Default(None) */
    val parcelId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("parcel_id", O.Default(None))
    /** Database column season_id SqlType(uuid), Default(None) */
    val seasonId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("season_id", O.Default(None))
    /** Database column source_code SqlType(varchar), Default(None) */
    val sourceCode: Rep[Option[String]] = column[Option[String]]("source_code", O.Default(None))
    /** Database column decision_code SqlType(varchar), Default(None) */
    val decisionCode: Rep[Option[String]] = column[Option[String]]("decision_code", O.Default(None))
    /** Database column crop_code SqlType(varchar), Default(None) */
    val cropCode: Rep[Option[String]] = column[Option[String]]("crop_code", O.Default(None))
    /** Database column verified_by SqlType(uuid), Default(None) */
    val verifiedBy: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("verified_by", O.Default(None))
    /** Database column created_at SqlType(timestamptz), Default(None) */
    val createdAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("created_at", O.Default(None))


    override val sortColumns: Map[String, Rep[?]] = Map(


    "id" -> this.id,
    "parcelId" -> this.parcelId,
    "seasonId" -> this.seasonId,
    "sourceCode" -> this.sourceCode,
    "decisionCode" -> this.decisionCode,
    "cropCode" -> this.cropCode,
    "verifiedBy" -> this.verifiedBy,
    "createdAt" -> this.createdAt,
    )
  }
  /** Collection-like TableQuery object for table VLatestVerification */
  lazy val VLatestVerification = new TableQuery(tag => new VLatestVerification(tag))

  /** Entity class storing rows of table VParcelSeasonStatus
   *  @param parcelId Database column parcel_id SqlType(uuid), Default(None)
   *  @param seasonId Database column season_id SqlType(uuid), Default(None)
   *  @param villageId Database column village_id SqlType(uuid), Default(None)
   *  @param mandalId Database column mandal_id SqlType(uuid), Default(None)
   *  @param districtId Database column district_id SqlType(uuid), Default(None)
   *  @param surveyNumber Database column survey_number SqlType(varchar), Default(None)
   *  @param subdivision Database column subdivision SqlType(varchar), Default(None)
   *  @param areaHa Database column area_ha SqlType(numeric), Default(None)
   *  @param isDemo Database column is_demo SqlType(bool), Default(None)
   *  @param farmerCropCode Database column farmer_crop_code SqlType(varchar), Default(None)
   *  @param farmerCropCodes Database column farmer_crop_codes SqlType(text), Default(None)
   *  @param sowingDate Database column sowing_date SqlType(date), Default(None)
   *  @param predictedCropCode Database column predicted_crop_code SqlType(varchar), Default(None)
   *  @param predictedConfidence Database column predicted_confidence SqlType(numeric), Default(None)
   *  @param predictionStatusCode Database column prediction_status_code SqlType(varchar), Default(None)
   *  @param predictionIsIllustrative Database column prediction_is_illustrative SqlType(bool), Default(None)
   *  @param farmerVerifiedCropCode Database column farmer_verified_crop_code SqlType(varchar), Default(None)
   *  @param farmerDecisionCode Database column farmer_decision_code SqlType(varchar), Default(None)
   *  @param officerCropCode Database column officer_crop_code SqlType(varchar), Default(None)
   *  @param supervisorCropCode Database column supervisor_crop_code SqlType(varchar), Default(None)
   *  @param registerCropCode Database column register_crop_code SqlType(varchar), Default(None)
   *  @param registerStatus Database column register_status SqlType(text), Default(None)
   *  @param openTaskCount Database column open_task_count SqlType(int8), Default(None) */
  case class VParcelSeasonStatusRow(parcelId: Option[java.util.UUID] = None, seasonId: Option[java.util.UUID] = None, villageId: Option[java.util.UUID] = None, mandalId: Option[java.util.UUID] = None, districtId: Option[java.util.UUID] = None, surveyNumber: Option[String] = None, subdivision: Option[String] = None, areaHa: Option[scala.math.BigDecimal] = None, isDemo: Option[Boolean] = None, farmerCropCode: Option[String] = None, farmerCropCodes: Option[String] = None, sowingDate: Option[java.sql.Date] = None, predictedCropCode: Option[String] = None, predictedConfidence: Option[scala.math.BigDecimal] = None, predictionStatusCode: Option[String] = None, predictionIsIllustrative: Option[Boolean] = None, farmerVerifiedCropCode: Option[String] = None, farmerDecisionCode: Option[String] = None, officerCropCode: Option[String] = None, supervisorCropCode: Option[String] = None, registerCropCode: Option[String] = None, registerStatus: Option[String] = None, openTaskCount: Option[Long] = None)
  /** Table description of table v_parcel_season_status. Objects of this class serve as prototypes for rows in queries. */
  class VParcelSeasonStatus(_tableTag: Tag) extends profile.api.Table[VParcelSeasonStatusRow](_tableTag, "v_parcel_season_status") with QueryExtender.HasSortColumns {
    def * = (parcelId :: seasonId :: villageId :: mandalId :: districtId :: surveyNumber :: subdivision :: areaHa :: isDemo :: farmerCropCode :: farmerCropCodes :: sowingDate :: predictedCropCode :: predictedConfidence :: predictionStatusCode :: predictionIsIllustrative :: farmerVerifiedCropCode :: farmerDecisionCode :: officerCropCode :: supervisorCropCode :: registerCropCode :: registerStatus :: openTaskCount :: HNil).mapTo[VParcelSeasonStatusRow]

    /** Database column parcel_id SqlType(uuid), Default(None) */
    val parcelId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("parcel_id", O.Default(None))
    /** Database column season_id SqlType(uuid), Default(None) */
    val seasonId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("season_id", O.Default(None))
    /** Database column village_id SqlType(uuid), Default(None) */
    val villageId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("village_id", O.Default(None))
    /** Database column mandal_id SqlType(uuid), Default(None) */
    val mandalId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("mandal_id", O.Default(None))
    /** Database column district_id SqlType(uuid), Default(None) */
    val districtId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("district_id", O.Default(None))
    /** Database column survey_number SqlType(varchar), Default(None) */
    val surveyNumber: Rep[Option[String]] = column[Option[String]]("survey_number", O.Default(None))
    /** Database column subdivision SqlType(varchar), Default(None) */
    val subdivision: Rep[Option[String]] = column[Option[String]]("subdivision", O.Default(None))
    /** Database column area_ha SqlType(numeric), Default(None) */
    val areaHa: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("area_ha", O.Default(None))
    /** Database column is_demo SqlType(bool), Default(None) */
    val isDemo: Rep[Option[Boolean]] = column[Option[Boolean]]("is_demo", O.Default(None))
    /** Database column farmer_crop_code SqlType(varchar), Default(None) */
    val farmerCropCode: Rep[Option[String]] = column[Option[String]]("farmer_crop_code", O.Default(None))
    /** Database column farmer_crop_codes SqlType(text), Default(None) */
    val farmerCropCodes: Rep[Option[String]] = column[Option[String]]("farmer_crop_codes", O.Default(None))
    /** Database column sowing_date SqlType(date), Default(None) */
    val sowingDate: Rep[Option[java.sql.Date]] = column[Option[java.sql.Date]]("sowing_date", O.Default(None))
    /** Database column predicted_crop_code SqlType(varchar), Default(None) */
    val predictedCropCode: Rep[Option[String]] = column[Option[String]]("predicted_crop_code", O.Default(None))
    /** Database column predicted_confidence SqlType(numeric), Default(None) */
    val predictedConfidence: Rep[Option[scala.math.BigDecimal]] = column[Option[scala.math.BigDecimal]]("predicted_confidence", O.Default(None))
    /** Database column prediction_status_code SqlType(varchar), Default(None) */
    val predictionStatusCode: Rep[Option[String]] = column[Option[String]]("prediction_status_code", O.Default(None))
    /** Database column prediction_is_illustrative SqlType(bool), Default(None) */
    val predictionIsIllustrative: Rep[Option[Boolean]] = column[Option[Boolean]]("prediction_is_illustrative", O.Default(None))
    /** Database column farmer_verified_crop_code SqlType(varchar), Default(None) */
    val farmerVerifiedCropCode: Rep[Option[String]] = column[Option[String]]("farmer_verified_crop_code", O.Default(None))
    /** Database column farmer_decision_code SqlType(varchar), Default(None) */
    val farmerDecisionCode: Rep[Option[String]] = column[Option[String]]("farmer_decision_code", O.Default(None))
    /** Database column officer_crop_code SqlType(varchar), Default(None) */
    val officerCropCode: Rep[Option[String]] = column[Option[String]]("officer_crop_code", O.Default(None))
    /** Database column supervisor_crop_code SqlType(varchar), Default(None) */
    val supervisorCropCode: Rep[Option[String]] = column[Option[String]]("supervisor_crop_code", O.Default(None))
    /** Database column register_crop_code SqlType(varchar), Default(None) */
    val registerCropCode: Rep[Option[String]] = column[Option[String]]("register_crop_code", O.Default(None))
    /** Database column register_status SqlType(text), Default(None) */
    val registerStatus: Rep[Option[String]] = column[Option[String]]("register_status", O.Default(None))
    /** Database column open_task_count SqlType(int8), Default(None) */
    val openTaskCount: Rep[Option[Long]] = column[Option[Long]]("open_task_count", O.Default(None))


    override val sortColumns: Map[String, Rep[?]] = Map(


    "parcelId" -> this.parcelId,
    "seasonId" -> this.seasonId,
    "villageId" -> this.villageId,
    "mandalId" -> this.mandalId,
    "districtId" -> this.districtId,
    "surveyNumber" -> this.surveyNumber,
    "subdivision" -> this.subdivision,
    "areaHa" -> this.areaHa,
    "isDemo" -> this.isDemo,
    "farmerCropCode" -> this.farmerCropCode,
    "farmerCropCodes" -> this.farmerCropCodes,
    "sowingDate" -> this.sowingDate,
    "predictedCropCode" -> this.predictedCropCode,
    "predictedConfidence" -> this.predictedConfidence,
    "predictionStatusCode" -> this.predictionStatusCode,
    "predictionIsIllustrative" -> this.predictionIsIllustrative,
    "farmerVerifiedCropCode" -> this.farmerVerifiedCropCode,
    "farmerDecisionCode" -> this.farmerDecisionCode,
    "officerCropCode" -> this.officerCropCode,
    "supervisorCropCode" -> this.supervisorCropCode,
    "registerCropCode" -> this.registerCropCode,
    "registerStatus" -> this.registerStatus,
    "openTaskCount" -> this.openTaskCount,
    )
  }
  /** Collection-like TableQuery object for table VParcelSeasonStatus */
  lazy val VParcelSeasonStatus = new TableQuery(tag => new VParcelSeasonStatus(tag))

  /** Entity class storing rows of table VUser
   *  @param id Database column id SqlType(uuid), Default(None)
   *  @param username Database column username SqlType(varchar), Default(None)
   *  @param active Database column active SqlType(bool), Default(None)
   *  @param lastLoginAt Database column last_login_at SqlType(timestamptz), Default(None)
   *  @param permissionGroupId Database column permission_group_id SqlType(uuid), Default(None)
   *  @param permissionGroupCode Database column permission_group_code SqlType(varchar), Default(None)
   *  @param permissionGroupName Database column permission_group_name SqlType(varchar), Default(None)
   *  @param personId Database column person_id SqlType(uuid), Default(None)
   *  @param fullName Database column full_name SqlType(varchar), Default(None)
   *  @param fullNameTe Database column full_name_te SqlType(varchar), Default(None)
   *  @param phone Database column phone SqlType(varchar), Default(None)
   *  @param email Database column email SqlType(varchar), Default(None)
   *  @param preferredLanguage Database column preferred_language SqlType(varchar), Default(None)
   *  @param farmerId Database column farmer_id SqlType(uuid), Default(None) */
  case class VUserRow(id: Option[java.util.UUID] = None, username: Option[String] = None, active: Option[Boolean] = None, lastLoginAt: Option[java.sql.Timestamp] = None, permissionGroupId: Option[java.util.UUID] = None, permissionGroupCode: Option[String] = None, permissionGroupName: Option[String] = None, personId: Option[java.util.UUID] = None, fullName: Option[String] = None, fullNameTe: Option[String] = None, phone: Option[String] = None, email: Option[String] = None, preferredLanguage: Option[String] = None, farmerId: Option[java.util.UUID] = None)
  /** Table description of table v_user. Objects of this class serve as prototypes for rows in queries. */
  class VUser(_tableTag: Tag) extends profile.api.Table[VUserRow](_tableTag, "v_user") with QueryExtender.HasSortColumns {
    def * = ((id, username, active, lastLoginAt, permissionGroupId, permissionGroupCode, permissionGroupName, personId, fullName, fullNameTe, phone, email, preferredLanguage, farmerId)).mapTo[VUserRow]

    /** Database column id SqlType(uuid), Default(None) */
    val id: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("id", O.Default(None))
    /** Database column username SqlType(varchar), Default(None) */
    val username: Rep[Option[String]] = column[Option[String]]("username", O.Default(None))
    /** Database column active SqlType(bool), Default(None) */
    val active: Rep[Option[Boolean]] = column[Option[Boolean]]("active", O.Default(None))
    /** Database column last_login_at SqlType(timestamptz), Default(None) */
    val lastLoginAt: Rep[Option[java.sql.Timestamp]] = column[Option[java.sql.Timestamp]]("last_login_at", O.Default(None))
    /** Database column permission_group_id SqlType(uuid), Default(None) */
    val permissionGroupId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("permission_group_id", O.Default(None))
    /** Database column permission_group_code SqlType(varchar), Default(None) */
    val permissionGroupCode: Rep[Option[String]] = column[Option[String]]("permission_group_code", O.Default(None))
    /** Database column permission_group_name SqlType(varchar), Default(None) */
    val permissionGroupName: Rep[Option[String]] = column[Option[String]]("permission_group_name", O.Default(None))
    /** Database column person_id SqlType(uuid), Default(None) */
    val personId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("person_id", O.Default(None))
    /** Database column full_name SqlType(varchar), Default(None) */
    val fullName: Rep[Option[String]] = column[Option[String]]("full_name", O.Default(None))
    /** Database column full_name_te SqlType(varchar), Default(None) */
    val fullNameTe: Rep[Option[String]] = column[Option[String]]("full_name_te", O.Default(None))
    /** Database column phone SqlType(varchar), Default(None) */
    val phone: Rep[Option[String]] = column[Option[String]]("phone", O.Default(None))
    /** Database column email SqlType(varchar), Default(None) */
    val email: Rep[Option[String]] = column[Option[String]]("email", O.Default(None))
    /** Database column preferred_language SqlType(varchar), Default(None) */
    val preferredLanguage: Rep[Option[String]] = column[Option[String]]("preferred_language", O.Default(None))
    /** Database column farmer_id SqlType(uuid), Default(None) */
    val farmerId: Rep[Option[java.util.UUID]] = column[Option[java.util.UUID]]("farmer_id", O.Default(None))


    override val sortColumns: Map[String, Rep[?]] = Map(


    "id" -> this.id,
    "username" -> this.username,
    "active" -> this.active,
    "lastLoginAt" -> this.lastLoginAt,
    "permissionGroupId" -> this.permissionGroupId,
    "permissionGroupCode" -> this.permissionGroupCode,
    "permissionGroupName" -> this.permissionGroupName,
    "personId" -> this.personId,
    "fullName" -> this.fullName,
    "fullNameTe" -> this.fullNameTe,
    "phone" -> this.phone,
    "email" -> this.email,
    "preferredLanguage" -> this.preferredLanguage,
    "farmerId" -> this.farmerId,
    )
  }
  /** Collection-like TableQuery object for table VUser */
  lazy val VUser = new TableQuery(tag => new VUser(tag))
}
