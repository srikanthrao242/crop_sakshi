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
  )
}

object DashboardRoutes {
  val routes = List(
    Secure.post[SimpleRequest[DashboardReq], SimpleResponse[DashboardSummary]]("dashboard/summary", "Dashboard", CS_VIEW_DASHBOARD)((s, r) =>
      ZIO.serviceWithZIO[DashboardRepository](_.summary(s, r.payload)).map(SimpleResponse(_)),
    ),
  )
}
