package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.time.LocalDateTime
import java.util.UUID

@JsonCodec
case class GetAllSocietyReq(code: Option[String], id: Option[UUID])

@JsonCodec
case class SearchSocietyFilter(code: Option[String], id: Option[UUID], title: Option[String])

@JsonCodec
case class GetAllSocietyByUserIdReq(id: UUID)

@JsonCodec
case class Society(
  id: Option[UUID],
  title: Option[String],
  dateOfRegistration: Option[LocalDateTime],
  active: Option[Boolean],
  contactAddressId: Option[UUID],
  street1: Option[String],
  street2: Option[String],
  city: Option[String],
  zipCode: Option[String],
  stateId: Option[UUID],
  stateCode: Option[String],
  stateDisplayName: Option[String],
  countryId: Option[UUID],
  countryCode: Option[String],
  countryDisplayName: Option[String],
  emailId: Option[UUID],
  email: Option[String],
  phoneId: Option[UUID],
  phone: Option[String],
)

@JsonCodec
case class AddSocietyContactsAddress(
  dictAddressTypeId: UUID,
  street1: Option[String],
  street2: Option[String],
  city: String,
  zipCode: String,
  stateId: UUID,
  countryId: UUID,
  isPrimary: Boolean,
)

@JsonCodec
case class SocietyContactsAddress(
  societyId: Option[UUID],
  contactAddressId: Option[UUID],
  dictAddressTypeId: Option[UUID],
  dictAddressTypeCode: Option[String],
  dictAddressTypeDisplayName: Option[String],
  street1: Option[String],
  street2: Option[String],
  city: Option[String],
  zipCode: Option[String],
  stateId: Option[UUID],
  stateCode: Option[String],
  stateDisplayName: Option[String],
  countryId: Option[UUID],
  countryCode: Option[String],
  countryDisplayName: Option[String],
  isPrimary: Option[Boolean],
)

object SocietyContactsAddress {

  def applyWithRow(row: Tables.VSocietyHasContactAddressRow): SocietyContactsAddress =
    SocietyContactsAddress(
      societyId = row.societyId,
      contactAddressId = row.contactAddresId,
      dictAddressTypeId = row.dictAddressTypeId,
      dictAddressTypeCode = row.dictAddressTypeCode,
      dictAddressTypeDisplayName = row.dictAddressTypeDisplayName,
      street1 = row.street1,
      street2 = row.street2,
      city = row.city,
      zipCode = row.zipCode,
      stateId = row.stateId,
      stateCode = row.stateCode,
      stateDisplayName = row.stateDisplayName,
      countryId = row.countryId,
      countryCode = row.countryCode,
      countryDisplayName = row.countryDisplayName,
      isPrimary = row.isPrimary,
    )
}

@JsonCodec
case class AddSocietyContactPhone(
  phone: String,
  isPrimary: Boolean,
  dictPhoneTypeId: UUID,
)

@JsonCodec
case class SocietyContactPhone(
  societyId: Option[UUID],
  phoneId: Option[UUID],
  phone: Option[String],
  isPrimary: Option[Boolean],
  dictPhoneTypeId: Option[UUID],
  dictPhoneTypeCode: Option[String],
  dictPhoneTypeDescription: Option[String],
  dictPhoneTypeDisplayName: Option[String],
)

object SocietyContactPhone {

  def applyRow(row: Tables.VSocietyHasContactPhoneRow): SocietyContactPhone =
    SocietyContactPhone(
      societyId = row.societyId,
      phoneId = row.phoneId,
      phone = row.phone,
      isPrimary = row.isPrimary,
      dictPhoneTypeId = row.dictPhoneTypeId,
      dictPhoneTypeCode = row.dictPhoneTypeCode,
      dictPhoneTypeDescription = row.dictPhoneTypeDescription,
      dictPhoneTypeDisplayName = row.dictPhoneTypeDisplayName,
    )
}

@JsonCodec
case class AddSocietyContactEmail(
  email: String,
  isPrimary: Boolean,
  dictEmailTypeId: UUID,
)

@JsonCodec
case class RemoveAddressEmailPhoneReq(
  id: UUID,
)

@JsonCodec
case class SocietyContactEmail(
  societyId: Option[UUID],
  emailId: Option[UUID],
  email: Option[String],
  isPrimary: Option[Boolean],
  dictEmailTypeId: Option[UUID],
  dictEmailTypeCode: Option[String],
  dictEmailTypeDescription: Option[String],
  dictEmailTypeDisplayName: Option[String],
)

