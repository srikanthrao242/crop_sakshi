package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.time.LocalDateTime
import java.util.UUID

@JsonCodec
case class UserTask(
  id: UUID,
  typeOfWork: UUID,
  displayName: String,
  description: String,
  dictWorkDuration: UUID,
  blockId: UUID,
  active: Option[Boolean],
  createdAt: LocalDateTime,
)

@JsonCodec
case class VUserTask(
  id: Option[UUID],
  taskId: Option[UUID],
  userId: Option[UUID],
  startDate: Option[LocalDateTime],
  endDate: Option[LocalDateTime],
  dictWorkStatusId: Option[UUID],
  dictWorkStatusDisplayName: Option[String],
  dictWorkStatusDescripton: Option[String],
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
  assignedUserId: Option[UUID],
  assignedUser: Option[String],
  approverUser: Option[String],
  approverUserId: Option[UUID],
  workApprovalStatusId: Option[UUID],
  workApprovalStatusDisplayName: Option[String],
  workApprovalStatusDescription: Option[String],
  taskTrackingId: Option[UUID],
)

object VUserTask {

  def applyRow(row: Tables.VUserTasksRow): VUserTask =
    VUserTask(
      id = row.id,
      taskId = row.taskId,
      userId = row.userId,
      startDate = MiscHelper.timestampToLocalDateTime(row.startDate),
      endDate = MiscHelper.timestampToLocalDateTime(row.startDate),
      dictWorkStatusId = row.dictWorkStatusId,
      dictWorkStatusDisplayName = row.dictWorkStatusDisplayName,
      dictWorkStatusDescripton = row.dictWorkStatusDescription,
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
      assignedUserId = row.assignedUserId,
      approverUser = row.approverUser,
      approverUserId = row.approverUserId,
      workApprovalStatusId = row.workApprovalStatusId,
      workApprovalStatusDisplayName = row.workApprovalStatusDisplayName,
      workApprovalStatusDescription = row.workApprovalStatusDescription,
      taskTrackingId = row.taskTrackingId,
    )
}

object UserTask {

  def applyRow(row: Tables.UserTaskRow): UserTask =
    UserTask(
      id = row.id,
      typeOfWork = row.typeOfWork,
      displayName = row.displayName,
      description = row.description,
      dictWorkDuration = row.dictWorkDuration,
      blockId = row.blockId,
      active = row.active,
      createdAt = MiscHelper.timestampToLocalDateTime(row.createdAt),
    )
}

@JsonCodec
case class AddUserTask(
  typeOfWork: UUID,
  displayName: String,
  description: String,
  dictWorkDuration: UUID,
  societyId: Option[UUID],
  blockId: UUID,
  active: Boolean,
)

@JsonCodec
case class UpdateUserTask(
  id: UUID,
  typeOfWork: UUID,
  displayName: String,
  description: String,
  dictWorkDuration: UUID,
  blockId: UUID,
  active: Boolean,
)

@JsonCodec
case class DeleteUserTask(
  id: UUID,
)

@JsonCodec
case class GetUserTask(
  id: UUID,
  societyId: UUID,
  blockId: UUID,
)

@JsonCodec
case class GetUserTasks(
  blockId: Option[UUID],
)

@JsonCodec
case class UserTasksFilter(
  displayName: Option[String],
  description: Option[String],
)

@JsonCodec
case class AssignUserTaskReq(
  taskId: UUID,
  userId: UUID,
  startDate: LocalDateTime,
  endDate: LocalDateTime,
  approvedBy: UUID,
  blockId: UUID,
)

@JsonCodec
case class UpdateUserTaskAssignmentReq(
  id: UUID,
  taskId: UUID,
  userId: UUID,
  startDate: LocalDateTime,
  endDate: LocalDateTime,
  dictWorkStatusId: UUID,
  approvedBy: UUID,
  blockId: UUID,
  active: Boolean,
)

@JsonCodec
case class UpdateUserTaskTrackingStatusReq(
  taskId: UUID,
  dictWorkApprovalStatus: UUID,
)
