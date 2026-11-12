package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.security.Crypto
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.Time.*
import io.circe.Json
import zio.*

import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

trait UserRepository {
  def list(session: CSSession, filter: UserFilter, limit: Int, offset: Int): Task[(List[UserSummary], Int)]
  def get(session: CSSession, id: UUID): Task[UserSummary]
  def create(session: CSSession, req: CreateUserReq): Task[UserSummary]
  def update(session: CSSession, req: UpdateUserReq): Task[UserSummary]
  def resetPassword(session: CSSession, req: ResetPasswordReq): Task[Boolean]
  def setScope(session: CSSession, req: SetUserScopeReq): Task[UserSummary]
  def changeOwnPassword(session: CSSession, req: ChangeOwnPasswordReq): Task[Boolean]
  def linkFarmerParcel(session: CSSession, req: FarmerLinkReq): Task[Boolean]
}

object UserRepository {
  val live: ZLayer[Db & ScopeRepository & AuditRepository, Nothing, UserRepository] =
    ZLayer.fromFunction(UserRepositoryImpl.apply)

  /** Groups only a system admin may grant. */
  val PrivilegedGroups = Set("CS_SYS_ADMIN", "CS_STATE_ADMIN", "CS_SYS_OPERATOR")
  /** Which area level each role works at. Roles not listed may have any level. */
  val RoleLevels: Map[String, Set[String]] = Map(
    "CS_DISTRICT_OFFICER" -> Set("DISTRICT"),
    "CS_MANDAL_OFFICER"   -> Set("MANDAL"),
    "CS_FIELD_OFFICER"    -> Set("VILLAGE"),
    "CS_REVENUE_OFFICER"  -> Set("MANDAL", "VILLAGE"),
    "CS_FARMER"           -> Set("VILLAGE"),
  )
  val MaxVillagesPerUser = 200
}

