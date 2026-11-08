package com.cropsakshi.api.data.entity

import com.cropsakshi.api.table.Tables
import io.circe.generic.JsonCodec

import java.time.{ LocalDate, LocalDateTime }
import java.util.UUID

@JsonCodec case class PermissionGroupFilter(
  code: Option[String],
  description: Option[String],
  displayName: Option[String],
)

@JsonCodec case class AssignPermissionToPermissionGroup(
  permissionId: UUID,
  permissionGroupId: UUID,
  startDate: Option[LocalDate],
  endDate: Option[LocalDate],
)

@JsonCodec case class AssignPermissionToUsers(
  permissionGroupId: UUID,
  userRoleId: UUID,
)

@JsonCodec case class RemovePermissionFromPermissionGroup(
  permissionGroupId: UUID,
  permissionId: UUID,
)

@JsonCodec case class GetPermissions(
  code: Option[String],
  description: Option[String],
  displayName: Option[String],
)

@JsonCodec case class CreatePermissionGroupReq(
  code: String,
  description: String,
  displayName: String,
)

@JsonCodec case class UpdatePermissionGroupReq(
  id: UUID,
  description: String,
  displayName: String,
  active: Boolean,
)

@JsonCodec case class Permission(
  userRoleId: UUID,
  permissionGroupId: UUID,
  permissionGroupCode: String,
  permissionGroupDescription: String,
  permissionGroupDisplayName: String,
  permissionId: UUID,
  permissionCode: String,
  permissionDescription: String,
  permissionDisplayName: String,
)

@JsonCodec
case class Permissions(
  id: UUID,
  code: String,
  displayName: String,
  description: String,
)

@JsonCodec
case class PermissionGroup(
  id: UUID,
  code: String,
  displayName: String,
  description: String,
  permissions: List[Permissions],
)

object PermissionGroup {

  def applyRow(
    group: Tables.DictPermissionGroupRow,
    per: List[Tables.DictPermissionRow],
  ): PermissionGroup =
    PermissionGroup(
      id = group.id,
      code = group.code,
      displayName = group.displayName,
      description = group.description,
      permissions = per.map(r => {
        Permissions(
          id = r.id,
          code = r.code,
          displayName = r.displayName,
          description = r.description,
        )
      }),
    )
}

@JsonCodec case class UserPermissionInfo(
  id: UUID,
  userRoleId: UUID,
  userRole: UserRole,
  sessionToken: SessionToken,
  refreshToken: RefreshToken,
  sessionExpires: LocalDateTime,
  refreshExpires: LocalDateTime,
  valid: Boolean,
  permissionGroup: Option[PermissionGroup],
  permissionInfo: Seq[Permission],
  tenantId: UUID,
  society: Society,
  passwordExpiresIn: Option[Long] = None,
) extends Entity

object UserPermissionInfo {

  def applyUserPermissionInfo(
    rows: Seq[(
      Tables.DictPermissionGroupRow,
      Tables.PermissionGroupHasPermissionRow,
      Tables.DictPermissionRow,
    )],
    userRoleSessionRow: Tables.UserRoleSessionRow,
    user: UserRole,
    tenantId: UUID,
    society: Society,
  ): UserPermissionInfo =
    UserPermissionInfo(
      userRoleSessionRow.id,
      userRoleSessionRow.userRoleId,
      user,
      SessionToken(userRoleSessionRow.sessionToken),
      RefreshToken(userRoleSessionRow.refreshToken),
      userRoleSessionRow.sessionExpires.toLocalDateTime,
      userRoleSessionRow.refreshExpires.toLocalDateTime,
      userRoleSessionRow.valid.get,
      if (rows.nonEmpty)
        Option(PermissionGroup(
          id = rows.head._1.id,
          code = rows.head._1.code,
          description = rows.head._1.description,
          displayName = rows.head._1.displayName,
          permissions = List.empty,
        ))
      else None,
      rows.map(row => {
        Permission(
          userRoleId = userRoleSessionRow.userRoleId,
          permissionGroupId = row._1.id,
          permissionGroupCode = row._1.code,
          permissionGroupDescription = row._1.description,
          permissionGroupDisplayName = row._1.displayName,
          permissionId = row._3.id,
          permissionCode = row._3.code,
          permissionDescription = row._3.description,
          permissionDisplayName = row._3.displayName,
        )
      }),
      society = society,
      tenantId = tenantId,
    )
}
