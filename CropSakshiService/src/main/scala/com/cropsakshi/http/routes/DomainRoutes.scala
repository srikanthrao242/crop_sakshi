package com.cropsakshi.http.routes

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.request.{ Empty, PaginatedFilteredRequest, PaginatedRequest, SimpleRequest }
import com.cropsakshi.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.cropsakshi.api.services.repository.*
import com.cropsakshi.api.util.Permissions.*
import io.circe.Json
import io.circe.generic.auto.*
import sttp.tapir.generic.auto.*
import sttp.tapir.json.circe.*
import zio.*

import java.util.UUID

/** All CropSakshi business routes. Pattern = water_measure: POST + SimpleRequest/PaginatedRequest + declared permissions. */
object DictionaryRoutes {
  private val Tag = "Dictionary"
  final case class TypeCodes(codes: List[String], includeInactive: Option[Boolean])

  val routes = List(
    Secure.post[SimpleRequest[Empty], SimpleResponse[List[DictionaryTypeDto]]]("dictionary/type/all", Tag, CS_VIEW_DICTIONARY)((_, _) =>
      ZIO.serviceWithZIO[DictionaryRepository](_.types()).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[TypeCodes], SimpleResponse[Map[String, List[DictionaryEntry]]]]("dictionary/code", Tag, CS_VIEW_DICTIONARY)((_, r) =>
      ZIO.serviceWithZIO[DictionaryRepository](_.byTypeCodes(r.payload.codes, r.payload.includeInactive.getOrElse(false))).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[DictionaryCreate], SimpleResponse[DictionaryEntry]]("dictionary/create", Tag, CS_EDIT_DICTIONARY)((s, r) =>
      ZIO.serviceWithZIO[DictionaryRepository](_.create(r.payload, s)).map(SimpleResponse(_, "Dictionary entry created")),
    ),
    Secure.post[SimpleRequest[DictionaryUpdate], SimpleResponse[Boolean]]("dictionary/update", Tag, CS_EDIT_DICTIONARY)((s, r) =>
      ZIO.serviceWithZIO[DictionaryRepository](_.update(r.payload, s)).map(SimpleResponse(_, "Dictionary entry updated")),
    ),
  )
}

object UserRoutes {
  private val Tag  = "Users"
  private def repo = ZIO.service[UserRepository]

