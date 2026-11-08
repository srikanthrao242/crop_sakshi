package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.time.LocalDateTime
import java.util.UUID

@JsonCodec
case class TaskAssignment(
  id: Option[UUID],
  taskId: Option[UUID],
  userId: Option[UUID],
  startDate: Option[LocalDateTime],
  endDate: Option[LocalDateTime],
  dictWorkStatusId: Option[UUID],
  approvedBy: Option[UUID],
  blockId: Option[UUID],
  active: Option[Boolean],
  createdAt: Option[LocalDateTime],
  displayName: Option[String],
  description: Option[String],
  workTypeId: Option[UUID],
  workTypeDisplayName: Option[String],
  workTypeDescription: Option[String],
  workDurationId: Option[UUID],
  workDurationDisplayName: Option[String],
  workDurationDescription: Option[String],
  assignedUser: Option[String],
  approveUser: Option[String],
)

object TaskAssignment {

  def apply(row: Tables.VUserTasksRow): TaskAssignment = TaskAssignment(
    id = row.id,
    taskId = row.taskId,
    userId = row.userId,
    startDate = MiscHelper.timestampToLocalDateTime(row.startDate),
    endDate = MiscHelper.timestampToLocalDateTime(row.endDate),
    dictWorkStatusId = row.dictWorkStatusId,
    approvedBy = row.approvedBy,
    blockId = row.blockId,
    active = row.active,
    createdAt = MiscHelper.timestampToLocalDateTime(row.createdAt),
    displayName = row.displayName,
    description = row.description,
    workTypeId = row.workTypeId,
    workTypeDisplayName = row.workTypeDisplayName,
    workTypeDescription = row.workTypeDescription,
    workDurationId = row.workDurationId,
    workDurationDisplayName = row.workDurationDisplayName,
    workDurationDescription = row.workDurationDescription,
    assignedUser = row.assignedUser,
    approveUser = row.approverUser,
  )
}

@JsonCodec
case class CreateTaskAssignmentReq(
  taskId: UUID,
  userId: UUID,
  startDate: LocalDateTime,
  endDate: Option[LocalDateTime],
  dictWorkStatusId: UUID,
  approvedBy: UUID,
  blockId: UUID,
  active: Option[Boolean],
)

@JsonCodec
case class UpdateTaskAssignmentReq(
  id: UUID,
  taskId: UUID,
  userId: UUID,
  startDate: LocalDateTime,
  endDate: Option[LocalDateTime],
  dictWorkStatusId: UUID,
  approvedBy: UUID,
  blockId: UUID,
  active: Option[Boolean],
)

@JsonCodec
case class DeleteTaskAssignmentReq(
  id: UUID,
)

@JsonCodec
case class GetAllTaskAssignmentReq(
  blockId: UUID,
)

@JsonCodec
case class GetTaskAssignmentReq(
  blockId: Option[UUID],
  id: UUID,
)

@JsonCodec
case class GetTaskAssignmentByTaskIdReq(
  blockId: Option[UUID],
  taskId: UUID,
)

@JsonCodec
case class GetTaskAssignmentReqFilter(
  taskDisplayName: Option[String],
  taskDescription: Option[String],
  workTypeDisplayName: Option[String],
  workTypeDescription: Option[String],
  workDurationDisplayName: Option[String],
  workDurationDescription: Option[String],
)
