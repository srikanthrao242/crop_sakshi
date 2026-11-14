package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.Time.*
import io.circe.Json
import zio.*

import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** Inspection tasks (disputes, low confidence, stress) and crop-stress alerts. */
trait TaskRepository {
  def list(session: CSSession, q: TaskQuery, f: TaskFilter, limit: Int, offset: Int): Task[(List[TaskDto], Int)]
  def forParcel(parcelId: UUID, seasonId: UUID): Task[List[TaskDto]]
  def create(session: CSSession, req: CreateTaskReq): Task[UUID]
  def assign(session: CSSession, req: AssignTaskReq): Task[Boolean]
  def resolve(session: CSSession, req: ResolveTaskReq): Task[Boolean]
  def assignees(session: CSSession, villageId: Option[UUID]): Task[List[Assignee]]

  def stressList(session: CSSession, q: StressQuery): Task[List[StressAlertDto]]
  def stressForParcel(parcelId: UUID, seasonId: UUID): Task[List[StressAlertDto]]
  def stressAssign(session: CSSession, req: StressAssignReq): Task[UUID]
  def stressDismiss(session: CSSession, req: StressDismissReq): Task[Boolean]
  def areaStressList(session: CSSession, q: StressQuery): Task[List[AreaStressAlertDto]]
  def areaStressAction(session: CSSession, req: AreaStressActionReq): Task[Boolean]
}

object TaskRepository {
  val live: ZLayer[Db & ScopeRepository & AuditRepository, Nothing, TaskRepository] =
    ZLayer.fromFunction(TaskRepositoryImpl.apply)

  /** Opens a task unless an unresolved one with the same reason exists. Returns the new task id if created. */
  def openTask(
    parcelId: UUID,
    seasonId: UUID,
    reasonCode: String,
    predictionId: Option[UUID],
    triggerVerificationId: Option[UUID],
    assignee: Option[UUID],
    assignedBy: Option[UUID],
    priority: Int,
    dueDate: Option[java.time.LocalDate] = None,
  ): DBIO[Option[UUID]] =
    for {
      reasonId <- Dict.id(Dict.TaskReason, reasonCode)
      exists   <- Tables.InspectionTask.filter(t =>
                    t.parcelId === parcelId && t.seasonId === seasonId && t.dictTaskReasonId === reasonId && t.resolvedAt.isEmpty,
                  ).exists.result
      created  <- if (exists) DBIO.successful(None)
                  else
                    Dict.id(Dict.TaskStatus, if (assignee.isDefined) "ASSIGNED" else "OPEN").flatMap { statusId =>
                      val id = UUID.randomUUID()
                      (Tables.InspectionTask += Tables.InspectionTaskRow(
                        id = id,
                        parcelId = parcelId,
                        seasonId = seasonId,
                        dictTaskReasonId = reasonId,
                        dictTaskStatusId = statusId,
                        predictionId = predictionId,
                        triggerVerificationId = triggerVerificationId,
                        assignedTo = assignee,
                        assignedBy = assignedBy,
                        dueDate = dueDate.map(_.sql),
                        priority = priority,
                        createdAt = now(),
                        updatedAt = now(),
                      )).map(_ => Some(id))
                    }
    } yield created
}