object SocietyContactEmail {

  def applyRow(row: Tables.VSocietyHasContactEmailRow): SocietyContactEmail = {
    SocietyContactEmail(
      societyId = row.societyId,
      emailId = row.emailId,
      email = row.email,
      isPrimary = row.isPrimary,
      dictEmailTypeId = row.dictEmailTypeId,
      dictEmailTypeCode = row.dictEmailTypeCode,
      dictEmailTypeDescription = row.dictEmailTypeDescription,
      dictEmailTypeDisplayName = row.dictEmailTypeDisplayName,
    )
  }
}

@JsonCodec
case class SocietyData(
  id: Option[UUID],
  title: Option[String],
  dateOfRegistration: Option[LocalDateTime],
  active: Option[Boolean],
  contactAddress: Seq[SocietyContactsAddress],
  contactEmail: Seq[SocietyContactEmail],
  contactPhone: Seq[SocietyContactPhone],
)

object SocietyData {

  def apply(
    societyRow: Tables.SocietyRow,
    contactAddress: Seq[Tables.VSocietyHasContactAddressRow],
    contactEmail: Seq[Tables.VSocietyHasContactEmailRow],
    contactPhone: Seq[Tables.VSocietyHasContactPhoneRow],
  ): SocietyData = {
    SocietyData(
      id = Some(societyRow.id),
      title = Some(societyRow.title),
      dateOfRegistration = Some(MiscHelper.timestampToLocalDateTime(societyRow.dateOfRegistration)),
      active = Some(societyRow.active),
      contactAddress = contactAddress.map(SocietyContactsAddress.applyWithRow),
      contactEmail = contactEmail.map(SocietyContactEmail.applyRow),
      contactPhone = contactPhone.map(SocietyContactPhone.applyRow),
    )
  }
}

@JsonCodec
case class AddSocietyData(
  title: String,
  dateOfRegistration: LocalDateTime,
  active: Boolean,
  contactAddress: Seq[AddSocietyContactsAddress],
  contactEmail: Seq[AddSocietyContactEmail],
  contactPhone: Seq[AddSocietyContactPhone],
)

@JsonCodec
case class UpdateSocietyData(
  id: UUID,
  title: String,
  dateOfRegistration: LocalDateTime,
  active: Boolean,
)

@JsonCodec
case class ValidateSocietyToken(id: UUID, tenantId: UUID)

@JsonCodec
case class AddSocietyRequest(
  title: String,
  street1: Option[String],
  street2: Option[String],
  city: Option[String],
  zipCode: Option[String],
  stateId: Option[UUID],
  countryId: Option[UUID],
  phone: String,
  email: String,
)

@JsonCodec
case class UpdateSocietyRequest(
  id: UUID,
  contactAddressId: UUID,
  title: String,
  street1: String,
  street2: Option[String],
  city: Option[String],
  zipCode: Option[String],
  stateId: Option[UUID],
  countryId: Option[UUID],
  phoneId: Option[UUID],
  phone: Option[String],
  emailId: Option[UUID],
  email: Option[String],
  active: Boolean,
)

@JsonCodec
case class AddSocietySubscriptions(
  societyId: UUID,
  subscriptionId: UUID,
  distribute: Option[Boolean] = Some(false),
)

@JsonCodec
case class GetSocietySubscriptions(
  societyId: UUID,
  subscriptionId: Option[UUID],
)

@JsonCodec
case class DeleteSocietySubscriptions(
  societyId: UUID,
  subscriptionId: UUID,
)

object Society {

  def applyWithRow(row: Tables.VSocietyRow): Society =
    Society(
      id = row.id,
      title = row.title,
      dateOfRegistration = MiscHelper.timestampToLocalDateTime(row.dateOfRegistration),
      active = row.active,
      contactAddressId = row.contactAddresId,
      street1 = row.street1,
      street2 = row.street2,
      city = row.city,
      zipCode = row.zipCode,
      stateId = row.stateId,
      stateCode = row.stateCode,
      stateDisplayName = row.stateDisplayName,
      countryId = row.countryId,
      countryCode = row.countryCode,
      countryDisplayName = row.countryDisplayName,
      emailId = row.emailId,
      email = row.email,
      phoneId = row.phoneId,
      phone = row.phone,
    )
}
