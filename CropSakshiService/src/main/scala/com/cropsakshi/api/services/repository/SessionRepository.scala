package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity._
import com.cropsakshi.api.data.error.SMSError._
import com.cropsakshi.api.data.request.{ LoginRequest, PasswordTokenRequest, RefreshTokenRequest, RefreshValidationRequest, SessionValidationRequest, SimpleRequest }
import com.cropsakshi.api.data.response.SimpleResponse
import com.cropsakshi.api.services.hash.HashService.HashService
import com.cropsakshi.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.cropsakshi.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import sttp.model.Header
import zio._
import zio.macros.accessible
import com.cropsakshi.api.interop.syntax._
import com.cropsakshi.api.services.email.EmailService.EmailService
import com.cropsakshi.api.services.hash.MessageDigest
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.services.hash.HashService.HashAlgorithm.SHA256.secure
import com.cropsakshi.api.services.hash.JwtService.{ JwtService, JwtToken }
import com.cropsakshi.api.table
import com.cropsakshi.api.util.MiscHelper
import com.cropsakshi.api.util.MiscHelper.{ getDbsCoreSMS, sqlTimestampNow }
import io.circe.Json
import sttp.tapir.EndpointInput

import java.nio.charset.StandardCharsets
import java.sql.Timestamp
import java.time.LocalDateTime
import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object SessionRepository {

  type SessionRepositoryService = Service

  trait Service {

    def login(
      loginRequest: LoginRequest,
      headers: List[Header],
    ): Task[SimpleResponse[UserPermissionInfo]]

    def parseTenantIdFromString(tenantId: String): Task[UUID]

    def validateSession(req: SessionValidationRequest): Task[SMSSession]

    def validateUserSession(req: SessionValidationRequest): ZIO[Any, Throwable, UserPermissionInfo]

    def requestPasswordResetToken(req: SimpleRequest[PasswordTokenRequest])
      : ZIO[Any, Throwable, SimpleResponse[Boolean]]

    def checkPermissionWithCodeAndLog(
      session: SMSSession,
      route: EndpointInput[Unit],
      permissionCode: String,
      req: Option[Json],
    ): Task[Seq[String]]

    def checkPermissionWithCodes(
      session: SMSSession,
      route: EndpointInput[Unit],
      permissionCodes: Seq[String],
    ): Task[Seq[String]]

    def checkPermissionWithCodes(
      session: SMSSession,
      route: String,
      permissionCodes: Seq[String],
    ): Task[Seq[String]]

    def refreshSession(
      req: SimpleRequest[RefreshTokenRequest],
    ): ZIO[HashService with SMSApplicationConfigService, Throwable, UserPermissionInfo]

  }

  val make: ZLayer[
    SMSProviderService
      with HashService
      with JwtService
      with SMSApplicationConfigService
      with EmailService,
    Nothing,
    Service,
  ] =
    ZLayer {
      for {
        hash                 <- ZIO.service[HashService]
        jwt                  <- ZIO.service[JwtService]
        emailService         <- ZIO.service[EmailService]
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield SessionRepositoryImpl(provider, database._1, hash, jwt, emailService, config)
    }

}

case class SessionRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  hashService: HashService,
  jwt: JwtService,
  emailService: EmailService,
  config: SMSApplicationConfigService,
) extends SessionRepository.SessionRepositoryService {

  import profile.api._

  val dbLayer = ZLayer.succeed(db)

  private def logRequest(session: SMSSession, request: Option[Json], route: String) = {
    val insertLog = (log: Tables.SessionAuditRow) => ZIO.fromMaster(Tables.SessionAudit += log)
    val log       = Tables.SessionAuditRow(
      sessionId = session.id,
      tenantId = session.tenantId,
      userRoleId = session.userRoleId,
      route = Option(route),
      requestDate = sqlTimestampNow(),
      request = request,
    )
    for {
      r <- insertLog(log).provide(dbLayer)
    } yield r
  }

  private def getPermissionByCode(session: SMSSession, code: String) =
    ZIO
      .fromDBIO(
        session,
        Tables.DictPermission.filter(_.code.toUpperCase === code.toUpperCase).result.headOption,
      )
      .provideLayer(dbLayer)

  private def insertRoute(session: SMSSession, code: String, routeString: String) =
    for {
      _            <- ZIO.logDebug(s"Inserting rout for code $code")
      permission   <- getPermissionByCode(session, code)
      _            <- ZIO.logDebug(s"got permissions for $code are $permission")
      permissionId <- ZIO.fromOption(permission).mapBoth(_ => PermissionInsertionSMSError(), _.id)
      insert       <- ZIO
                        .fromDBIO(
                          session,
                          Tables.RouteHasPermission += Tables
                            .RouteHasPermissionRow(route = routeString, dictPermissionId = permissionId),
                        )
                        .provide(dbLayer)
    } yield insert

  private def routeHasPermissions(session: SMSSession, routeString: String) = {
    ZIO
      .fromDBIO(
        session,
        Tables.RouteHasPermission
          .filter(_.route.toUpperCase === routeString)
          .join(Tables.DictPermission)
          .on(_.dictPermissionId === _.id)
          .map(_._2.code.toUpperCase)
          .result,
      )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  private def getUserPermissionsForSession(session: SMSSession)
    : ZIO[Any, DatabaseSMSError, Seq[String]] =
    ZIO
      .fromDBIO(
        session,
        Tables.VUserRolePermissions
          .filter(_.userRoleId === session.userRoleId)
          .map(_.permissionCode.toUpperCase)
          .distinct
          .result,
      )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap(data => ZIO.succeed(data.flatten))

  def checkPermissionWithCode(
    session: SMSSession,
    route: EndpointInput[Unit],
    permissionCode: String,
  ): Task[Seq[String]] = {
    val routeString                = route.show.replace(" ", "").toUpperCase()
    val checkRoutePermissionExists = for {
      exists <- ZIO
                  .fromDBIO(
                    session,
                    Tables.RouteHasPermission
                      .join(Tables.DictPermission)
                      .on(_.dictPermissionId === _.id)
                      .filter(r =>
                        r._1.route.toUpperCase === routeString && r._2.code.toUpperCase === permissionCode.toUpperCase,
                      )
                      .map(r => (r._1.route, r._2.code, r._2.id))
                      .result,
                  )
                  .provideLayer(dbLayer)
      _      <- ZIO.ifZIO(ZIO.succeed(exists.isEmpty))(
                  onTrue = insertRoute(session, permissionCode, routeString),
                  onFalse = ZIO.unit,
                )
    } yield ()
    for {
      _                <- checkRoutePermissionExists
      routePermissions <- routeHasPermissions(session, routeString)
      userPermissions  <- getUserPermissionsForSession(session)
      authorized       <- ZIO.succeed(routePermissions.exists(p => userPermissions.contains(p)))
      v                <-
        ZIO.ifZIO(ZIO.succeed(authorized))(
          onTrue = ZIO.succeed(true),
          onFalse = ZIO.fail(UserDoesntHavePermission()),
        )
    } yield userPermissions
  }

  override def checkPermissionWithCodeAndLog(
    session: SMSSession,
    route: EndpointInput[Unit],
    permissionCode: String,
    req: Option[Json],
  ): Task[Seq[String]] = {
    val routeString = route.show.replace(" ", "").toUpperCase()
    for {
      p <- checkPermissionWithCode(session, route, permissionCode)
      _ <- logRequest(session, req, routeString)
    } yield p
  }

  override def parseTenantIdFromString(tenantId: String): Task[UUID] =
    ZIO
      .attempt(UUID.fromString(tenantId))
      .flatMap(tenantId => {
        ZIO.fromMaster(Tables.Society.filter(_.id === tenantId).result.headOption)
          .flatMap {
            case Some(s) => ZIO.succeed(s.id)
            case None    => ZIO.fail(TenantSMSError())
          }
          .provideLayer(dbLayer)
          .mapError(err => DatabaseSMSError(err.getMessage))
      })
      .orElseFail(TenantSMSError(tenantId))

  private def getUserSessionBySessionToken(
    sessionToken: String,
    tenantId: UUID,
  ): Task[Tables.UserRoleSessionRow] =
    ZIO
      .fromDBIO(
        tenantId,
        Tables.UserRoleSession.filter(v => v.sessionToken === sessionToken && v.valid).result,
      )
      .map(_.headOption)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap(maybeSession => ZIO.getOrFailWith(SessionNotFound())(maybeSession))

  def sessionExpired(userRoleSessionRow: Tables.UserRoleSessionRow)
    : Task[Tables.UserRoleSessionRow] =
    jwt.verifySessionToken(JwtToken(userRoleSessionRow.sessionToken))
      .flatMap {
        case Some(token) => ZIO.succeed(userRoleSessionRow)
        case None        => ZIO.fail(ExpiredSessionToken())
      }

  private def getUserPermissionsForUserRoleId(
    tenantID: UUID,
    userRoleId: UUID,
  ): ZIO[Any, DatabaseSMSError, Seq[String]] =
    ZIO
      .fromDBIO(
        tenantID,
        Tables.VUserRolePermissions
          .filter(_.userRoleId === userRoleId)
          .map(_.permissionCode.toUpperCase)
          .distinct
          .result,
      )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap(data => ZIO.succeed(data.flatten))

  override def validateSession(req: SessionValidationRequest): Task[SMSSession] =
    (for {
      session          <- getUserSessionBySessionToken(req.token, req.tenantID)
      _                <- sessionExpired(session)
      society          <- getSocietyDetails(session.userRoleId)
      permissions      <- getUserPermissionsForUserRoleId(session.tenantId, session.userRoleId)
      validatedSession <- SMSSession.fromUserRoleSessionRow(session, permissions, society)
    } yield validatedSession)
      .orElseFail(ExpiredSessionToken())

  override def validateUserSession(req: SessionValidationRequest)
    : ZIO[Any, Throwable, UserPermissionInfo] =
    for {
      session    <- getUserSessionBySessionToken(req.token, req.tenantID)
      user       <- getUserBySessionToken(req.token, req.tenantID)
      society    <- getSocietyDetails(session.userRoleId)
      permission <- userPermission(user, session, user, req.tenantID, society)
    } yield permission

  def insertSession(user: UserRole, tenantId: UUID): Task[UUID] = {
    val sessionUUID = UUID.randomUUID()
    val c           = config.applicationConfig.sessionConfig
    for {
      sessionToken <- jwt.generateSessionToken(tenantId.toString, user.id.toString)
      refreshToken <- jwt.generateRefreshToken(tenantId.toString, user.id.toString)
      res          <- ZIO
                        .fromDBIO(
                          tenantId,
                          Tables.UserRoleSession
                            .returning(
                              Tables.UserRoleSession.map(_.id),
                            ) += Tables.UserRoleSessionRow(
                            id = sessionUUID,
                            tenantId = tenantId,
                            userRoleId = user.id,
                            sessionToken = sessionToken.value,
                            refreshToken = refreshToken.value,
                            sessionExpires =
                              Timestamp.valueOf(LocalDateTime.now.plusHours(c.sessionExpireHours)),
                            refreshExpires =
                              Timestamp.valueOf(LocalDateTime.now.plusHours(c.refreshExpireHours)),
                            valid = Option(true),
                          ),
                        )
                        .provideLayer(dbLayer)
    } yield res

  }

  private def getSession(id: UUID, tenantId: UUID): Task[Tables.UserRoleSessionRow] =
    ZIO
      .fromDBIO(tenantId, Tables.UserRoleSession.filter(v => v.id === id.value && v.valid).result)
      .map(_.headOption)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap(maybeSession => ZIO.getOrFailWith(SessionNotFound())(maybeSession))

  def createSession(user: UserRole, tenantId: UUID): Task[Tables.UserRoleSessionRow] =
    for {
      sessionId <- insertSession(user, tenantId)
      session   <- getSession(sessionId, tenantId)
    } yield session

  def getUserRoleByUsername(username: String): ZIO[Any, DatabaseSMSError, UserRole] =
    (for {
      userRow     <- ZIO.fromMaster(Tables.Users.filter(v =>
                       v.username === username && v.active === true,
                     ).result.headOption)
      user        <- ZIO.getOrFailWith(UserNotFound())(userRow)
      society     <- getSocietyDetails(user.id)
      societyId   <- ZIO.fromOption(society.id).orElseFail(SocietyNotExistError())
      userRoleRow <- ZIO.fromDBIO(
                       societyId,
                       Tables.UserRole.filter(_.id === userRow.map(_.id)).result.headOption,
                     )
      userRole    <- ZIO.getOrFailWith(UserNotFound())(userRoleRow)
    } yield (user, userRole))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map {
        case (user, userRole) => UserRole.fromUserRoleRow(user, userRole)
        case _                => throw UserNotFoundError()
      }

  def validatePassword(userRole: UserRole, password: String): Task[Boolean] =
    userRole.secure match {
      case Some(pw) =>
        hashService.verify(password, MessageDigest(pw), StandardCharsets.UTF_8).flatMap {
          case true  => ZIO.succeed(true)
          case false => ZIO.fail(UserPasswordSMSError())
        }
      case _        =>
        ZIO.fail(UserPasswordSMSError())
    }

  def userPermission(
    userRole: UserRole,
    session: Tables.UserRoleSessionRow,
    user: UserRole,
    tenantId: UUID,
    society: Society,
  ): Task[UserPermissionInfo] = {
    val userPermissionFilter = ZIO
      .fromDBIO(
        session.tenantId,
        Tables.UserRole
          .filter(_.id === userRole.id)
          .join(Tables.DictPermissionGroup)
          .on(_.dictPermissionGroupId === _.id)
          .join(Tables.PermissionGroupHasPermission)
          .on(_._2.id === _.dictPermissionGroupId)
          .join(Tables.DictPermission)
          .on(_._2.dictPermissionId === _.id)
          .result,
      )
      .map(r => r.map(f => (f._1._1._2, f._1._2, f._2)))

    userPermissionFilter
      .provideLayer(dbLayer)
      .flatMap {
        value =>
          ZIO.succeed(UserPermissionInfo.applyUserPermissionInfo(
            value.toList,
            session,
            user,
            tenantId,
            society,
          ))
      }
  }

  override def checkPermissionWithCodes(
    session: SMSSession,
    routeString: String,
    permissionCodes: Seq[String],
  ): Task[Seq[String]] = {
    val checkRoutePermissionExists = for {
      existedPermissions <- ZIO
                              .fromDBIO(
                                session,
                                Tables.RouteHasPermission
                                  .join(Tables.DictPermission)
                                  .on(_.dictPermissionId === _.id)
                                  .filter(r =>
                                    r._1.route.toUpperCase === routeString && r._2.code.toUpperCase
                                      .inSet(permissionCodes.map(_.toUpperCase)),
                                  )
                                  .map(r => (r._1.route, r._2.code, r._2.id))
                                  .result,
                              )
                              .provideLayer(dbLayer)
      existedCodes        = existedPermissions.map(_._2)
      nonExistedCodes     = permissionCodes.filter(v => !existedCodes.contains(v))
      _                  <- ZIO.foreachDiscard(nonExistedCodes)(code => insertRoute(session, code, routeString))
    } yield ()
    for {
      _                <- checkRoutePermissionExists
      routePermissions <- routeHasPermissions(session, routeString)
      userPermissions  <- getUserPermissionsForSession(session)
      authorized       <- ZIO.succeed(routePermissions.exists(p => userPermissions.contains(p)))
      v                <-
        ZIO.ifZIO(ZIO.succeed(authorized))(
          onTrue = ZIO.succeed(true),
          onFalse = ZIO.fail(UserDoesntHavePermission()),
        )
    } yield userPermissions
  }

  override def checkPermissionWithCodes(
    session: SMSSession,
    route: EndpointInput[Unit],
    permissionCodes: Seq[String],
  ): Task[Seq[String]] = {
    val routeString = route.show.replace(" ", "").toUpperCase()
    checkPermissionWithCodes(session, routeString, permissionCodes)
  }

  def getAllSocietiesByUserId(id: UUID, tenantId: UUID): Task[List[Society]] =
    ZIO.fromDBIO(
      tenantId,
      Tables.VSociety.join(Tables.SocietyHasUsers.filter(_.userRoleId === id))
        .on {
          case (vs, shu) => vs.id === shu.societyId
        }
        .map(_._1)
        .sortBy(_.title)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap(rows => ZIO.succeed(rows.map(Society.applyWithRow).toList))

  private def getSocietyDetails(userId: UUID): Task[Society] = {
    ZIO.fromMaster(Tables.VSociety.join(Tables.SocietyHasUsers.filter(_.userRoleId === userId))
      .on {
        case (vs, shu) => vs.id === shu.societyId
      }
      .map(_._1)
      .sortBy(_.title)
      .result)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case rows if rows.nonEmpty =>
          ZIO.succeed(rows.map(Society.applyWithRow).head)
        case _                     => ZIO.fail(SocietyNotRegisteredWithUser())
      }
  }

  override def login(
    loginRequest: LoginRequest,
    headers: List[Header],
  ): Task[SimpleResponse[UserPermissionInfo]] = {
    for {
      user       <- getUserRoleByUsername(loginRequest.username)
      _          <- validatePassword(user, loginRequest.password)
      society    <- getSocietyDetails(user.id)
      societyId  <- ZIO.fromOption(society.id).orElseFail(SocietyNotExistError())
      session    <- createSession(user, societyId)
      permission <- userPermission(user, session, user, societyId, society)
      _          <- SMSSession.fromUserRoleSessionRow(session, Seq.empty, society)
    } yield SimpleResponse(permission)
  }

  def refreshTokenExpired(userRoleSessionRow: Tables.UserRoleSessionRow)
    : Task[Tables.UserRoleSessionRow] =
    jwt.verifyRefreshToken(JwtToken(userRoleSessionRow.refreshToken))
      .flatMap {
        case Some(token) => ZIO.succeed(userRoleSessionRow)
        case None        => ZIO.fail(ExpiredSessionToken())
      }

  private def getSessionByRefreshToken(
    refreshToken: String,
    tenantId: UUID,
  ): Task[Tables.UserRoleSessionRow] =
    ZIO
      .fromDBIO(tenantId, Tables.UserRoleSession.filter(_.refreshToken === refreshToken).result)
      .map(_.headOption)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap(maybeSession => ZIO.getOrFailWith(SessionNotFound())(maybeSession))

  private def validateRefreshToken(req: RefreshValidationRequest): Task[SMSSession] =
    (for {
      session          <- getSessionByRefreshToken(req.token, req.tenantID)
      _                <- refreshTokenExpired(session)
      society          <- getSocietyDetails(session.userRoleId)
      societyId        <- ZIO.fromOption(society.id).orElseFail(SocietyNotExistError())
      permissions      <- getUserPermissionsForUserRoleId(session.tenantId, session.userRoleId)
      validatedSession <- SMSSession.fromUserRoleSessionRow(session, permissions, society)
    } yield validatedSession)
      .orElseFail(InvalidRefreshToken())

  private def getUserByRefreshToken(refreshToken: String, tenantId: UUID): Task[UserRole] = {

    (for {
      userSession <- ZIO.fromDBIO(
                       tenantId,
                       Tables.UserRoleSession.filter(_.refreshToken === refreshToken).result,
                     ).provideLayer(dbLayer)
      user        <- ZIO.fromMaster(
                       Tables.Users.filter(_.id.inSet(userSession.map(_.userRoleId))).result,
                     ).provideLayer(dbLayer)
      userRole    <- ZIO.fromDBIO(
                       tenantId,
                       Tables.UserRole.filter(_.id.inSet(userSession.map(_.userRoleId))).result,
                     ).provideLayer(dbLayer)
    } yield (userRole.headOption, user.headOption))
      .flatMap {
        case (userRole, user) =>
          for {
            userR <- ZIO.getOrFailWith(SessionNotFound())(userRole)
            us    <- ZIO.getOrFailWith(SessionNotFound())(user)
          } yield (userR, us)
      }
      .orElseFail(SessionNotFound())
      .flatMap(u => ZIO.succeed(UserRole.fromUserRoleRow(u._2, u._1)))
  }

  private def getUserBySessionToken(sessionToke: String, tenantId: UUID): Task[UserRole] = {

    (for {
      userSession <- ZIO.fromDBIO(
                       tenantId,
                       Tables.UserRoleSession.filter(_.sessionToken === sessionToke).result,
                     ).provideLayer(dbLayer)
      user        <- ZIO.fromMaster(
                       Tables.Users.filter(_.id.inSet(userSession.map(_.userRoleId))).result,
                     ).provideLayer(dbLayer)
      userRole    <- ZIO.fromDBIO(
                       tenantId,
                       Tables.UserRole.filter(_.id.inSet(userSession.map(_.userRoleId))).result,
                     ).provideLayer(dbLayer)
    } yield (userRole.headOption, user.headOption))
      .flatMap {
        case (userRole, user) =>
          for {
            userR <- ZIO.getOrFailWith(SessionNotFound())(userRole)
            us    <- ZIO.getOrFailWith(SessionNotFound())(user)
          } yield (userR, us)
      }
      .orElseFail(SessionNotFound())
      .flatMap(u => ZIO.succeed(UserRole.fromUserRoleRow(u._2, u._1)))
  }

  private def createSessionFromRefreshToken(
    user: UserRole,
    tenantId: UUID,
  ): Task[Tables.UserRoleSessionRow] =
    for {
      sessionId <- insertSession(user, tenantId)
      session   <- getSession(sessionId, tenantId)
    } yield session

  override def refreshSession(
    req: SimpleRequest[RefreshTokenRequest],
  ): ZIO[HashService with SMSApplicationConfigService, Throwable, UserPermissionInfo] =
    for {
      session    <-
        validateRefreshToken(RefreshValidationRequest(req.payload.token, req.payload.tenantId))
      user       <- getUserByRefreshToken(req.payload.token, req.payload.tenantId)
      society    <- getSocietyDetails(session.userRoleId)
      sessionRow <- createSessionFromRefreshToken(user, session.tenantId)
      permission <- userPermission(user, sessionRow, user, req.payload.tenantId, society)
    } yield permission

  override def requestPasswordResetToken(req: SimpleRequest[PasswordTokenRequest])
    : ZIO[Any, Throwable, SimpleResponse[Boolean]] = {
    ZIO.fromMaster { implicit ec: ExecutionContext =>
      for {
        user <- Tables.VUser.filter(_.username === req.payload.username).result.headOption
        token = UUID.randomUUID().toString
        add  <- Tables.PasswordResetTokens += Tables.PasswordResetTokensRow(
                  id = UUID.randomUUID(),
                  username = req.payload.username,
                  token = token,
                  createdAt = MiscHelper.sqlTimestampNow(),
                  expiresAt = MiscHelper.localDateTimeToTimeStamp(LocalDateTime.now().plusHours(
                    config.applicationConfig.userLoginTokenSession.sessionExpireHours,
                  )),
                  used = false,
                )
      } yield (user, add, token)
    }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case (user, v, token) if v >= 1 && user.exists(_.email.isDefined) =>
          emailService.sendmail(
            user.get.email.get,
            "Password reset token from SMS",
            token,
            "text/html",
          )
            .flatMap {
              case true  => ZIO.succeed(SimpleResponse(true, "Rows Inserted Successfully"))
              case false => ZIO.fail(DatabaseSMSError())
            }
        case _                                                            => ZIO.fail(DatabaseSMSError())
      }
  }
}
