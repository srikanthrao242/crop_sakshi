package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PlainSql.{ given, * }
import io.circe.Json
import slick.jdbc.GetResult
import zio.*

import java.sql.{ Date, Timestamp }
import java.time.Instant
import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** Imports of external data (geography, parcels, official statistics, insurance declarations) and the
  * decision views built on them (area estimate vs official, insurance integrity, procurement forecast). */
trait InsightRepository {
  def importGeography(session: CSSession, req: GeoImportReq): Task[GeoImportResult]
  def importParcels(session: CSSession, rows: List[ParcelImportRow]): Task[ParcelImportResult]
  def importOfficialAreas(session: CSSession, rows: List[OfficialAreaRow]): Task[ImportCount]
  def writeAreaEstimate(session: CSSession, req: AreaEstimateWrite): Task[AreaEstimateResult]
  def areaComparison(session: CSSession, req: AreaComparisonReq): Task[List[AreaComparison]]
  def importInsurance(session: CSSession, rows: List[InsuranceImportRow]): Task[ImportCount]
  def insuranceCheck(session: CSSession, req: InsuranceCheckReq): Task[InsuranceCheckResult]
  def procurement(session: CSSession, req: ProcurementReq): Task[List[ProcurementRow]]
}

object InsightRepository {
  val live: ZLayer[Db & ScopeRepository & AuditRepository, Nothing, InsightRepository] = ZLayer.fromFunction(InsightRepositoryImpl.apply)
  val MaxBatch = 5000
}

