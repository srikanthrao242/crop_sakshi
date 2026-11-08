package com.cropsakshi.api.data.request

import io.circe.Json
import io.circe.generic.JsonCodec

import java.time.LocalDate
import java.util.UUID

@JsonCodec final case class SimpleRequest[A](payload: A)

@JsonCodec final case class ChangePasswordRequest(password: String, token: String)

@JsonCodec final case class ChangePasswordByUsernameRequest(
  password: String,
  username: Option[String],
  token: String,
)

@JsonCodec final case class RefreshTokenRequest(token: String, tenantId: UUID)

@JsonCodec final case class ValidateTokenRequest(token: String)

@JsonCodec final case class UserRoleIdRequest(userRoleId: UUID)

@JsonCodec final case class GetUsersRequest(activeOnly: Option[Boolean], searchAll: Option[String])

@JsonCodec final case class CheckUserByUsernameRequest(username: String)

@JsonCodec final case class SessionValidationRequest(token: String, tenantID: UUID)
@JsonCodec final case class PasswordTokenRequest(username: String)
@JsonCodec final case class PasswordResetRequest(userRoleId: UUID, password: String)
@JsonCodec final case class RefreshValidationRequest(token: String, tenantID: UUID)
