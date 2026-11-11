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
  def rebuildBoundaries(session: CSSession, req: GeoBoundaryRebuildReq): Task[GeoBoundaryRebuildResult]
  def geographyBrowse(session: CSSession, req: GeoBrowseReq): Task[GeoBrowseResult]
  def geographyMap(session: CSSession, req: GeoMapReq): Task[Json]
  def geographySearch(session: CSSession, req: GeoSearchReq): Task[List[GeoSearchHit]]
  def logGeographyFile(session: CSSession, req: GeoFileLog): Task[Unit]
  def geographyImportHistory(session: CSSession): Task[List[GeoFileImport]]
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
                    sqlu"""INSERT INTO district (lgd_code, name, name_te, geom, boundary_source) VALUES (${x.code}, ${x.name}, ${x.nameTe},
                             ST_Multi(ST_CollectionExtract(ST_MakeValid(ST_SetSRID(ST_GeomFromGeoJSON($gj), 4326)), 3)),
                             CASE WHEN ${gj}::text IS NULL THEN NULL ELSE 'UPLOADED' END)
                           ON CONFLICT (lgd_code) DO UPDATE SET name = excluded.name, name_te = coalesce(excluded.name_te, district.name_te),
                             geom = coalesce(excluded.geom, district.geom),
                             boundary_source = CASE WHEN excluded.geom IS NOT NULL THEN 'UPLOADED' ELSE district.boundary_source END,
                             updated_at = now()"""
                  })
             m <- DBIO.sequence(r.mandals.map { x =>
                    val gj = x.geojson.map(_.noSpaces)
                    sqlu"""INSERT INTO mandal (district_id, lgd_code, name, name_te, geom, boundary_source)
                           SELECT d.id, ${x.code}, ${x.name}, ${x.nameTe},
                                  ST_Multi(ST_CollectionExtract(ST_MakeValid(ST_SetSRID(ST_GeomFromGeoJSON($gj), 4326)), 3)),
                                  CASE WHEN ${gj}::text IS NULL THEN NULL ELSE 'UPLOADED' END
                           FROM district d WHERE d.lgd_code = ${x.districtCode}
                           ON CONFLICT (lgd_code) DO UPDATE SET name = excluded.name, name_te = coalesce(excluded.name_te, mandal.name_te),
                             geom = coalesce(excluded.geom, mandal.geom), district_id = excluded.district_id,
                             boundary_source = CASE WHEN excluded.geom IS NOT NULL THEN 'UPLOADED' ELSE mandal.boundary_source END,
                             updated_at = now()"""
                  })
             v <- DBIO.sequence(r.villages.map { x =>
                    val gj = x.geojson.map(_.noSpaces)
                    sqlu"""INSERT INTO village (mandal_id, lgd_code, name, name_te, geom)
                           SELECT m.id, ${x.code}, ${x.name}, ${x.nameTe},
                                  ST_Multi(ST_CollectionExtract(ST_MakeValid(ST_SetSRID(ST_GeomFromGeoJSON($gj), 4326)), 3))
                           FROM mandal m WHERE m.lgd_code = ${x.mandalCode}
                           ON CONFLICT (lgd_code) DO UPDATE SET name = excluded.name, name_te = coalesce(excluded.name_te, village.name_te),
                             geom = coalesce(excluded.geom, village.geom), mandal_id = excluded.mandal_id, updated_at = now()"""
                  })
             _ <- audit.action(session, "GEOGRAPHY_IMPORT", "village", None,
                    Json.obj("districts" -> Json.fromInt(d.sum), "mandals" -> Json.fromInt(m.sum), "villages" -> Json.fromInt(v.sum)))
           } yield GeoImportResult(d.sum, m.sum, v.sum))
      _ <- ZIO.fail(CSError.Validation("Some mandals/villages reference an unknown district/mandal code"))
             .when(n.mandals != r.mandals.size || n.villages != r.villages.size)
    } yield n

  override def rebuildBoundaries(session: CSSession, r: GeoBoundaryRebuildReq): Task[GeoBoundaryRebuildResult] =
    for {
      _ <- ZIO.fail(CSError.Validation("districtCodes is required", Some("districtCodes"))).when(r.districtCodes.isEmpty)
      _ <- ZIO.foreachDiscard(r.districtCodes)(requireCode(_, "districtCodes"))
      // Default: only fill outlines that are missing, so an official mandal/district boundary is never overwritten.
      onlyMissing = if (r.replaceExisting.contains(true)) "TRUE" else "geom IS NULL"
      // One district per statement: a single statement over many districts makes Postgres hash-aggregate every mandal's
      // ST_Union state at once, which spills and runs for minutes. Per district it is ~0.3 s.
      perDistrict = r.districtCodes.distinct.map { code =>
                      for {
                        _ <- sqlu"SET LOCAL enable_hashagg = off"
                        m <- sqlu"""UPDATE mandal m SET geom = u.geom, boundary_source = 'DERIVED', updated_at = now()
                                    FROM (SELECT v.mandal_id, ST_Multi(ST_CollectionExtract(ST_MakeValid(ST_Union(v.geom)), 3)) AS geom
                                          FROM village v JOIN mandal mm ON mm.id = v.mandal_id JOIN district d ON d.id = mm.district_id
                                          WHERE d.lgd_code = $code AND v.geom IS NOT NULL GROUP BY v.mandal_id) u
                                    WHERE m.id = u.mandal_id AND #${onlyMissing.replace("geom", "m.geom")}"""
                        d <- sqlu"""UPDATE district d SET geom = u.geom, boundary_source = 'DERIVED', updated_at = now()
                                    FROM (SELECT m.district_id, ST_Multi(ST_CollectionExtract(ST_MakeValid(ST_Union(m.geom)), 3)) AS geom
                                          FROM mandal m JOIN district dd ON dd.id = m.district_id
                                          WHERE dd.lgd_code = $code AND m.geom IS NOT NULL GROUP BY m.district_id) u
                                    WHERE d.id = u.district_id AND #${onlyMissing.replace("geom", "d.geom")}"""
                      } yield (m, d)
                    }
      n <- db.tx(for {
             counts <- DBIO.sequence(perDistrict)
             m       = counts.map(_._1).sum
             d       = counts.map(_._2).sum
             _      <- audit.action(session, "GEOGRAPHY_BOUNDARIES_REBUILT", "district", None,
                         Json.obj("districtCodes" -> Json.fromValues(r.districtCodes.map(Json.fromString)), "mandals" -> Json.fromInt(m),
                           "districts" -> Json.fromInt(d)))
           } yield GeoBoundaryRebuildResult(m, d))
    } yield n

  private given GetResult[GeoNode] = GetResult { r =>
    GeoNode(
      id = UUID.fromString(r.nextString()),
      level = r.nextString(),
      code = r.nextStringOption(),
      name = r.nextString(),
      nameTe = r.nextStringOption(),
      areaHa = r.nextBigDecimalOption(),
      hasBoundary = r.nextBoolean(),
      boundarySource = r.nextStringOption(),
      mandals = r.nextIntOption(),
      villages = r.nextIntOption(),
      villagesWithBoundary = r.nextIntOption(),
      parcels = r.nextIntOption(),
      createdAt = r.nextTimestamp().toInstant,
      updatedAt = r.nextTimestampOption().map(_.toInstant),
    )
  }

  private given GetResult[ParcelNode] = GetResult { r =>
    ParcelNode(UUID.fromString(r.nextString()), r.nextString(), r.nextString(), r.nextBigDecimalOption(), r.nextBigDecimalOption(), r.nextString(),
      r.nextString(), r.nextBooleanOption(), r.nextStringOption(), r.nextTimestamp().toInstant)
  }

  private val area = "round((ST_Area(x.geom::geography) / 10000)::numeric, 1)"

  /** Village counts are limited to the caller's scope; district and mandal names are master data and always listed. */
  override def geographyBrowse(session: CSSession, r: GeoBrowseReq): Task[GeoBrowseResult] =
    scope.villageIds(session).flatMap { vs =>
      val inScope = s"v.id = ANY(${uuidArray(vs)})"
      // Admins (who load geography) see every district / mandal, also ones with no village yet.
      // Officers see only districts / mandals that contain at least one of their villages.
      val all     = session.has("CS_EDIT_GEOGRAPHY")
      val dScope  = if (all) "TRUE" else s"EXISTS (SELECT 1 FROM village v JOIN mandal m ON m.id = v.mandal_id WHERE m.district_id = x.id AND $inScope)"
      val mScope  = if (all) "TRUE" else s"EXISTS (SELECT 1 FROM village v WHERE v.mandal_id = x.id AND $inScope)"
      val districts =
        sql"""SELECT x.id, 'district', x.lgd_code, x.name, x.name_te, #$area, x.geom IS NOT NULL, x.boundary_source,
                     (SELECT count(*)::int FROM mandal m WHERE m.district_id = x.id),
                     (SELECT count(*)::int FROM village v JOIN mandal m ON m.id = v.mandal_id WHERE m.district_id = x.id AND #$inScope),
                     (SELECT count(v.geom)::int FROM village v JOIN mandal m ON m.id = v.mandal_id WHERE m.district_id = x.id AND #$inScope),
                     (SELECT count(*)::int FROM land_parcel lp JOIN village v ON v.id = lp.village_id JOIN mandal m ON m.id = v.mandal_id
                      WHERE m.district_id = x.id AND lp.active AND #$inScope),
                     x.created_at, x.updated_at
              FROM district x"""
      val mandals =
        sql"""SELECT x.id, 'mandal', x.lgd_code, x.name, x.name_te, #$area, x.geom IS NOT NULL, x.boundary_source, NULL::int,
                     (SELECT count(*)::int FROM village v WHERE v.mandal_id = x.id AND #$inScope),
                     (SELECT count(v.geom)::int FROM village v WHERE v.mandal_id = x.id AND #$inScope),
                     (SELECT count(*)::int FROM land_parcel lp JOIN village v ON v.id = lp.village_id WHERE v.mandal_id = x.id AND lp.active AND #$inScope),
                     x.created_at, x.updated_at
              FROM mandal x"""
      val villages =
        sql"""SELECT x.id, 'village', x.lgd_code, x.name, x.name_te, #$area, x.geom IS NOT NULL,
                     CASE WHEN x.geom IS NULL THEN NULL ELSE 'UPLOADED' END, NULL::int, NULL::int, NULL::int,
                     (SELECT count(*)::int FROM land_parcel lp WHERE lp.village_id = x.id AND lp.active), x.created_at, x.updated_at
              FROM village x"""
      val q = (r.districtId, r.mandalId, r.villageId) match {
        case (_, _, Some(v))       =>
          for {
            parent  <- (villages concat sql" WHERE x.id = $v AND x.id = ANY(#${uuidArray(vs)})").as[GeoNode].headOption
            parcels <- sql"""SELECT lp.id, lp.survey_number, lp.subdivision, lp.area_ha, lp.recorded_area_ha, ps.code, gs.code,
                                     CASE WHEN lp.geom IS NULL OR vv.geom IS NULL THEN NULL ELSE ST_Within(ST_PointOnSurface(lp.geom), vv.geom) END,
                                     lp.source_reference, lp.updated_at
                              FROM land_parcel lp JOIN village vv ON vv.id = lp.village_id
                                   JOIN dict_parcel_source ps ON ps.id = lp.dict_parcel_source_id
                                   JOIN dict_geometry_status gs ON gs.id = lp.dict_geometry_status_id
                              WHERE lp.village_id = $v AND lp.active AND vv.id = ANY(#${uuidArray(vs)})
                              ORDER BY length(lp.survey_number), lp.survey_number, lp.subdivision""".as[ParcelNode]
          } yield GeoBrowseResult(parent, Nil, parcels.toList)
        case (_, Some(m), None)    =>
          for {
            parent   <- (mandals concat sql" WHERE x.id = $m AND #$mScope").as[GeoNode].headOption
            children <- (villages concat sql" WHERE x.mandal_id = $m AND x.id = ANY(#${uuidArray(vs)}) ORDER BY x.name").as[GeoNode]
          } yield GeoBrowseResult(parent, children.toList, Nil)
        case (Some(d), None, None) =>
          for {
            parent   <- (districts concat sql" WHERE x.id = $d AND #$dScope").as[GeoNode].headOption
            children <- (mandals concat sql" WHERE x.district_id = $d AND #$mScope ORDER BY x.name").as[GeoNode]
          } yield GeoBrowseResult(parent, children.toList, Nil)
        case (None, None, None)    =>
          (districts concat sql" WHERE #$dScope ORDER BY x.name").as[GeoNode].map(cs => GeoBrowseResult(None, cs.toList, Nil))
      }
      db.run(q)
    }

  /** None: all district outlines. A district: its outline + its mandals. A mandal: its outline + its villages.
    * Feature properties: id, name, code, kind (district | mandal | village). */
  override def geographyMap(session: CSSession, r: GeoMapReq): Task[Json] = {
    def feature(kind: String, tol: Double) =
      s"""json_build_object('type', 'Feature', 'properties', json_build_object('id', x.id, 'name', x.name, 'code', x.lgd_code, 'kind', '$kind'),
                            'geometry', ST_AsGeoJSON(ST_SimplifyPreserveTopology(x.geom, $tol), 6)::json)"""
    scope.villageIds(session).flatMap { vs =>
      val inScope = s"v.id = ANY(${uuidArray(vs)})"
      val all     = session.has("CS_EDIT_GEOGRAPHY")
      val dScope  = if (all) "TRUE" else s"EXISTS (SELECT 1 FROM village v JOIN mandal m ON m.id = v.mandal_id WHERE m.district_id = x.id AND $inScope)"
      val mScope  = if (all) "TRUE" else s"EXISTS (SELECT 1 FROM village v WHERE v.mandal_id = x.id AND $inScope)"
      val query = (r.districtId, r.mandalId, r.villageId) match {
        case (_, _, Some(v))       =>
          sql"""SELECT coalesce(json_agg(f), '[]'::json)::text FROM (
                  SELECT #${feature("village", 0.00001)} AS f FROM village x WHERE x.id = $v AND x.geom IS NOT NULL AND x.id = ANY(#${uuidArray(vs)})
                  UNION ALL
                  SELECT json_build_object('type', 'Feature',
                           'properties', json_build_object('id', p.id, 'kind', 'parcel', 'code', p.survey_number,
                                           'name', 'Sy.No ' || p.survey_number || CASE WHEN p.subdivision <> '' THEN '/' || p.subdivision ELSE '' END),
                           'geometry', ST_AsGeoJSON(p.geom, 7)::json)
                  FROM land_parcel p WHERE p.village_id = $v AND p.active AND p.geom IS NOT NULL AND p.village_id = ANY(#${uuidArray(vs)})) t""".as[String].head
        case (_, Some(m), None)    =>
          sql"""SELECT coalesce(json_agg(f), '[]'::json)::text FROM (
                  SELECT #${feature("mandal", 0.0001)} AS f FROM mandal x WHERE x.id = $m AND x.geom IS NOT NULL AND #$mScope
                  UNION ALL
                  SELECT #${feature("village", 0.00002)} FROM village x
                  WHERE x.mandal_id = $m AND x.geom IS NOT NULL AND x.id = ANY(#${uuidArray(vs)})) t""".as[String].head
        case (Some(d), None, None) =>
          sql"""SELECT coalesce(json_agg(f), '[]'::json)::text FROM (
                  SELECT #${feature("district", 0.0003)} AS f FROM district x WHERE x.id = $d AND x.geom IS NOT NULL AND #$dScope
                  UNION ALL
                  SELECT #${feature("mandal", 0.0001)} FROM mandal x WHERE x.district_id = $d AND x.geom IS NOT NULL AND #$mScope) t""".as[String].head
        case (None, None, None)    =>
          sql"""SELECT coalesce(json_agg(f), '[]'::json)::text FROM (
                  SELECT #${feature("district", 0.0005)} AS f FROM district x WHERE x.geom IS NOT NULL AND #$dScope) t""".as[String].head
      }
      db.run(query).map(s =>
        Json.obj("type" -> Json.fromString("FeatureCollection"), "features" -> io.circe.parser.parse(s).getOrElse(Json.arr())),
      )
    }
  }

  private given GetResult[GeoSearchHit] = GetResult { r =>
    GeoSearchHit(r.nextString(), UUID.fromString(r.nextString()), r.nextStringOption(), r.nextString(), r.nextStringOption(), r.nextString(),
      r.nextStringOption().map(UUID.fromString), r.nextStringOption().map(UUID.fromString))
  }

  override def geographySearch(session: CSSession, r: GeoSearchReq): Task[List[GeoSearchHit]] = {
    val q = r.query.trim
    if (q.length < 2) ZIO.succeed(Nil)
    else
      scope.villageIds(session).flatMap { vs =>
        val all    = session.has("CS_EDIT_GEOGRAPHY")
        val inV    = s"vv.id = ANY(${uuidArray(vs)})"
        val dScope = if (all) "TRUE" else s"EXISTS (SELECT 1 FROM village vv JOIN mandal mm ON mm.id = vv.mandal_id WHERE mm.district_id = d.id AND $inV)"
        val mScope = if (all) "TRUE" else s"EXISTS (SELECT 1 FROM village vv WHERE vv.mandal_id = m.id AND $inV)"
        val like = s"%${q.toLowerCase.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")}%"
        db.run(
          sql"""SELECT * FROM (
                  SELECT 'district' AS level, d.id, d.lgd_code, d.name, d.name_te, 'Telangana' AS path, NULL::text, NULL::text, 1 AS ord
                  FROM district d WHERE (lower(d.name) LIKE $like OR d.lgd_code = $q OR d.name_te LIKE $like) AND #$dScope
                  UNION ALL
                  SELECT 'mandal', m.id, m.lgd_code, m.name, m.name_te, d.name, d.id::text, NULL::text, 2
                  FROM mandal m JOIN district d ON d.id = m.district_id
                  WHERE (lower(m.name) LIKE $like OR m.lgd_code = $q OR m.name_te LIKE $like) AND #$mScope
                  UNION ALL
                  SELECT 'village', v.id, v.lgd_code, v.name, v.name_te, d.name || ' › ' || m.name, d.id::text, m.id::text, 3
                  FROM village v JOIN mandal m ON m.id = v.mandal_id JOIN district d ON d.id = m.district_id
                  WHERE (lower(v.name) LIKE $like OR v.lgd_code = $q OR v.name_te LIKE $like) AND v.id = ANY(#${uuidArray(vs)})
                ) t ORDER BY ord, name LIMIT 40""".as[(String, String, Option[String], String, Option[String], String, Option[String], Option[String], Int)],
        ).map(_.toList.map { case (l, id, c, n, te, p, d, m, _) =>
          GeoSearchHit(l, UUID.fromString(id), c, n, te, p, d.map(UUID.fromString), m.map(UUID.fromString))
        })
      }
  }

  override def logGeographyFile(session: CSSession, r: GeoFileLog): Task[Unit] =
    db.run(audit.action(session, "GEOGRAPHY_FILE_IMPORTED", "geography", None, Json.obj(
      "level" -> Json.fromString(r.level), "fileName" -> Json.fromString(r.fileName.take(200)), "format" -> Json.fromString(r.format),
      "rowsRead" -> Json.fromInt(r.rowsRead), "imported" -> Json.fromInt(r.imported), "skipped" -> Json.fromInt(r.skipped),
      "withBoundary" -> Json.fromInt(r.withBoundary), "outcome" -> Json.fromString(r.outcome.take(500)),
      "problems" -> Json.fromValues(r.problems.take(200).map(p => Json.fromString(p.take(300)))),
    ))).unit

  override def geographyImportHistory(session: CSSession): Task[List[GeoFileImport]] =
    db.run(
      sql"""SELECT a.occurred_at, u.username, p.full_name, a.detail::text
            FROM audit_log a LEFT JOIN user_role u ON u.id = a.actor_id LEFT JOIN person p ON p.id = u.person_id
            WHERE a.action = 'GEOGRAPHY_FILE_IMPORTED' ORDER BY a.occurred_at DESC LIMIT 200"""
        .as[(Timestamp, Option[String], Option[String], String)],
    ).map(_.toList.map { case (at, user, name, d) =>
      val j = io.circe.parser.parse(d).getOrElse(Json.obj()).hcursor
      GeoFileImport(
        occurredAt = at.toInstant, username = user, fullName = name,
        level = j.get[String]("level").getOrElse(""), fileName = j.get[String]("fileName").getOrElse(""),
        format = j.get[String]("format").getOrElse(""), rowsRead = j.get[Int]("rowsRead").getOrElse(0),
        imported = j.get[Int]("imported").getOrElse(0), skipped = j.get[Int]("skipped").getOrElse(0),
        withBoundary = j.get[Int]("withBoundary").getOrElse(0), outcome = j.get[String]("outcome").getOrElse(""),
        problems = j.get[List[String]]("problems").getOrElse(Nil),
      )
    })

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
      // A row whose village is unknown or outside the caller's area is skipped and reported, not the whole batch.
      skipped  = rows.flatMap { p =>
                   villages.get(p.villageCode) match {
                     case None                         => Some(ParcelSkip(p.sourceReference, s"Village code ${p.villageCode} is not loaded (import it under Geography first)"))
                     case Some(v) if !mine.contains(v) => Some(ParcelSkip(p.sourceReference, s"Village code ${p.villageCode} is outside your assigned area"))
                     case _                            => None
                   }
                 }
      skipRefs = skipped.map(_.sourceReference).toSet
      ok       = rows.filterNot(p => skipRefs.contains(p.sourceReference))
      out     <- if (ok.isEmpty) ZIO.succeed(Nil) else db.tx(for {
                   statusValid   <- Dict.id(Dict.GeometryStatus, "VALID")
                   statusUnver   <- Dict.id(Dict.GeometryStatus, "UNVERIFIED")
                   statusMissing <- Dict.id(Dict.GeometryStatus, "MISSING")
                   res           <- DBIO.sequence(ok.map { p =>
                                      val vid = villages(p.villageCode)
                                      val gj  = p.geojson.filterNot(_.isNull).map(_.noSpaces)
                                      val ver = p.sourceVersion.getOrElse("v1")
                                      for {
                                        src   <- Dict.id(Dict.ParcelSource, p.sourceCode)
                                        valid <- gj.fold(DBIO.successful(true): DBIO[Boolean])(g =>
                                                   sql"SELECT ST_IsValid(ST_SetSRID(ST_GeomFromGeoJSON($g), 4326))".as[Boolean].head)
                                        // Only an authorised cadastral boundary is "VALID"; research / survey boundaries stay UNVERIFIED.
                                        status = if (gj.isEmpty) statusMissing else if (valid && p.sourceCode == "OFFICIAL") statusValid else statusUnver
                                        row  <- sql"""INSERT INTO land_parcel (village_id, survey_number, subdivision, geom, recorded_area_ha,
                                                         dict_parcel_source_id, dict_geometry_status_id, source_reference, source_version)
                                                      VALUES ($vid, ${p.surveyNumber}, ${p.subdivision.getOrElse("")},
                                                         ST_Multi(ST_CollectionExtract(ST_MakeValid(ST_SetSRID(ST_GeomFromGeoJSON($gj), 4326)), 3)),
                                                         ${p.recordedAreaHa}, $src, $status, ${p.sourceReference}, $ver)
                                                      ON CONFLICT (village_id, survey_number, subdivision, source_version) DO UPDATE SET
                                                         geom = coalesce(excluded.geom, land_parcel.geom),
                                                         recorded_area_ha = coalesce(excluded.recorded_area_ha, land_parcel.recorded_area_ha),
                                                         dict_parcel_source_id = excluded.dict_parcel_source_id,
                                                         dict_geometry_status_id = CASE WHEN excluded.geom IS NULL AND land_parcel.geom IS NOT NULL
                                                                                        THEN land_parcel.dict_geometry_status_id
                                                                                        ELSE excluded.dict_geometry_status_id END,
                                                         source_reference = excluded.source_reference, active = true, updated_at = now()
                                                      RETURNING id, (xmax = 0),
                                                         ST_Within(ST_PointOnSurface(geom), (SELECT geom FROM village WHERE id = $vid))"""
                                                  .as[(UUID, Boolean, Option[Boolean])].head
                                      } yield (p.sourceReference, row._1, row._2, row._3.contains(false), !valid, gj.isEmpty)
                                    })
                   _             <- audit.action(session, "PARCEL_IMPORT", "land_parcel", None,
                                      Json.obj("rows" -> Json.fromInt(rows.size), "skipped" -> Json.fromInt(skipped.size),
                                        "sources" -> Json.fromString(rows.map(_.sourceCode).distinct.mkString(","))))
                 } yield res)
    } yield ParcelImportResult(
      inserted = out.count(_._3),
      updated = out.count(!_._3),
      outsideVillage = out.count(_._4),
      repairedGeometry = out.count(_._5),
      withoutBoundary = out.count(_._6),
      parcelIds = out.map(r => r._1 -> r._2).toMap,
      skipped = skipped,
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
      calendarAreaHa = r.nextBigDecimalOption().getOrElse(BigDecimal(0)),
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
                         est AS (SELECT 'AREA_ESTIMATE'::text AS basis, a.mandal_id, c.code AS crop_code, a.harvest_week AS harvest_date, a.estimated_ha AS area_ha
                                 FROM area_estimate a JOIN latest l ON l.run_id = a.run_id JOIN dict_crop c ON c.id = a.dict_crop_id
                                 WHERE a.harvest_week IS NOT NULL
                                   AND a.mandal_id IN (SELECT DISTINCT mandal_id FROM village WHERE id = ANY(#$villages))),
                         parcels AS (SELECT CASE WHEN st.register_crop_code IS NOT NULL THEN 'REGISTER' ELSE 'MODEL' END AS basis,
                                            st.mandal_id,
                                            coalesce(st.register_crop_code,
                                                     CASE WHEN lp.status_code IN ('PREDICTED', 'PROVISIONAL') THEN lp.crop_code END) AS crop_code,
                                            lp.expected_harvest_date AS harvest_date,
                                            st.area_ha
                                     FROM v_parcel_season_status st
                                              LEFT JOIN v_latest_prediction lp ON lp.parcel_id = st.parcel_id AND lp.season_id = st.season_id
                                     WHERE st.season_id = #$s AND st.village_id = ANY(#$villages)
                                       AND st.mandal_id NOT IN (SELECT mandal_id FROM latest)),
                         allrows AS (SELECT * FROM est UNION ALL SELECT * FROM parcels WHERE crop_code IS NOT NULL AND area_ha IS NOT NULL),
                         -- A satellite harvest date outside the crop normal window, or none at all, is replaced by the
                         -- crop calendar typical day (crop_yield_norm.harvest_*_day, days after the season start).
                         dated AS (SELECT a.basis, d.name AS district_name, m.id AS mandal_id, m.name AS mandal_name, a.crop_code, y.produce,
                                          a.area_ha, y.yield_t_per_ha, y.is_assumption,
                                          (y.harvest_typical_day IS NOT NULL AND (a.harvest_date IS NULL OR a.harvest_date NOT BETWEEN
                                              se.start_date + y.harvest_earliest_day AND se.start_date + y.harvest_latest_day)) AS from_calendar,
                                          y.harvest_typical_day, se.start_date, a.harvest_date
                                   FROM allrows a
                                            JOIN mandal m ON m.id = a.mandal_id
                                            JOIN district d ON d.id = m.district_id
                                            JOIN season se ON true
                                            JOIN dict_crop c ON c.code = a.crop_code
                                            JOIN LATERAL (SELECT * FROM crop_yield_norm n
                                                          WHERE n.dict_crop_id = c.id AND n.dict_season_type_id = se.dict_season_type_id
                                                            AND (n.district_id = d.id OR n.district_id IS NULL)
                                                          ORDER BY n.district_id NULLS LAST LIMIT 1) y ON true
                                   WHERE #$crop)
                         SELECT basis, district_name, mandal_id, mandal_name, crop_code, produce,
                                date_trunc('week', CASE WHEN from_calendar THEN start_date + harvest_typical_day ELSE harvest_date END)::date AS week,
                                round(sum(area_ha), 2), round(sum(area_ha * yield_t_per_ha), 1), yield_t_per_ha, is_assumption,
                                round(sum(area_ha) FILTER (WHERE from_calendar), 2)
                         FROM dated
                         GROUP BY 1, 2, 3, 4, 5, 6, 7, 10, 11
                         ORDER BY district_name, mandal_name, crop_code, week NULLS LAST""".as[ProcurementRow],
                 )
    } yield rows.toList
}
