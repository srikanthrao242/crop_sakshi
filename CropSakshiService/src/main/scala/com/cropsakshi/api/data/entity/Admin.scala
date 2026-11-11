package com.cropsakshi.api.data.entity

import io.circe.Json

import java.time.Instant
import java.util.UUID

final case class PermissionGroup(id: UUID, code: String, displayName: String, displayNameTe: Option[String], description: String)
final case class PermissionInfo(id: UUID, code: String, displayName: String, description: String)
final case class GroupPermissionChange(groupId: UUID, permissionId: UUID)

final case class AuditEntry(
  id: UUID,
  occurredAt: Instant,
  actorId: Option[UUID],
  actorUsername: Option[String],
  actorName: Option[String],
  action: String,
  entity: String,
  entityId: Option[UUID],
  detail: Option[Json],
)
final case class AuditFilter(entity: Option[String], entityId: Option[UUID])
