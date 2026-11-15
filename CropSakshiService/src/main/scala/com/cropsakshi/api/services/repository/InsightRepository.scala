package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PostGis
import com.cropsakshi.api.util.Time.now
import io.circe.Json
import zio.*

import java.sql.Date
import java.time.{ Instant, LocalDate }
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
  /** Insert by LGD code, or update: names always, Telugu name and outline only when the file has them. */
  override def importGeography(session: CSSession, r: GeoImportReq): Task[GeoImportResult] =
    for {
      _ <- ZIO.fail(CSError.Validation("Nothing to import")).when(r.districts.isEmpty && r.mandals.isEmpty && r.villages.isEmpty)
      _ <- ZIO.fail(CSError.Validation(s"At most ${InsightRepository.MaxBatch} villages per call")).when(r.villages.size > InsightRepository.MaxBatch)
      _ <- ZIO.foreachDiscard(r.districts.map(_.code) ++ r.mandals.map(_.code) ++ r.villages.map(_.code))(requireCode(_, "code"))
      n <- db.tx(for {
             d <- DBIO.sequence(r.districts.map { x =>
                    for {
                      geom <- PostGis.polygons(x.geojson)
                      old  <- Tables.District.filter(_.lgdCode === x.code).map(d => (d.id, d.nameTe)).result.headOption
                      _    <- old match {
                                case Some((id, te)) =>
                                  val q = Tables.District.filter(_.id === id)
                                  q.map(d => (d.name, d.nameTe, d.updatedAt)).update((x.name, x.nameTe.orElse(te), Some(now()))) >>
                                    geom.fold(DBIO.successful(0))(g => q.map(d => (d.geom, d.boundarySource)).update((Some(g), Some("UPLOADED"))))
                                case None           =>
                                  Tables.District += Tables.DistrictRow(UUID.randomUUID(), Some(x.code), x.name, x.nameTe, geom, createdAt = now(),
                                    boundarySource = geom.map(_ => "UPLOADED"), updatedAt = Some(now()))
                              }
                    } yield 1
                  })
             m <- DBIO.sequence(r.mandals.map { x =>
                    Tables.District.filter(_.lgdCode === x.districtCode).map(_.id).result.headOption.flatMap {
                      case None           => DBIO.successful(0) // unknown district: reported below
                      case Some(district) =>
                        for {
                          geom <- PostGis.polygons(x.geojson)
                          old  <- Tables.Mandal.filter(_.lgdCode === x.code).map(m => (m.id, m.nameTe)).result.headOption
                          _    <- old match {
                                    case Some((id, te)) =>
                                      val q = Tables.Mandal.filter(_.id === id)
                                      q.map(m => (m.name, m.nameTe, m.districtId, m.updatedAt)).update((x.name, x.nameTe.orElse(te), district, Some(now()))) >>
                                        geom.fold(DBIO.successful(0))(g => q.map(m => (m.geom, m.boundarySource)).update((Some(g), Some("UPLOADED"))))
                                    case None           =>
                                      Tables.Mandal += Tables.MandalRow(UUID.randomUUID(), district, Some(x.code), x.name, x.nameTe, geom, createdAt = now(),
                                        boundarySource = geom.map(_ => "UPLOADED"), updatedAt = Some(now()))
                                  }
                        } yield 1
                    }
                  })
             v <- DBIO.sequence(r.villages.map { x =>
                    Tables.Mandal.filter(_.lgdCode === x.mandalCode).map(_.id).result.headOption.flatMap {
                      case None         => DBIO.successful(0)
                      case Some(mandal) =>
                        for {
                          geom <- PostGis.polygons(x.geojson)
                          old  <- Tables.Village.filter(_.lgdCode === x.code).map(v => (v.id, v.nameTe)).result.headOption
                          _    <- old match {
                                    case Some((id, te)) =>
                                      val q = Tables.Village.filter(_.id === id)
                                      q.map(v => (v.name, v.nameTe, v.mandalId, v.updatedAt)).update((x.name, x.nameTe.orElse(te), mandal, Some(now()))) >>
                                        geom.fold(DBIO.successful(0))(g => q.map(_.geom).update(Some(g)))
                                    case None           =>
                                      Tables.Village += Tables.VillageRow(UUID.randomUUID(), mandal, Some(x.code), x.name, x.nameTe, geom,
                                        createdAt = now(), updatedAt = Some(now()))
                                  }
                        } yield 1
                    }
                  })
             _ <- audit.action(session, "GEOGRAPHY_IMPORT", "village", None,
                    Json.obj("districts" -> Json.fromInt(d.sum), "mandals" -> Json.fromInt(m.sum), "villages" -> Json.fromInt(v.sum)))
           } yield GeoImportResult(d.sum, m.sum, v.sum))
      _ <- ZIO.fail(CSError.Validation("Some mandals/villages reference an unknown district/mandal code"))
             .when(n.mandals != r.mandals.size || n.villages != r.villages.size)
    } yield n

  /** The one place left on plain SQL: an UPDATE from a spatial union (ST_Union aggregate) per mandal / district, with a
    * per-transaction planner setting. Slick's typed API can express neither. `code` is bound; `onlyMissing` is a constant. */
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

  // Which districts / mandals the caller sees. Admins (who load geography) see every district / mandal, also ones with
  // no village yet; officers only those containing at least one of their villages.
  private def mine(session: CSSession) = ScopeRepository.villageIdsOf(session.userRoleId)
  private def districtVisible(session: CSSession, d: Rep[UUID]): Rep[Boolean] =
    if (session.has("CS_EDIT_GEOGRAPHY")) LiteralColumn(true)
    else (Tables.Village join Tables.Mandal on (_.mandalId === _.id)).filter { case (v, m) => m.districtId === d && (v.id in mine(session)) }.exists
  private def mandalVisible(session: CSSession, m: Rep[UUID]): Rep[Boolean] =
    if (session.has("CS_EDIT_GEOGRAPHY")) LiteralColumn(true)
    else Tables.Village.filter(v => v.mandalId === m && (v.id in mine(session))).exists

  private def hectares1(a: Option[BigDecimal]) = a.map(_.setScale(1, BigDecimal.RoundingMode.HALF_UP))

  /** Village counts are limited to the caller's scope; district and mandal names are master data and always listed. */
  override def geographyBrowse(session: CSSession, r: GeoBrowseReq): Task[GeoBrowseResult] = {
    val villagesInScope = Tables.Village.filter(_.id in mine(session))
    val activeParcels   = Tables.LandParcel.filter(_.active)

    def districts(q: Query[Tables.District, Tables.DistrictRow, Seq]): DBIO[Seq[GeoNode]] =
      q.map { x =>
        val vs = (villagesInScope join Tables.Mandal on (_.mandalId === _.id)).filter(_._2.districtId === x.id).map(_._1)
        (x.id, x.lgdCode, x.name, x.nameTe, PostGis.areaHa(x.geom), x.geom.isDefined, x.boundarySource,
          Tables.Mandal.filter(_.districtId === x.id).length, vs.length, vs.filter(_.geom.isDefined).length,
          (activeParcels join vs on (_.villageId === _.id)).length, x.createdAt, x.updatedAt)
      }.result.map(_.map { case (id, code, name, te, area, has, src, ms, vs, vb, ps, at, up) =>
        GeoNode(id, "district", code, name, te, hectares1(area), has, src, Some(ms), Some(vs), Some(vb), Some(ps), at.toInstant, up.map(_.toInstant))
      })

    def mandals(q: Query[Tables.Mandal, Tables.MandalRow, Seq]): DBIO[Seq[GeoNode]] =
      q.map { x =>
        val vs = villagesInScope.filter(_.mandalId === x.id)
        (x.id, x.lgdCode, x.name, x.nameTe, PostGis.areaHa(x.geom), x.geom.isDefined, x.boundarySource,
          vs.length, vs.filter(_.geom.isDefined).length, (activeParcels join vs on (_.villageId === _.id)).length, x.createdAt, x.updatedAt)
      }.result.map(_.map { case (id, code, name, te, area, has, src, vs, vb, ps, at, up) =>
        GeoNode(id, "mandal", code, name, te, hectares1(area), has, src, None, Some(vs), Some(vb), Some(ps), at.toInstant, up.map(_.toInstant))
      })

    def villages(q: Query[Tables.Village, Tables.VillageRow, Seq]): DBIO[Seq[GeoNode]] =
      q.map(x => (x.id, x.lgdCode, x.name, x.nameTe, PostGis.areaHa(x.geom), x.geom.isDefined,
          activeParcels.filter(_.villageId === x.id).length, x.createdAt, x.updatedAt))
        .result.map(_.map { case (id, code, name, te, area, has, ps, at, up) =>
          GeoNode(id, "village", code, name, te, hectares1(area), has, Option.when(has)("UPLOADED"), None, None, None, Some(ps), at.toInstant,
            up.map(_.toInstant))
        })

    val q: DBIO[GeoBrowseResult] = (r.districtId, r.mandalId, r.villageId) match {
      case (_, _, Some(v))       =>
        for {
          parent  <- villages(villagesInScope.filter(_.id === v)).map(_.headOption)
          parcels <- (for {
                       lp <- activeParcels if lp.villageId === v
                       vv <- villagesInScope if vv.id === lp.villageId
                       ps <- Tables.DictParcelSource if ps.id === lp.dictParcelSourceId
                       gs <- Tables.DictGeometryStatus if gs.id === lp.dictGeometryStatusId
                     } yield (lp, ps.code, gs.code, lp.geom.pointOnSurface.within(vv.geom)))
                       .map { case (lp, ps, gs, inside) =>
                         (lp.id, lp.surveyNumber, lp.subdivision, lp.areaHa, lp.recordedAreaHa, ps, gs, inside, lp.sourceReference, lp.updatedAt)
                       }.result
        } yield GeoBrowseResult(parent, Nil,
          parcels.toList
            .sortBy { case (_, sy, sub, _, _, _, _, _, _, _) => (sy.length, sy, sub) }
            .map { case (id, sy, sub, area, rec, ps, gs, inside, ref, up) => ParcelNode(id, sy, sub, area, rec, ps, gs, inside, ref, up.toInstant) })
      case (_, Some(m), None)    =>
        for {
          parent   <- mandals(Tables.Mandal.filter(x => x.id === m && mandalVisible(session, x.id))).map(_.headOption)
          children <- villages(villagesInScope.filter(_.mandalId === m).sortBy(_.name))
        } yield GeoBrowseResult(parent, children.toList, Nil)
      case (Some(d), None, None) =>
        for {
          parent   <- districts(Tables.District.filter(x => x.id === d && districtVisible(session, x.id))).map(_.headOption)
          children <- mandals(Tables.Mandal.filter(x => x.districtId === d && mandalVisible(session, x.id)).sortBy(_.name))
        } yield GeoBrowseResult(parent, children.toList, Nil)
      case (None, None, None)    =>
        districts(Tables.District.filter(x => districtVisible(session, x.id)).sortBy(_.name)).map(cs => GeoBrowseResult(None, cs.toList, Nil))
    }
    db.run(q)
  }

  /** None: all district outlines. A district: its outline + its mandals. A mandal: its outline + its villages.
    * Feature properties: id, name, code, kind (district | mandal | village | parcel). Outlines are simplified per zoom level. */
  override def geographyMap(session: CSSession, r: GeoMapReq): Task[Json] = {
    type Shape = (UUID, String, Option[String], Option[String]) // id, name, code, GeoJSON geometry
    def outlines(rows: DBIO[Seq[Shape]], kind: String): DBIO[Seq[Json]] =
      rows.map(_.map { case (id, name, code, geometry) =>
        Json.obj(
          "type" -> Json.fromString("Feature"),
          "properties" -> Json.obj("id" -> Json.fromString(id.toString), "name" -> Json.fromString(name),
            "code" -> code.fold(Json.Null)(Json.fromString), "kind" -> Json.fromString(kind)),
          "geometry" -> geometry.flatMap(io.circe.parser.parse(_).toOption).getOrElse(Json.Null),
        )
      })
    def districts(q: Query[Tables.District, Tables.DistrictRow, Seq], tol: Float) =
      outlines(q.filter(_.geom.isDefined).map(x => (x.id, x.name, x.lgdCode, x.geom.simplifyPreserveTopology(tol).asGeoJSON(6))).result, "district")
    def mandals(q: Query[Tables.Mandal, Tables.MandalRow, Seq], tol: Float) =
      outlines(q.filter(_.geom.isDefined).map(x => (x.id, x.name, x.lgdCode, x.geom.simplifyPreserveTopology(tol).asGeoJSON(6))).result, "mandal")
    def villages(q: Query[Tables.Village, Tables.VillageRow, Seq], tol: Float) =
      outlines(q.filter(_.geom.isDefined).map(x => (x.id, x.name, x.lgdCode, x.geom.simplifyPreserveTopology(tol).asGeoJSON(6))).result, "village")
    val inScope = Tables.Village.filter(_.id in mine(session))

    val features: DBIO[Seq[Json]] = (r.districtId, r.mandalId, r.villageId) match {
      case (_, _, Some(v))       =>
        val parcels = Tables.LandParcel.filter(p => p.villageId === v && p.active && p.geom.isDefined && (p.villageId in inScope.map(_.id)))
          .map(p => (p.id, p.surveyNumber, p.subdivision, p.geom.asGeoJSON(7))).result
          .map(_.map { case (id, sy, sub, g) => (id, "Sy.No " + sy + (if (sub.nonEmpty) "/" + sub else ""), Some(sy), g) })
        for { a <- villages(inScope.filter(_.id === v), 0.00001f); b <- outlines(parcels, "parcel") } yield a ++ b
      case (_, Some(m), None)    =>
        for {
          a <- mandals(Tables.Mandal.filter(x => x.id === m && mandalVisible(session, x.id)), 0.0001f)
          b <- villages(inScope.filter(_.mandalId === m), 0.00002f)
        } yield a ++ b
      case (Some(d), None, None) =>
        for {
          a <- districts(Tables.District.filter(x => x.id === d && districtVisible(session, x.id)), 0.0003f)
          b <- mandals(Tables.Mandal.filter(x => x.districtId === d && mandalVisible(session, x.id)), 0.0001f)
        } yield a ++ b
      case (None, None, None)    =>
        districts(Tables.District.filter(x => districtVisible(session, x.id)), 0.0005f)
    }
    db.run(features).map(fs => Json.obj("type" -> Json.fromString("FeatureCollection"), "features" -> Json.fromValues(fs)))
  }

  override def geographySearch(session: CSSession, r: GeoSearchReq): Task[List[GeoSearchHit]] = {
    val q = r.query.trim
    if (q.length < 2) ZIO.succeed(Nil)
    else {
      val like = s"%${q.toLowerCase.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")}%"
      db.run(for {
        ds <- Tables.District
                .filter(d => (d.name.toLowerCase.like(like) || d.lgdCode === q || d.nameTe.like(like)) && districtVisible(session, d.id))
                .sortBy(_.name).take(40).result
        ms <- (Tables.Mandal join Tables.District on (_.districtId === _.id))
                .filter { case (m, _) => (m.name.toLowerCase.like(like) || m.lgdCode === q || m.nameTe.like(like)) && mandalVisible(session, m.id) }
                .sortBy(_._1.name).take(40).result
        vs <- (Tables.Village.filter(_.id in mine(session)) join Tables.Mandal on (_.mandalId === _.id) join Tables.District on (_._2.districtId === _.id))
                .filter { case ((v, _), _) => v.name.toLowerCase.like(like) || v.lgdCode === q || v.nameTe.like(like) }
                .sortBy(_._1._1.name).take(40).result
      } yield {
        ds.map(d => GeoSearchHit("district", d.id, d.lgdCode, d.name, d.nameTe, "Telangana", None, None)) ++
          ms.map { case (m, d) => GeoSearchHit("mandal", m.id, m.lgdCode, m.name, m.nameTe, d.name, Some(d.id), None) } ++
          vs.map { case ((v, m), d) => GeoSearchHit("village", v.id, v.lgdCode, v.name, v.nameTe, d.name + " › " + m.name, Some(d.id), Some(m.id)) }
      }.take(40).toList)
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
    db.run(AuditRepository.fileImports("GEOGRAPHY_FILE_IMPORTED")).map(_.toList)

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
                                      val gj  = p.geojson.filterNot(_.isNull)
                                      val ver = p.sourceVersion.getOrElse("v1")
                                      val sub = p.subdivision.getOrElse("")
                                      for {
                                        src   <- Dict.id(Dict.ParcelSource, p.sourceCode)
                                        valid <- gj.fold(DBIO.successful(true))(PostGis.isValid)
                                        geom  <- PostGis.polygons(gj)
                                        // Only an authorised cadastral boundary is "VALID"; research / survey boundaries stay UNVERIFIED.
                                        status = if (gj.isEmpty) statusMissing else if (valid && p.sourceCode == "OFFICIAL") statusValid else statusUnver
                                        same   = Tables.LandParcel.filter(x => x.villageId === vid && x.surveyNumber === p.surveyNumber &&
                                                   x.subdivision === sub && x.sourceVersion === ver)
                                        old   <- same.map(x => (x.id, x.geom.isDefined, x.recordedAreaHa, x.dictGeometryStatusId)).result.headOption
                                        id    <- old match {
                                                   case Some((id, hadGeom, rec, oldStatus)) =>
                                                     // A file without a boundary keeps the stored one and its status.
                                                     val q = Tables.LandParcel.filter(_.id === id)
                                                     for {
                                                       _ <- q.map(x => (x.recordedAreaHa, x.dictParcelSourceId, x.dictGeometryStatusId, x.sourceReference, x.active, x.updatedAt))
                                                              .update((p.recordedAreaHa.orElse(rec), src, if (geom.isEmpty && hadGeom) oldStatus else status,
                                                                Some(p.sourceReference), true, now()))
                                                       _ <- geom.fold(DBIO.successful(0))(g => q.map(_.geom).update(Some(g)))
                                                     } yield id
                                                   case None                                =>
                                                     val id = UUID.randomUUID()
                                                     (Tables.LandParcel += Tables.LandParcelRow(id, vid, p.surveyNumber, sub, geom, None, p.recordedAreaHa, src,
                                                       status, Some(p.sourceReference), ver, now(), None, active = true, createdAt = now(), updatedAt = now()))
                                                       .map(_ => id)
                                                 }
                                        inside <- (Tables.LandParcel.filter(_.id === id) join Tables.Village on (_.villageId === _.id))
                                                    .map { case (lp, v) => lp.geom.pointOnSurface.within(v.geom) }.result.head
                                      } yield (p.sourceReference, id, old.isEmpty, inside.contains(false), !valid, gj.isEmpty)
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
  /** One row per season type, year, district, mandal and crop name: a re-import replaces the numbers. */
  override def importOfficialAreas(session: CSSession, rows: List[OfficialAreaRow]): Task[ImportCount] =
    for {
      _ <- limit(rows)
      _ <- ZIO.foreachDiscard(rows)(r =>
             ZIO.fail(CSError.Validation("Areas must be >= 0", Some("actualAreaHa")))
               .when(r.actualAreaHa.exists(_ < 0) || r.normalAreaHa.exists(_ < 0)),
           )
      n <- db.tx(for {
             types     <- Tables.DictSeasonType.map(t => (t.code, t.id)).result.map(_.toMap)
             districts <- Tables.District.filter(_.lgdCode inSet rows.flatMap(_.districtCode)).map(d => (d.lgdCode, d.id)).result
                            .map(_.collect { case (Some(c), id) => c -> id }.toMap)
             mandals   <- Tables.Mandal.filter(_.lgdCode inSet rows.flatMap(_.mandalCode)).map(m => (m.lgdCode, m.id)).result
                            .map(_.collect { case (Some(c), id) => c -> id }.toMap)
             crops     <- Tables.DictCrop.filter(_.code inSet rows.flatMap(_.cropCode)).map(c => (c.code, c.id)).result.map(_.toMap)
             n         <- DBIO.sequence(rows.map { r =>
                            types.get(r.seasonTypeCode).fold(DBIO.successful(0)) { typeId =>
                              val row  = Tables.OfficialCropAreaRow(UUID.randomUUID(), typeId, r.agriYear, r.districtCode.flatMap(districts.get),
                                r.mandalCode.flatMap(mandals.get), r.districtName, r.mandalName, r.cropName, r.cropCode.flatMap(crops.get),
                                r.normalAreaHa, r.actualAreaHa, r.source, r.sourceUrl, now())
                              val same = Tables.OfficialCropArea.filter(o => o.dictSeasonTypeId === typeId && o.agriYear === r.agriYear &&
                                o.districtName === r.districtName && o.mandalName === r.mandalName && o.cropName === r.cropName)
                              same.map(_.id).result.headOption.flatMap {
                                case Some(id) => same.update(row.copy(id = id))
                                case None     => Tables.OfficialCropArea += row
                              }
                            }
                          })
             _         <- audit.action(session, "OFFICIAL_AREA_IMPORT", "official_crop_area", None, Json.fromInt(n.sum))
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
                  crops <- Tables.DictCrop.filter(_.code inSet r.rows.map(_.cropCode)).map(c => (c.code, c.id)).result.map(_.toMap)
                  known  = r.rows.flatMap(x => crops.get(x.cropCode).map(x -> _))
                  _     <- Tables.AreaEstimate ++= known.map { case (x, crop) =>
                             Tables.AreaEstimateRow(UUID.randomUUID(), r.seasonId, mandal, crop, x.harvestWeek.map(Date.valueOf), x.estimatedHa,
                               Some(r.cellsTotal), Some(r.cellsInsufficient), Some(r.cellSizeM), r.method, model, runId, r.jobId, now())
                           }
                  _     <- audit.action(session, "AREA_ESTIMATE_WRITE", "mandal", Some(mandal), Json.obj("run" -> Json.fromString(runId.toString)))
                } yield known.size)
      _      <- ZIO.fail(CSError.Validation("Unknown crop code in rows", Some("cropCode"))).when(n != r.rows.size)
    } yield AreaEstimateResult(runId, n)

  /** Mandals the caller may see: those containing at least one village in scope. */
  private def mandalsInScope(session: CSSession) = Tables.Village.filter(_.id in mine(session)).map(_.mandalId)

  override def areaComparison(session: CSSession, req: AreaComparisonReq): Task[List[AreaComparison]] =
    db.run(
      Tables.VAreaComparison.filter(_.mandalId in mandalsInScope(session))
        .filterOpt(req.seasonId)(_.seasonId === _)
        .sortBy(a => (a.districtName, a.mandalName, a.estimatedHa.desc))
        .result,
    ).map(_.toList.collect { case a if a.seasonId.isDefined && a.mandalId.isDefined =>
      AreaComparison(
        seasonId = a.seasonId.get, mandalId = a.mandalId.get, mandalName = a.mandalName.getOrElse(""), districtName = a.districtName.getOrElse(""),
        cropCode = a.cropCode.getOrElse(""), estimatedHa = a.estimatedHa.getOrElse(BigDecimal(0)), officialHa = a.officialHa,
        officialNormalHa = a.officialNormalHa, diffPct = a.diffPct, officialSource = a.officialSource, cellsTotal = a.cellsTotal,
        cellsInsufficient = a.cellsInsufficient, cellSizeM = a.cellSizeM, method = a.method.getOrElse(""), model = a.model,
        modelIsExperimental = a.modelIsExperimental.getOrElse(false), createdAt = a.createdAt.fold(Instant.EPOCH)(_.toInstant),
      )
    })

  // ---------------------------------------------------------------- insurance
  /** One row per policy reference: a re-import updates crop, area, sum insured and date. */
  override def importInsurance(session: CSSession, rows: List[InsuranceImportRow]): Task[ImportCount] =
    for {
      _ <- limit(rows)
      _ <- ZIO.foreachDiscard(rows)(r => requireCode(r.externalRef, "externalRef") *> requireCode(r.scheme, "scheme"))
      _ <- ZIO.fail(CSError.Validation("insuredAreaHa must be > 0", Some("insuredAreaHa"))).when(rows.exists(_.insuredAreaHa <= 0))
      mine <- scope.villageIds(session)
      ok   <- db.run(Tables.LandParcel.filter(p => p.id.inSet(rows.map(_.parcelId).toSet) && p.villageId.inSet(mine)).length.result)
      _    <- ZIO.fail(CSError.OutOfScope("Parcel")).when(ok != rows.map(_.parcelId).distinct.size)
      n    <- db.tx(for {
                crops <- Tables.DictCrop.filter(_.code inSet rows.map(_.cropCode)).map(c => (c.code, c.id)).result.map(_.toMap)
                n     <- DBIO.sequence(rows.map { r =>
                           crops.get(r.cropCode).fold(DBIO.successful(0)) { crop =>
                             val on   = Date.valueOf(r.declaredOn)
                             val same = Tables.InsuranceDeclaration.filter(_.externalRef === r.externalRef)
                             same.exists.result.flatMap {
                               case true  => same.map(d => (d.dictCropId, d.insuredAreaHa, d.sumInsured, d.declaredOn, d.importedAt))
                                               .update((crop, r.insuredAreaHa, r.sumInsured, on, now()))
                               case false => Tables.InsuranceDeclaration += Tables.InsuranceDeclarationRow(UUID.randomUUID(), r.seasonId, r.parcelId,
                                               r.scheme, r.externalRef, r.insuredName, crop, r.insuredAreaHa, r.sumInsured, on, r.source, r.isSimulated, now())
                             }
                           }
                         })
                _     <- audit.action(session, "INSURANCE_IMPORT", "insurance_declaration", None,
                           Json.obj("rows" -> Json.fromInt(n.sum), "simulated" -> Json.fromBoolean(rows.exists(_.isSimulated))))
              } yield n.sum)
      _    <- ZIO.fail(CSError.Validation("Unknown crop code", Some("cropCode"))).when(n != rows.size)
    } yield ImportCount(n)

  override def insuranceCheck(session: CSSession, req: InsuranceCheckReq): Task[InsuranceCheckResult] =
    for {
      mine   <- scope.villageIds(session)
      base    = Tables.VInsuranceCheck.filter(c => c.seasonId === req.seasonId && c.villageId.inSet(req.villageId.fold(mine)(v => mine.filter(_ == v))))
      // Most serious first: a field officer saw another crop, then no crop at all, then the satellite disagrees.
      rows   <- db.run(
                  base.filterOpt(req.cropCheck)(_.cropCheck === _).filterOpt(req.areaCheck)(_.areaCheck === _)
                    .sortBy { c =>
                      val crop = c.cropCheck.getOrElse("")
                      (Case.If(crop === "VERIFIED_MISMATCH").Then(0).If(crop === "NO_CROP_SIGNAL").Then(1)
                         .If(crop === "SATELLITE_MISMATCH").Then(2).Else(3),
                       Case.If(c.areaCheck.getOrElse("") === "EXCEEDS_PARCEL").Then(0).Else(1),
                       c.externalRef)
                    }
                    .take(2000).result,
                )
      byCrop <- db.run(base.groupBy(_.cropCheck).map { case (c, g) => (c, g.length) }.result)
      byArea <- db.run(base.groupBy(_.areaCheck).map { case (c, g) => (c, g.length) }.result)
    } yield {
      def counts(xs: Seq[(Option[String], Int)]) = xs.collect { case (Some(c), n) => c -> n.toLong }.toMap
      InsuranceCheckResult(
        rows.toList.map { c =>
          InsuranceCheckRow(
            id = c.id.get, parcelId = c.parcelId.get, scheme = c.scheme.getOrElse(""), externalRef = c.externalRef.getOrElse(""),
            insuredName = c.insuredName, declaredCropCode = c.declaredCropCode.getOrElse(""), insuredAreaHa = c.insuredAreaHa.getOrElse(BigDecimal(0)),
            sumInsured = c.sumInsured, declaredOn = c.declaredOn.map(_.toLocalDate).getOrElse(LocalDate.EPOCH), source = c.source.getOrElse(""),
            isSimulated = c.isSimulated.getOrElse(false), villageId = c.villageId.get, villageName = c.villageName.getOrElse(""),
            mandalName = c.mandalName.getOrElse(""), surveyNumber = c.surveyNumber.getOrElse(""), parcelAreaHa = c.parcelAreaHa,
            registerCropCode = c.registerCropCode, registerStatus = c.registerStatus, predictedCropCode = c.predictedCropCode,
            predictionStatusCode = c.predictionStatusCode, predictedConfidence = c.predictedConfidence,
            openTaskCount = c.openTaskCount.getOrElse(0L), cropCheck = c.cropCheck.getOrElse(""), areaCheck = c.areaCheck.getOrElse(""),
          )
        },
        counts(byCrop), counts(byArea), byCrop.map(_._2.toLong).sum,
      )
    }

  // ---------------------------------------------------------------- procurement
  /** Expected arrivals = area x yield norm, bucketed by the ISO week (Monday) harvest is expected.
    * Mandals with a wall-to-wall satellite estimate use it (latest run); elsewhere parcels contribute their register crop
    * (verified) or, failing that, their predicted crop - each row says which basis it uses. A satellite harvest date
    * outside the crop's normal window, or none at all, is replaced by the crop calendar's typical day
    * (crop_yield_norm.harvest_*_day, days after the season start). */
  override def procurement(session: CSSession, req: ProcurementReq): Task[List[ProcurementRow]] = {
    val two = BigDecimal.RoundingMode.HALF_UP
    for {
      _      <- ZIO.fail(CSError.Validation("Invalid crop code", Some("cropCode"))).when(req.cropCode.exists(!_.matches("[A-Z_]{1,30}")))
      season <- db.run(Tables.CropSeason.filter(_.id === req.seasonId).map(s => (s.startDate, s.dictSeasonTypeId)).result.headOption)
      rows   <- season.fold(ZIO.succeed(List.empty[ProcurementRow])) { case (startDate, seasonType) =>
                  val start = startDate.toLocalDate
                  db.run(for {
                    runs     <- Tables.AreaEstimate.filter(_.seasonId === req.seasonId).map(a => (a.mandalId, a.runId, a.createdAt)).distinct.result
                    latest    = runs.groupBy(_._1).view.mapValues(_.maxBy(_._3.getTime)._2).toMap // mandal -> latest run
                    estimate <- (Tables.AreaEstimate.filter(a => a.runId.inSet(latest.values) && a.harvestWeek.isDefined &&
                                  (a.mandalId in mandalsInScope(session))) join Tables.DictCrop on (_.dictCropId === _.id))
                                  .map { case (a, c) => (a.mandalId, c.code, a.harvestWeek, a.estimatedHa) }.result
                    // Parcels outside estimated mandals, summed per mandal, crop and expected harvest date.
                    parcels  <- Tables.VParcelSeasonStatus
                                  .filter(st => st.seasonId === req.seasonId && (st.villageId in mine(session)) && !st.mandalId.inSet(latest.keys))
                                  .joinLeft(Tables.VLatestPrediction).on((st, lp) => lp.parcelId === st.parcelId && lp.seasonId === st.seasonId)
                                  .map { case (st, lp) =>
                                    (st.mandalId, st.registerCropCode, lp.flatMap(_.statusCode), lp.flatMap(_.cropCode), lp.flatMap(_.expectedHarvestDate), st.areaHa)
                                  }
                                  .groupBy(r => (r._1, r._2, r._3, r._4, r._5))
                                  .map { case (k, g) => (k, g.map(_._6).sum) }.result
                    norms    <- (Tables.CropYieldNorm.filter(_.dictSeasonTypeId === seasonType) join Tables.DictCrop on (_.dictCropId === _.id))
                                  .map { case (n, c) => (c.code, n) }.result
                    mandalIds = (estimate.map(_._1) ++ parcels.flatMap(_._1._1)).distinct
                    places   <- (Tables.Mandal.filter(_.id inSet mandalIds) join Tables.District on (_.districtId === _.id))
                                  .map { case (m, d) => (m.id, (m.name, d.id, d.name)) }.result.map(_.toMap)
                  } yield {
                    val fromEstimate = estimate.map { case (m, crop, week, ha) => ("AREA_ESTIMATE", m, crop, week, ha) }
                    val fromParcels  = parcels.collect { case ((Some(m), register, status, predicted, harvest), Some(ha)) =>
                                         // Early-season estimates count too, as their own basis, so planners can see how much of
                                         // the forecast rests on them (they firm up as the season goes on).
                                         val modelCrop = predicted.filter(_ => status.exists(Set("PREDICTED", "PROVISIONAL", "EARLY_ESTIMATE").contains))
                                         val crop      = register.orElse(modelCrop)
                                         val basis     = if (register.isDefined) "REGISTER" else if (status.contains("EARLY_ESTIMATE")) "EARLY_MODEL" else "MODEL"
                                         crop.map(c => (basis, m, c, harvest, ha))
                                       }.flatten
                    val dated = (fromEstimate ++ fromParcels).filter(r => req.cropCode.forall(_ == r._3)).flatMap { case (basis, m, crop, harvest, ha) =>
                      for {
                        (mandalName, districtId, districtName) <- places.get(m)
                        // District norm first, else the state-wide one.
                        norm <- norms.collect { case (`crop`, n) if n.districtId.contains(districtId) => n }.headOption
                                  .orElse(norms.collect { case (`crop`, n) if n.districtId.isEmpty => n }.headOption)
                      } yield {
                        val day     = harvest.map(_.toLocalDate)
                        val inside  = for { e <- norm.harvestEarliestDay; l <- norm.harvestLatestDay; d <- day }
                                        yield !d.isBefore(start.plusDays(e)) && !d.isAfter(start.plusDays(l))
                        val fromCal = norm.harvestTypicalDay.isDefined && (day.isEmpty || inside.contains(false))
                        val date    = if (fromCal) norm.harvestTypicalDay.map(t => start.plusDays(t)) else day
                        val week    = date.map(_.`with`(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)))
                        ((basis, districtName, m, mandalName, crop, norm.produce, week, norm.yieldTPerHa, norm.isAssumption), (ha, fromCal))
                      }
                    }
                    dated.groupBy(_._1).toList.map { case ((basis, district, m, mandal, crop, produce, week, yieldT, assumed), xs) =>
                      val area = xs.map(_._2._1).sum
                      ProcurementRow(basis, district, m, mandal, crop, produce, week, area.setScale(2, two),
                        (area * yieldT).setScale(1, two), yieldT, assumed, xs.collect { case (_, (ha, true)) => ha }.sum.setScale(2, two))
                    }.sortBy(r => (r.districtName, r.mandalName, r.cropCode, r.harvestWeek.isEmpty, r.harvestWeek.map(_.toEpochDay).getOrElse(0L), r.basis))
                  })
                }
    } yield rows
  }
}