final case class UserRepositoryImpl(db: Db, scope: ScopeRepository, audit: AuditRepository) extends UserRepository {

  private val phonePattern = "^\\+91[6-9][0-9]{9}$".r

  private def validatePassword(pw: String): Task[Unit] =
    ZIO.fail(CSError.Validation("Password must be at least 10 characters with a letter and a digit", Some("password")))
      .unless(pw.length >= 10 && pw.exists(_.isLetter) && pw.exists(_.isDigit)).unit

  private def scopesOf(ids: Seq[UUID]): DBIO[Map[UUID, List[ScopeDto]]] =
    // Village rows store only village_id and mandal rows only mandal_id; fill in the parents so the edit form can
    // show district -> mandal -> villages.
    for {
      rows <- (Tables.UserGeoScope.filter(_.userRoleId inSet ids) join Tables.DictGeoLevel on (_.dictGeoLevelId === _.id))
                .map { case (s, l) => (s, l.code) }.result
      vs   <- Tables.Village.filter(_.id inSet rows.flatMap(_._1.villageId)).map(v => (v.id, (v.mandalId, v.name))).result.map(_.toMap)
      ms   <- Tables.Mandal.filter(_.id inSet (rows.flatMap(_._1.mandalId) ++ vs.values.map(_._1)))
                .map(m => (m.id, (m.districtId, m.name))).result.map(_.toMap)
      ds   <- Tables.District.filter(_.id inSet (rows.flatMap(_._1.districtId) ++ ms.values.map(_._1)))
                .map(d => (d.id, d.name)).result.map(_.toMap)
    } yield rows.groupBy(_._1.userRoleId).view.mapValues(_.map { case (s, level) =>
      val v = s.villageId
      val m = s.mandalId.orElse(v.flatMap(vs.get).map(_._1))
      val d = s.districtId.orElse(m.flatMap(ms.get).map(_._1))
      val name = v.flatMap(vs.get).map(_._2).orElse(m.flatMap(ms.get).map(_._2)).orElse(d.flatMap(ds.get))
        .orElse(Option.when(level == "STATE")("Telangana"))
      ScopeDto(level, d, m, v, name)
    }.toList.sortBy(_.name.getOrElse(""))).toMap

  private def summaries(rows: Seq[Tables.VUserRow]): DBIO[List[UserSummary]] =
    scopesOf(rows.flatMap(_.id)).map { scopes =>
      rows.map { u =>
        UserSummary(
          id = u.id.get,
          username = u.username.getOrElse(""),
          fullName = u.fullName.getOrElse(""),
          fullNameTe = u.fullNameTe,
          phone = u.phone,
          email = u.email,
          groupCode = u.permissionGroupCode.getOrElse(""),
          groupName = u.permissionGroupName.getOrElse(""),
          active = u.active.getOrElse(false),
          language = u.preferredLanguage.getOrElse("te"),
          lastLoginAt = u.lastLoginAt.map(_.instant),
          farmerId = u.farmerId,
          scopes = scopes.getOrElse(u.id.get, Nil),
        )
      }.toList
    }

  /** Users visible to the caller: those with at least one scope village inside the caller's villages, plus farmers in them. */
  private def visibleUserIds(session: CSSession): Task[Set[UUID]] =
    scope.villageIds(session).flatMap { vs =>
      db.run(
        for {
          farmers  <- Tables.Farmer.filter(_.villageId inSet vs).map(_.userRoleId).result
          officers <- Tables.UserRole.filter(u => ScopeRepository.villageIdsOf(u.id).filter(_ inSet vs).exists).map(_.id).result
        } yield farmers.flatten.toSet ++ officers,
      )
    }

  override def list(session: CSSession, filter: UserFilter, limit: Int, offset: Int): Task[(List[UserSummary], Int)] =
    visibleUserIds(session).flatMap { ids =>
      val q = Tables.VUser
        .filter(_.id inSet ids)
        .filterOpt(filter.groupCode)(_.permissionGroupCode === _)
        .filterOpt(filter.active)(_.active === _)
        .filterOpt(filter.search.map(s => s"%${s.trim.toLowerCase}%"))((u, s) =>
          u.fullName.toLowerCase.like(s) || u.username.toLowerCase.like(s) || u.phone.like(s),
        )
      db.run(for {
        rows  <- q.sortBy(_.fullName).drop(offset).take(limit).result
        list  <- summaries(rows)
        count <- q.length.result
      } yield (list, count))
    }

  override def get(session: CSSession, id: UUID): Task[UserSummary] =
    for {
      ids  <- visibleUserIds(session)
      _    <- ZIO.fail(CSError.OutOfScope("User")).unless(ids.contains(id) || id == session.userRoleId)
      rows <- db.run(Tables.VUser.filter(_.id === id).result.flatMap(summaries))
      user <- ZIO.fromOption(rows.headOption).orElseFail(CSError.NotFound("User"))
    } yield user

  /** The villages of a VILLAGE scope: the list when given, else the single villageId. */
  private def villagesOf(villageId: Option[UUID], villageIds: Option[List[UUID]]): List[UUID] =
    villageIds.filter(_.nonEmpty).getOrElse(villageId.toList).distinct

  private def validateScope(session: CSSession, groupCode: String, level: String, districtId: Option[UUID], mandalId: Option[UUID],
                            villages: List[UUID]): Task[Unit] = {
    def need(o: Option[UUID], name: String) = ZIO.fromOption(o).orElseFail(CSError.Validation(s"$name is required for this scope", Some(name)))
    val allowed = UserRepository.RoleLevels.get(groupCode)
    ZIO.fail(CSError.Validation(s"This role works at ${allowed.map(_.mkString(" or ").toLowerCase).getOrElse("")} level, not ${level.toLowerCase}", Some("scopeLevel")))
      .when(allowed.exists(a => !a.contains(level))) *>
      scope.villageIds(session).flatMap { mine =>
        level match {
          case "STATE"    =>
            ZIO.fail(CSError.Forbidden("Only a system administrator can grant state-wide access"))
              .unless(session.groupCode == "CS_SYS_ADMIN").unit
          case "DISTRICT" =>
            need(districtId, "districtId").flatMap(d =>
              db.run((Tables.Village join Tables.Mandal.filter(_.districtId === d) on (_.mandalId === _.id)).map(_._1.id).result)
                .flatMap(vs => ZIO.fail(CSError.OutOfScope("District")).unless(vs.nonEmpty && vs.forall(mine.contains)).unit),
            )
          case "MANDAL"   =>
            need(mandalId, "mandalId").flatMap(m =>
              db.run(Tables.Village.filter(_.mandalId === m).map(_.id).result)
                .flatMap(vs => ZIO.fail(CSError.OutOfScope("Mandal")).unless(vs.nonEmpty && vs.forall(mine.contains)).unit),
            )
          case "VILLAGE"  =>
            ZIO.fail(CSError.Validation("Choose at least one village", Some("villageIds"))).when(villages.isEmpty) *>
              ZIO.fail(CSError.Validation(s"At most ${UserRepository.MaxVillagesPerUser} villages", Some("villageIds")))
                .when(villages.size > UserRepository.MaxVillagesPerUser) *>
              ZIO.fail(CSError.OutOfScope("Village")).unless(villages.forall(mine.contains)).unit
          case other      => ZIO.fail(CSError.Validation(s"Unknown scope level $other", Some("scopeLevel")))
        }
      }
  }

  /** One user_geo_scope row per district / mandal, or one per village for a village cluster. */
  private def scopeRows(userId: UUID, levelId: UUID, level: String, districtId: Option[UUID], mandalId: Option[UUID], villages: List[UUID]) =
    level match {
      case "VILLAGE" => villages.map(v => Tables.UserGeoScopeRow(UUID.randomUUID(), userId, levelId, None, None, Some(v)))
      case _         => List(Tables.UserGeoScopeRow(UUID.randomUUID(), userId, levelId,
                          districtId.filter(_ => level == "DISTRICT"), mandalId.filter(_ => level == "MANDAL"), None))
    }

  override def setScope(session: CSSession, req: SetUserScopeReq): Task[UserSummary] =
    for {
      existing <- get(session, req.userId)
      _        <- ZIO.fail(CSError.Validation("A farmer's village is set from the farmer record, not here")).when(existing.groupCode == "CS_FARMER")
      _        <- ZIO.fail(CSError.Forbidden("Only a system administrator can change this user's area"))
                    .when(UserRepository.PrivilegedGroups.contains(existing.groupCode) && session.groupCode != "CS_SYS_ADMIN")
      villages  = villagesOf(None, req.villageIds)
      _        <- validateScope(session, existing.groupCode, req.scopeLevel, req.districtId, req.mandalId, villages)
      _        <- db.tx(for {
                    levelId <- Dict.id(Dict.GeoLevel, req.scopeLevel)
                    _       <- Tables.UserGeoScope.filter(_.userRoleId === req.userId).delete
                    _       <- Tables.UserGeoScope ++= scopeRows(req.userId, levelId, req.scopeLevel, req.districtId, req.mandalId, villages)
                    _       <- audit.action(session, "USER_SCOPE_SET", "user_role", Some(req.userId),
                                 Json.obj("from" -> Json.fromString(existing.scopes.map(x => s"${x.level}:${x.name.getOrElse("")}").mkString(", ")),
                                   "level" -> Json.fromString(req.scopeLevel), "villages" -> Json.fromInt(villages.size)))
                  } yield ())
      updated  <- get(session, req.userId)
    } yield updated

  override def create(session: CSSession, req: CreateUserReq): Task[UserSummary] = {
    val isFarmer = req.groupCode == "CS_FARMER"
    val phone    = req.phone.map(_.replaceAll("\\s", "")).filter(_.nonEmpty)
    for {
      _        <- ZIO.fail(CSError.Forbidden("Only a system administrator can create this role"))
                    .when(UserRepository.PrivilegedGroups.contains(req.groupCode) && session.groupCode != "CS_SYS_ADMIN")
      _        <- ZIO.fail(CSError.Validation("Full name is required", Some("fullName"))).when(req.fullName.isBlank)
      _        <- ZIO.fail(CSError.Validation("Valid +91 mobile number required", Some("phone")))
                    .when(phone.exists(p => !phonePattern.matches(p)) || (isFarmer && phone.isEmpty))
      _        <- ZIO.fail(CSError.Validation("Farmers must be created with VILLAGE scope", Some("scopeLevel")))
                    .when(isFarmer && req.scopeLevel != "VILLAGE")
      villages  = villagesOf(req.villageId, req.villageIds)
      _        <- validateScope(session, req.groupCode, req.scopeLevel, req.districtId, req.mandalId, villages)
      username  = (if (isFarmer) s"farmer.${phone.get.stripPrefix("+91")}" else req.username.getOrElse("")).trim.toLowerCase
      _        <- ZIO.fail(CSError.Validation("Username is required (letters, digits, . _ -)", Some("username")))
                    .unless(username.matches("^[a-z0-9._-]{3,40}$"))
      pwHash   <- if (isFarmer) ZIO.none
                  else ZIO.fromOption(req.password).orElseFail(CSError.Validation("Password is required", Some("password")))
                    .tap(validatePassword).map(p => Some(Crypto.hashPassword(p)))
      personId  = UUID.randomUUID()
      userId    = UUID.randomUUID()
      _        <- db.tx(for {
                    groupId <- Dict.id(Dict.PermissionGroup, req.groupCode)
                    levelId <- Dict.id(Dict.GeoLevel, req.scopeLevel)
                    _       <- Tables.Person += Tables.PersonRow(personId, req.fullName.trim, req.fullNameTe, phone, req.email, None,
                                 req.language.getOrElse("te"), now(), now())
                    _       <- Tables.UserRole += Tables.UserRoleRow(userId, username, pwHash, groupId, personId, true, None, now())
                    _       <- if (isFarmer)
                                 (Tables.Farmer += Tables.FarmerRow(UUID.randomUUID(), personId, Some(userId), villages.headOption, false, now())).map(_ => ())
                               else
                                 (Tables.UserGeoScope ++= scopeRows(userId, levelId, req.scopeLevel, req.districtId, req.mandalId, villages)).map(_ => ())
                    _       <- audit.action(session, "USER_CREATE", "user_role", Some(userId),
                                 Json.obj("username" -> Json.fromString(username), "group" -> Json.fromString(req.groupCode)))
                  } yield ())
      user     <- db.run(Tables.VUser.filter(_.id === userId).result.flatMap(summaries)).map(_.head)
    } yield user
  }

  override def update(session: CSSession, req: UpdateUserReq): Task[UserSummary] =
    for {
      existing <- get(session, req.id)
      _        <- ZIO.fail(CSError.Forbidden("Only a system administrator can edit this user"))
                    .when(UserRepository.PrivilegedGroups.contains(existing.groupCode) && session.groupCode != "CS_SYS_ADMIN")
      phone     = req.phone.map(_.replaceAll("\\s", "")).filter(_.nonEmpty)
      _        <- ZIO.fail(CSError.Validation("Valid +91 mobile number required", Some("phone"))).when(phone.exists(p => !phonePattern.matches(p)))
      personId <- db.run(Tables.UserRole.filter(_.id === req.id).map(_.personId).result.head)
      _        <- db.tx(
                    Tables.Person.filter(_.id === personId)
                      .map(p => (p.fullName, p.fullNameTe, p.phone, p.email, p.preferredLanguage, p.updatedAt))
                      .update((req.fullName, req.fullNameTe, phone, req.email, req.language, now())) >>
                      Tables.UserRole.filter(_.id === req.id).map(_.active).update(req.active) >>
                      Tables.UserRoleSession.filter(s => s.userRoleId === req.id && !req.active).map(_.valid).update(false) >>
                      audit.action(session, "USER_UPDATE", "user_role", Some(req.id), Json.obj("active" -> Json.fromBoolean(req.active))),
                  )
      updated  <- get(session, req.id)
    } yield updated

  override def resetPassword(session: CSSession, req: ResetPasswordReq): Task[Boolean] =
    for {
      existing <- get(session, req.id)
      _        <- ZIO.fail(CSError.Validation("Farmers sign in with OTP and have no password")).when(existing.groupCode == "CS_FARMER")
      _        <- ZIO.fail(CSError.Forbidden("Only a system administrator can reset this password"))
                    .when(UserRepository.PrivilegedGroups.contains(existing.groupCode) && session.groupCode != "CS_SYS_ADMIN")
      _        <- validatePassword(req.newPassword)
      n        <- db.tx(
                    for {
                      n <- Tables.UserRole.filter(_.id === req.id).map(_.passwordHash).update(Some(Crypto.hashPassword(req.newPassword)))
                      _ <- Tables.UserRoleSession.filter(_.userRoleId === req.id).map(_.valid).update(false)
                      _ <- audit.action(session, "USER_PASSWORD_RESET", "user_role", Some(req.id), Json.Null)
                    } yield n,
                  )
    } yield n > 0

  override def changeOwnPassword(session: CSSession, req: ChangeOwnPasswordReq): Task[Boolean] =
    for {
      hash <- db.run(Tables.UserRole.filter(_.id === session.userRoleId).map(_.passwordHash).result.head)
      _    <- ZIO.fail(CSError.InvalidCredentials()).unless(hash.exists(h => Crypto.verifyPassword(req.currentPassword, h)))
      _    <- validatePassword(req.newPassword)
      n    <- db.run(Tables.UserRole.filter(_.id === session.userRoleId).map(_.passwordHash).update(Some(Crypto.hashPassword(req.newPassword))))
      _    <- audit.log(session, "USER_PASSWORD_CHANGE", "user_role", Some(session.userRoleId))
    } yield n > 0

  override def linkFarmerParcel(session: CSSession, req: FarmerLinkReq): Task[Boolean] =
    for {
      _      <- scope.requireParcelAccess(session, req.parcelId)
      exists <- db.run(Tables.FarmerLandLink.filter(l => l.farmerId === req.farmerId && l.parcelId === req.parcelId && l.validTo.isEmpty).exists.result)
      _      <- ZIO.fail(CSError.Conflict("Farmer is already linked to this parcel")).when(exists)
      _      <- db.tx(for {
                  src <- Dict.id(Dict.LinkSource, "OFFICER_VERIFIED")
                  _   <- Tables.FarmerLandLink += Tables.FarmerLandLinkRow(UUID.randomUUID(), req.farmerId, req.parcelId, src,
                           req.shareFraction, Some(session.userRoleId), java.sql.Date.valueOf(java.time.LocalDate.now()), None, now())
                  _   <- audit.action(session, "FARMER_LINK", "land_parcel", Some(req.parcelId), Json.fromString(req.farmerId.toString))
                } yield ())
    } yield true
}
