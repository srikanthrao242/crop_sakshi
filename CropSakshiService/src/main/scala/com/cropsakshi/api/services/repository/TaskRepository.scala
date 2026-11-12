package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PlainSql.{ given, * }
import slick.jdbc.GetResult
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
      names <- Tables.VUser.filter(_.id inSet userIds).map(u => (u.id, u.fullName)).result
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
          assignedToName = t.assignedTo.flatMap(nameMap.get).flatten,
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
      covered <- db.run(sql"SELECT count(*) FROM cs_user_village_ids(CAST(${assigneeId.toString} AS uuid)) WHERE village_id = CAST(${village.toString} AS uuid)".as[Int].head)
      _       <- ZIO.fail(CSError.Validation("Field officer is not assigned to this parcel's village", Some("assigneeId"))).when(covered == 0)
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
        sql"""SELECT u.id, p.full_name, p.full_name_te,
                     (SELECT count(*) FROM inspection_task t WHERE t.assigned_to = u.id AND t.resolved_at IS NULL)::int
              FROM user_role u
              JOIN person p ON p.id = u.person_id
              JOIN dict_permission_group g ON g.id = u.dict_permission_group_id
              WHERE g.code = 'CS_FIELD_OFFICER' AND u.active
                AND EXISTS (SELECT 1 FROM cs_user_village_ids(u.id) x
                            WHERE x.village_id = ANY(#${com.cropsakshi.api.services.persistence.PlainSql.uuidArray(villages)}))
              ORDER BY p.full_name""".as[(String, String, Option[String], Int)],
      ).map(_.map { case (id, n, nt, c) => Assignee(UUID.fromString(id), n, nt, c) }.toList)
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
  private given GetResult[AreaStressAlertDto] = GetResult { r =>
    AreaStressAlertDto(
      id = UUID.fromString(r.nextString()), villageId = UUID.fromString(r.nextString()), villageName = r.nextString(),
      mandalName = r.nextString(), cropCode = r.nextString(), observedOn = r.nextString(), fieldsSeen = r.nextInt(),
      fieldsDropped = r.nextInt(), medianBefore = r.nextBigDecimalOption(), medianNow = r.nextBigDecimalOption(),
      comparisonBasis = r.nextStringOption(), statusCode = r.nextString(), note = r.nextStringOption(),
      actionedBy = r.nextStringOption(), actionedAt = r.nextStringOption(),
    )
  }

  override def areaStressList(session: CSSession, q: StressQuery): Task[List[AreaStressAlertDto]] =
    scope.villageIds(session).flatMap { villages =>
      val status = q.statusCode.filter(_.matches("[A-Z_]{1,40}")).fold("TRUE")(c => s"st.code = '$c'")
      db.run(
        sql"""SELECT a.id, v.id, v.name, m.name, c.code, a.observed_on::text, a.fields_seen, a.fields_dropped, a.median_before,
                     a.median_now, a.comparison_basis, st.code, a.note, ur.username, to_char(a.actioned_at, 'YYYY-MM-DD HH24:MI')
              FROM crop_area_alert a
                       JOIN village v ON v.id = a.village_id
                       JOIN mandal m ON m.id = v.mandal_id
                       JOIN dict_crop c ON c.id = a.dict_crop_id
                       JOIN dict_alert_status st ON st.id = a.dict_alert_status_id
                       LEFT JOIN user_role ur ON ur.id = a.actioned_by
              WHERE a.season_id = ${q.seasonId} AND a.village_id = ANY(#${uuidArray(villages)}) AND #$status
              ORDER BY a.observed_on DESC, v.name, c.code""".as[AreaStressAlertDto],
      ).map(_.toList)
    }

  override def areaStressAction(session: CSSession, req: AreaStressActionReq): Task[Boolean] =
    for {
      code    <- req.action match {
                   case "NOTED"     => ZIO.succeed("CONFIRMED_ISSUE")
                   case "DISMISSED" => ZIO.succeed("DISMISSED")
                   case other       => ZIO.fail(CSError.Validation(s"Unknown action '$other'", Some("action")))
                 }
      _       <- ZIO.fail(CSError.Validation("Say what was found or why it is dismissed", Some("note"))).when(req.note.isBlank)
      village <- db.run(sql"SELECT village_id FROM crop_area_alert WHERE id = ${req.alertId}".as[UUID].headOption)
                   .someOrFail(CSError.NotFound("Area alert"))
      _       <- scope.requireVillageAccess(session, village)
      _       <- db.tx(for {
                   st <- Dict.id(Dict.AlertStatus, code)
                   note = req.note.trim.take(500)
                   _  <- sqlu"""UPDATE crop_area_alert SET dict_alert_status_id = $st, note = $note,
                                      actioned_by = ${session.userRoleId}, actioned_at = now() WHERE id = ${req.alertId}"""
                   _  <- audit.action(session, s"AREA_STRESS_$code", "crop_area_alert", Some(req.alertId), Json.fromString(note))
                 } yield ())
    } yield true
}