final case class TaskRepositoryImpl(db: Db, scope: ScopeRepository, audit: AuditRepository) extends TaskRepository {

  private def baseQuery =
    for {
      t  <- Tables.InspectionTask
      p  <- Tables.VLandParcel if p.id === t.parcelId
      r  <- Tables.DictTaskReason if r.id === t.dictTaskReasonId
      st <- Tables.DictTaskStatus if st.id === t.dictTaskStatusId
      ps <- Tables.VParcelSeasonStatus if ps.parcelId === t.parcelId && ps.seasonId === t.seasonId
    } yield (t, p, r.code, st.code, ps.predictedCropCode, ps.farmerVerifiedCropCode.ifNull(ps.farmerCropCode))

  private def toDtos(rows: Seq[(Tables.InspectionTaskRow, Tables.VLandParcelRow, String, String, Option[String], Option[String])]): DBIO[List[TaskDto]] = {
    val userIds = rows.flatMap(_._1.assignedTo).distinct
    val cropIds = rows.flatMap(_._1.resolutionCropId).distinct
    for {
      names <- Tables.VUser.filter(_.id inSet userIds).map(u => (u.id, (u.fullName, u.fullNameTe))).result
      crops <- Tables.DictCrop.filter(_.id inSet cropIds).map(c => (c.id, c.code)).result
    } yield {
      val nameMap = names.collect { case (Some(id), n) => id -> n }.toMap
      val cropMap = crops.toMap
      rows.map { case (t, p, reason, status, pred, farmer) =>
        TaskDto(
          id = t.id,
          parcelId = t.parcelId,
          seasonId = t.seasonId,
          surveyNumber = p.surveyNumber.getOrElse(""),
          subdivision = p.subdivision.getOrElse(""),
          villageName = p.villageName.getOrElse(""),
          villageNameTe = p.villageNameTe,
          reasonCode = reason,
          statusCode = status,
          priority = t.priority,
          assignedTo = t.assignedTo,
          assignedToName = t.assignedTo.flatMap(nameMap.get).flatMap(_._1),
          assignedToNameTe = t.assignedTo.flatMap(nameMap.get).flatMap(_._2),
          dueDate = t.dueDate.map(_.local),
          predictedCropCode = pred,
          farmerCropCode = farmer,
          resolutionCropCode = t.resolutionCropId.flatMap(cropMap.get),
          resolutionNote = t.resolutionNote,
          centroidLat = p.centroidLat,
          centroidLon = p.centroidLon,
          createdAt = t.createdAt.instant,
        )
      }.toList
    }
  }

  override def list(session: CSSession, q: TaskQuery, f: TaskFilter, limit: Int, offset: Int): Task[(List[TaskDto], Int)] =
    scope.villageIds(session).flatMap { villages =>
      // Field officers only ever see their own tasks.
      val onlyMine = q.mine || !session.has("CS_ASSIGN_TASK")
      val query    = baseQuery
        .filter(r => r._1.seasonId === q.seasonId && (r._2.villageId inSet villages))
        .filterIf(onlyMine)(_._1.assignedTo === session.userRoleId)
        .filterOpt(f.statusCode)(_._4 === _)
        .filterOpt(f.reasonCode)(_._3 === _)
        .filterOpt(f.villageId)(_._2.villageId === _)
      db.run(for {
        rows  <- query.sortBy(r => (r._1.resolvedAt.isDefined, r._1.priority, r._1.dueDate.asc.nullsLast, r._1.createdAt)).drop(offset).take(limit).result
        dtos  <- toDtos(rows)
        count <- query.length.result
      } yield (dtos, count))
    }

  override def forParcel(parcelId: UUID, seasonId: UUID): Task[List[TaskDto]] =
    db.run(baseQuery.filter(r => r._1.parcelId === parcelId && r._1.seasonId === seasonId).sortBy(_._1.createdAt.desc).result.flatMap(toDtos))

  private def requireAssignee(session: CSSession, assigneeId: UUID, parcelId: UUID): Task[Unit] =
    for {
      group   <- db.run(Tables.VUser.filter(u => u.id === assigneeId && u.active).map(_.permissionGroupCode).result.headOption)
                   .someOrFail(CSError.NotFound("Assignee"))
      _       <- ZIO.fail(CSError.Validation("Tasks can only be assigned to field officers", Some("assigneeId")))
                   .unless(group.contains("CS_FIELD_OFFICER"))
      village <- db.run(Tables.LandParcel.filter(_.id === parcelId).map(_.villageId).result.head)
      covered <- db.run(ScopeRepository.villageIdsOf(assigneeId).filter(_ === village).exists.result)
      _       <- ZIO.fail(CSError.Validation("Field officer is not assigned to this parcel's village", Some("assigneeId"))).unless(covered)
    } yield ()

  override def create(session: CSSession, req: CreateTaskReq): Task[UUID] =
    for {
      _  <- scope.requireParcelAccess(session, req.parcelId)
      _  <- ZIO.foreachDiscard(req.assigneeId)(a => requireAssignee(session, a, req.parcelId))
      id <- db.tx(
              TaskRepository.openTask(req.parcelId, req.seasonId, req.reasonCode, None, None, req.assigneeId,
                req.assigneeId.map(_ => session.userRoleId), req.priority.getOrElse(3), req.dueDate)
                .flatMap {
                  case Some(id) => audit.action(session, "TASK_CREATE", "inspection_task", Some(id), Json.fromString(req.reasonCode)).map(_ => id)
                  case None     => DBIO.failed(CSError.Conflict("An open task with this reason already exists for the parcel"))
                },
            )
    } yield id

  private def taskRow(taskId: UUID): Task[Tables.InspectionTaskRow] =
    db.run(Tables.InspectionTask.filter(_.id === taskId).result.headOption).someOrFail(CSError.NotFound("Task"))

  override def assign(session: CSSession, req: AssignTaskReq): Task[Boolean] =
    for {
      t <- taskRow(req.taskId)
      _ <- scope.requireParcelAccess(session, t.parcelId)
      _ <- ZIO.fail(CSError.Conflict("Task is already resolved")).when(t.resolvedAt.isDefined)
      _ <- requireAssignee(session, req.assigneeId, t.parcelId)
      _ <- db.tx(for {
             st <- Dict.id(Dict.TaskStatus, "ASSIGNED")
             _  <- Tables.InspectionTask.filter(_.id === t.id)
                     .map(x => (x.assignedTo, x.assignedBy, x.dueDate, x.dictTaskStatusId, x.updatedAt))
                     .update((Some(req.assigneeId), Some(session.userRoleId), req.dueDate.map(_.sql).orElse(t.dueDate), st, now()))
             _  <- audit.action(session, "TASK_ASSIGN", "inspection_task", Some(t.id), Json.fromString(req.assigneeId.toString))
           } yield ())
    } yield true

  /** Supervisor decision. Appends a SUPERVISOR verification; nothing earlier is overwritten. */
  override def resolve(session: CSSession, req: ResolveTaskReq): Task[Boolean] =
    for {
      t <- taskRow(req.taskId)
      _ <- scope.requireParcelAccess(session, t.parcelId)
      _ <- ZIO.fail(CSError.Conflict("Task is already resolved")).when(t.resolvedAt.isDefined)
      _ <- ZIO.fail(CSError.Validation("A reason is required to resolve a task", Some("note"))).when(req.note.isBlank)
      _ <- db.tx(for {
             cropId <- Dict.id(Dict.Crop, req.cropCode)
             st     <- Dict.id(Dict.TaskStatus, "RESOLVED")
             src    <- Dict.id(Dict.EvidenceSource, "SUPERVISOR")
             predCrop <- t.predictionId.map(pid => Tables.CropPrediction.filter(_.id === pid).map(_.dictCropId).result.head)
                           .getOrElse(DBIO.successful(None))
             dec    <- Dict.id(Dict.VerificationDecision, if (t.predictionId.isEmpty) "REPORTED" else if (predCrop.contains(cropId)) "CONFIRMED" else "CORRECTED")
             _      <- Tables.CropVerification += Tables.CropVerificationRow(
                         id = UUID.randomUUID(), parcelId = t.parcelId, seasonId = t.seasonId, predictionId = t.predictionId,
                         taskId = Some(t.id), dictEvidenceSourceId = src, dictVerificationDecisionId = dec, dictCropId = cropId,
                         verifiedBy = session.userRoleId, notes = Some(req.note), uploadedAt = now(), createdAt = now(),
                       )
             _      <- Tables.InspectionTask.filter(_.id === t.id)
                         .map(x => (x.dictTaskStatusId, x.resolutionCropId, x.resolutionNote, x.resolvedBy, x.resolvedAt, x.updatedAt))
                         .update((st, Some(cropId), Some(req.note), Some(session.userRoleId), Some(now()), now()))
             _      <- audit.action(session, "TASK_RESOLVE", "inspection_task", Some(t.id),
                         Json.obj("crop" -> Json.fromString(req.cropCode), "note" -> Json.fromString(req.note)))
           } yield ())
    } yield true

  override def assignees(session: CSSession, villageId: Option[UUID]): Task[List[Assignee]] =
    scope.villageIds(session).flatMap { mine =>
      val villages = villageId.filter(mine.contains).map(Set(_)).getOrElse(mine)
      db.run(
        for {
          officers <- (for {
                        u <- Tables.UserRole if u.active && ScopeRepository.villageIdsOf(u.id).filter(_ inSet villages).exists
                        g <- Tables.DictPermissionGroup if g.id === u.dictPermissionGroupId && g.code === "CS_FIELD_OFFICER"
                        p <- Tables.Person if p.id === u.personId
                      } yield (u.id, p.fullName, p.fullNameTe)).sortBy(_._2).result
          open     <- Tables.InspectionTask.filter(t => t.resolvedAt.isEmpty && t.assignedTo.inSet(officers.map(_._1)))
                        .groupBy(_.assignedTo).map { case (a, g) => (a, g.length) }.result
                        .map(_.collect { case (Some(a), n) => a -> n }.toMap)
        } yield officers.toList.map { case (id, n, nt) => Assignee(id, n, nt, open.getOrElse(id, 0)) },
      )
    }

  // ------------------------------------------------------------------ stress alerts

  private def stressQuery =
    for {
      a  <- Tables.CropStressAlert
      p  <- Tables.VLandParcel if p.id === a.parcelId
      st <- Tables.DictAlertStatus if st.id === a.dictAlertStatusId
    } yield (a, p, st.code)

  private def stressDto(a: Tables.CropStressAlertRow, p: Tables.VLandParcelRow, status: String) =
    StressAlertDto(
      a.id, a.parcelId, p.surveyNumber.getOrElse(""), p.subdivision.getOrElse(""), p.villageName.getOrElse(""), a.metric,
      a.observedValue, a.expectedValue, a.zScore, a.comparisonBasis, status, a.taskId, a.isIllustrative, a.createdAt.instant,
      villageNameTe = p.villageNameTe,
    )

  override def stressList(session: CSSession, q: StressQuery): Task[List[StressAlertDto]] =
    scope.villageIds(session).flatMap { villages =>
      db.run(
        stressQuery.filter(r => r._1.seasonId === q.seasonId && (r._2.villageId inSet villages))
          .filterOpt(q.statusCode)(_._3 === _)
          .sortBy(_._1.zScore)
          .result,
      ).map(_.map(stressDto.tupled).toList)
    }

  override def stressForParcel(parcelId: UUID, seasonId: UUID): Task[List[StressAlertDto]] =
    db.run(stressQuery.filter(r => r._1.parcelId === parcelId && r._1.seasonId === seasonId).sortBy(_._1.createdAt.desc).result)
      .map(_.map(stressDto.tupled).toList)

  private def alertRow(id: UUID): Task[Tables.CropStressAlertRow] =
    db.run(Tables.CropStressAlert.filter(_.id === id).result.headOption).someOrFail(CSError.NotFound("Stress alert"))

  override def stressAssign(session: CSSession, req: StressAssignReq): Task[UUID] =
    for {
      a      <- alertRow(req.alertId)
      _      <- scope.requireParcelAccess(session, a.parcelId)
      _      <- requireAssignee(session, req.assigneeId, a.parcelId)
      taskId <- db.tx(for {
                  created <- TaskRepository.openTask(a.parcelId, a.seasonId, "STRESS_ALERT", None, None, Some(req.assigneeId),
                               Some(session.userRoleId), 2, req.dueDate)
                  taskId  <- created match {
                               case Some(id) => DBIO.successful(id)
                               case None     => DBIO.failed(CSError.Conflict("An open stress inspection already exists for this parcel"))
                             }
                  st      <- Dict.id(Dict.AlertStatus, "INSPECTION_ASSIGNED")
                  _       <- Tables.CropStressAlert.filter(_.id === a.id).map(x => (x.dictAlertStatusId, x.taskId)).update((st, Some(taskId)))
                  _       <- audit.action(session, "STRESS_ASSIGN", "crop_stress_alert", Some(a.id), Json.fromString(taskId.toString))
                } yield taskId)
    } yield taskId

  override def stressDismiss(session: CSSession, req: StressDismissReq): Task[Boolean] =
    for {
      a <- alertRow(req.alertId)
      _ <- scope.requireParcelAccess(session, a.parcelId)
      _ <- ZIO.fail(CSError.Validation("A reason is required", Some("note"))).when(req.note.isBlank)
      _ <- db.tx(for {
             st <- Dict.id(Dict.AlertStatus, "DISMISSED")
             _  <- Tables.CropStressAlert.filter(_.id === a.id).map(_.dictAlertStatusId).update(st)
             _  <- audit.action(session, "STRESS_DISMISS", "crop_stress_alert", Some(a.id), Json.fromString(req.note))
           } yield ())
    } yield true

  // ---------------------------------------------------------------- area-wide drops (crop_area_alert)
  override def areaStressList(session: CSSession, q: StressQuery): Task[List[AreaStressAlertDto]] =
    scope.villageIds(session).flatMap { villages =>
      val at = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(java.time.ZoneId.systemDefault())
      db.run(
        Tables.CropAreaAlert.filter(a => a.seasonId === q.seasonId && a.villageId.inSet(villages))
          .join(Tables.Village).on(_.villageId === _.id)
          .join(Tables.Mandal).on(_._2.mandalId === _.id)
          .join(Tables.DictCrop).on(_._1._1.dictCropId === _.id)
          .join(Tables.DictAlertStatus).on(_._1._1._1.dictAlertStatusId === _.id)
          .joinLeft(Tables.UserRole).on(_._1._1._1._1.actionedBy === _.id)
          .filterOpt(q.statusCode) { case ((((((_, _), _), _), st), _), code) => st.code === code }
          .sortBy { case (((((a, v), _), c), _), _) => (a.observedOn.desc, v.name, c.code) }
          .map { case (((((a, v), m), c), st), u) => (a, v.name, m.name, c.code, st.code, u.map(_.username)) }
          .result,
      ).map(_.toList.map { case (a, villageName, mandalName, crop, status, by) =>
        AreaStressAlertDto(
          id = a.id, villageId = a.villageId, villageName = villageName, mandalName = mandalName, cropCode = crop,
          observedOn = a.observedOn.toString, fieldsSeen = a.fieldsSeen, fieldsDropped = a.fieldsDropped,
          medianBefore = a.medianBefore, medianNow = a.medianNow, comparisonBasis = a.comparisonBasis, statusCode = status,
          note = a.note, actionedBy = by, actionedAt = a.actionedAt.map(t => at.format(t.toInstant)),
        )
      })
    }

  override def areaStressAction(session: CSSession, req: AreaStressActionReq): Task[Boolean] =
    for {
      code    <- req.action match {
                   case "NOTED"     => ZIO.succeed("CONFIRMED_ISSUE")
                   case "DISMISSED" => ZIO.succeed("DISMISSED")
                   case other       => ZIO.fail(CSError.Validation(s"Unknown action '$other'", Some("action")))
                 }
      _       <- ZIO.fail(CSError.Validation("Say what was found or why it is dismissed", Some("note"))).when(req.note.isBlank)
      village <- db.run(Tables.CropAreaAlert.filter(_.id === req.alertId).map(_.villageId).result.headOption)
                   .someOrFail(CSError.NotFound("Area alert"))
      _       <- scope.requireVillageAccess(session, village)
      _       <- db.tx(for {
                   st <- Dict.id(Dict.AlertStatus, code)
                   note = req.note.trim.take(500)
                   _  <- Tables.CropAreaAlert.filter(_.id === req.alertId).map(a => (a.dictAlertStatusId, a.note, a.actionedBy, a.actionedAt))
                           .update((st, Some(note), Some(session.userRoleId), Some(now())))
                   _  <- audit.action(session, s"AREA_STRESS_$code", "crop_area_alert", Some(req.alertId), Json.fromString(note))
                 } yield ())
    } yield true
}
