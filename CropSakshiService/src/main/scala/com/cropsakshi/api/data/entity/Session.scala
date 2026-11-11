package com.cropsakshi.api.data.entity

import java.time.Instant
import java.util.UUID

/** Authenticated principal for a request. Permissions are loaded once per request at validation. */
final case class CSSession(
  sessionId: UUID,
  userRoleId: UUID,
  personId: UUID,
  username: String,
  fullName: String,
  groupCode: String,
  farmerId: Option[UUID],
  language: String,
  permissions: Set[String],
) {
  def has(code: String): Boolean = permissions.contains(code)
  def isFarmer: Boolean          = groupCode == "CS_FARMER"
}

final case class LoginRequest(username: String, password: String)
final case class OtpRequest(phone: String)
final case class OtpVerifyRequest(phone: String, code: String)
final case class RefreshRequest(refreshToken: String)
final case class OtpRequested(phone: String, expiresInSeconds: Int, devHint: Option[String])

final case class UserPermissionInfo(
  userRoleId: UUID,
  personId: UUID,
  username: String,
  fullName: String,
  fullNameTe: Option[String],
  groupCode: String,
  groupName: String,
  farmerId: Option[UUID],
  language: String,
  permissions: List[String],
  sessionToken: String,
  refreshToken: String,
  sessionExpires: Instant,
  refreshExpires: Instant,
)
