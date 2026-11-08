package com.cropsakshi.api.util

import com.cropsakshi.api.data.entity.SMSSession
import com.cropsakshi.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.cropsakshi.api.util.Constants.MASTER_DB_ID
import io.circe.{ Json, JsonObject }
import slick.ast.Library.SqlFunction
import slick.jdbc.{ JdbcBackend, JdbcProfile }
import slick.lifted.Rep
import zio.{ Reloadable, Task, ZIO }

import java.sql.{ Date, Timestamp }
import java.text.SimpleDateFormat
import java.time._
import java.time.format.DateTimeFormatter
import java.util.{ Locale, UUID }

object MiscHelper {

  val jsonFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ENGLISH)

  val jsonFormatter2: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS[xxx][xx][X]", Locale.ENGLISH)

  val dobFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH)
  val ymdFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ENGLISH)

  val simpleDobFormatter = new SimpleDateFormat("yyyy-MM-dd");

  val hl7DateFormatter = new SimpleDateFormat("yyyyMMdd")

  def localDateToHl7String(date: LocalDate): String =
    hl7DateFormatter.format(date)

  def dateToHl7String(date: Date): String =
    hl7DateFormatter.format(date)

  def dateToHl7String(date: java.util.Date): String =
    hl7DateFormatter.format(date)

  def formatDateString(date: Date, formatter: SimpleDateFormat): String = formatter.format(date)

  def formatIcdCode(code: String): String = {
    code.length match {
      case 3 => s"$code."
      case _ => s"${code.substring(0, 3)}.${code.substring(3, code.length)}"
    }

  }

  def parseJsonOrReturnEmptyObject(s: Option[String]): Json =
    s match {
      case Some(value) =>
        io.circe.parser.parse(value).toOption.getOrElse(Json.fromJsonObject(JsonObject.empty))
      case None        => Json.fromJsonObject(JsonObject.empty)
    }

  def parseJsonOption(s: Option[String]): Option[Json] =
    s match {
      case Some(value) => io.circe.parser.parse(value).toOption
      case None        => None
    }

  def parseJsonOrReturnEmptyObject(s: String): Json =
    parseJsonOrReturnEmptyObject(Option(s))

  def jsonToString(j: Option[Json]): Option[String] =
    j match {
      case Some(value) => Some(value.toString())
      case None        => None
    }

  def localDateTimeEndDay(): LocalDateTime =
    LocalDate.now().atTime(LocalTime.MAX)

  def randomUUID: UUID = UUID.randomUUID()

  val randomUUIDZio: Task[UUID] = ZIO.succeed(UUID.randomUUID())

  def localDateToTimeStamp(localDate: Option[LocalDate]): Option[Timestamp] =
    localDate match {
      case Some(value) => Option(Timestamp.valueOf(value.atStartOfDay))
      case _           => None
    }

  def stringToUUIDOption(s: Option[String]) = s match {
    case Some(value) => Option(UUID.fromString(value))
    case None        => None
  }

  def cachePrefixZio(tenant: UUID, typeCode: String, code: String): Task[String] =
    ZIO.succeed(s"$tenant.$typeCode.$code")

  def cachePrefix(tenant: UUID, typeCode: String, code: String): String =
    s"$tenant.$typeCode.$code"

  def cachePrefix(session: SMSSession, typeCode: String, code: String): String =
    cachePrefix(session.tenantId, typeCode, code)

  def localDateToTimeStamp(localDate: LocalDate): Timestamp =
    Timestamp.valueOf(localDate.atStartOfDay)

  def localDateToSqlDate(d: LocalDate): java.sql.Date =
    Date.valueOf(d);

  def localDateToSqlDate(d: Option[LocalDate]): Option[java.sql.Date] =
    d match {
      case Some(value) => Option(Date.valueOf(value))
      case None        => None
    }

  def dateToTimestamp(date: Option[Date]): Option[Timestamp] =
    date match {
      case Some(value) => Option(new Timestamp(value.getTime()))
      case None        => None
    }

  def dateToTimestamp(date: Date): Timestamp =
    new Timestamp(date.getTime)

  def jsonStringToLocalDateTime(string: Option[String]): Option[LocalDateTime] =
    string match {
      case Some(value) =>
        try
          Option(LocalDateTime.parse(value, jsonFormatter))
        finally None
      case None        => None
    }

  def jsonStringToLocalDate(string: Option[String]): Option[LocalDate] =
    string match {
      case Some(value) =>
        try
          Option(LocalDate.parse(value, jsonFormatter))
        finally None
      case None        => None
    }

  def jsonStringToMYLocalDate(value: String): Option[LocalDate] =
    try
      Option(LocalDate.parse(value, ymdFormatter))
    finally None

  def jsonStringToLocalDate(string: String): LocalDate =
    LocalDate.parse(string, jsonFormatter)

  def jsonStringToSqlDate(string: Option[String]): Option[Date] =
    string match {
      case Some(value) =>
        try
          Option(java.sql.Date.valueOf(LocalDateTime.parse(value, jsonFormatter).toLocalDate))
        finally None
      case None        => None
    }

  def jsonStringToSqlDate(string: String): Date =
    java.sql.Date.valueOf(LocalDateTime.parse(string, jsonFormatter).toLocalDate)

  def jsonStringToTimestamp(string: Option[String]): Option[Timestamp] =
    string match {
      case Some(value) =>
        try
          localDateTimeToTimeStamp(Option(LocalDateTime.parse(value, jsonFormatter)))
        finally None
      case None        => None
    }

  def jsonStringToESTString(string: Option[String]): Option[String] =
    string map (ZonedDateTime.parse(_).withZoneSameInstant(ZoneId.of("US/Eastern"))
      .format(DateTimeFormatter.ofPattern("MM/dd/yyyy hh:mm a", Locale.ENGLISH)))

  def jsonStringToTimestamp(string: String): Timestamp = {
    val date = LocalDateTime.parse(string, jsonFormatter)
    localDateTimeToTimeStamp(date)
  }

  def jsonStringToTimestamp2(string: String): Timestamp = {
    val date = LocalDateTime.parse(string, jsonFormatter2)
    localDateTimeToTimeStamp(date)
  }

  def createIdfromJsonStringTimestamp2(string: Option[String]): Option[String] = {
    string match {
      case Some(value) => Option(localDateTimeToTimeStamp(LocalDateTime.parse(
          value,
          jsonFormatter2,
        )).getTime.toString)
      case None        => Option(randomUUID.toString)
    }

  }

  def jsonStringToTimestamp2(string: Option[String]): Option[Timestamp] =
    string match {
      case Some(value) =>
        try
          localDateTimeToTimeStamp(Option(LocalDateTime.parse(value, jsonFormatter2)))
        finally None
      case None        => None
    }

  def jsonOffsetStringToTimestamp(string: Option[String]): Option[Timestamp] = {
    //    ISO_OFFSET_DATE_TIM
    string match {
      case Some(value) =>
        try
          localDateTimeToTimeStamp(Option(LocalDateTime.parse(
            value,
            DateTimeFormatter.ISO_OFFSET_DATE_TIME,
          )))
        finally None
      case None        => None
    }
  }

  def offsetDateTimeToTimestamp(d: Option[OffsetDateTime]): Option[Timestamp] = {
    d match {
      case Some(value) =>
        Some(Timestamp.valueOf(value.atZoneSameInstant(ZoneOffset.UTC).toLocalDateTime))
      case None        => None
    }
  }

  def localDateTimeToJsonString(localDateTime: Option[LocalDateTime]): Option[String] =
    localDateTime match {
      case Some(value) =>
        Option(value.format(jsonFormatter))
      case None        => None
    }

  def localDateToJsonString(date: Option[LocalDate]): Option[String] =
    date match {
      case Some(value) =>
        Option(value.format(jsonFormatter))
      case None        => None
    }

  def localDateTimeToDobSimple(localDateTime: Option[LocalDateTime]): Option[String] =
    localDateTime match {
      case Some(value) =>
        Option(value.format(dobFormatter))
      case None        => None
    }

  def localDateTimeToDobSimple(localDateTime: LocalDateTime): String =
    localDateTime.format(dobFormatter)

  def localDateTimeToDobSimple(date: Date): String =
    simpleDobFormatter.format(date)

  def localDateTimeToJsonString(localDateTime: LocalDateTime): String =
    localDateTime.format(jsonFormatter)

  def timestampToJsonString(timestamp: Option[Timestamp]): Option[String] =
    localDateTimeToJsonString(timestampToLocalDateTime(timestamp))

  def timestampToJsonString(timestamp: Timestamp): String =
    localDateTimeToJsonString(timestampToLocalDateTime(timestamp))

  def localDateTimeToTimeStamp(localDate: Option[LocalDateTime]): Option[Timestamp] =
    localDate match {
      case Some(value) => Option(Timestamp.valueOf(value))
      case _           => None
    }

  def localDateTimeToTimeStamp(localDate: LocalDateTime): Timestamp =
    Timestamp.valueOf(localDate)

  def instantToTimeStamp(i: Option[Instant]): Option[Timestamp] =
    i match {
      case Some(value) => Option(Timestamp.from(value))
      case _           => None
    }

  def localDateToDate(localDate: Option[LocalDate]): Option[Date] =
    localDate match {
      case Some(value) => if (value == "") None else Option(java.sql.Date.valueOf(value))
      case _           => None
    }

  def localDateToDate(localDate: LocalDate): Date =
    java.sql.Date.valueOf(localDate)

  def timestampToLocalDate(timeStamp: Option[Timestamp]): Option[LocalDate] =
    timeStamp match {
      case Some(value) => Option(value.toLocalDateTime.toLocalDate)
      case _           => None
    }

  def timestampToLocalDate(timeStamp: Timestamp): LocalDate =
    timeStamp.toLocalDateTime.toLocalDate

  def timestampToOffsetDateTime(timestamp: Option[Timestamp]): Option[OffsetDateTime] = {
    timestamp match {
      case Some(value) =>
        Some(OffsetDateTime.ofInstant(
          value.toLocalDateTime.toInstant(ZoneOffset.UTC),
          ZoneOffset.UTC,
        ))
      case None        => None
    }
  }

  def timestampToZonedDateTime(timestamp: Option[Timestamp]): Option[ZonedDateTime] = {
    timestamp match {
      case Some(value) =>
        Some(ZonedDateTime.ofInstant(
          value.toLocalDateTime.toInstant(ZoneOffset.UTC),
          ZoneOffset.UTC,
        ))

      case None => None
    }
  }

  def timestampToDate(timeStamp: Option[Timestamp]): Option[Date] =
    timeStamp match {
      case Some(value) => Option(new Date(value.getTime))
      case _           => None
    }

  def timestampToLocalDateTime(timeStamp: Option[Timestamp]): Option[LocalDateTime] =
    timeStamp match {
      case Some(value) => Option(value.toLocalDateTime)
      case _           => None
    }

  def timestampToLocalDateTime(timeStamp: Timestamp): LocalDateTime =
    timeStamp.toLocalDateTime

  def timestampToZonedDateTime(timeStamp: Timestamp): ZonedDateTime =
    ZonedDateTime.ofInstant(timeStamp.toInstant, ZoneId.of("UTC"))

  def dateToLocalDate(date: Option[Date]): Option[LocalDate] =
    date match {
      case Some(value) => Option(value.toLocalDate)
      case _           => None
    }

  def instantToLocalDateTime(i: Option[Instant]): Option[LocalDateTime] =
    i match {
      case Some(value) =>
        val z: ZoneId = ZoneId.of("UTC")
        Option(LocalDateTime.ofInstant(value, z))
      case None        => None
    }

  def sqlDateToLocalDate(d: Option[java.sql.Date]): Option[LocalDate] =
    d match {
      case Some(value) => Option(value.toLocalDate)
      case None        => None
    }

  def sqlDateToLocalDate(d: java.sql.Date): LocalDate = d.toLocalDate

  def sqlDateNow(): Date =
    java.sql.Date.valueOf(LocalDate.now())

  def sqlDateFor(m: Int, y: Int): java.sql.Date =
    java.sql.Date.valueOf(f"$y-$m%02d-01")

  def sqlDateFor(m: Option[Int], y: Option[Int]): Date = {
    // Get the current date
    val currentDate = LocalDate.now()

    // Use the provided month and year or fall back to the current month and year
    val month = m.getOrElse(currentDate.getMonthValue) // Get the month, default to current month
    val year  = y.getOrElse(currentDate.getYear)       // Get the year, default to current year
    val day   = currentDate.getDayOfMonth              // Get the year, default to current year

    // Create a LocalDate for the first day of the specified month and year
    java.sql.Date.valueOf(
      s"$year-${month.toString.padTo(2, '0')}-${day.toString.padTo(2, '0')}",
    ) // Returns java.sql.Date
  }

  def sqlTimestampFor(m: Option[Int], y: Option[Int]): Timestamp = {
    // Get the current date and time
    val currentDateTime = LocalDateTime.now()

    // Use the provided month and year or fall back to the current month and year
    val month =
      m.getOrElse(currentDateTime.getMonthValue) // Get the month, default to current month
    val year = y.getOrElse(currentDateTime.getYear) // Get the year, default to current year
    val day  = currentDateTime.getDayOfMonth

    // Create a LocalDateTime for the first day of the specified month and year at midnight
    val localDateTime = LocalDateTime.of(year, month, day, 0, 0) // Midnight on the 1st day

    // Convert LocalDateTime to Timestamp
    Timestamp.valueOf(localDateTime) // Returns java.sql.Timestamp
  }

  def sqlTimestampNow(): Timestamp =
    java.sql.Timestamp.valueOf(LocalDateTime.now())

  def simpleFormatDate(string: Option[String]): Option[Timestamp] =
    string match {
      case Some(value) =>
        try {
          val ff = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
          Option(new Timestamp(ff.parse(value).getTime))
        } finally None
      case None        => None
    }

  def toTuple[A <: Object](as: List[A]): Product = {
    val tupleClass = Class.forName("scala.Tuple" + as.size)
    tupleClass.getConstructors.apply(0).newInstance(as: _*).asInstanceOf[Product]
  }

  def getDbs()
    : ZIO[SMSProviderService, Nothing, Map[String, (JdbcProfile, JdbcBackend#JdbcDatabaseDef)]] =
    for {
      reloadable <- ZIO.service[SMSProviderService]
      service    <- reloadable.get
      db         <- service.databases
    } yield db

  def getDbsCoreSMS() =
    for {
      provider <- ZIO.service[SMSProviderService]
      core     <- provider.get
      db       <- core.coreSMS
    } yield (provider, db)

  def extractYear(implicit profile: JdbcProfile) = {
    import profile.api._
    SimpleExpression.unary[Timestamp, Int] { (node, qb) =>
      qb.sqlBuilder += "EXTRACT(YEAR FROM "
      qb.expr(node)
      qb.sqlBuilder += ")"
    }
  }

  def extractOptYear(implicit profile: JdbcProfile) = {
    import profile.api._
    SimpleExpression.unary[Option[Timestamp], Option[Int]] { (node, qb) =>
      qb.sqlBuilder += "EXTRACT(YEAR FROM "
      qb.expr(node)
      qb.sqlBuilder += ")"
    }
  }

  // Extract month from Timestamp
  def extractMonth(implicit profile: JdbcProfile) = {
    import profile.api._
    SimpleExpression.unary[Timestamp, Int] { (node, qb) =>
      qb.sqlBuilder += "EXTRACT(MONTH FROM "
      qb.expr(node)
      qb.sqlBuilder += ")"
    }
  }

  def extractMonthFromDate(implicit profile: JdbcProfile) = {
    import profile.api._
    SimpleExpression.unary[java.sql.Date, Int] { (node, qb) =>
      qb.sqlBuilder += "EXTRACT(MONTH FROM "
      qb.expr(node)
      qb.sqlBuilder += ")"
    }
  }

  def extractOptMonth(implicit profile: JdbcProfile) = {
    import profile.api._
    SimpleExpression.unary[Option[Timestamp], Option[Int]] { (node, qb) =>
      qb.sqlBuilder += "EXTRACT(MONTH FROM "
      qb.expr(node)
      qb.sqlBuilder += ")"
    }
  }

  def extractOptMonthFromDate(implicit profile: JdbcProfile) = {
    import profile.api._
    SimpleExpression.unary[Option[java.sql.Date], Option[Int]] { (node, qb) =>
      qb.sqlBuilder += "EXTRACT(MONTH FROM "
      qb.expr(node)
      qb.sqlBuilder += ")"
    }
  }

  def extractOptYearFromDate(implicit profile: JdbcProfile) = {
    import profile.api._
    SimpleExpression.unary[Option[java.sql.Date], Option[Int]] { (node, qb) =>
      qb.sqlBuilder += "EXTRACT(YEAR FROM "
      qb.expr(node)
      qb.sqlBuilder += ")"
    }
  }
}
