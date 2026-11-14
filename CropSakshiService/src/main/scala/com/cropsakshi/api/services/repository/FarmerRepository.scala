package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.{ Db, PostGis }
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.util.Time.now
import com.cropsakshi.api.table.Tables
import io.circe.Json
import zio.*

import java.time.LocalDate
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
  private def syLabel(sy: String, sub: Option[String]) = sy + sub.map("/" + _).getOrElse("")

  // ------------------------------------------------------------------ read
  private def query(session: CSSession, f: FarmerFilter, farmerId: Option[UUID], limit: Int, offset: Int): Task[(List[FarmerSummary], Int)] = {
    val search = clean(f.search).map(s => s"%${s.toLowerCase}%")
    val mine   = ScopeRepository.villageIdsOf(session.userRoleId)
    // The caller's villages, narrowed by the filter.
    val vs = (Tables.Village join Tables.Mandal on (_.mandalId === _.id))
      .filter { case (v, _) => v.id in mine }
      .filterOpt(f.villageId) { case ((v, _), id) => v.id === id }
      .filterOpt(f.mandalId) { case ((_, m), id) => m.id === id }
      .filterOpt(f.districtId) { case ((_, m), id) => m.districtId === id }
      .map(_._1.id)
    def holdsLandIn(farmer: Rep[UUID]) =
      (Tables.FarmerLandLink join Tables.LandParcel on (_.parcelId === _.id))
        .filter { case (l, lp) => l.farmerId === farmer && l.validTo.isEmpty && (lp.villageId in vs) }.exists
    val matching = (Tables.Farmer join Tables.Person on (_.personId === _.id))
      .filterOpt(farmerId) { case ((fa, _), id) => fa.id === id }
      .filter { case (fa, _) => vs.filter(_ === fa.villageId).exists || holdsLandIn(fa.id) }
      .filterOpt(search) { case ((fa, p), s) =>
        p.fullName.toLowerCase.like(s) || p.fullNameTe.getOrElse("").toLowerCase.like(s) || p.phone.getOrElse("").like(s) ||
          fa.passbookNumber.getOrElse("").toLowerCase.like(s)
      }
    for {
      counted       <- db.run(matching.length.result zip matching.sortBy { case (fa, p) => (p.fullName, fa.id) }.drop(offset).take(limit).result)
      (total, page)  = counted
      ids            = page.map(_._1.id)
      extra         <- db.run(for {
                         users     <- Tables.UserRole.filter(_.id inSet page.flatMap(_._1.userRoleId)).map(u => (u.id, (u.active, u.lastLoginAt))).result
                         genders   <- Tables.DictGender.map(g => (g.id, g.code)).result
                         villages  <- (Tables.Village.filter(_.id inSet page.flatMap(_._1.villageId)) join Tables.Mandal on (_.mandalId === _.id)
                                        join Tables.District on (_._2.districtId === _.id))
                                        .map { case ((v, m), d) => (v.id, (v.name, m.id, m.name, d.id, d.name)) }.result
                         tenures   <- Tables.DictTenure.map(t => (t.id, t.code)).result
                         lands     <- (for {
                                        l  <- Tables.FarmerLandLink if l.validTo.isEmpty && l.farmerId.inSet(ids)
                                        lp <- Tables.LandParcel if lp.id === l.parcelId && (lp.villageId in mine)
                                        v  <- Tables.Village if v.id === lp.villageId
                                        s  <- Tables.DictLinkSource if s.id === l.dictLinkSourceId
                                      } yield (l, v.id, v.name, lp.surveyNumber, lp.subdivision, PostGis.areaHa(lp.geom), s.code))
                                        .sortBy(r => (r._3, r._4, r._5)).result
                       } yield (users.toMap, genders.toMap, villages.toMap, tenures.toMap, lands))
      (users, genders, villages, tenures, lands) = extra
      showPhone      = session.has("CS_EDIT_FARMER")
      byFarmer       = lands.groupBy(_._1.farmerId)
    } yield (
      page.toList.map { case (fa, p) =>
        val user  = fa.userRoleId.flatMap(users.get)
        val place = fa.villageId.flatMap(villages.get)
        FarmerSummary(
          id = fa.id, userRoleId = fa.userRoleId, fullName = p.fullName, fullNameTe = p.fullNameTe,
          phone = if (showPhone) p.phone else maskPhone(p.phone),
          passbookNumber = fa.passbookNumber, aadhaarLast4 = fa.aadhaarLast4, genderCode = p.dictGenderId.flatMap(genders.get),
          language = p.preferredLanguage, villageId = fa.villageId, villageName = place.map(_._1), mandalName = place.map(_._3),
          districtName = place.map(_._5), mandalId = place.map(_._2), districtId = place.map(_._4),
          active = user.exists(_._1), lastLoginAt = user.flatMap(_._2).map(_.toInstant), sourceReference = fa.sourceReference,
          lands = byFarmer.getOrElse(fa.id, Vector.empty).toList.map { case (l, vid, vname, sy, sub, area, src) =>
            FarmerLand(l.id, l.parcelId, vid, vname, sy, Option(sub).filter(_.nonEmpty), l.dictTenureId.flatMap(tenures.get), l.areaHeldHa,
              l.shareFraction, area.map(_.setScale(3, BigDecimal.RoundingMode.HALF_UP)), src, l.validFrom.toString)
          },
        )
      },
      total,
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
    Tables.Person.filter(_.phone inSet phones)
      .joinLeft(Tables.Farmer).on(_.id === _.personId)
      .joinLeft(Tables.UserRole).on(_._1.id === _.personId)
      .map { case ((p, f), u) => (p.phone, p.id, f.map(_.id), u.map(_.username)) }.result
      .map(_.collect { case (Some(phone), pid, fid, user) => phone -> (pid, fid, user) }.toMap)

  /** passbook (upper case) -> (farmerId, phone). */
  private def ownersOfPassbooks(passbooks: Iterable[String]): DBIO[Map[String, (UUID, Option[String])]] =
    (Tables.Farmer join Tables.Person on (_.personId === _.id))
      .filter(_._1.passbookNumber.toUpperCase inSet passbooks.map(_.toUpperCase))
      .map { case (f, p) => (f.passbookNumber, f.id, p.phone) }.result
      .map(_.collect { case (Some(pb), fid, phone) => pb.toUpperCase -> (fid, phone) }.toMap)

  private def createFarmer(d: FarmerData): DBIO[UUID] = {
    val (pid, uid, fid) = (UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())
    val at              = now()
    for {
      groupId  <- Dict.id(Dict.PermissionGroup, "CS_FARMER")
      genderId <- Dict.idOpt(Dict.Gender, d.genderCode)
      _        <- Tables.Person += Tables.PersonRow(pid, d.fullName, d.fullNameTe, Some(d.phone), None, genderId, d.language.getOrElse("te"), at, at)
      // No password: farmers sign in with phone + OTP.
      _        <- Tables.UserRole += Tables.UserRoleRow(uid, "farmer." + d.phone.stripPrefix("+91"), None, groupId, pid, active = true, createdAt = at)
      _        <- Tables.Farmer += Tables.FarmerRow(fid, pid, Some(uid), d.villageId, createdAt = at, passbookNumber = d.passbook,
                    aadhaarLast4 = d.aadhaar4, sourceReference = d.sourceRef, updatedAt = Some(at))
    } yield fid
  }

  /** Registry import: fills gaps, never blanks a value already recorded. */
  private def mergeFarmer(personId: UUID, farmerId: UUID, d: FarmerData): DBIO[Unit] =
    for {
      genderId <- Dict.idOpt(Dict.Gender, d.genderCode)
      p        <- Tables.Person.filter(_.id === personId).result.head
      _        <- Tables.Person.filter(_.id === personId).map(x => (x.fullName, x.fullNameTe, x.dictGenderId, x.updatedAt))
                    .update((d.fullName, d.fullNameTe.orElse(p.fullNameTe), genderId.orElse(p.dictGenderId), now()))
      f        <- Tables.Farmer.filter(_.id === farmerId).result.head
      _        <- Tables.Farmer.filter(_.id === farmerId).map(x => (x.passbookNumber, x.aadhaarLast4, x.villageId, x.sourceReference, x.updatedAt))
                    .update((d.passbook.orElse(f.passbookNumber), d.aadhaar4.orElse(f.aadhaarLast4), f.villageId.orElse(d.villageId),
                      d.sourceRef.orElse(f.sourceReference), Some(now())))
    } yield ()

  /** One current holding per farmer and survey number: a repeat updates it. Returns true when a new holding was added. */
  private def upsertLand(farmerId: UUID, parcelId: UUID, tenureCode: String, area: Option[BigDecimal], share: Option[BigDecimal],
                         linkSource: String, verifiedBy: Option[UUID], sourceRef: Option[String]): DBIO[Boolean] =
    for {
      src     <- Dict.id(Dict.LinkSource, linkSource)
      tenure  <- Dict.id(Dict.Tenure, tenureCode)
      current  = Tables.FarmerLandLink.filter(l => l.farmerId === farmerId && l.parcelId === parcelId && l.validTo.isEmpty)
      old     <- current.result.headOption
      _       <- old match {
                   case Some(l) =>
                     current.map(x => (x.dictLinkSourceId, x.shareFraction, x.verifiedBy, x.dictTenureId, x.areaHeldHa, x.sourceReference, x.updatedAt))
                       .update((src, share, verifiedBy, Some(tenure), area, sourceRef.orElse(l.sourceReference), Some(now())))
                   case None    =>
                     Tables.FarmerLandLink += Tables.FarmerLandLinkRow(UUID.randomUUID(), farmerId, parcelId, src, share, verifiedBy,
                       java.sql.Date.valueOf(LocalDate.now()), None, now(), Some(tenure), area, sourceRef, Some(now()))
                 }
    } yield old.isEmpty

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
      tenures  <- db.run(Tables.DictTenure.filter(_.active).map(_.code).result).map(_.toSet)
      genders  <- db.run(Tables.DictGender.filter(_.active).map(_.code).result).map(_.toSet)
      mine     <- scope.villageIds(session)
      codes     = rows.map(_.villageCode.trim).distinct
      villages <- db.run(Tables.Village.filter(_.lgdCode inSet codes).map(v => (v.lgdCode, v.id)).result)
                    .map(_.collect { case (Some(c), id) => c -> id }.toMap)
      parcels  <- db.run(ParcelRepository.matchKeys(villages.values.filter(mine.contains))).map(_.view.mapValues(_.map(_._4)).toMap)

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
                   for {
                     tenant <- Tables.DictTenure.filter(_.code === "TENANT").map(_.id).result.headOption
                     links  <- Tables.FarmerLandLink.filter(l => l.parcelId.inSet(touched.keys) && l.validTo.isEmpty)
                                 .filterOpt(tenant)((l, t) => l.dictTenureId.isEmpty || l.dictTenureId =!= t)
                                 .map(l => (l.parcelId, l.areaHeldHa, l.shareFraction)).result
                     fields <- Tables.LandParcel.filter(_.id inSet links.map(_._1)).map(p => (p.id, (p.surveyNumber, p.subdivision, PostGis.areaHa(p.geom)))).result
                   } yield {
                     val field = fields.toMap
                     def total(xs: Seq[Option[BigDecimal]]) = Option.when(xs.exists(_.isDefined))(xs.flatten.sum)
                     links.groupBy(_._1).toVector.map { case (pid, ls) =>
                       val (sy, sub, area) = field(pid)
                       (pid, sy, Option(sub).filter(_.nonEmpty), total(ls.map(_._2)), total(ls.map(_._3)),
                         area.map(_.setScale(2, BigDecimal.RoundingMode.HALF_UP)), ls.size)
                     }
                   },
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
                                      ids      <- Tables.Farmer.filter(_.id === c.id).map(f => (f.personId, f.userRoleId)).result.head
                                      genderId <- Dict.idOpt(Dict.Gender, data.genderCode)
                                      lang     <- Tables.Person.filter(_.id === ids._1).map(_.preferredLanguage).result.head
                                      // An officer edit overwrites: blank fields clear the value.
                                      _        <- Tables.Person.filter(_.id === ids._1)
                                                    .map(p => (p.fullName, p.fullNameTe, p.phone, p.dictGenderId, p.preferredLanguage, p.updatedAt))
                                                    .update((data.fullName, data.fullNameTe, Some(phone), genderId, data.language.getOrElse(lang), now()))
                                      _        <- Tables.Farmer.filter(_.id === c.id).map(f => (f.passbookNumber, f.aadhaarLast4, f.villageId, f.updatedAt))
                                                    .update((pb, aad, Some(req.villageId), Some(now())))
                                      _        <- ids._2.fold(DBIO.successful(0): DBIO[Int]) { uid =>
                                                    val user = Tables.UserRole.filter(_.id === uid)
                                                    req.active.fold(user.map(_.username).update("farmer." + phone.stripPrefix("+91")))(a =>
                                                      user.map(u => (u.username, u.active)).update(("farmer." + phone.stripPrefix("+91"), a)))
                                                  }
                                      _        <- ids._2.filter(_ => req.active.contains(false) || c.phone.exists(_ != phone)).fold(DBIO.successful(0): DBIO[Int])(uid =>
                                                    Tables.UserRoleSession.filter(_.userRoleId === uid).map(_.valid).update(false))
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
      link <- db.run(Tables.FarmerLandLink.filter(l => l.id === req.linkId && l.validTo.isEmpty).map(l => (l.farmerId, l.parcelId)).result.headOption)
                .someOrFail(CSError.NotFound("Current land holding"))
      _    <- scope.requireParcelAccess(session, link._2)
      // valid_to is inclusive elsewhere (ScopeRepository), so "ended today" means valid until yesterday.
      _    <- db.tx(
                Tables.FarmerLandLink.filter(_.id === req.linkId).map(l => (l.validTo, l.updatedAt))
                  .update((Some(java.sql.Date.valueOf(LocalDate.now().minusDays(1))), Some(now()))) >>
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
    db.run(AuditRepository.fileImports("FARMER_FILE_IMPORTED")).map(_.toList)
}
