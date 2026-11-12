package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PlainSql.{ given, * }
import com.cropsakshi.api.table.Tables
import io.circe.Json
import slick.jdbc.GetResult
import zio.*

import java.sql.Timestamp
import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** The farmer registry (walkthrough step 4): farmers and the survey numbers they hold.
  *
  * A farmer is three rows: `person` (name, phone), `user_role` (group CS_FARMER, username farmer.<10 digits>, no password —
  * they sign in with phone + OTP) and `farmer` (passbook number, home village). Each holding is a `farmer_land_link`
  * to a `land_parcel` with tenure (owner / joint owner / tenant) and area held.
  *
  * Officers see a farmer when the farmer's home village, or any of their current holdings, is inside the officer's area;
  * the holdings listed are only those inside that area. */
trait FarmerRepository {
  def list(session: CSSession, filter: FarmerFilter, limit: Int, offset: Int): Task[(List[FarmerSummary], Int)]
  def get(session: CSSession, id: UUID): Task[FarmerSummary]
  def importRows(session: CSSession, req: FarmerImportReq): Task[FarmerImportResult]
  def save(session: CSSession, req: FarmerSaveReq): Task[FarmerSummary]
  def saveLand(session: CSSession, req: FarmerLandSaveReq): Task[FarmerSummary]
  def endLand(session: CSSession, req: FarmerLandEndReq): Task[FarmerSummary]
  def logFile(session: CSSession, req: GeoFileLog): Task[Unit]
  def importHistory(session: CSSession): Task[List[GeoFileImport]]
}

object FarmerRepository {
  val live: ZLayer[Db & ScopeRepository & AuditRepository, Nothing, FarmerRepository] = ZLayer.fromFunction(FarmerRepositoryImpl.apply)
  val MaxBatch = 500
}

