package com.cropsakshi.api.data.entity

import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.time.LocalDate
import java.util.UUID

@JsonCodec case class CreateUserRequest(
  token: UUID,
  firstName: Option[String],
  lastName: Option[String],
  middleName: Option[String],
  dateOfBirth: Option[LocalDate],
  dictPermissionGroupId: Option[UUID],
  email: String,
  phone: String,
  username: String,
  secure: String,
  active: Option[Boolean] = Some(true),
)

@JsonCodec case class CreateUserRequestByAdmin(
  token: UUID,
  firstName: Option[String],
  lastName: Option[String],
  middleName: Option[String],
  username: String,
  password: String,
)

@JsonCodec case class UpdateUserRequest(
  userRoleId: UUID,
  personId: UUID,
  firstName: Option[String],
  title: Option[String],
  lastName: Option[String],
  middleName: Option[String],
  dateOfBirth: Option[LocalDate],
  dictGenderId: Option[UUID],
  dictEducationLevelId: Option[UUID],
  dictMaritalStatusId: Option[UUID],
  dictEthnicityId: Option[UUID],
  dictRaceId: Option[UUID],
  secure: Option[String],
)

@JsonCodec case class UpdateUserPermissionReq(
  userRoleId: UUID,
  personId: UUID,
  dictPermissionGroupId: Option[UUID],
  isActive: Option[Boolean],
)

@JsonCodec case class GetUserPermissionReq(
  userRoleId: UUID,
)

@JsonCodec case class PasswordValidation(password: String)

@JsonCodec case class LockUserRequest(
  username: Option[String],
  userRoleId: Option[UUID],
  tenantId: java.util.UUID,
  isLock: Boolean,
)

@JsonCodec case class UserStatusUpdateRequst(
  userRoleId: UUID,
  isActive: Boolean,
)

@JsonCodec case class GetByUserRoleIdReq(
  userRoleId: UUID,
)

@JsonCodec case class User(
  userRoleId: Option[UUID],
  personId: Option[UUID],
  username: Option[String],
  email: Option[String],
  phone: Option[String],
  active: Option[Boolean],
  title: Option[String],
  firstName: Option[String],
  middleName: Option[String],
  lastName: Option[String],
  credentials: Option[String] = None,
  suffix: Option[String],
  dictGenderId: Option[UUID],
  genderDisplayName: Option[String],
  genderDescription: Option[String],
  genderCode: Option[String],
  dictEducationLevelId: Option[UUID],
  educationLevelDisplayName: Option[String],
  educationLevelDescription: Option[String],
  educationLevelCode: Option[String],
  dictEthnicityId: Option[UUID],
  ethnicityDisplayName: Option[String],
  ethnicityDescription: Option[String],
  ethnicityCode: Option[String],
  dictRaceId: Option[UUID],
  raceDisplayName: Option[String],
  raceDescription: Option[String],
  raceCode: Option[String],
  dictMaritalStatusId: Option[UUID],
  maritalStatusDisplayName: Option[String],
  maritalStatusDescription: Option[String],
  maritalStatusCode: Option[String],
  dateOfBirth: Option[LocalDate],
  street1: Option[String],
  street2: Option[String],
  city: Option[String],
  dictStateId: Option[UUID],
  dictStateCode: Option[String],
  dictStateDisplayName: Option[String],
  zipCode: Option[String],
  dictCountryId: Option[UUID],
  dictCountryCode: Option[String],
  dictCountryDisplayName: Option[String],
  locked: Option[Boolean],
)

object User {

  def applyWithRow(row: Tables.VUserRow): User = {
    User(
      userRoleId = row.userRoleId,
      personId = row.personId,
      username = row.username,
      email = row.email,
      phone = row.phone,
      active = row.active,
      title = row.title,
      firstName = row.firstName,
      middleName = row.middleName,
      lastName = row.lastName,
      credentials = row.credentials,
      suffix = row.suffix,
      dictGenderId = row.dictGenderId,
      genderDisplayName = row.genderDisplayName,
      genderDescription = row.genderDescription,
      genderCode = row.genderCode,
      dictEducationLevelId = row.dictEducationLevelId,
      educationLevelDisplayName = row.educationLevelDisplayName,
      educationLevelDescription = row.educationLevelDescription,
      educationLevelCode = row.educationLevelCode,
      dictEthnicityId = row.dictEthnicityId,
      ethnicityDisplayName = row.ethnicityDisplayName,
      ethnicityDescription = row.ethnicityDescription,
      ethnicityCode = row.ethnicityCode,
      dictRaceId = row.dictRaceId,
      raceDisplayName = row.raceDisplayName,
      raceDescription = row.raceDescription,
      raceCode = row.raceCode,
      dictMaritalStatusId = row.dictMaritalStatusId,
      maritalStatusDisplayName = row.maritalStatusDisplayName,
      maritalStatusDescription = row.maritalStatusDescription,
      maritalStatusCode = row.maritalStatusCode,
      dateOfBirth = MiscHelper.sqlDateToLocalDate(row.dateOfBirth),
      street1 = row.street1,
      street2 = row.street2,
      city = row.city,
      dictStateId = row.dictStateId,
      dictStateCode = row.dictStateCode,
      dictStateDisplayName = row.dictStateDisplayName,
      zipCode = row.zipCode,
      dictCountryId = row.dictCountryId,
      dictCountryCode = row.dictCountryCode,
      dictCountryDisplayName = row.dictCountryDisplayName,
      locked = row.locked,
    )
  }
}

@JsonCodec
case class PersonImageReq(personId: UUID)

@JsonCodec
case class PersonImageUpdateReq(personId: UUID, img: String)

@JsonCodec
case class PersonImage(img: String)
