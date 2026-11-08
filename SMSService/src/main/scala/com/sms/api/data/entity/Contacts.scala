package com.sms.api.data.entity

import com.sms.api.table.Tables
import io.circe.generic.JsonCodec
import io.circe.generic.extras.{ Configuration, ConfiguredJsonCodec }

import java.util.UUID

@ConfiguredJsonCodec sealed trait ContactsTo

@JsonCodec
case class PersonContact(
  person: UUID,
) extends ContactsTo

@JsonCodec
case class SocietyContact(
  society: UUID,
) extends ContactsTo

object ContactsTo {
  implicit val config: Configuration = Configuration.default.withDiscriminator("type")

}

@JsonCodec
case class GetContactAddressContactToId(
  id: ContactsTo,
)

@JsonCodec
case class GetContactPhoneByUserRoleId(
  id: ContactsTo,
)

@JsonCodec
case class GetContactEmailByUserRoleId(
  id: ContactsTo,
)

@JsonCodec
case class DeleteContactAddressReq(
  contactsTo: ContactsTo,
  id: UUID,
)

@JsonCodec
case class DeleteContactPhoneReq(
  contactsTo: ContactsTo,
  id: UUID,
)

@JsonCodec
case class DeleteContactEmailReq(
  contactsTo: ContactsTo,
  id: UUID,
)

@JsonCodec
case class AddContactAddressReq(
  contactsTo: ContactsTo,
  dictAddressTypeId: UUID,
  street1: Option[String],
  street2: Option[String],
  city: Option[String],
  zipCode: Option[String],
  stateId: Option[UUID],
  countryId: Option[UUID],
  isPrimary: Boolean,
)

@JsonCodec
case class UpdateContactAddressReq(
  id: UUID,
  contactsTo: ContactsTo,
  dictAddressTypeId: UUID,
  street1: Option[String],
  street2: Option[String],
  city: Option[String],
  zipCode: Option[String],
  stateId: Option[UUID],
  countryId: Option[UUID],
  isPrimary: Boolean,
)

@JsonCodec
case class AddContactEmailReq(
  contactsTo: ContactsTo,
  dictEmailTypeId: UUID,
  email: String,
  isPrimary: Boolean,
)

@JsonCodec
case class AddContactPhoneReq(
  contactsTo: ContactsTo,
  dictPhoneTypeId: UUID,
  phone: String,
  isPrimary: Boolean,
)

@JsonCodec
case class UpdateContactPhoneReq(
  id: UUID,
  contactsTo: ContactsTo,
  dictPhoneTypeId: UUID,
  phone: String,
  isPrimary: Boolean,
)

@JsonCodec
case class UpdateContactEmailReq(
  id: UUID,
  contactsTo: ContactsTo,
  dictEmailTypeId: UUID,
  email: String,
  isPrimary: Boolean,
)

@JsonCodec
case class ContactsAddressData(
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

object ContactsAddressData {

  def applyWithRow(row: Tables.VUserRoleHasContactAddressRow): ContactsAddressData =
    ContactsAddressData(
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

  def applyWithRow(row: Tables.VSocietyHasContactAddressRow): ContactsAddressData =
    ContactsAddressData(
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
case class ContactPhoneData(
  phoneId: Option[UUID],
  phone: Option[String],
  isPrimary: Option[Boolean],
  dictPhoneTypeId: Option[UUID],
  dictPhoneTypeCode: Option[String],
  dictPhoneTypeDescription: Option[String],
  dictPhoneTypeDisplayName: Option[String],
)

object ContactPhoneData {

  def applyRow(row: Tables.VUserRoleHasContactPhoneRow): ContactPhoneData =
    ContactPhoneData(
      phoneId = row.phoneId,
      phone = row.phone,
      isPrimary = row.isPrimary,
      dictPhoneTypeId = row.dictPhoneTypeId,
      dictPhoneTypeCode = row.dictPhoneTypeCode,
      dictPhoneTypeDescription = row.dictPhoneTypeDescription,
      dictPhoneTypeDisplayName = row.dictPhoneTypeDisplayName,
    )

  def applyRow(row: Tables.VSocietyHasContactPhoneRow): ContactPhoneData =
    ContactPhoneData(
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
case class ContactEmailData(
  emailId: Option[UUID],
  email: Option[String],
  isPrimary: Option[Boolean],
  dictEmailTypeId: Option[UUID],
  dictEmailTypeCode: Option[String],
  dictEmailTypeDescription: Option[String],
  dictEmailTypeDisplayName: Option[String],
)

object ContactEmailData {

  def applyRow(row: Tables.VUserRoleHasContactEmailRow): ContactEmailData = {
    ContactEmailData(
      emailId = row.emailId,
      email = row.email,
      isPrimary = row.isPrimary,
      dictEmailTypeId = row.dictEmailTypeId,
      dictEmailTypeCode = row.dictEmailTypeCode,
      dictEmailTypeDescription = row.dictEmailTypeDescription,
      dictEmailTypeDisplayName = row.dictEmailTypeDisplayName,
    )
  }

  def applyRow(row: Tables.VSocietyHasContactEmailRow): ContactEmailData = {
    ContactEmailData(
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
