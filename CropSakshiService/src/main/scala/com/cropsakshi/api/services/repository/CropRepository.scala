package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.Time.*
import io.circe.Json
import org.locationtech.jts.geom.{ Coordinate, Geometry, GeometryFactory, PrecisionModel }
import zio.*

import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** The three evidence streams: farmer bookings/verifications, officer inspections, model predictions.
  * All writes append; idempotency keys make mobile retries safe.
  */
trait CropRepository {
  def createBooking(session: CSSession, req: CreateBookingReq): Task[BookingDto]
  def farmerVerify(session: CSSession, req: FarmerVerifyReq): Task[VerificationResult]
  def inspect(session: CSSession, req: InspectionReq): Task[VerificationResult]
  def writePredictions(session: CSSession, preds: List[PredictionWrite]): Task[PredictionWriteResult]
  def models(): Task[List[ModelVersionDto]]
}

object CropRepository {
  /** Statuses a prediction write may carry, and the ones that carry no crop (CropSakshiML classify.py). */
  val PredictionStatuses: Set[String] = Set("PROVISIONAL", "PREDICTED", "NEEDS_REVIEW", "INSUFFICIENT_DATA", "EARLY_ESTIMATE", "TOO_EARLY")
  val NoCropStatuses: Set[String]     = Set("INSUFFICIENT_DATA", "TOO_EARLY")

  val live: ZLayer[Db & ScopeRepository & AuditRepository, Nothing, CropRepository] =
    ZLayer.fromFunction(CropRepositoryImpl.apply)

  /** Below this confidence a PREDICTED result still opens a review task. */
  val ReviewConfidence: BigDecimal = BigDecimal("0.60")
  val MaxGpsAccuracyM: BigDecimal  = BigDecimal("50")

  /** Same as the ML service's PREDICT_MIN_MARGIN: a crop within this probability of the top one is a close call, and the
    * satellite has not ruled it out (e.g. cotton vs maize before any clear image after mid-September). */
  val CloseCallMargin: Double = 0.15

  /** The crops a prediction cannot tell apart: its own crop plus any within CloseCallMargin of the top probability. */
  def plausibleCrops(crop: String, probabilities: Option[Json]): Set[String] = {
    val probs = probabilities.flatMap(_.as[Map[String, Double]].toOption).getOrElse(Map.empty)
    val top   = probs.values.maxOption.getOrElse(0.0)
    probs.collect { case (c, p) if top - p < CloseCallMargin => c }.toSet + crop
  }

  /** Spec: "a disagreement creates an inspection task". When the parcel's current booking names no crop that the latest
    * satellite result (PREDICTED or PROVISIONAL) shows or cannot yet rule out (a close call, see plausibleCrops), open a BOOKING_MISMATCH field visit — unless an officer or
    * supervisor has already verified the field this season. When booking and satellite agree again (re-booking or a
    * newer prediction), an open, not-yet-inspected mismatch visit is cancelled. Returns the new task id, if any. */
  def bookingMismatchTask(parcelId: UUID, seasonId: UUID): DBIO[Option[UUID]] = {
    import Tables.*
    val latest = VLatestPrediction
      .filter(p => p.parcelId === parcelId && p.seasonId === seasonId && p.cropCode.isDefined && p.statusCode.inSet(Seq("PREDICTED", "PROVISIONAL")))
      .join(CropPrediction).on(_.id === _.id)
      .map { case (p, cp) => (p.id, p.cropCode, cp.probabilities) }
    val current = CropBooking.filter(b => b.parcelId === parcelId && b.seasonId === seasonId && b.supersededBy.isEmpty)
    val bookedCrops = for {
      b <- current
      i <- CropBookingItem if i.cropBookingId === b.id
      c <- DictCrop if c.id === i.dictCropId
    } yield c.code
    val officerVerified = for {
      v <- CropVerification if v.parcelId === parcelId && v.seasonId === seasonId
      s <- DictEvidenceSource if s.id === v.dictEvidenceSourceId && s.code.inSet(Seq("FIELD_OFFICER", "SUPERVISOR"))
    } yield v.id

    latest.result.headOption.flatMap {
      case Some((Some(predictionId), Some(crop), probabilities)) =>
        val seen = plausibleCrops(crop, probabilities)
        for {
          booked   <- current.exists.result
          crops    <- bookedCrops.result
          verified <- officerVerified.exists.result
          agree     = crops.exists(seen.contains)
          task     <-
            if (booked && !agree && !verified)
              TaskRepository.openTask(parcelId, seasonId, "BOOKING_MISMATCH", Some(predictionId), None, None, None, 1)
            else if (booked && agree)
              cancelOpenTasks(parcelId, seasonId, "BOOKING_MISMATCH", "Cancelled automatically: booking and satellite now agree").map(_ => None)
            else DBIO.successful(None)
        } yield task
      case _ => DBIO.successful(None)
    }
  }