final case class InsightRepositoryImpl(db: Db, scope: ScopeRepository, audit: AuditRepository) extends InsightRepository {

  private def limit[A](rows: List[A]): Task[Unit] =
    ZIO.fail(CSError.Validation("Nothing to import")).when(rows.isEmpty) *>
      ZIO.fail(CSError.Validation(s"At most ${InsightRepository.MaxBatch} rows per call")).when(rows.size > InsightRepository.MaxBatch).unit

  private def requireCode(code: String, field: String): Task[Unit] =
    ZIO.fail(CSError.Validation(s"$field must be 1-60 characters", Some(field))).when(code.isBlank || code.length > 60).unit

  // ---------------------------------------------------------------- geography
  override def importGeography(session: CSSession, r: GeoImportReq): Task[GeoImportResult] =
    for {
      _ <- ZIO.fail(CSError.Validation("Nothing to import")).when(r.districts.isEmpty && r.mandals.isEmpty && r.villages.isEmpty)
      _ <- ZIO.fail(CSError.Validation(s"At most ${InsightRepository.MaxBatch} villages per call")).when(r.villages.size > InsightRepository.MaxBatch)
      _ <- ZIO.foreachDiscard(r.districts.map(_.code) ++ r.mandals.map(_.code) ++ r.villages.map(_.code))(requireCode(_, "code"))
      // Geometry: GeoJSON -> SRID 4326 -> repaired (ST_MakeValid) -> polygons only -> MultiPolygon. NULL stays NULL.
      n <- db.tx(for {
             d <- DBIO.sequence(r.districts.map { x =>
                    val gj = x.geojson.map(_.noSpaces)
                    sqlu"""INSERT INTO district (lgd_code, name, name_te, geom) VALUES (${x.code}, ${x.name}, ${x.nameTe},
                             ST_Multi(ST_CollectionExtract(ST_MakeValid(ST_SetSRID(ST_GeomFromGeoJSON($gj), 4326)), 3)))
                           ON CONFLICT (lgd_code) DO UPDATE SET name = excluded.name, name_te = coalesce(excluded.name_te, district.name_te),
                             geom = coalesce(excluded.geom, district.geom)"""
                  })
             m <- DBIO.sequence(r.mandals.map { x =>
                    val gj = x.geojson.map(_.noSpaces)
                    sqlu"""INSERT INTO mandal (district_id, lgd_code, name, name_te, geom)
                           SELECT d.id, ${x.code}, ${x.name}, ${x.nameTe},
                                  ST_Multi(ST_CollectionExtract(ST_MakeValid(ST_SetSRID(ST_GeomFromGeoJSON($gj), 4326)), 3))
                           FROM district d WHERE d.lgd_code = ${x.districtCode}
                           ON CONFLICT (lgd_code) DO UPDATE SET name = excluded.name, name_te = coalesce(excluded.name_te, mandal.name_te),
                             geom = coalesce(excluded.geom, mandal.geom), district_id = excluded.district_id"""
                  })
             v <- DBIO.sequence(r.villages.map { x =>
                    val gj = x.geojson.map(_.noSpaces)
                    sqlu"""INSERT INTO village (mandal_id, lgd_code, name, name_te, geom)
                           SELECT m.id, ${x.code}, ${x.name}, ${x.nameTe},
                                  ST_Multi(ST_CollectionExtract(ST_MakeValid(ST_SetSRID(ST_GeomFromGeoJSON($gj), 4326)), 3))
                           FROM mandal m WHERE m.lgd_code = ${x.mandalCode}
                           ON CONFLICT (lgd_code) DO UPDATE SET name = excluded.name, name_te = coalesce(excluded.name_te, village.name_te),
                             geom = coalesce(excluded.geom, village.geom), mandal_id = excluded.mandal_id"""
                  })
             _ <- audit.action(session, "GEOGRAPHY_IMPORT", "village", None,
                    Json.obj("districts" -> Json.fromInt(d.sum), "mandals" -> Json.fromInt(m.sum), "villages" -> Json.fromInt(v.sum)))
           } yield GeoImportResult(d.sum, m.sum, v.sum))
      _ <- ZIO.fail(CSError.Validation("Some mandals/villages reference an unknown district/mandal code"))
             .when(n.mandals != r.mandals.size || n.villages != r.villages.size)
    } yield n

  // ---------------------------------------------------------------- parcels
  override def importParcels(session: CSSession, rows: List[ParcelImportRow]): Task[ParcelImportResult] =
    for {
      _       <- limit(rows)
      _       <- ZIO.foreachDiscard(rows) { p =>
                   requireCode(p.surveyNumber, "surveyNumber") *> requireCode(p.sourceReference, "sourceReference") *>
                     ZIO.fail(CSError.Validation("OFFICIAL parcels must come from the authorised cadastral import", Some("sourceCode")))
                       .when(p.sourceCode == "OFFICIAL" && !session.has("CS_EDIT_PARCEL"))
                 }
      mine    <- scope.villageIds(session)
      codes    = rows.map(_.villageCode).distinct
      villages <- db.run(Tables.Village.filter(_.lgdCode inSet codes).map(v => (v.lgdCode, v.id)).result)
                    .map(_.collect { case (Some(c), id) => c -> id }.toMap)
      missing  = codes.filterNot(villages.contains)
      _       <- ZIO.fail(CSError.Validation(s"Unknown village codes: ${missing.take(5).mkString(",")}", Some("villageCode"))).when(missing.nonEmpty)
      _       <- ZIO.fail(CSError.OutOfScope("Village")).unless(villages.values.forall(mine.contains))
      out     <- db.tx(for {
                   statusValid <- Dict.id(Dict.GeometryStatus, "VALID")
                   statusUnver <- Dict.id(Dict.GeometryStatus, "UNVERIFIED")
                   res         <- DBIO.sequence(rows.map { p =>
                                    val vid = villages(p.villageCode)
                                    val gj  = p.geojson.noSpaces
                                    val ver = p.sourceVersion.getOrElse("v1")
                                    for {
                                      src   <- Dict.id(Dict.ParcelSource, p.sourceCode)
                                      valid <- sql"SELECT ST_IsValid(ST_SetSRID(ST_GeomFromGeoJSON($gj), 4326))".as[Boolean].head
                                      // Research / survey boundaries are never "VALID" cadastral geometry.
                                      status = if (valid && p.sourceCode == "OFFICIAL") statusValid else statusUnver
                                      row  <- sql"""INSERT INTO land_parcel (village_id, survey_number, subdivision, geom, recorded_area_ha,
                                                       dict_parcel_source_id, dict_geometry_status_id, source_reference, source_version)
                                                    VALUES ($vid, ${p.surveyNumber}, ${p.subdivision.getOrElse("")},
                                                       ST_Multi(ST_CollectionExtract(ST_MakeValid(ST_SetSRID(ST_GeomFromGeoJSON($gj), 4326)), 3)),
                                                       ${p.recordedAreaHa}, $src, $status, ${p.sourceReference}, $ver)
                                                    ON CONFLICT (village_id, survey_number, subdivision, source_version) DO UPDATE SET
                                                       geom = excluded.geom, recorded_area_ha = excluded.recorded_area_ha,
                                                       dict_parcel_source_id = excluded.dict_parcel_source_id,
                                                       dict_geometry_status_id = excluded.dict_geometry_status_id,
                                                       source_reference = excluded.source_reference, active = true
                                                    RETURNING id, (xmax = 0),
                                                       ST_Within(ST_PointOnSurface(geom), (SELECT geom FROM village WHERE id = $vid))"""
                                                .as[(UUID, Boolean, Option[Boolean])].head
                                    } yield (p.sourceReference, row._1, row._2, row._3.contains(false), !valid)
                                  })
                   _           <- audit.action(session, "PARCEL_IMPORT", "land_parcel", None,
                                    Json.obj("rows" -> Json.fromInt(rows.size), "sources" -> Json.fromString(rows.map(_.sourceCode).distinct.mkString(","))))
                 } yield res)
    } yield ParcelImportResult(
      inserted = out.count(_._3),
      updated = out.count(!_._3),
      outsideVillage = out.count(_._4),
      repairedGeometry = out.count(_._5),
      parcelIds = out.map(r => r._1 -> r._2).toMap,
    )

  // ---------------------------------------------------------------- official statistics
  override def importOfficialAreas(session: CSSession, rows: List[OfficialAreaRow]): Task[ImportCount] =
    for {
      _ <- limit(rows)
      _ <- ZIO.foreachDiscard(rows)(r =>
             ZIO.fail(CSError.Validation("Areas must be >= 0", Some("actualAreaHa")))
               .when(r.actualAreaHa.exists(_ < 0) || r.normalAreaHa.exists(_ < 0)),
           )
      n <- db.tx(for {
             n <- DBIO.sequence(rows.map { r =>
                    sqlu"""INSERT INTO official_crop_area (dict_season_type_id, agri_year, district_id, mandal_id, district_name, mandal_name,
                                                           crop_name, dict_crop_id, normal_area_ha, actual_area_ha, source, source_url)
                           SELECT st.id, ${r.agriYear}, (SELECT id FROM district WHERE lgd_code = ${r.districtCode}),
                                  (SELECT id FROM mandal WHERE lgd_code = ${r.mandalCode}), ${r.districtName}, ${r.mandalName}, ${r.cropName},
                                  (SELECT id FROM dict_crop WHERE code = ${r.cropCode}), ${r.normalAreaHa}, ${r.actualAreaHa}, ${r.source}, ${r.sourceUrl}
                           FROM dict_season_type st WHERE st.code = ${r.seasonTypeCode}
                           ON CONFLICT (dict_season_type_id, agri_year, district_name, mandal_name, crop_name) DO UPDATE SET
                             district_id = excluded.district_id, mandal_id = excluded.mandal_id, dict_crop_id = excluded.dict_crop_id,
                             normal_area_ha = excluded.normal_area_ha, actual_area_ha = excluded.actual_area_ha,
                             source = excluded.source, source_url = excluded.source_url, imported_at = now()"""
                  })
             _ <- audit.action(session, "OFFICIAL_AREA_IMPORT", "official_crop_area", None, Json.fromInt(n.sum))
           } yield n.sum)
      _ <- ZIO.fail(CSError.Validation("Unknown season type code", Some("seasonTypeCode"))).when(n != rows.size)
    } yield ImportCount(n)

  // ---------------------------------------------------------------- area estimates
  override def writeAreaEstimate(session: CSSession, r: AreaEstimateWrite): Task[AreaEstimateResult] =
    for {
      _      <- limit(r.rows)
      _      <- ZIO.fail(CSError.Validation("estimatedHa must be >= 0", Some("estimatedHa"))).when(r.rows.exists(_.estimatedHa < 0))
      mandal <- db.run(Tables.Mandal.filter(_.lgdCode === r.mandalCode).map(_.id).result.headOption).someOrFail(CSError.NotFound("Mandal"))
      model  <- (r.modelName, r.modelVersion) match {
                  case (Some(n), Some(v)) =>
                    db.run(Tables.ModelVersion.filter(m => m.name === n && m.version === v).map(_.id).result.headOption)
                      .someOrFail(CSError.Validation(s"Unknown model $n:$v", Some("modelVersion"))).map(Some(_))
                  case _                  => ZIO.none
                }
      runId   = UUID.randomUUID()
      n      <- db.tx(for {
                  n <- DBIO.sequence(r.rows.map { x =>
                         val week = x.harvestWeek.map(Date.valueOf)
                         sqlu"""INSERT INTO area_estimate (season_id, mandal_id, dict_crop_id, harvest_week, estimated_ha, cells_total,
                                                          cells_insufficient, cell_size_m, method, model_version_id, run_id, job_id)
                                SELECT ${r.seasonId}, $mandal, c.id, $week, ${x.estimatedHa}, ${r.cellsTotal}, ${r.cellsInsufficient},
                                       ${r.cellSizeM}, ${r.method}, $model, $runId, ${r.jobId}
                                FROM dict_crop c WHERE c.code = ${x.cropCode}"""
                       })
                  _ <- audit.action(session, "AREA_ESTIMATE_WRITE", "mandal", Some(mandal), Json.obj("run" -> Json.fromString(runId.toString)))
                } yield n.sum)
      _      <- ZIO.fail(CSError.Validation("Unknown crop code in rows", Some("cropCode"))).when(n != r.rows.size)
    } yield AreaEstimateResult(runId, n)

  /** Mandals the caller may see: those containing at least one village in scope. */
  private def mandalScope(session: CSSession): Task[String] =
    scope.villageIds(session).map(v => s"mandal_id IN (SELECT DISTINCT mandal_id FROM village WHERE id = ANY(${uuidArray(v)}))")

  private given GetResult[AreaComparison] = GetResult { r =>
    AreaComparison(
      seasonId = UUID.fromString(r.nextString()),
      mandalId = UUID.fromString(r.nextString()),
      mandalName = r.nextString(),
      districtName = r.nextString(),
      cropCode = r.nextString(),
      estimatedHa = r.nextBigDecimal(),
      officialHa = r.nextBigDecimalOption(),
      officialNormalHa = r.nextBigDecimalOption(),
      diffPct = r.nextBigDecimalOption(),
      officialSource = r.nextStringOption(),
      cellsTotal = r.nextIntOption(),
      cellsInsufficient = r.nextIntOption(),
      cellSizeM = r.nextIntOption(),
      method = r.nextString(),
      model = r.nextStringOption(),
      modelIsExperimental = r.nextBoolean(),
      createdAt = r.nextTimestamp().toInstant,
    )
  }

  override def areaComparison(session: CSSession, req: AreaComparisonReq): Task[List[AreaComparison]] =
    mandalScope(session).flatMap { inScope =>
      val season = req.seasonId.fold("TRUE")(s => s"season_id = '$s'")
      db.run(
        sql"""SELECT season_id, mandal_id, mandal_name, district_name, crop_code, estimated_ha, official_ha, official_normal_ha, diff_pct,
                     official_source, cells_total, cells_insufficient, cell_size_m, method, model, model_is_experimental, created_at
              FROM v_area_comparison WHERE #$inScope AND #$season ORDER BY district_name, mandal_name, estimated_ha DESC""".as[AreaComparison],
      ).map(_.toList)
    }

  // ---------------------------------------------------------------- insurance
  override def importInsurance(session: CSSession, rows: List[InsuranceImportRow]): Task[ImportCount] =
    for {
      _ <- limit(rows)
      _ <- ZIO.foreachDiscard(rows)(r => requireCode(r.externalRef, "externalRef") *> requireCode(r.scheme, "scheme"))
      _ <- ZIO.fail(CSError.Validation("insuredAreaHa must be > 0", Some("insuredAreaHa"))).when(rows.exists(_.insuredAreaHa <= 0))
      mine <- scope.villageIds(session)
      ok   <- db.run(Tables.LandParcel.filter(p => p.id.inSet(rows.map(_.parcelId).toSet) && p.villageId.inSet(mine)).length.result)
      _    <- ZIO.fail(CSError.OutOfScope("Parcel")).when(ok != rows.map(_.parcelId).distinct.size)
      n    <- db.tx(for {
                n <- DBIO.sequence(rows.map { r =>
                       val on = Date.valueOf(r.declaredOn)
                       sqlu"""INSERT INTO insurance_declaration (season_id, parcel_id, scheme, external_ref, insured_name, dict_crop_id,
                                                                insured_area_ha, sum_insured, declared_on, source, is_simulated)
                              SELECT ${r.seasonId}, ${r.parcelId}, ${r.scheme}, ${r.externalRef}, ${r.insuredName}, c.id, ${r.insuredAreaHa},
                                     ${r.sumInsured}, $on, ${r.source}, ${r.isSimulated}
                              FROM dict_crop c WHERE c.code = ${r.cropCode}
                              ON CONFLICT (external_ref) DO UPDATE SET dict_crop_id = excluded.dict_crop_id, insured_area_ha = excluded.insured_area_ha,
                                     sum_insured = excluded.sum_insured, declared_on = excluded.declared_on, imported_at = now()"""
                     })
                _ <- audit.action(session, "INSURANCE_IMPORT", "insurance_declaration", None,
                       Json.obj("rows" -> Json.fromInt(n.sum), "simulated" -> Json.fromBoolean(rows.exists(_.isSimulated))))
              } yield n.sum)
      _    <- ZIO.fail(CSError.Validation("Unknown crop code", Some("cropCode"))).when(n != rows.size)
    } yield ImportCount(n)

  private given GetResult[InsuranceCheckRow] = GetResult { r =>
    InsuranceCheckRow(
      id = UUID.fromString(r.nextString()),
      parcelId = UUID.fromString(r.nextString()),
      scheme = r.nextString(),
      externalRef = r.nextString(),
      insuredName = r.nextStringOption(),
      declaredCropCode = r.nextString(),
      insuredAreaHa = r.nextBigDecimal(),
      sumInsured = r.nextBigDecimalOption(),
      declaredOn = r.nextDate().toLocalDate,
      source = r.nextString(),
      isSimulated = r.nextBoolean(),
      villageId = UUID.fromString(r.nextString()),
      villageName = r.nextString(),
      mandalName = r.nextString(),
      surveyNumber = r.nextString(),
      parcelAreaHa = r.nextBigDecimalOption(),
      registerCropCode = r.nextStringOption(),
      registerStatus = r.nextStringOption(),
      predictedCropCode = r.nextStringOption(),
      predictionStatusCode = r.nextStringOption(),
      predictedConfidence = r.nextBigDecimalOption(),
      openTaskCount = r.nextLongOption().getOrElse(0L),
      cropCheck = r.nextString(),
      areaCheck = r.nextString(),
    )
  }

  private val CheckCode = "[A-Z_]{1,30}"

  override def insuranceCheck(session: CSSession, req: InsuranceCheckReq): Task[InsuranceCheckResult] =
    for {
      _       <- ZIO.fail(CSError.Validation("Invalid check code")).when((req.cropCheck ++ req.areaCheck).exists(!_.matches(CheckCode)))
      mine    <- scope.villageIds(session)
      base     = s"season_id = '${req.seasonId}' AND village_id = ANY(${uuidArray(req.villageId.fold(mine)(v => mine.filter(_ == v)))})"
      filter   = base + req.cropCheck.fold("")(c => s" AND crop_check = '$c'") + req.areaCheck.fold("")(a => s" AND area_check = '$a'")
      rows    <- db.run(
                   sql"""SELECT id, parcel_id, scheme, external_ref, insured_name, declared_crop_code, insured_area_ha, sum_insured, declared_on,
                                source, is_simulated, village_id, village_name, mandal_name, survey_number, parcel_area_ha, register_crop_code,
                                register_status, predicted_crop_code, prediction_status_code, predicted_confidence, open_task_count, crop_check, area_check
                         FROM v_insurance_check WHERE #$filter
                         ORDER BY CASE crop_check WHEN 'VERIFIED_MISMATCH' THEN 0 WHEN 'NO_CROP_SIGNAL' THEN 1 WHEN 'SATELLITE_MISMATCH' THEN 2 ELSE 3 END,
                                  CASE area_check WHEN 'EXCEEDS_PARCEL' THEN 0 ELSE 1 END, external_ref
                         LIMIT 2000""".as[InsuranceCheckRow],
                 )
      byCrop  <- db.run(sql"SELECT crop_check, count(*) FROM v_insurance_check WHERE #$base GROUP BY 1".as[(String, Long)])
      byArea  <- db.run(sql"SELECT area_check, count(*) FROM v_insurance_check WHERE #$base GROUP BY 1".as[(String, Long)])
    } yield InsuranceCheckResult(rows.toList, byCrop.toMap, byArea.toMap, byCrop.map(_._2).sum)

  // ---------------------------------------------------------------- procurement
  private given GetResult[ProcurementRow] = GetResult { r =>
    ProcurementRow(
      basis = r.nextString(),
      districtName = r.nextString(),
      mandalId = UUID.fromString(r.nextString()),
      mandalName = r.nextString(),
      cropCode = r.nextString(),
      produce = r.nextString(),
      harvestWeek = r.nextDateOption().map(_.toLocalDate),
      areaHa = r.nextBigDecimal(),
      tonnes = r.nextBigDecimal(),
      yieldTPerHa = r.nextBigDecimal(),
      yieldIsAssumption = r.nextBoolean(),
    )
  }

  /** Expected arrivals = area x yield norm, bucketed by the ISO week harvest is expected.
    * Mandals with a wall-to-wall satellite estimate use it; elsewhere parcels contribute their register crop
    * (verified) or, failing that, their predicted crop - each row says which basis it uses. */
  override def procurement(session: CSSession, req: ProcurementReq): Task[List[ProcurementRow]] =
    for {
      _       <- ZIO.fail(CSError.Validation("Invalid crop code", Some("cropCode"))).when(req.cropCode.exists(!_.matches("[A-Z_]{1,30}")))
      mine    <- scope.villageIds(session)
      villages = uuidArray(mine)
      crop     = req.cropCode.fold("TRUE")(c => s"crop_code = '$c'")
      s        = s"'${req.seasonId}'::uuid"
      rows    <- db.run(
                   sql"""WITH season AS (SELECT * FROM crop_season WHERE id = #$s),
                         latest AS (SELECT DISTINCT ON (mandal_id) mandal_id, run_id FROM area_estimate
                                    WHERE season_id = #$s ORDER BY mandal_id, created_at DESC),
                         est AS (SELECT 'AREA_ESTIMATE'::text AS basis, a.mandal_id, c.code AS crop_code, a.harvest_week, a.estimated_ha AS area_ha
                                 FROM area_estimate a JOIN latest l ON l.run_id = a.run_id JOIN dict_crop c ON c.id = a.dict_crop_id
                                 WHERE a.harvest_week IS NOT NULL
                                   AND a.mandal_id IN (SELECT DISTINCT mandal_id FROM village WHERE id = ANY(#$villages))),
                         parcels AS (SELECT CASE WHEN st.register_crop_code IS NOT NULL THEN 'REGISTER' ELSE 'MODEL' END AS basis,
                                            st.mandal_id,
                                            coalesce(st.register_crop_code,
                                                     CASE WHEN lp.status_code IN ('PREDICTED', 'PROVISIONAL') THEN lp.crop_code END) AS crop_code,
                                            date_trunc('week', lp.expected_harvest_date)::date AS harvest_week,
                                            st.area_ha
                                     FROM v_parcel_season_status st
                                              LEFT JOIN v_latest_prediction lp ON lp.parcel_id = st.parcel_id AND lp.season_id = st.season_id
                                     WHERE st.season_id = #$s AND st.village_id = ANY(#$villages)
                                       AND st.mandal_id NOT IN (SELECT mandal_id FROM latest)),
                         allrows AS (SELECT * FROM est UNION ALL SELECT * FROM parcels WHERE crop_code IS NOT NULL AND area_ha IS NOT NULL)
                         SELECT a.basis, d.name, m.id, m.name, a.crop_code, y.produce, a.harvest_week,
                                round(sum(a.area_ha), 2), round(sum(a.area_ha * y.yield_t_per_ha), 1), y.yield_t_per_ha, y.is_assumption
                         FROM allrows a
                                  JOIN mandal m ON m.id = a.mandal_id
                                  JOIN district d ON d.id = m.district_id
                                  JOIN season se ON true
                                  JOIN dict_crop c ON c.code = a.crop_code
                                  JOIN LATERAL (SELECT * FROM crop_yield_norm n
                                                WHERE n.dict_crop_id = c.id AND n.dict_season_type_id = se.dict_season_type_id
                                                  AND (n.district_id = d.id OR n.district_id IS NULL)
                                                ORDER BY n.district_id NULLS LAST LIMIT 1) y ON true
                         WHERE #$crop
                         GROUP BY 1, 2, 3, 4, 5, 6, 7, 10, 11
                         ORDER BY d.name, m.name, a.crop_code, a.harvest_week NULLS LAST""".as[ProcurementRow],
                 )
    } yield rows.toList
}
