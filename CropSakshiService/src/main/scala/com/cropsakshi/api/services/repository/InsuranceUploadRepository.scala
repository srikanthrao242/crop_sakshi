package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PlainSql.{ given, * }
import com.cropsakshi.api.table.Tables
import io.circe.Json
import zio.*

import java.sql.Date
import java.time.LocalDate
import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global
import scala.util.Try

/** Insurance declarations from a file (insurer / scheme portal export): who insured which crop on which survey number.
  * Rows are matched to mapped parcels by village LGD code + survey number; the policy reference is the key, so a
  * re-upload updates. Files marked simulated keep the SIMULATED label everywhere they are shown. The check itself
  * (declared crop / area vs the register) is the existing Insurance integrity report. */
trait InsuranceUploadRepository {
  def importFile(session: CSSession, req: InsuranceFileReq): Task[InsuranceFileResult]
}

object InsuranceUploadRepository {
  val live: ZLayer[Db & ScopeRepository & AuditRepository, Nothing, InsuranceUploadRepository] =
    ZLayer.fromFunction(InsuranceUploadRepositoryImpl.apply)
  val MaxBatch = 2000
}

final case class InsuranceUploadRepositoryImpl(db: Db, scope: ScopeRepository, audit: AuditRepository) extends InsuranceUploadRepository {
  private def clean(s: Option[String])                 = s.map(_.trim).filter(_.nonEmpty)
  private def syLabel(sy: String, sub: Option[String]) = sub.fold(sy)(s => s"$sy/$s")
  private final case class Ok(row: InsuranceFileRow, parcelId: UUID, cropId: UUID, on: LocalDate, mapHa: Option[BigDecimal])

  override def importFile(session: CSSession, req: InsuranceFileReq): Task[InsuranceFileResult] = {
    val rows   = req.rows
    val source = req.source.trim
    for {
      _        <- ZIO.fail(CSError.Validation("Nothing to import")).when(rows.isEmpty)
      _        <- ZIO.fail(CSError.Validation(s"At most ${InsuranceUploadRepository.MaxBatch} rows per call")).when(rows.size > InsuranceUploadRepository.MaxBatch)
      _        <- ZIO.fail(CSError.Validation("Say where the file comes from (insurer / portal export and date)", Some("source")))
                    .when(source.length < 3 || source.length > 200)
      season   <- db.run(sql"SELECT start_date, end_date FROM crop_season WHERE id = ${req.seasonId}".as[(Date, Date)].headOption)
                    .someOrFail(CSError.NotFound("Season"))
      crops    <- db.run(sql"SELECT id, code, display_name, display_name_te FROM dict_crop WHERE active".as[(UUID, String, String, Option[String])])
                    .map(_.flatMap { case (id, code, en, te) => (List(code, en) ++ te.toList).map(_.trim.toUpperCase -> id) }.toMap)
      mine     <- scope.villageIds(session)
      villages <- db.run(Tables.Village.filter(_.lgdCode inSet rows.map(_.villageCode.trim).distinct).map(v => (v.lgdCode, v.id)).result)
                    .map(_.collect { case (Some(c), id) => c -> id }.toMap)
      parcels  <- db.run(
                    sql"""SELECT village_id, upper(trim(survey_number)), upper(coalesce(trim(subdivision), '')), id,
                                 round((ST_Area(geom::geography) / 10000)::numeric, 4)
                          FROM land_parcel WHERE active AND village_id = ANY(#${uuidArray(villages.values.filter(mine.contains))})"""
                      .as[(UUID, String, String, UUID, Option[BigDecimal])],
                  ).map(_.groupBy(r => (r._1, r._2, r._3)))
      (start, end) = (season._1.toLocalDate, season._2.toLocalDate)
      checked   = rows.map { r =>
                    val sub   = clean(r.subdivision)
                    val sy    = r.surveyNumber.trim
                    val vid   = villages.get(r.villageCode.trim)
                    val on    = Try(LocalDate.parse(r.declaredOn.trim)).toOption
                    val found = vid.flatMap(v => parcels.get((v, sy.toUpperCase, sub.map(_.toUpperCase).getOrElse(""))))
                    val err: Option[String] =
                      if (r.policyRef.isBlank || r.policyRef.length > 60) Some("Policy reference is missing (or longer than 60 characters)")
                      else if (r.scheme.isBlank || r.scheme.length > 60) Some("Scheme is missing (or longer than 60 characters)")
                      else if (!crops.contains(r.crop.trim.toUpperCase)) Some(s"Crop '${r.crop}' is not in the crop dictionary")
                      else if (r.insuredAreaHa <= 0 || r.insuredAreaHa > 1000) Some("Insured area must be between 0 and 1000 ha")
                      else if (r.sumInsured.exists(_ < 0)) Some("Sum insured can't be negative")
                      else if (on.isEmpty) Some(s"Declared on '${r.declaredOn}' must be yyyy-mm-dd")
                      else if (on.get.isBefore(start.minusDays(90)) || on.get.isAfter(end)) Some(s"Declared on ${on.get} is far outside this season ($start – $end)")
                      else if (sy.isEmpty) Some("Survey number is missing")
                      else if (vid.isEmpty) Some(s"Village code ${r.villageCode} is not loaded")
                      else if (!mine.contains(vid.get)) Some(s"Village code ${r.villageCode} is outside your assigned area")
                      else found match {
                        case None                    => Some(s"Survey number ${syLabel(sy, sub)} is not mapped in village ${r.villageCode}")
                        case Some(ps) if ps.size > 1 => Some(s"Survey number ${syLabel(sy, sub)} matches ${ps.size} parcels")
                        case _                       => None
                      }
                    err.fold[Either[FarmerProblem, Ok]](Right(Ok(r, found.get.head._4, crops(r.crop.trim.toUpperCase), on.get, found.get.head._5)))(e =>
                      Left(FarmerProblem(r.rowNo, e)),
                    )
                  }
      bad       = checked.collect { case Left(p) => p }
      seen      = scala.collection.mutable.Map.empty[String, Int]
      dups      = scala.collection.mutable.ListBuffer.empty[FarmerProblem]
      good      = checked.collect { case Right(o) => o }.filter { o =>
                    val k = o.row.policyRef.trim.toUpperCase
                    seen.get(k) match {
                      case Some(first) => dups += FarmerProblem(o.row.rowNo, s"Policy ${o.row.policyRef} repeats row $first"); false
                      case None        => seen(k) = o.row.rowNo; true
                    }
                  }
      // Warnings only: the report itself does the integrity check, these just point at obvious file problems.
      warns     = good.flatMap(o => o.mapHa.filter(m => o.row.insuredAreaHa > m * BigDecimal("1.1")).map(m =>
                    FarmerProblem(o.row.rowNo, s"Sy. ${o.row.surveyNumber.trim}: insured ${o.row.insuredAreaHa} ha, mapped field is $m ha"))) ++
                  good.groupBy(_.parcelId).values.filter(_.size > 1).map(os =>
                    FarmerProblem(os.head.row.rowNo, s"Sy. ${os.head.row.surveyNumber.trim} has ${os.size} policies in this file (rows ${os.map(_.row.rowNo).mkString(", ")})"))
      res      <- if (good.isEmpty) ZIO.succeed(Vector.empty[Boolean])
                  else db.tx(for {
                    r <- DBIO.sequence(good.map { o =>
                           val on = Date.valueOf(o.on)
                           val nm = clean(o.row.insuredName)
                           sql"""INSERT INTO insurance_declaration (season_id, parcel_id, scheme, external_ref, insured_name, dict_crop_id,
                                                                    insured_area_ha, sum_insured, declared_on, source, is_simulated)
                                 VALUES (${req.seasonId}, ${o.parcelId}, ${o.row.scheme.trim}, ${o.row.policyRef.trim}, $nm, ${o.cropId},
                                         ${o.row.insuredAreaHa}, ${o.row.sumInsured}, $on, $source, ${req.isSimulated})
                                 ON CONFLICT (external_ref) DO UPDATE SET season_id = excluded.season_id, parcel_id = excluded.parcel_id,
                                   scheme = excluded.scheme, insured_name = excluded.insured_name, dict_crop_id = excluded.dict_crop_id,
                                   insured_area_ha = excluded.insured_area_ha, sum_insured = excluded.sum_insured,
                                   declared_on = excluded.declared_on, source = excluded.source, is_simulated = excluded.is_simulated,
                                   imported_at = now()
                                 RETURNING (xmax = 0)""".as[Boolean].head
                         }).map(_.toVector)
                    _ <- audit.action(session, "INSURANCE_FILE_IMPORT", "insurance_declaration", None, Json.obj(
                           "source" -> Json.fromString(source), "simulated" -> Json.fromBoolean(req.isSimulated),
                           "rows" -> Json.fromInt(rows.size), "added" -> Json.fromInt(r.count(identity)), "updated" -> Json.fromInt(r.count(!_))))
                  } yield r)
    } yield InsuranceFileResult(res.count(identity), res.count(!_), (bad ++ dups).sortBy(_.rowNo).toList, warns.toList.sortBy(_.rowNo))
  }
}
