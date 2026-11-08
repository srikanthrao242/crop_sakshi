package com.cropsakshi.api.data.entity

import com.cropsakshi.api.table.Tables
import io.circe.Codec
import io.circe.generic.semiauto.deriveCodec

import java.util.UUID

final case class UserRole(
  id: UUID,
  personId: UUID,
  username: String,
  secure: Option[String],
  dictPermissionGroupId: Option[UUID],
  active: Boolean,
) extends Entity {

  def withOutSecure(): UserRole =
    UserRole(
      this.id,
      this.personId,
      this.username,
      None,
      None,
      this.active,
    )
}

object UserRole {
  implicit val codec: Codec[UserRole] = deriveCodec

  def fromUserRoleRow(userRow: Tables.UsersRow, userRoleRow: Tables.UserRoleRow): UserRole =
    UserRole(
      userRoleRow.id,
      userRoleRow.personId,
      userRoleRow.username,
      userRow.secure,
      userRoleRow.dictPermissionGroupId,
      userRow.active.get,
    )
}