final case class FarmerRepositoryImpl(db: Db, scope: ScopeRepository, audit: AuditRepository) extends FarmerRepository {

  private given GetResult[Option[UUID]] = GetResult(r => r.nextStringOption().map(UUID.fromString))

  private val phonePattern    = "^\\+91[6-9][0-9]{9}$".r
  private val passbookPattern = "^[A-Za-z0-9/-]{1,40}$".r

  /** "98480 12345", "+91-9848012345", "919848012345" -> "+919848012345". */
  private def normPhone(raw: String): Option[String] = {
    val d = raw.filter(_.isDigit)
    val p = if (d.length == 10) "+91" + d else if (d.length == 12 && d.startsWith("91")) "+" + d else ""
    Some(p).filter(phonePattern.matches)
  }
  private def clean(s: Option[String]): Option[String] = s.map(_.trim).filter(_.nonEmpty)
  private def maskPhone(p: Option[String])             = p.map(n => n.take(5) + "*****" + n.takeRight(2))
  private def sqlTextArray(xs: Iterable[String])       = // only for values already checked against a strict pattern
    if (xs.isEmpty) "ARRAY[]::text[]" else xs.map(x => s"'$x'").mkString("ARRAY[", ",", "]::text[]")
  private def syLabel(sy: String, sub: Option[String]) = sy + sub.map("/" + _).getOrElse("")

  // ------------------------------------------------------------------ read
  private type FarmerRow = (UUID, Option[UUID], String, Option[String], Option[String], Option[String], Option[String], Option[String], String,
    Option[UUID], Option[String], Option[String], Option[String], Boolean, Option[Timestamp], Option[String], Int, Option[UUID], Option[UUID])

  private def query(session: CSSession, f: FarmerFilter, farmerId: Option[UUID], limit: Int, offset: Int): Task[(List[FarmerSummary], Int)] = {
    val search = clean(f.search).map(s => s"%${s.toLowerCase}%")
    for {
      rows  <- db.run(
                 sql"""WITH vs AS (
                         SELECT v.id FROM cs_user_village_ids(${session.userRoleId}) x
                         JOIN village v ON v.id = x.village_id JOIN mandal m ON m.id = v.mandal_id
                         WHERE (${f.villageId}::uuid IS NULL OR v.id = ${f.villageId})
                           AND (${f.mandalId}::uuid IS NULL OR m.id = ${f.mandalId})
                           AND (${f.districtId}::uuid IS NULL OR m.district_id = ${f.districtId}))
                       SELECT f.id, f.user_role_id::text, p.full_name, p.full_name_te, p.phone, f.passbook_number, f.aadhaar_last4, g.code,
                              p.preferred_language, f.village_id::text, v.name, m.name, d.name, coalesce(u.active, false), u.last_login_at,
                              f.source_reference, (count(*) OVER ())::int, m.id::text, d.id::text
                       FROM farmer f
                       JOIN person p ON p.id = f.person_id
                       LEFT JOIN user_role u ON u.id = f.user_role_id
                       LEFT JOIN dict_gender g ON g.id = p.dict_gender_id
                       LEFT JOIN village v ON v.id = f.village_id
                       LEFT JOIN mandal m ON m.id = v.mandal_id
                       LEFT JOIN district d ON d.id = m.district_id
                       WHERE (${farmerId}::uuid IS NULL OR f.id = ${farmerId})
                         AND (f.village_id IN (SELECT id FROM vs)
                              OR EXISTS (SELECT 1 FROM farmer_land_link l JOIN land_parcel lp ON lp.id = l.parcel_id
                                         WHERE l.farmer_id = f.id AND l.valid_to IS NULL AND lp.village_id IN (SELECT id FROM vs)))
                         AND (${search}::text IS NULL OR lower(p.full_name) LIKE ${search} OR lower(coalesce(p.full_name_te, '')) LIKE ${search}
                              OR p.phone LIKE ${search} OR lower(coalesce(f.passbook_number, '')) LIKE ${search})
                       ORDER BY p.full_name, f.id
                       LIMIT $limit OFFSET $offset""".as[FarmerRow],
               )
      ids    = rows.map(_._1)
      lands <- if (ids.isEmpty) ZIO.succeed(Vector.empty)
               else db.run(
                 sql"""SELECT l.farmer_id, l.id, lp.id, v.id, v.name, lp.survey_number, nullif(lp.subdivision, ''), t.code,
                              l.area_held_ha, l.share_fraction, round((ST_Area(lp.geom::geography) / 10000)::numeric, 3), s.code, l.valid_from::text
                       FROM farmer_land_link l
                       JOIN land_parcel lp ON lp.id = l.parcel_id
                       JOIN village v ON v.id = lp.village_id
                       JOIN dict_link_source s ON s.id = l.dict_link_source_id
                       LEFT JOIN dict_tenure t ON t.id = l.dict_tenure_id
                       WHERE l.valid_to IS NULL AND l.farmer_id = ANY(#${uuidArray(ids)})
                         AND lp.village_id IN (SELECT village_id FROM cs_user_village_ids(${session.userRoleId}))
                       ORDER BY v.name, lp.survey_number, lp.subdivision"""
                   .as[(UUID, UUID, UUID, UUID, String, String, Option[String], Option[String], Option[BigDecimal], Option[BigDecimal],
                     Option[BigDecimal], String, String)],
               )
      showPhone = session.has("CS_EDIT_FARMER")
      byFarmer  = lands.groupBy(_._1)
    } yield (
      rows.toList.map { r =>
        FarmerSummary(
          id = r._1, userRoleId = r._2, fullName = r._3, fullNameTe = r._4,
          phone = if (showPhone) r._5 else maskPhone(r._5),
          passbookNumber = r._6, aadhaarLast4 = r._7, genderCode = r._8, language = r._9,
          villageId = r._10, villageName = r._11, mandalName = r._12, districtName = r._13, mandalId = r._18, districtId = r._19,
          active = r._14, lastLoginAt = r._15.map(_.toInstant), sourceReference = r._16,
          lands = byFarmer.getOrElse(r._1, Vector.empty).toList.map { l =>
            FarmerLand(l._2, l._3, l._4, l._5, l._6, l._7, l._8, l._9, l._10, l._11, l._12, l._13)
          },
        )
      },
      rows.headOption.map(_._17).getOrElse(0),
    )
  }

  override def list(session: CSSession, filter: FarmerFilter, limit: Int, offset: Int): Task[(List[FarmerSummary], Int)] =
    query(session, filter, None, limit.max(1).min(500), offset.max(0))

  override def get(session: CSSession, id: UUID): Task[FarmerSummary] =
    query(session, FarmerFilter(None, None, None, None), Some(id), 1, 0)
      .flatMap(r => ZIO.fromOption(r._1.headOption).orElseFail(CSError.OutOfScope("Farmer")))

  // ------------------------------------------------------------------ write helpers
  private final case class FarmerData(fullName: String, fullNameTe: Option[String], phone: String, passbook: Option[String],
                                      aadhaar4: Option[String], genderCode: Option[String], language: Option[String],
                                      villageId: Option[UUID], sourceRef: Option[String])

  /** Who already owns a phone: (personId, farmerId, username) — farmerId empty means an officer account. */
  private def ownersOfPhones(phones: Iterable[String]): DBIO[Map[String, (UUID, Option[UUID], Option[String])]] =
    sql"""SELECT p.phone, p.id, f.id::text, u.username FROM person p
          LEFT JOIN farmer f ON f.person_id = p.id
          LEFT JOIN user_role u ON u.person_id = p.id
          WHERE p.phone = ANY(#${sqlTextArray(phones)})"""
      .as[(String, UUID, Option[UUID], Option[String])].map(_.map(r => r._1 -> (r._2, r._3, r._4)).toMap)

  /** passbook (upper case) -> (farmerId, phone). */
  private def ownersOfPassbooks(passbooks: Iterable[String]): DBIO[Map[String, (UUID, Option[String])]] =
    sql"""SELECT upper(f.passbook_number), f.id, p.phone FROM farmer f JOIN person p ON p.id = f.person_id
          WHERE upper(f.passbook_number) = ANY(#${sqlTextArray(passbooks.map(_.toUpperCase))})"""
      .as[(String, UUID, Option[String])].map(_.map(r => r._1 -> (r._2, r._3)).toMap)

  private def createFarmer(d: FarmerData): DBIO[UUID] = {
    val (pid, uid, fid) = (UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())
    for {
      groupId  <- Dict.id(Dict.PermissionGroup, "CS_FARMER")
      genderId <- Dict.idOpt(Dict.Gender, d.genderCode)
      _        <- sqlu"""INSERT INTO person (id, full_name, full_name_te, phone, dict_gender_id, preferred_language)
                         VALUES ($pid, ${d.fullName}, ${d.fullNameTe}, ${d.phone}, $genderId, ${d.language.getOrElse("te")})"""
      _        <- sqlu"""INSERT INTO user_role (id, username, password_hash, dict_permission_group_id, person_id, active)
                         VALUES ($uid, ${"farmer." + d.phone.stripPrefix("+91")}, NULL, $groupId, $pid, true)"""
      _        <- sqlu"""INSERT INTO farmer (id, person_id, user_role_id, village_id, passbook_number, aadhaar_last4, source_reference, updated_at)
                         VALUES ($fid, $pid, $uid, ${d.villageId}, ${d.passbook}, ${d.aadhaar4}, ${d.sourceRef}, now())"""
    } yield fid
  }

  /** Registry import: fills gaps, never blanks a value already recorded. */
  private def mergeFarmer(personId: UUID, farmerId: UUID, d: FarmerData): DBIO[Unit] =
    for {
      genderId <- Dict.idOpt(Dict.Gender, d.genderCode)
      _        <- sqlu"""UPDATE person SET full_name = ${d.fullName}, full_name_te = coalesce(${d.fullNameTe}, full_name_te),
                           dict_gender_id = coalesce($genderId, dict_gender_id), updated_at = now() WHERE id = $personId"""
      _        <- sqlu"""UPDATE farmer SET passbook_number = coalesce(${d.passbook}, passbook_number),
                           aadhaar_last4 = coalesce(${d.aadhaar4}, aadhaar_last4), village_id = coalesce(village_id, ${d.villageId}),
                           source_reference = coalesce(${d.sourceRef}, source_reference), updated_at = now() WHERE id = $farmerId"""
    } yield ()

  private def upsertLand(farmerId: UUID, parcelId: UUID, tenureCode: String, area: Option[BigDecimal], share: Option[BigDecimal],
                         linkSource: String, verifiedBy: Option[UUID], sourceRef: Option[String]): DBIO[Boolean] =
    for {
      src    <- Dict.id(Dict.LinkSource, linkSource)
      tenure <- Dict.id(Dict.Tenure, tenureCode)
      fresh  <- sql"""INSERT INTO farmer_land_link (farmer_id, parcel_id, dict_link_source_id, share_fraction, verified_by,
                                                    dict_tenure_id, area_held_ha, source_reference, updated_at)
                      VALUES ($farmerId, $parcelId, $src, $share, $verifiedBy, $tenure, $area, $sourceRef, now())
                      ON CONFLICT (farmer_id, parcel_id) WHERE valid_to IS NULL DO UPDATE SET
                        dict_link_source_id = excluded.dict_link_source_id, share_fraction = excluded.share_fraction,
                        verified_by = excluded.verified_by, dict_tenure_id = excluded.dict_tenure_id,
                        area_held_ha = excluded.area_held_ha,
                        source_reference = coalesce(excluded.source_reference, farmer_land_link.source_reference), updated_at = now()
                      RETURNING (xmax = 0)""".as[Boolean].head
    } yield fresh

  private def checkNumbers(area: Option[BigDecimal], share: Option[BigDecimal]): Option[String] =
    if (area.exists(a => a <= 0 || a > 1000)) Some("Area held must be between 0 and 1000 ha")
    else if (share.exists(s => s <= 0 || s > 1)) Some("Share must be more than 0 and at most 1 (e.g. 0.5 for half)")
    else None

  // ------------------------------------------------------------------ import
  private final case class Ok(row: FarmerImportRow, phone: String, villageId: UUID, parcelId: UUID, passbook: Option[String])

  override def importRows(session: CSSession, req: FarmerImportReq): Task[FarmerImportResult] = {
    val rows = req.rows
    for {
      _        <- ZIO.fail(CSError.Validation("Nothing to import")).when(rows.isEmpty)
      _        <- ZIO.fail(CSError.Validation(s"At most ${FarmerRepository.MaxBatch} rows per call")).when(rows.size > FarmerRepository.MaxBatch)
      tenures  <- db.run(sql"SELECT code FROM dict_tenure WHERE active".as[String]).map(_.toSet)
      genders  <- db.run(sql"SELECT code FROM dict_gender WHERE active".as[String]).map(_.toSet)
      mine     <- scope.villageIds(session)
      codes     = rows.map(_.villageCode.trim).distinct
      villages <- db.run(Tables.Village.filter(_.lgdCode inSet codes).map(v => (v.lgdCode, v.id)).result)
                    .map(_.collect { case (Some(c), id) => c -> id }.toMap)
      parcels  <- db.run(
                    sql"""SELECT village_id, upper(trim(survey_number)), upper(trim(subdivision)), id FROM land_parcel
                          WHERE active AND village_id = ANY(#${uuidArray(villages.values.filter(mine.contains))})"""
                      .as[(UUID, String, String, UUID)],
                  ).map(_.groupBy(r => (r._1, r._2, r._3)).view.mapValues(_.map(_._4)).toMap)

      // 1. Row checks that need no farmer lookup.
      checked = rows.map { r =>
                  val sub  = clean(r.subdivision)
                  val sy   = r.surveyNumber.trim
                  val pb   = clean(r.passbookNumber)
                  val vid  = villages.get(r.villageCode.trim)
                  val err: Option[String] =
                    if (r.fullName.isBlank) Some("Farmer name is missing")
                    else if (normPhone(r.phone).isEmpty) Some(s"Phone '${r.phone}' is not a 10-digit Indian mobile number")
                    else if (!tenures.contains(r.tenureCode.trim.toUpperCase)) Some(s"Tenure '${r.tenureCode}' must be one of ${tenures.toList.sorted.mkString(", ")}")
                    else if (clean(r.genderCode).exists(g => !genders.contains(g.toUpperCase))) Some(s"Gender '${r.genderCode.getOrElse("")}' must be one of ${genders.toList.sorted.mkString(", ")}")
                    else if (clean(r.aadhaarLast4).exists(a => !a.matches("^[0-9]{4}$"))) Some("Aadhaar: give only the last 4 digits (never the full number)")
                    else if (pb.exists(p => !passbookPattern.matches(p))) Some("Passbook number may use only letters, digits, / and - (max 40)")
                    else if (sy.isEmpty) Some("Survey number is missing")
                    else if (vid.isEmpty) Some(s"Village code ${r.villageCode} is not loaded (import it under Geography first)")
                    else if (!mine.contains(vid.get)) Some(s"Village code ${r.villageCode} is outside your assigned area")
                    else checkNumbers(r.areaHeldHa, r.shareFraction).orElse {
                      parcels.get((vid.get, sy.toUpperCase, sub.map(_.toUpperCase).getOrElse(""))) match {
                        case None                     => Some(s"Survey number ${syLabel(sy, sub)} is not in village ${r.villageCode} (import the parcel first)")
                        case Some(ps) if ps.size > 1  => Some(s"Survey number ${syLabel(sy, sub)} matches ${ps.size} parcels (several source versions)")
                        case _                        => None
                      }
                    }
                  err match {
                    case Some(e) => Left(FarmerProblem(r.rowNo, e))
                    case None    => Right(Ok(r, normPhone(r.phone).get, vid.get,
                                      parcels((vid.get, sy.toUpperCase, sub.map(_.toUpperCase).getOrElse(""))).head, pb))
                  }
                }
      badRows  = checked.collect { case Left(p) => p }
      goodRows = checked.collect { case Right(o) => o }

      // 2. Per-farmer consistency inside the file (one farmer = one phone).
      groups   = goodRows.groupBy(_.phone).toList.sortBy(_._2.head.row.rowNo)
      inFile   = groups.map { case (phone, rs) =>
                   val pbs = rs.flatMap(_.passbook.map(_.toUpperCase)).distinct
                   if (pbs.size > 1)
                     Left(rs.map(o => FarmerProblem(o.row.rowNo, s"Phone $phone has ${pbs.size} different passbook numbers in this file (${pbs.mkString(", ")})")))
                   else {
                     val seen  = scala.collection.mutable.Map.empty[UUID, Int]
                     val dups  = rs.flatMap { o =>
                                   seen.get(o.parcelId) match {
                                     case Some(first) => Some(FarmerProblem(o.row.rowNo, s"Repeats row $first (same farmer and survey number)"))
                                     case None        => seen(o.parcelId) = o.row.rowNo; None
                                   }
                                 }
                     val dupRows = dups.map(_.rowNo).toSet
                     val names   = rs.map(_.row.fullName.trim).distinct
                     val warn    = if (names.size > 1) List(FarmerProblem(rs.head.row.rowNo,
                                     s"Phone $phone has different names (${names.mkString(" / ")}); used '${names.head}'")) else Nil
                     Right((phone, rs.filterNot(o => dupRows.contains(o.row.rowNo)), dups, warn))
                   }
                 }
      phones   = groups.map(_._1)
      pbAll    = goodRows.flatMap(_.passbook)
      owners  <- db.run(ownersOfPhones(phones))
      pbOwners <- db.run(ownersOfPassbooks(pbAll))
      fileSkip = inFile.collect { case Left(ps) => ps }.flatten

      // 3. Against the database: phone held by an officer, passbook held by another farmer.
      plans    = inFile.collect { case Right((phone, rs, dups, warn)) =>
                   val pb       = rs.flatMap(_.passbook).headOption
                   val existing = owners.get(phone)
                   val pbOwner  = pb.flatMap(p => pbOwners.get(p.toUpperCase)).filterNot(o => existing.flatMap(_._2).contains(o._1))
                   if (existing.exists(_._2.isEmpty))
                     Left(rs.map(o => FarmerProblem(o.row.rowNo, s"Phone $phone already belongs to the officer account '${existing.flatMap(_._3).getOrElse("?")}'")) ++ dups)
                   else if (pbOwner.isDefined)
                     Left(rs.map(o => FarmerProblem(o.row.rowNo, s"Passbook ${pb.get} already belongs to another farmer (phone ${maskPhone(pbOwner.get._2).getOrElse("?")})")) ++ dups)
                   else Right((phone, rs, existing.map(e => (e._1, e._2.get)), dups, warn))
                 }
      dbSkip   = plans.collect { case Left(ps) => ps }.flatten
      todo     = plans.collect { case Right(p) => p }
      refAll   = clean(req.sourceReference)

      // 4. Write: one transaction for the whole batch.
      written <- if (todo.isEmpty) ZIO.succeed(Nil)
                 else db.tx(for {
                   res <- DBIO.sequence(todo.map { case (phone, rs, existing, _, _) =>
                            val first = rs.head.row
                            val data  = FarmerData(first.fullName.trim, clean(first.fullNameTe), phone, rs.flatMap(_.passbook).headOption,
                                          rs.flatMap(o => clean(o.row.aadhaarLast4)).headOption, clean(first.genderCode).map(_.toUpperCase),
                                          None, Some(rs.head.villageId), clean(first.sourceReference).orElse(refAll))
                            for {
                              fid   <- existing match {
                                         case Some((pid, fid)) => mergeFarmer(pid, fid, data).map(_ => fid)
                                         case None             => createFarmer(data)
                                       }
                              links <- DBIO.sequence(rs.map(o =>
                                         upsertLand(fid, o.parcelId, o.row.tenureCode.trim.toUpperCase, o.row.areaHeldHa, o.row.shareFraction,
                                           "REVENUE_RECORD", None, clean(o.row.sourceReference).orElse(refAll)),
                                       ))
                            } yield (existing.isEmpty, links)
                          })
                   _   <- audit.action(session, "FARMER_IMPORT", "farmer", None, Json.obj(
                            "rows" -> Json.fromInt(rows.size), "farmers" -> Json.fromInt(res.size),
                            "created" -> Json.fromInt(res.count(_._1)), "skipped" -> Json.fromInt(rows.size - todo.map(_._2.size).sum)))
                 } yield res)

      // 5. Integrity warnings on the touched survey numbers: holdings larger than the mapped field, shares above 100%.
      touched  = todo.flatMap(_._2.map(o => o.parcelId -> o.row.rowNo)).toMap
      sums    <- if (touched.isEmpty) ZIO.succeed(Vector.empty)
                 else db.run(
                   // A tenant cultivates the owner's land, so only owners' areas and shares must add up.
                   sql"""SELECT lp.id, lp.survey_number, nullif(lp.subdivision, ''), sum(l.area_held_ha), sum(l.share_fraction),
                                round((ST_Area(lp.geom::geography) / 10000)::numeric, 2), count(*)::int
                         FROM land_parcel lp
                         JOIN farmer_land_link l ON l.parcel_id = lp.id AND l.valid_to IS NULL
                         LEFT JOIN dict_tenure t ON t.id = l.dict_tenure_id
                         WHERE lp.id = ANY(#${uuidArray(touched.keys)}) AND t.code IS DISTINCT FROM 'TENANT'
                         GROUP BY lp.id, lp.survey_number, lp.subdivision, lp.geom"""
                     .as[(UUID, String, Option[String], Option[BigDecimal], Option[BigDecimal], Option[BigDecimal], Int)],
                 )
      areaWarn = sums.toList.flatMap { case (pid, sy, sub, held, share, mapped, n) =>
                   val row = touched(pid)
                   List(
                     for { h <- held; m <- mapped if m > 0 && h > m * BigDecimal("1.1") } yield
                       FarmerProblem(row, s"Sy.No ${syLabel(sy, sub)}: owners hold ${h.bigDecimal.stripTrailingZeros.toPlainString} ha in total but the mapped field is ${m.bigDecimal.stripTrailingZeros.toPlainString} ha"),
                     share.filter(_ > 1).map(s => FarmerProblem(row, s"Sy.No ${syLabel(sy, sub)}: shares add up to ${(s * 100).setScale(0, BigDecimal.RoundingMode.HALF_UP)}%")),
                   ).flatten
                 }
      dupSkip  = todo.flatMap(_._4)
      nameWarn = todo.flatMap(_._5)
    } yield FarmerImportResult(
      farmersCreated = written.count(_._1),
      farmersUpdated = written.count(!_._1),
      landsLinked = written.flatMap(_._2).count(identity),
      landsUpdated = written.flatMap(_._2).count(!_),
      skipped = (badRows ++ fileSkip ++ dbSkip ++ dupSkip).sortBy(_.rowNo),
      warnings = (nameWarn ++ areaWarn).sortBy(_.rowNo),
    )
  }

  // ------------------------------------------------------------------ single farmer
  override def save(session: CSSession, req: FarmerSaveReq): Task[FarmerSummary] = {
    val pb  = clean(req.passbookNumber)
    val aad = clean(req.aadhaarLast4)
    for {
      phone    <- ZIO.fromOption(normPhone(req.phone)).orElseFail(CSError.Validation("Enter a 10-digit Indian mobile number", Some("phone")))
      _        <- ZIO.fail(CSError.Validation("Full name is required", Some("fullName"))).when(req.fullName.isBlank)
      _        <- ZIO.fail(CSError.Validation("Aadhaar: give only the last 4 digits", Some("aadhaarLast4"))).when(aad.exists(a => !a.matches("^[0-9]{4}$")))
      _        <- ZIO.fail(CSError.Validation("Passbook number may use only letters, digits, / and -", Some("passbookNumber")))
                    .when(pb.exists(p => !passbookPattern.matches(p)))
      _        <- scope.requireVillageAccess(session, req.villageId)
      current  <- ZIO.foreach(req.id)(get(session, _))
      owners   <- db.run(ownersOfPhones(List(phone)))
      pbOwners <- db.run(ownersOfPassbooks(pb.toList))
      _        <- owners.get(phone) match {
                    case Some((_, None, user))                                => ZIO.fail(CSError.Conflict(s"This phone belongs to the officer account '${user.getOrElse("?")}'"))
                    case Some((_, Some(fid), _)) if !req.id.contains(fid)     => ZIO.fail(CSError.Conflict("Another farmer already has this phone number"))
                    case _                                                    => ZIO.unit
                  }
      _        <- ZIO.fail(CSError.Conflict("Another farmer already has this passbook number"))
                    .when(pb.flatMap(p => pbOwners.get(p.toUpperCase)).exists(o => !req.id.contains(o._1)))
      data      = FarmerData(req.fullName.trim, clean(req.fullNameTe), phone, pb, aad, clean(req.genderCode).map(_.toUpperCase),
                    clean(req.language), Some(req.villageId), None)
      fid      <- current match {
                    case None    => db.tx(createFarmer(data).flatMap(id =>
                                      audit.action(session, "FARMER_CREATE", "farmer", Some(id), Json.obj("phone" -> Json.fromString(phone))).map(_ => id)))
                    case Some(c) => db.tx(for {
                                      ids      <- sql"SELECT person_id, user_role_id::text FROM farmer WHERE id = ${c.id}".as[(UUID, Option[UUID])].head
                                      genderId <- Dict.idOpt(Dict.Gender, data.genderCode)
                                      // An officer edit overwrites: blank fields clear the value.
                                      _        <- sqlu"""UPDATE person SET full_name = ${data.fullName}, full_name_te = ${data.fullNameTe}, phone = $phone,
                                                          dict_gender_id = $genderId, preferred_language = coalesce(${data.language}, preferred_language),
                                                          updated_at = now() WHERE id = ${ids._1}"""
                                      _        <- sqlu"""UPDATE farmer SET passbook_number = $pb, aadhaar_last4 = $aad, village_id = ${req.villageId},
                                                          updated_at = now() WHERE id = ${c.id}"""
                                      _        <- ids._2.fold(DBIO.successful(0): DBIO[Int])(uid =>
                                                    sqlu"""UPDATE user_role SET username = ${"farmer." + phone.stripPrefix("+91")},
                                                             active = coalesce(${req.active}, active) WHERE id = $uid""")
                                      _        <- ids._2.filter(_ => req.active.contains(false) || c.phone.exists(_ != phone)).fold(DBIO.successful(0): DBIO[Int])(uid =>
                                                    sqlu"UPDATE user_role_session SET valid = false WHERE user_role_id = $uid")
                                      _        <- audit.action(session, "FARMER_UPDATE", "farmer", Some(c.id), Json.obj("phoneChanged" -> Json.fromBoolean(c.phone.exists(_ != phone))))
                                    } yield c.id)
                  }
      out      <- get(session, fid)
    } yield out
  }

  override def saveLand(session: CSSession, req: FarmerLandSaveReq): Task[FarmerSummary] =
    for {
      _ <- get(session, req.farmerId)
      _ <- scope.requireParcelAccess(session, req.parcelId)
      _ <- ZIO.foreachDiscard(checkNumbers(req.areaHeldHa, req.shareFraction))(m => ZIO.fail(CSError.Validation(m)))
      _ <- db.tx(
             upsertLand(req.farmerId, req.parcelId, req.tenureCode.trim.toUpperCase, req.areaHeldHa, req.shareFraction, "OFFICER_VERIFIED",
               Some(session.userRoleId), None) >>
               audit.action(session, "FARMER_LAND_SAVE", "land_parcel", Some(req.parcelId), Json.obj("farmerId" -> Json.fromString(req.farmerId.toString))),
           )
      out <- get(session, req.farmerId)
    } yield out

  override def endLand(session: CSSession, req: FarmerLandEndReq): Task[FarmerSummary] =
    for {
      link <- db.run(sql"SELECT farmer_id, parcel_id FROM farmer_land_link WHERE id = ${req.linkId} AND valid_to IS NULL".as[(UUID, UUID)].headOption)
                .someOrFail(CSError.NotFound("Current land holding"))
      _    <- scope.requireParcelAccess(session, link._2)
      // valid_to is inclusive elsewhere (ScopeRepository), so "ended today" means valid until yesterday.
      _    <- db.tx(
                sqlu"UPDATE farmer_land_link SET valid_to = current_date - 1, updated_at = now() WHERE id = ${req.linkId}" >>
                  audit.action(session, "FARMER_LAND_END", "land_parcel", Some(link._2), Json.obj("farmerId" -> Json.fromString(link._1.toString))),
              )
      out  <- get(session, link._1)
    } yield out

  // ------------------------------------------------------------------ file log (same shape as the geography import log)
  override def logFile(session: CSSession, r: GeoFileLog): Task[Unit] =
    db.run(audit.action(session, "FARMER_FILE_IMPORTED", "farmer", None, Json.obj(
      "level" -> Json.fromString(r.level), "fileName" -> Json.fromString(r.fileName.take(200)), "format" -> Json.fromString(r.format),
      "rowsRead" -> Json.fromInt(r.rowsRead), "imported" -> Json.fromInt(r.imported), "skipped" -> Json.fromInt(r.skipped),
      "withBoundary" -> Json.fromInt(r.withBoundary), "outcome" -> Json.fromString(r.outcome.take(500)),
      "problems" -> Json.fromValues(r.problems.take(200).map(p => Json.fromString(p.take(300)))),
    ))).unit

  override def importHistory(session: CSSession): Task[List[GeoFileImport]] =
    db.run(
      sql"""SELECT a.occurred_at, u.username, p.full_name, a.detail::text
            FROM audit_log a LEFT JOIN user_role u ON u.id = a.actor_id LEFT JOIN person p ON p.id = u.person_id
            WHERE a.action = 'FARMER_FILE_IMPORTED' ORDER BY a.occurred_at DESC LIMIT 200"""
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
}
