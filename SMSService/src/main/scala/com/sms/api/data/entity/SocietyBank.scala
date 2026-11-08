package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.{ CryptoUtil, MiscHelper }
import io.circe.generic.JsonCodec

import java.time.LocalDateTime
import java.util.UUID

@JsonCodec
case class AddSocietyBankDetailsReq(
  accountHolderName: String,
  email: String,
  phoneNumber: String,
  bankName: String,
  accountNumber: String,
  ifsc: String,
)

@JsonCodec
case class GetSocietyBankDetailsReq(id: Option[UUID], bankName: Option[String])

@JsonCodec
case class UpdateSocietyBankDetailsReq(
  id: UUID,
  bankName: String,
  accountNumber: String,
  ifsc: String,
  active: Boolean,
)

@JsonCodec
case class SocietyBankDetails(
  id: UUID,
  bankName: String,
  accountNumber: String,
  ifsc: String,
  updatedBy: UUID,
  addedBy: UUID,
  updatedAt: LocalDateTime,
  createdAt: LocalDateTime,
)

object SocietyBankDetails {

  def applyRow(row: Tables.SocietyBankAccountRow) = SocietyBankDetails(
    id = row.id,
    bankName = row.bankName,
    accountNumber = CryptoUtil.decrypt(row.accountNumberEncrypted),
    ifsc = CryptoUtil.decrypt(row.ifscEncrypted),
    updatedBy = row.updatedBy,
    addedBy = row.addedBy,
    updatedAt = MiscHelper.timestampToLocalDateTime(row.updatedAt),
    createdAt = MiscHelper.timestampToLocalDateTime(row.createdAt),
  )
}