  /** Cancel the parcel's open, not-yet-inspected (OPEN / ASSIGNED) tasks for one reason, once the reason is gone.
    * A task already inspected stays for the supervisor. */
  def cancelOpenTasks(parcelId: UUID, seasonId: UUID, reasonCode: String, note: String): DBIO[Int] = {
    import Tables.*
    for {
      reason    <- Dict.id(Dict.TaskReason, reasonCode)
      cancelled <- Dict.id(Dict.TaskStatus, "CANCELLED")
      waiting   <- DictTaskStatus.filter(_.code.inSet(Seq("OPEN", "ASSIGNED"))).map(_.id).result
      at         = now()
      n         <- InspectionTask
                     .filter(t => t.parcelId === parcelId && t.seasonId === seasonId && t.resolvedAt.isEmpty
                                  && t.dictTaskReasonId === reason && t.dictTaskStatusId.inSet(waiting))
                     .map(t => (t.dictTaskStatusId, t.resolvedAt, t.updatedAt, t.resolutionNote))
                     .update((cancelled, Some(at), at, Some(note)))
    } yield n
  }
}

final case class CropRepositoryImpl(db: Db, scope: ScopeRepository, audit: AuditRepository)
    extends CropRepository {

  private val geometryFactory = new GeometryFactory(new PrecisionModel(), 4326)

  private def point(lat: Option[Double], lon: Option[Double]): Task[Option[Geometry]] =
    (lat, lon) match {
      case (Some(la), Some(lo)) if la >= -90 && la <= 90 && lo >= -180 && lo <= 180 =>
        ZIO.some(geometryFactory.createPoint(new Coordinate(lo, la)))
      case (None, None) => ZIO.none
      case _            => ZIO.fail(CSError.Validation("Invalid GPS coordinates", Some("lat")))
    }

  private def season(seasonId: UUID): Task[Tables.CropSeasonRow] =
    db.run(Tables.CropSeason.filter(s => s.id === seasonId && s.active).result.headOption).someOrFail(CSError.NotFound("Season"))

  private def requireKey(key: String) =
    ZIO.fail(CSError.Validation("idempotencyKey is required", Some("idempotencyKey"))).when(key.isBlank || key.length > 100)

  // ---------------------------------------------------------------- booking

  override def createBooking(session: CSSession, req: CreateBookingReq): Task[BookingDto] =
    db.run(Tables.CropBooking.filter(_.idempotencyKey === req.idempotencyKey).map(_.id).result.headOption).flatMap {
      case Some(existing) => bookingDto(existing) // retry of an already-stored submission
      case None           =>
        for {
          _      <- requireKey(req.idempotencyKey)
          _      <- scope.requireParcelAccess(session, req.parcelId)
          s      <- season(req.seasonId)
          _      <- ZIO.fail(CSError.Conflict("Crop booking is closed for this season")).unless(s.bookingOpen)
          _      <- ZIO.fail(CSError.Validation("Add at least one crop", Some("items"))).when(req.items.isEmpty)
          _      <- ZIO.fail(CSError.Validation("Each crop area must be greater than zero", Some("items"))).when(req.items.exists(_.areaHa <= 0))
          _      <- ZIO.fail(CSError.Validation("A crop is listed twice", Some("items"))).when(req.items.map(_.cropCode).distinct.size != req.items.size)
          _      <- ZIO.fail(CSError.Validation("Sowing date must be within the season", Some("sowingDate")))
                      .when(req.sowingDate.exists(d => d.isBefore(s.startDate.toLocalDate.minusDays(30)) || d.isAfter(java.time.LocalDate.now())))
          area   <- db.run(Tables.LandParcel.filter(_.id === req.parcelId).map(_.areaHa).result.head)
          total   = req.items.map(_.areaHa).sum
          _      <- ZIO.fail(CSError.Validation(f"Total crop area $total%.2f ha exceeds parcel area ${area.getOrElse(BigDecimal(0))}%.2f ha", Some("items")))
                      .when(area.exists(a => total > a * BigDecimal("1.10")))
          farmer <- bookingFarmer(session, req)
          id      = UUID.randomUUID()
          _      <- db.tx(for {
                      irr      <- Dict.idOpt(Dict.Irrigation, req.irrigationCode)
                      cropIds  <- DBIO.sequence(req.items.map(i => Dict.id(Dict.Crop, i.cropCode)))
                      previous <- Tables.CropBooking.filter(b => b.parcelId === req.parcelId && b.seasonId === req.seasonId && b.supersededBy.isEmpty)
                                    .map(_.id).result
                      _        <- Tables.CropBooking += Tables.CropBookingRow(
                                    id = id, parcelId = req.parcelId, seasonId = req.seasonId, farmerId = farmer, reportedBy = session.userRoleId,
                                    sowingDate = req.sowingDate.map(_.sql), dictIrrigationId = irr, notes = req.notes,
                                    supersededBy = None, idempotencyKey = Some(req.idempotencyKey), clientCapturedAt = req.capturedAt.map(_.ts),
                                    createdAt = now(),
                                  )
                      _        <- Tables.CropBookingItem ++= req.items.zip(cropIds).map { case (i, cid) =>
                                    Tables.CropBookingItemRow(UUID.randomUUID(), id, cid, i.areaHa, i.isIntercrop)
                                  }
                      _        <- Tables.CropBooking.filter(_.id inSet previous).map(_.supersededBy).update(Some(id))
                      _        <- CropRepository.bookingMismatchTask(req.parcelId, req.seasonId)
                      _        <- audit.action(session, "BOOKING_CREATE", "land_parcel", Some(req.parcelId),
                                    Json.obj("booking" -> Json.fromString(id.toString), "crops" -> Json.fromString(req.items.map(_.cropCode).mkString(","))))
                    } yield ())
          dto    <- bookingDto(id)
        } yield dto
    }

  /** Whose crop is being reported. A farmer reports for themself. An officer booking on a farmer's behalf names one of
    * the parcel's current holders; with a single holder it is that person, with none the booking has no farmer.
    * (Picking "the first link" silently credited the wrong person on tenant / joint-owner survey numbers.) */
  private def bookingFarmer(session: CSSession, req: CreateBookingReq): Task[Option[UUID]] =
    if (session.isFarmer) ZIO.succeed(session.farmerId)
    else
      db.run(Tables.FarmerLandLink
               .filter(l => l.parcelId === req.parcelId && (l.validTo.isEmpty || l.validTo >= java.sql.Date.valueOf(java.time.LocalDate.now())))
               .map(_.farmerId).distinct.result)
        .flatMap { holders =>
          req.farmerId match {
            case Some(f) if holders.contains(f) => ZIO.some(f)
            case Some(_)                        => ZIO.fail(CSError.Validation("This farmer does not hold the survey number", Some("farmerId")))
            case None if holders.isEmpty        => ZIO.none
            case None if holders.size == 1     => ZIO.some(holders.head)
            case None                           =>
              ZIO.fail(CSError.Validation("Several farmers hold this survey number: choose who is reporting", Some("farmerId")))
          }
        }

  private def farmerName(id: Option[UUID]): Task[Option[String]] =
    ZIO.foreach(id)(f => db.run((Tables.Farmer.filter(_.id === f) join Tables.Person on (_.personId === _.id)).map(_._2.fullName).result.headOption))
      .map(_.flatten)

  private def bookingDto(id: UUID): Task[BookingDto] =
    db.run(for {
      row   <- Tables.CropBooking.filter(_.id === id)
                 .joinLeft(Tables.VUser).on(_.reportedBy === _.id)
                 .joinLeft(Tables.DictIrrigation).on(_._1.dictIrrigationId === _.id)
                 .result.head
      items <- (for {
                 i <- Tables.CropBookingItem if i.cropBookingId === id
                 c <- Tables.DictCrop if c.id === i.dictCropId
               } yield (c.code, i.areaHa, i.isIntercrop)).result
    } yield {
      val ((b, u), irr) = row
      BookingDto(
        b.id, b.parcelId, b.seasonId, b.reportedBy, u.flatMap(_.fullName), b.farmerId, None, b.sowingDate.map(_.toLocalDate),
        irr.map(_.code), b.notes, b.supersededBy.isDefined, items.map(BookingItemDto.apply.tupled).toList, b.createdAt.instant,
      )
    }).flatMap(dto => farmerName(dto.farmerId).map(n => dto.copy(farmerName = n)))

  // ---------------------------------------------------------------- verification

  private def existingVerification(key: String): Task[Option[VerificationResult]] =
    db.run(Tables.CropVerification.filter(_.idempotencyKey === key).map(_.id).result.headOption)
      .map(_.map(id => VerificationResult(id, None, duplicate = true)))

  private def latestPrediction(parcelId: UUID, seasonId: UUID): Task[Option[Tables.VLatestPredictionRow]] =
    db.run(Tables.VLatestPrediction.filter(p => p.parcelId === parcelId && p.seasonId === seasonId).result.headOption)

  override def farmerVerify(session: CSSession, req: FarmerVerifyReq): Task[VerificationResult] =
    existingVerification(req.idempotencyKey).someOrElseZIO {
      for {
        _        <- requireKey(req.idempotencyKey)
        _        <- ZIO.fail(CSError.Forbidden("Only the linked farmer can confirm this crop")).unless(session.isFarmer)
        _        <- scope.requireParcelAccess(session, req.parcelId)
        _        <- season(req.seasonId)
        latest   <- latestPrediction(req.parcelId, req.seasonId)
        _        <- ZIO.fail(CSError.Conflict("The prediction has been updated. Please review the latest result."))
                      .when(req.predictionId.isDefined && latest.flatMap(_.id) != req.predictionId)
        decision  = req.decisionCode
        _        <- ZIO.fail(CSError.Validation("decisionCode must be CONFIRMED, CORRECTED or REPORTED", Some("decisionCode")))
                      .unless(Set("CONFIRMED", "CORRECTED", "REPORTED").contains(decision))
        _        <- ZIO.fail(CSError.Validation("Nothing to confirm: no crop was predicted", Some("decisionCode")))
                      .when(decision == "CONFIRMED" && latest.flatMap(_.cropCode).isEmpty)
        _        <- ZIO.fail(CSError.Validation("Confirmed crop must match the predicted crop", Some("cropCode")))
                      .when(decision == "CONFIRMED" && latest.flatMap(_.cropCode) != Some(req.cropCode))
        location <- point(req.lat, req.lon)
        id        = UUID.randomUUID()
        // Disagreement with a model prediction opens a DISPUTE task for field verification.
        dispute   = latest.flatMap(_.cropCode).exists(_ != req.cropCode)
        task     <- db.tx(for {
                      src    <- Dict.id(Dict.EvidenceSource, "FARMER")
                      dec    <- Dict.id(Dict.VerificationDecision, if (dispute) "CORRECTED" else decision)
                      crop   <- Dict.id(Dict.Crop, req.cropCode)
                      _      <- Tables.CropVerification += Tables.CropVerificationRow(
                                  id = id, parcelId = req.parcelId, seasonId = req.seasonId, predictionId = latest.flatMap(_.id),
                                  taskId = None, dictEvidenceSourceId = src, dictVerificationDecisionId = dec, dictCropId = crop,
                                  sownAreaHa = req.sownAreaHa, verifiedBy = session.userRoleId, notes = req.notes, location = location,
                                  gpsAccuracyM = req.gpsAccuracyM, capturedAt = req.capturedAt.map(_.ts), uploadedAt = now(),
                                  idempotencyKey = Some(req.idempotencyKey), createdAt = now(),
                                )
                      task   <- if (dispute) TaskRepository.openTask(req.parcelId, req.seasonId, "DISPUTE", latest.flatMap(_.id), Some(id), None, None, 1)
                                else DBIO.successful(None)
                      _      <- audit.action(session, "FARMER_VERIFY", "land_parcel", Some(req.parcelId),
                                  Json.obj("decision" -> Json.fromString(decision), "crop" -> Json.fromString(req.cropCode)))
                    } yield task)
      } yield VerificationResult(id, task, duplicate = false)
    }

  override def inspect(session: CSSession, req: InspectionReq): Task[VerificationResult] =
    existingVerification(req.idempotencyKey).someOrElseZIO {
      for {
        _        <- requireKey(req.idempotencyKey)
        _        <- scope.requireParcelAccess(session, req.parcelId)
        _        <- season(req.seasonId)
        task     <- ZIO.foreach(req.taskId)(tid =>
                      db.run(Tables.InspectionTask.filter(_.id === tid).result.headOption).someOrFail(CSError.NotFound("Task")),
                    )
        _        <- ZIO.foreachDiscard(task) { t =>
                      ZIO.fail(CSError.Validation("Task belongs to a different parcel", Some("taskId"))).when(t.parcelId != req.parcelId) *>
                        ZIO.fail(CSError.Conflict("Task is already resolved")).when(t.resolvedAt.isDefined) *>
                        ZIO.fail(CSError.Forbidden("This task is assigned to another officer"))
                          .when(t.assignedTo.exists(_ != session.userRoleId) && !session.has("CS_ASSIGN_TASK"))
                    }
        _        <- ZIO.fail(CSError.Validation("GPS location is required for a field inspection", Some("lat"))).when(req.lat.isEmpty || req.lon.isEmpty)
        location <- point(req.lat, req.lon)
        // Officer must be on or near the parcel (100 m tolerance) when GPS accuracy is reasonable.
        distance <- db.run(
                      // Metres on the sphere (ST_DistanceSphere): within a fraction of a metre of the spheroid at 100 m.
                      Tables.LandParcel.filter(_.id === req.parcelId)
                        .map(_.geom.distanceSphere(geometryFactory.createPoint(new Coordinate(req.lon.get, req.lat.get)).bind))
                        .result.head.map(_.map(_.toDouble)),
                    )
        _        <- ZIO.fail(CSError.Validation(f"You appear to be ${distance.getOrElse(0d)}%.0f m from the parcel. Inspect on site.", Some("lat")))
                      .when(distance.exists(_ > 100) && req.gpsAccuracyM.forall(_ <= CropRepository.MaxGpsAccuracyM))
        latest   <- latestPrediction(req.parcelId, req.seasonId)
        id        = UUID.randomUUID()
        _        <- db.tx(for {
                      src  <- Dict.id(Dict.EvidenceSource, "FIELD_OFFICER")
                      dec  <- Dict.id(Dict.VerificationDecision,
                                latest.flatMap(_.cropCode) match {
                                  case None                        => "REPORTED"
                                  case Some(c) if c == req.cropCode => "CONFIRMED"
                                  case _                           => "CORRECTED"
                                })
                      crop <- Dict.id(Dict.Crop, req.cropCode)
                      _    <- Tables.CropVerification += Tables.CropVerificationRow(
                                id = id, parcelId = req.parcelId, seasonId = req.seasonId, predictionId = latest.flatMap(_.id),
                                taskId = req.taskId, dictEvidenceSourceId = src, dictVerificationDecisionId = dec, dictCropId = crop,
                                sownAreaHa = req.sownAreaHa, verifiedBy = session.userRoleId, notes = req.notes, location = location,
                                gpsAccuracyM = req.gpsAccuracyM, capturedAt = req.capturedAt.map(_.ts), uploadedAt = now(),
                                idempotencyKey = Some(req.idempotencyKey), createdAt = now(),
                              )
                      st   <- Dict.id(Dict.TaskStatus, "INSPECTED")
                      _    <- req.taskId.map(tid => Tables.InspectionTask.filter(_.id === tid).map(t => (t.dictTaskStatusId, t.updatedAt)).update((st, now())))
                                .getOrElse(DBIO.successful(0))
                      _    <- audit.action(session, "FIELD_INSPECTION", "land_parcel", Some(req.parcelId),
                                Json.obj("crop" -> Json.fromString(req.cropCode), "task" -> req.taskId.fold(Json.Null)(t => Json.fromString(t.toString))))
                    } yield ())
      } yield VerificationResult(id, None, duplicate = false)
    }

  // ---------------------------------------------------------------- predictions

  override def writePredictions(session: CSSession, preds: List[PredictionWrite]): Task[PredictionWriteResult] =
    for {
      _       <- ZIO.fail(CSError.Validation("No predictions supplied")).when(preds.isEmpty)
      _       <- ZIO.fail(CSError.Validation("At most 5000 predictions per call")).when(preds.size > 5000)
      _       <- ZIO.foreachDiscard(preds) { p =>
                   val valid = CropRepository.PredictionStatuses.contains(p.statusCode)
                   val noCrop = CropRepository.NoCropStatuses.contains(p.statusCode)
                   ZIO.fail(CSError.Validation(s"Invalid status ${p.statusCode}", Some("statusCode"))).unless(valid) *>
                     ZIO.fail(CSError.Validation(s"${p.statusCode} must not carry a crop", Some("cropCode")))
                       .when(noCrop && p.cropCode.isDefined) *>
                     ZIO.fail(CSError.Validation("A crop is required unless INSUFFICIENT_DATA or TOO_EARLY", Some("cropCode")))
                       .when(!noCrop && p.cropCode.isEmpty) *>
                     ZIO.fail(CSError.Validation("confidence must be between 0 and 1", Some("confidence")))
                       .when(p.confidence.exists(c => c < 0 || c > 1))
                 }
      created <- db.tx(DBIO.sequence(preds.map { p =>
                   for {
                     model  <- Tables.ModelVersion.filter(m => m.name === p.modelName && m.version === p.modelVersion).map(_.id).result.headOption
                                 .flatMap {
                                   case Some(id) => DBIO.successful(id)
                                   case None     => DBIO.failed(CSError.Validation(s"Unknown model ${p.modelName}:${p.modelVersion}", Some("modelVersion")))
                                 }
                     status <- Dict.id(Dict.PredictionStatus, p.statusCode)
                     crop   <- Dict.idOpt(Dict.Crop, p.cropCode)
                     // A result for an earlier date than one already stored (a replay) is history only: it neither opens
                     // nor cancels tasks, and v_latest_prediction keeps showing the later evidence.
                     newest <- Tables.CropPrediction.filter(c => c.parcelId === p.parcelId && c.seasonId === p.seasonId).map(_.evidenceCutoff).max.result
                     replay  = newest.exists(_.after(p.evidenceCutoff.sql))
                     id      = UUID.randomUUID()
                     _      <- Tables.CropPrediction += Tables.CropPredictionRow(
                                 id = id, parcelId = p.parcelId, seasonId = p.seasonId, modelVersionId = model, dictCropId = crop,
                                 confidence = p.confidence, probabilities = p.probabilities, dictPredictionStatusId = status,
                                 statusReason = p.statusReason, evidenceCutoff = p.evidenceCutoff.sql, observationCount = p.observationCount,
                                 validPixelCount = p.validPixelCount, isIllustrative = p.isIllustrative, createdAt = now(),
                                 expectedHarvestDate = p.expectedHarvestDate.map(_.sql),
                               )
                     review  = !replay && (p.statusCode == "NEEDS_REVIEW" || (p.statusCode == "PREDICTED" && p.confidence.exists(_ < CropRepository.ReviewConfidence)))
                     task   <- if (replay) DBIO.successful(None)
                               else if (review) TaskRepository.openTask(p.parcelId, p.seasonId, "LOW_CONFIDENCE", Some(id), None, None, None, 2)
                               else if (p.statusCode == "INSUFFICIENT_DATA") TaskRepository.openTask(p.parcelId, p.seasonId, "INSUFFICIENT_DATA", Some(id), None, None, None, 3)
                               else DBIO.successful(None)
                     // The satellite can now see this field: an "insufficient data" visit nobody has made yet is no longer
                     // needed. Only OPEN / ASSIGNED tasks are cancelled; one already inspected stays for the supervisor.
                     // Early-season results (EARLY_ESTIMATE, TOO_EARLY) open no task at all: in the first weeks most fields
                     // cannot be told apart yet, and that is not a reason to send an officer (FLOWS 12.3).
                     _      <- if (replay || CropRepository.NoCropStatuses.contains(p.statusCode)) DBIO.successful(0)
                               else CropRepository.cancelOpenTasks(p.parcelId, p.seasonId, "INSUFFICIENT_DATA",
                                      s"Cancelled automatically: satellite data became available (prediction $id)")
                     mismatch <- if (replay) DBIO.successful(None) else CropRepository.bookingMismatchTask(p.parcelId, p.seasonId)
                   } yield task.orElse(mismatch)
                 }).flatMap(tasks => audit.action(session, "PREDICTIONS_WRITE", "crop_prediction", None, Json.fromInt(preds.size)).map(_ => tasks)))
    } yield PredictionWriteResult(preds.size, created.count(_.isDefined))

  override def models(): Task[List[ModelVersionDto]] =
    db.run(Tables.ModelVersion.sortBy(_.createdAt.desc).result).map(_.map { m =>
      ModelVersionDto(m.id, m.name, m.version, m.algorithm, m.cropClasses, m.isExperimental, m.metrics, m.trainingData, m.createdAt.instant)
    }.toList)
}
