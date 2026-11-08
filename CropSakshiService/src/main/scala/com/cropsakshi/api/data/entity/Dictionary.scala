package com.cropsakshi.api.data.entity

import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.MiscHelper.{ dateToLocalDate, timestampToLocalDate }
import io.circe.generic.JsonCodec
import slick.jdbc.GetResult

import java.time.LocalDate
import java.util.UUID

@JsonCodec case class DictionaryType(
  id: java.util.UUID,
  code: String,
  description: String,
  displayName: Option[String] = None,
  createdDate: LocalDate,
  systemGenerated: Boolean,
  startDate: Option[LocalDate],
  endDate: Option[LocalDate] = None,
)

@JsonCodec case class CreateDictionaryType(
  code: String,
  description: String,
  displayName: Option[String] = None,
  createdDate: LocalDate,
  systemGenerated: Boolean,
  startDate: Option[LocalDate],
  endDate: Option[LocalDate] = None,
)

@JsonCodec case class DictionaryIdOrCode(
  id: Option[UUID],
  code: Option[String],
  dictionaryTypeCode: String,
)

@JsonCodec case class DictionaryTypeCode(code: String, isAll: Option[Boolean])

object DictionaryType {

  def applyFromDictionaryTypeOptionRow(row: Option[Tables.DictionaryTypeRow])
    : Option[DictionaryType] =
    row match {
      case Some(value) =>
        Option(
          DictionaryType(
            value.id,
            value.code,
            value.description,
            value.displayName,
            value.createdDate.toLocalDateTime.toLocalDate,
            value.systemGenerated,
            value.startDate match {
              case Some(value) => Option(value.toLocalDate)
              case _           => None
            },
            value.endDate match {
              case Some(value) => Option(value.toLocalDate)
              case _           => None
            },
          ),
        )
      case None        => None
    }

  def applyFromDictionaryTypeRow(rows: Tables.DictionaryTypeRow): DictionaryType =
    DictionaryType(
      rows.id,
      rows.code,
      rows.description,
      rows.displayName,
      rows.createdDate.toLocalDateTime.toLocalDate,
      rows.systemGenerated,
      rows.startDate match {
        case Some(value) => Option(value.toLocalDate)
        case _           => None
      },
      rows.endDate match {
        case Some(value) => Option(value.toLocalDate)
        case _           => None
      },
    )

  def applyFromDictionaryTypeRows(rows: Seq[Tables.DictionaryTypeRow]): Seq[DictionaryType] =
    for {
      row <- rows
    } yield DictionaryType(
      row.id,
      row.code,
      row.description,
      row.displayName,
      row.createdDate.toLocalDateTime.toLocalDate,
      row.systemGenerated,
      row.startDate match {
        case Some(value) => Option(value.toLocalDate)
        case _           => None
      },
      row.endDate match {
        case Some(value) => Option(value.toLocalDate)
        case _           => None
      },
    )

}

@JsonCodec case class Dictionary(
  id: java.util.UUID,
  code: String,
  description: String,
  displayName: String,
  dictionaryTypeId: java.util.UUID,
  active: Boolean = true,
  inactivateDate: Option[LocalDate] = None,
  additionalFields: Option[String] = None,
  hasExternalTable: Option[Boolean] = Some(false),
  externalTable: Option[String] = None,
  parentDictionaryId: Option[UUID] = None,
)

object Dictionary {

  implicit val getDictionaryResult = GetResult(r =>
    Dictionary(
      id = UUID.fromString(r.nextString()),
      code = r.<<,
      description = r.<<,
      displayName = r.<<,
      dictionaryTypeId = UUID.fromString(r.nextString()),
      active = r.<<,
      inactivateDate = dateToLocalDate(Option(r.nextDate())),
      additionalFields = r.<<,
      hasExternalTable = r.<<,
      externalTable = r.<<,
    ),
  )

  def applyFromDictionaryRow(rows: Tables.DictionaryRow): Dictionary =
    Dictionary(
      rows.id,
      rows.code,
      rows.description,
      rows.displayName,
      rows.dictionaryTypeId,
      rows.active,
      timestampToLocalDate(rows.inactivateDate),
    )
}

@JsonCodec case class DictionaryAndDictionaryTypeJoin(
  id: UUID,
  code: Option[String],
  description: Option[String],
  active: Option[Boolean],
  inactivateDate: Option[LocalDate],
  displayName: Option[String],
  dictTypeId: Option[UUID],
  dictTypeCode: Option[String],
  dictTypeDescription: Option[String],
  dictTypeDisplayName: Option[String] = None,
  dictTypeCreatedDate: Option[LocalDate],
  dictTypeSystemGenerated: Option[Boolean],
  dictTypeStartDate: Option[LocalDate],
  dictTypeEndDate: Option[LocalDate] = None,
)

object DictionaryAndDictionaryTypeJoin {

  def applyFromDictionaryAndDictionaryTypeJoinRow(
    rows: (Tables.DictionaryRow, Tables.DictionaryTypeRow),
  ): DictionaryAndDictionaryTypeJoin = {
    val dic  = rows._1
    val dict = rows._2
    DictionaryAndDictionaryTypeJoin(
      dic.id,
      Option(dic.code),
      Option(dic.description),
      Option(dic.active),
      dic.inactivateDate match {
        case Some(value) => Option(value.toLocalDateTime.toLocalDate)
        case _           => None
      },
      Option(dic.displayName),
      Option(dict.id),
      Option(dict.code),
      Option(dict.description),
      dict.displayName,
      Option(dict.createdDate) match {
        case Some(value) => Option(value.toLocalDateTime.toLocalDate)
        case _           => None
      },
      Option(dict.systemGenerated),
      dict.startDate match {
        case Some(value) => Option(value.toLocalDate)
        case _           => None
      },
      dict.endDate match {
        case Some(value) => Option(value.toLocalDate)
        case _           => None
      },
    )
  }
}

@JsonCodec case class DictionarySearch(
  dictionaryTypeCode: String,
  code: Option[String],
  displayName: Option[String],
  dictType: Option[String],
  description: Option[String],
  active: Option[Boolean],
)

@JsonCodec final case class DictionarySearchRequest(allDict: Boolean)

@JsonCodec case class DictionaryTextIndexSearch(
  dictionaryTypeCode: String,
  searchString: String,
  active: Option[Boolean],
  favorites: Option[Boolean],
)

@JsonCodec case class DictionaryTypeSearch(
  code: Option[String],
  description: Option[String],
  displayName: Option[String],
  active: Option[Boolean],
)
