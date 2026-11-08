package com.cropsakshi.api.data.codec

import io.circe.Decoder

import java.time.format.DateTimeFormatter
import java.time.{ LocalDate, YearMonth }
import java.util.Locale
import scala.util.Try

object decoders {
  private val localDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

  val jsonFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH)
  private val yearMonth                = DateTimeFormatter.ofPattern("yyyyMM")
  private val `month/year`             = DateTimeFormatter.ofPattern("MM/yyyy")

  private val emptyLocalDateDecoder = Decoder.decodeString.map(_ => LocalDate.of(0, 1, 1))

  implicit val localDateDecoder: Decoder[LocalDate] =
    Decoder.decodeLocalDateWithFormatter(jsonFormatter).or(emptyLocalDateDecoder)

  implicit val yearMonthDecoder: Decoder[YearMonth] =
    Decoder.decodeInt.map(v => YearMonth.parse(v.toString, yearMonth))
      .or(Decoder.decodeYearMonthWithFormatter(`month/year`))

  implicit val bigDecimalDecoder: Decoder[BigDecimal] =
    Decoder.decodeString.emapTry { str =>
      Try(BigDecimal(str.replace(".", "").replace(",", ".")))
    }.or(Decoder.decodeBigDecimal)
}
