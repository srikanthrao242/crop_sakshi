package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.util.Time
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
      season   <- db.run(Tables.CropSeason.filter(_.id === req.seasonId).map(s => (s.startDate, s.endDate)).result.headOption)
                    .someOrFail(CSError.NotFound("Season"))
      crops    <- db.run(ParcelRepository.cropIdsByName)
      mine     <- scope.villageIds(session)
      villages <- db.run(Tables.Village.filter(_.lgdCode inSet rows.map(_.villageCode.trim).distinct).map(v => (v.lgdCode, v.id)).result)
                    .map(_.collect { case (Some(c), id) => c -> id }.toMap)
      parcels  <- db.run(ParcelRepository.matchKeys(villages.values.filter(mine.contains)))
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
                           val ref = o.row.policyRef.trim
                           // One policy reference = one row: a re-imported file updates it in place. Returns true when added.
                           Tables.InsuranceDeclaration.filter(_.externalRef === ref).map(_.id).result.headOption.flatMap { existing =>
                             Tables.InsuranceDeclaration.insertOrUpdate(Tables.InsuranceDeclarationRow(
                               existing.getOrElse(UUID.randomUUID()), req.seasonId, o.parcelId, o.row.scheme.trim, ref, nm, o.cropId,
                               o.row.insuredAreaHa, o.row.sumInsured, on, source, req.isSimulated, Time.now(),
                             )).map(_ => existing.isEmpty)
                           }
                         }).map(_.toVector)
                    _ <- audit.action(session, "INSURANCE_FILE_IMPORT", "insurance_declaration", None, Json.obj(
                           "source" -> Json.fromString(source), "simulated" -> Json.fromBoolean(req.isSimulated),
                           "rows" -> Json.fromInt(rows.size), "added" -> Json.fromInt(r.count(identity)), "updated" -> Json.fromInt(r.count(!_))))
                  } yield r)
    } yield InsuranceFileResult(res.count(identity), res.count(!_), (bad ++ dups).sortBy(_.rowNo).toList, warns.toList.sortBy(_.rowNo))
  }
}