  val routes = List(
    Secure.post[PaginatedRequest[UserFilter], PaginatedResponse[UserSummary]]("user/list", Tag, CS_VIEW_USER)((s, r) =>
      repo.flatMap(_.list(s, r.payload, r.limit, r.offset)).map((l, c) => PaginatedResponse(l, c, r.offset, r.limit)),
    ),
    Secure.post[SimpleRequest[UUID], SimpleResponse[UserSummary]]("user/get", Tag, CS_VIEW_USER)((s, r) =>
      repo.flatMap(_.get(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[CreateUserReq], SimpleResponse[UserSummary]]("user/create", Tag, CS_EDIT_USER)((s, r) =>
      repo.flatMap(_.create(s, r.payload)).map(SimpleResponse(_, "User created")),
    ),
    Secure.post[SimpleRequest[UpdateUserReq], SimpleResponse[UserSummary]]("user/update", Tag, CS_EDIT_USER)((s, r) =>
      repo.flatMap(_.update(s, r.payload)).map(SimpleResponse(_, "User updated")),
    ),
    Secure.post[SimpleRequest[ResetPasswordReq], SimpleResponse[Boolean]]("user/password/reset", Tag, CS_EDIT_USER)((s, r) =>
      repo.flatMap(_.resetPassword(s, r.payload)).map(SimpleResponse(_, "Password reset; user must sign in again")),
    ),
    Secure.post[SimpleRequest[SetUserScopeReq], SimpleResponse[UserSummary]]("user/scope/set", Tag, CS_EDIT_USER)((s, r) =>
      repo.flatMap(_.setScope(s, r.payload)).map(SimpleResponse(_, "Area updated")),
    ),
    Secure.post[SimpleRequest[ChangeOwnPasswordReq], SimpleResponse[Boolean]]("user/password/change", Tag, CS_VIEW_DICTIONARY)((s, r) =>
      repo.flatMap(_.changeOwnPassword(s, r.payload)).map(SimpleResponse(_, "Password changed")),
    ),
    Secure.post[SimpleRequest[FarmerLinkReq], SimpleResponse[Boolean]]("user/farmer/link", Tag, CS_EDIT_FARMER_LINK)((s, r) =>
      repo.flatMap(_.linkFarmerParcel(s, r.payload)).map(SimpleResponse(_, "Farmer linked to parcel")),
    ),
  )
}

object GeographyRoutes {
  private val Tag  = "Geography"
  private def repo = ZIO.service[GeographyRepository]
  final case class MandalReq(districtId: UUID)
  final case class VillageReq(mandalId: Option[UUID])
  final case class SeasonListReq(activeOnly: Option[Boolean])

  val routes = List(
    Secure.post[SimpleRequest[Empty], SimpleResponse[List[GeoUnit]]]("geography/districts", Tag, CS_VIEW_GEOGRAPHY)((s, _) =>
      repo.flatMap(_.districts(s)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[MandalReq], SimpleResponse[List[GeoUnit]]]("geography/mandals", Tag, CS_VIEW_GEOGRAPHY)((s, r) =>
      repo.flatMap(_.mandals(s, r.payload.districtId)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[VillageReq], SimpleResponse[List[GeoUnit]]]("geography/villages", Tag, CS_VIEW_GEOGRAPHY)((s, r) =>
      repo.flatMap(_.villages(s, r.payload.mandalId)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[SeasonListReq], SimpleResponse[List[Season]]]("season/list", "Season", CS_VIEW_SEASON)((_, r) =>
      repo.flatMap(_.seasons(r.payload.activeOnly.getOrElse(true))).map(SimpleResponse(_)),
    ),
  )
}

object ParcelRoutes {
  private val Tag  = "Parcels"
  private def repo = ZIO.service[ParcelRepository]

  val routes = List(
    Secure.post[PaginatedFilteredRequest[ParcelSearch, ParcelFilter], PaginatedResponse[ParcelSummary]]("parcel/search", Tag, CS_VIEW_PARCEL)(
      (s, r) => repo.flatMap(_.search(s, r.payload, r.filter, r.limit min 500, r.offset)).map((l, c) => PaginatedResponse(l, c, r.offset, r.limit)),
    ),
    Secure.post[SimpleRequest[ParcelMapReq], SimpleResponse[Json]]("parcel/map", Tag, CS_VIEW_PARCEL)((s, r) =>
      repo.flatMap(_.map(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[ParcelSeasonReq], SimpleResponse[ParcelDetail]]("parcel/detail", Tag, CS_VIEW_PARCEL, CS_VIEW_OWN_PARCEL)((s, r) =>
      repo.flatMap(_.detail(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[SeasonReq], SimpleResponse[Json]]("parcel/mine", Tag, CS_VIEW_OWN_PARCEL)((s, r) =>
      repo.flatMap(_.mine(s, r.payload.seasonId)).map(SimpleResponse(_)),
    ),
  )
}

object CropRoutes {
  private def repo = ZIO.service[CropRepository]

  val routes = List(
    Secure.post[SimpleRequest[CreateBookingReq], SimpleResponse[BookingDto]]("booking/create", "Crop booking", CS_CREATE_BOOKING)((s, r) =>
      repo.flatMap(_.createBooking(s, r.payload)).map(SimpleResponse(_, "Crop booking saved")),
    ),
    Secure.post[SimpleRequest[FarmerVerifyReq], SimpleResponse[VerificationResult]]("verification/farmer", "Verification", CS_VERIFY_OWN_CROP)((s, r) =>
      repo.flatMap(_.farmerVerify(s, r.payload)).map(v =>
        SimpleResponse(v, if (v.taskCreated.isDefined) "Thank you. A field officer will verify the crop." else "Thank you for confirming."),
      ),
    ),
    Secure.post[SimpleRequest[InspectionReq], SimpleResponse[VerificationResult]]("verification/inspect", "Verification", CS_INSPECT_PARCEL)((s, r) =>
      repo.flatMap(_.inspect(s, r.payload)).map(SimpleResponse(_, "Inspection recorded")),
    ),
    Secure.post[SimpleRequest[List[PredictionWrite]], SimpleResponse[PredictionWriteResult]]("prediction/write", "Predictions", CS_WRITE_PREDICTION)(
      (s, r) => repo.flatMap(_.writePredictions(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[Empty], SimpleResponse[List[ModelVersionDto]]]("prediction/models", "Predictions", CS_VIEW_PREDICTION)((_, _) =>
      repo.flatMap(_.models()).map(SimpleResponse(_)),
    ),
  )
}

object TaskRoutes {
  private val Tag  = "Inspection tasks"
  private def repo = ZIO.service[TaskRepository]
  final case class AssigneeReq(villageId: Option[UUID])

  val routes = List(
    Secure.post[PaginatedFilteredRequest[TaskQuery, TaskFilter], PaginatedResponse[TaskDto]]("task/list", Tag, CS_VIEW_TASK)((s, r) =>
      repo.flatMap(_.list(s, r.payload, r.filter, r.limit min 500, r.offset)).map((l, c) => PaginatedResponse(l, c, r.offset, r.limit)),
    ),
    Secure.post[SimpleRequest[CreateTaskReq], SimpleResponse[UUID]]("task/create", Tag, CS_ASSIGN_TASK)((s, r) =>
      repo.flatMap(_.create(s, r.payload)).map(SimpleResponse(_, "Inspection task created")),
    ),
    Secure.post[SimpleRequest[AssignTaskReq], SimpleResponse[Boolean]]("task/assign", Tag, CS_ASSIGN_TASK)((s, r) =>
      repo.flatMap(_.assign(s, r.payload)).map(SimpleResponse(_, "Task assigned")),
    ),
    Secure.post[SimpleRequest[ResolveTaskReq], SimpleResponse[Boolean]]("task/resolve", Tag, CS_RESOLVE_DISPUTE)((s, r) =>
      repo.flatMap(_.resolve(s, r.payload)).map(SimpleResponse(_, "Task resolved")),
    ),
    Secure.post[SimpleRequest[AssigneeReq], SimpleResponse[List[Assignee]]]("task/assignees", Tag, CS_ASSIGN_TASK)((s, r) =>
      repo.flatMap(_.assignees(s, r.payload.villageId)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[StressQuery], SimpleResponse[List[StressAlertDto]]]("stress/list", "Crop stress", CS_VIEW_STRESS)((s, r) =>
      repo.flatMap(_.stressList(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[StressAssignReq], SimpleResponse[UUID]]("stress/assign", "Crop stress", CS_EDIT_STRESS)((s, r) =>
      repo.flatMap(_.stressAssign(s, r.payload)).map(SimpleResponse(_, "Inspection assigned")),
    ),
    Secure.post[SimpleRequest[StressDismissReq], SimpleResponse[Boolean]]("stress/dismiss", "Crop stress", CS_EDIT_STRESS)((s, r) =>
      repo.flatMap(_.stressDismiss(s, r.payload)).map(SimpleResponse(_, "Alert dismissed")),
    ),
    Secure.post[SimpleRequest[StressQuery], SimpleResponse[List[AreaStressAlertDto]]]("stress/area/list", "Crop stress", CS_VIEW_STRESS)((s, r) =>
      repo.flatMap(_.areaStressList(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[AreaStressActionReq], SimpleResponse[Boolean]]("stress/area/action", "Crop stress", CS_EDIT_STRESS)((s, r) =>
      repo.flatMap(_.areaStressAction(s, r.payload)).map(SimpleResponse(_, if (r.payload.action == "NOTED") "Noted" else "Alert dismissed")),
    ),
  )
}

object DashboardRoutes {
  val routes = List(
    Secure.post[SimpleRequest[DashboardReq], SimpleResponse[DashboardSummary]]("dashboard/summary", "Dashboard", CS_VIEW_DASHBOARD)((s, r) =>
      ZIO.serviceWithZIO[DashboardRepository](_.summary(s, r.payload)).map(SimpleResponse(_)),
    ),
  )
}

/** Endpoints for the Python geo/ML service (CropSakshiML) and the satellite evidence shown to officers. */
object MlRoutes {
  private val Tag  = "ML service"
  private def repo = ZIO.service[MlRepository]

  val routes = List(
    Secure.post[SimpleRequest[MlParcelReq], SimpleResponse[List[MlParcel]]]("ml/parcels", Tag, CS_MANAGE_JOBS)((s, r) =>
      repo.flatMap(_.parcels(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[ObservationUpsert], SimpleResponse[UUID]]("ml/observation/upsert", Tag, CS_MANAGE_JOBS)((s, r) =>
      repo.flatMap(_.upsertObservation(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[List[FeatureWrite]], SimpleResponse[FeatureWriteResult]]("ml/features/write", Tag, CS_MANAGE_JOBS)((s, r) =>
      repo.flatMap(_.writeFeatures(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[FeatureSeriesReq], SimpleResponse[List[FeaturePoint]]]("ml/features/series", Tag, CS_MANAGE_JOBS, CS_VIEW_SATELLITE)(
      (s, r) => repo.flatMap(_.series(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[List[StressWrite]], SimpleResponse[FeatureWriteResult]]("ml/stress/write", Tag, CS_MANAGE_JOBS)((s, r) =>
      repo.flatMap(_.writeStress(s, r.payload)).map(n => SimpleResponse(FeatureWriteResult(n))),
    ),
    Secure.post[SimpleRequest[List[AreaStressWrite]], SimpleResponse[FeatureWriteResult]]("ml/stress/area/write", Tag, CS_MANAGE_JOBS)((s, r) =>
      repo.flatMap(_.writeAreaStress(s, r.payload)).map(n => SimpleResponse(FeatureWriteResult(n))),
    ),
    Secure.post[SimpleRequest[LabelReq], SimpleResponse[List[TrainingLabel]]]("ml/labels", Tag, CS_MANAGE_JOBS)((s, r) =>
      repo.flatMap(_.labels(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[SowingReq], SimpleResponse[List[SowingDate]]]("ml/sowing", Tag, CS_MANAGE_JOBS)((s, r) =>
      repo.flatMap(_.sowing(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[LabelReq], SimpleResponse[TrainingReadiness]]("ml/training/readiness", Tag, CS_MANAGE_JOBS, CS_TRAIN_MODEL)((s, r) =>
      repo.flatMap(_.readiness(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[ModelRegister], SimpleResponse[ModelVersionDto]]("ml/model/register", Tag, CS_MANAGE_JOBS)((s, r) =>
      repo.flatMap(_.registerModel(s, r.payload)).map(SimpleResponse(_, "Model version registered")),
    ),
    Secure.post[SimpleRequest[JobStart], SimpleResponse[JobDto]]("ml/job/start", Tag, CS_MANAGE_JOBS)((s, r) =>
      repo.flatMap(_.startJob(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[JobFinish], SimpleResponse[JobDto]]("ml/job/finish", Tag, CS_MANAGE_JOBS)((s, r) =>
      repo.flatMap(_.finishJob(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[JobListReq], SimpleResponse[List[JobDto]]]("ml/job/list", Tag, CS_MANAGE_JOBS, CS_VIEW_SATELLITE, CS_RUN_SATELLITE)((_, r) =>
      repo.flatMap(_.jobs(r.payload)).map(SimpleResponse(_)),
    ),
  )
}

/** External data imports and the decision views built on them: official statistics vs satellite area estimates,
  * insurance integrity checks and the procurement arrivals forecast. */
object InsightRoutes {
  private def repo = ZIO.service[InsightRepository]

  val routes = List(
    Secure.post[SimpleRequest[GeoImportReq], SimpleResponse[GeoImportResult]]("geography/import", "Geography", CS_EDIT_GEOGRAPHY)((s, r) =>
      repo.flatMap(_.importGeography(s, r.payload)).map(SimpleResponse(_, "Geography imported")),
    ),
    Secure.post[SimpleRequest[GeoBoundaryRebuildReq], SimpleResponse[GeoBoundaryRebuildResult]]("geography/boundaries/rebuild", "Geography", CS_EDIT_GEOGRAPHY)(
      (s, r) => repo.flatMap(_.rebuildBoundaries(s, r.payload)).map(SimpleResponse(_, "Mandal and district boundaries rebuilt")),
    ),
    Secure.post[SimpleRequest[GeoBrowseReq], SimpleResponse[GeoBrowseResult]]("geography/browse", "Geography", CS_VIEW_GEOGRAPHY)((s, r) =>
      repo.flatMap(_.geographyBrowse(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[GeoMapReq], SimpleResponse[Json]]("geography/map", "Geography", CS_VIEW_GEOGRAPHY)((s, r) =>
      repo.flatMap(_.geographyMap(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[GeoSearchReq], SimpleResponse[List[GeoSearchHit]]]("geography/search", "Geography", CS_VIEW_GEOGRAPHY)((s, r) =>
      repo.flatMap(_.geographySearch(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[GeoFileLog], SimpleResponse[Boolean]]("geography/import/log", "Geography", CS_EDIT_GEOGRAPHY)((s, r) =>
      repo.flatMap(_.logGeographyFile(s, r.payload)).as(SimpleResponse(true)),
    ),
    Secure.post[SimpleRequest[Empty], SimpleResponse[List[GeoFileImport]]]("geography/import/history", "Geography", CS_EDIT_GEOGRAPHY)((s, _) =>
      repo.flatMap(_.geographyImportHistory(s)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[List[ParcelImportRow]], SimpleResponse[ParcelImportResult]]("parcel/import", "Parcels", CS_IMPORT_PARCEL)((s, r) =>
      repo.flatMap(_.importParcels(s, r.payload)).map(SimpleResponse(_, "Parcels imported")),
    ),
    Secure.post[SimpleRequest[List[OfficialAreaRow]], SimpleResponse[ImportCount]]("stats/official/import", "Statistics", CS_IMPORT_DATA)((s, r) =>
      repo.flatMap(_.importOfficialAreas(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[AreaEstimateWrite], SimpleResponse[AreaEstimateResult]]("stats/area-estimate/write", "Statistics", CS_MANAGE_JOBS)(
      (s, r) => repo.flatMap(_.writeAreaEstimate(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[AreaComparisonReq], SimpleResponse[List[AreaComparison]]]("stats/area-comparison", "Statistics", CS_VIEW_AREA_STATS)(
      (s, r) => repo.flatMap(_.areaComparison(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[List[InsuranceImportRow]], SimpleResponse[ImportCount]]("insurance/import", "Insurance", CS_IMPORT_DATA)((s, r) =>
      repo.flatMap(_.importInsurance(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[InsuranceFileReq], SimpleResponse[InsuranceFileResult]]("insurance/upload", "Insurance", CS_IMPORT_DATA)((s, r) =>
      ZIO.serviceWithZIO[InsuranceUploadRepository](_.importFile(s, r.payload)).map(SimpleResponse(_, "Insurance declarations imported")),
    ),
    Secure.post[SimpleRequest[InsuranceCheckReq], SimpleResponse[InsuranceCheckResult]]("insurance/check", "Insurance", CS_VIEW_INSURANCE)((s, r) =>
      repo.flatMap(_.insuranceCheck(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[ProcurementReq], SimpleResponse[List[ProcurementRow]]]("procurement/forecast", "Procurement", CS_VIEW_PROCUREMENT)(
      (s, r) => repo.flatMap(_.procurement(s, r.payload)).map(SimpleResponse(_)),
    ),
  )
}

/** Farmer registry (walkthrough step 4): Revenue file import, manual add/edit, holdings per survey number. */
object FarmerRoutes {
  private val Tag  = "Farmers"
  private def repo = ZIO.service[FarmerRepository]

  val routes = List(
    Secure.post[PaginatedRequest[FarmerFilter], PaginatedResponse[FarmerSummary]]("farmer/list", Tag, CS_VIEW_FARMER)((s, r) =>
      repo.flatMap(_.list(s, r.payload, r.limit, r.offset)).map((l, c) => PaginatedResponse(l, c, r.offset, r.limit)),
    ),
    Secure.post[SimpleRequest[UUID], SimpleResponse[FarmerSummary]]("farmer/get", Tag, CS_VIEW_FARMER)((s, r) =>
      repo.flatMap(_.get(s, r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[FarmerImportReq], SimpleResponse[FarmerImportResult]]("farmer/import", Tag, CS_EDIT_FARMER)((s, r) =>
      repo.flatMap(_.importRows(s, r.payload)).map(SimpleResponse(_, "Farmers imported")),
    ),
    Secure.post[SimpleRequest[FarmerSaveReq], SimpleResponse[FarmerSummary]]("farmer/save", Tag, CS_EDIT_FARMER)((s, r) =>
      repo.flatMap(_.save(s, r.payload)).map(SimpleResponse(_, "Farmer saved")),
    ),
    Secure.post[SimpleRequest[FarmerLandSaveReq], SimpleResponse[FarmerSummary]]("farmer/land/save", Tag, CS_EDIT_FARMER_LINK)((s, r) =>
      repo.flatMap(_.saveLand(s, r.payload)).map(SimpleResponse(_, "Land holding saved")),
    ),
    Secure.post[SimpleRequest[FarmerLandEndReq], SimpleResponse[FarmerSummary]]("farmer/land/end", Tag, CS_EDIT_FARMER_LINK)((s, r) =>
      repo.flatMap(_.endLand(s, r.payload)).map(SimpleResponse(_, "Land holding ended")),
    ),
    Secure.post[SimpleRequest[GeoFileLog], SimpleResponse[Boolean]]("farmer/import/log", Tag, CS_EDIT_FARMER)((s, r) =>
      repo.flatMap(_.logFile(s, r.payload)).as(SimpleResponse(true)),
    ),
    Secure.post[SimpleRequest[Empty], SimpleResponse[List[GeoFileImport]]]("farmer/import/history", Tag, CS_EDIT_FARMER)((s, _) =>
      repo.flatMap(_.importHistory(s)).map(SimpleResponse(_)),
    ),
  )
}

/** Start satellite updates / training from the web (forwarded to the geo/ML service; see MlServiceRepository). */
object MlServiceRoutes {
  private val Tag  = "ML service"
  private def repo = ZIO.service[MlServiceRepository]

  val routes = List(
    Secure.post[SimpleRequest[Empty], SimpleResponse[MlServiceStatus]]("ml/service/status", Tag, CS_MANAGE_JOBS, CS_RUN_SATELLITE, CS_TRAIN_MODEL)((_, _) =>
      repo.flatMap(_.status).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[Empty], SimpleResponse[WeeklyRunStatus]]("ml/service/weekly", Tag, CS_MANAGE_JOBS, CS_RUN_SATELLITE, CS_TRAIN_MODEL)((_, _) =>
      ZIO.serviceWithZIO[WeeklyRunner](_.status).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[SeasonRunReq], SimpleResponse[MlRun]]("ml/service/run-season", Tag, CS_RUN_SATELLITE)((s, r) =>
      repo.flatMap(_.runSeason(s, r.payload)).map(SimpleResponse(_, "Satellite update started")),
    ),
    Secure.post[SimpleRequest[AreaRunReq], SimpleResponse[MlRun]]("ml/service/run-area", Tag, CS_RUN_SATELLITE)((s, r) =>
      repo.flatMap(_.runArea(s, r.payload)).map(SimpleResponse(_, "Mandal area estimate started")),
    ),
    Secure.post[SimpleRequest[TrainRunReq], SimpleResponse[MlRun]]("ml/service/train", Tag, CS_TRAIN_MODEL)((s, r) =>
      repo.flatMap(_.train(s, r.payload)).map(SimpleResponse(_, "Training started")),
    ),
    Secure.post[SimpleRequest[String], SimpleResponse[MlRun]]("ml/service/run", Tag, CS_MANAGE_JOBS, CS_RUN_SATELLITE, CS_TRAIN_MODEL)((_, r) =>
      repo.flatMap(_.run(r.payload)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[String], SimpleResponse[MlRun]]("ml/service/stop", Tag, CS_RUN_SATELLITE, CS_TRAIN_MODEL)((s, r) =>
      repo.flatMap(_.stop(s, r.payload)).map(SimpleResponse(_, "Stopping: the job finishes the scenes it is reading and keeps what it stored")),
    ),
  )
}

/** Past-season crop records imported as extra training labels (not verifications; see CropRecordRepository). */
object CropRecordRoutes {
  private val Tag  = "ML service"
  private def repo = ZIO.service[CropRecordRepository]

  val routes = List(
    Secure.post[SimpleRequest[CropRecordImportReq], SimpleResponse[CropRecordImportResult]]("ml/records/import", Tag, CS_IMPORT_CROP_RECORD)((s, r) =>
      repo.flatMap(_.importRows(s, r.payload)).map(SimpleResponse(_, "Crop records imported")),
    ),
    Secure.post[SimpleRequest[Empty], SimpleResponse[List[CropRecordBatch]]]("ml/records/batches", Tag, CS_IMPORT_CROP_RECORD, CS_MANAGE_JOBS)((s, _) =>
      repo.flatMap(_.batches(s)).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[UUID], SimpleResponse[Int]]("ml/records/withdraw", Tag, CS_IMPORT_CROP_RECORD)((s, r) =>
      repo.flatMap(_.deleteBatch(s, r.payload)).map(n => SimpleResponse(n, s"$n crop record(s) withdrawn")),
    ),
  )
}

/** Seasons (walkthrough step 5): create, change dates, open / close crop booking. */
object SeasonRoutes {
  private val Tag  = "Season"
  private def repo = ZIO.service[SeasonRepository]
  final case class SeasonAdminListReq(includeRetired: Option[Boolean])

  val routes = List(
    Secure.post[SimpleRequest[SeasonAdminListReq], SimpleResponse[List[SeasonDetail]]]("season/admin/list", Tag, CS_VIEW_SEASON)((s, r) =>
      repo.flatMap(_.list(s, r.payload.includeRetired.getOrElse(false))).map(SimpleResponse(_)),
    ),
    Secure.post[SimpleRequest[SeasonCreateReq], SimpleResponse[SeasonDetail]]("season/create", Tag, CS_EDIT_SEASON)((s, r) =>
      repo.flatMap(_.create(s, r.payload)).map(SimpleResponse(_, "Season created (booking is closed until you open it)")),
    ),
    Secure.post[SimpleRequest[SeasonUpdateReq], SimpleResponse[SeasonDetail]]("season/update", Tag, CS_EDIT_SEASON)((s, r) =>
      repo.flatMap(_.update(s, r.payload)).map(SimpleResponse(_, "Season updated")),
    ),
    Secure.post[SimpleRequest[SeasonBookingReq], SimpleResponse[SeasonDetail]]("season/booking", Tag, CS_EDIT_SEASON)((s, r) =>
      repo.flatMap(_.setBooking(s, r.payload)).map(d => SimpleResponse(d, if (d.bookingOpen) "Crop booking is open" else "Crop booking is closed")),
    ),
  )
}
