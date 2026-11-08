package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity._
import com.cropsakshi.api.data.error.SMSError
import com.cropsakshi.api.data.error.SMSError._
import com.cropsakshi.api.data.request._
import com.cropsakshi.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.cropsakshi.api.interop.syntax._
import com.cropsakshi.api.services.hash.{ HashService, MessageDigest }
import com.cropsakshi.api.services.hash.HashService.HashAlgorithm.SHA256.secure
import com.cropsakshi.api.services.hash.HashService.HashService
import com.cropsakshi.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.cropsakshi.api.services.repository.UserRepositoryService.UserDataFilter
import com.cropsakshi.api.table
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.table.Tables.VUser
import com.cropsakshi.api.util.{ Constants, MiscHelper }
import com.cropsakshi.api.util.Constants.DictionaryTypes.IDS.SYS_ADMIN_PERMISSION_GROUP
import com.cropsakshi.api.util.MiscHelper._
import com.cropsakshi.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import io.circe.generic.JsonCodec
import slick.jdbc.JdbcProfile
import zio._
import zio.macros.accessible

import java.nio.charset.StandardCharsets
import java.sql.Timestamp
import java.time.{ LocalDate, LocalDateTime, LocalTime }
import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object UserRepositoryService {

  type UserRepositoryService = Service

  @JsonCodec case class UserDataFilter(
    firstName: Option[String],
    userName: Option[String],
    lastName: Option[String],
    genderName: Option[String],
    searchAll: Option[String],
    email: Option[String],
    dictPermissionGroupDisplayName: Option[String],
    societyId: Option[UUID],
    id: Option[UUID],
    ids: Option[List[UUID]],
  )

  trait Service {

    def updateUserPassword(req: SimpleRequest[ChangePasswordRequest])
      : ZIO[HashService, Throwable, SimpleResponse[Boolean]]

    def updateUserPasswordByUserName(req: SimpleRequest[ChangePasswordByUsernameRequest])
      : ZIO[HashService, Throwable, SimpleResponse[Boolean]]

    def getUserById(id: UUID, session: SMSSession): Task[SimpleResponse[UserRole]]

    def getPersonImage(
      req: SimpleRequest[PersonImageReq],
      session: SMSSession,
    ): Task[SimpleResponse[PersonImage]]

    def updatePersonImage(
      req: SimpleRequest[PersonImageUpdateReq],
      session: SMSSession,
    ): Task[SimpleResponse[PersonImage]]

    def getUserByRoleId(
      req: SimpleRequest[GetByUserRoleIdReq],
      session: SMSSession,
    ): Task[SimpleResponse[User]]

    def checkUserByUsername(username: String): Task[SimpleResponse[User]]

    def createUser(personReq: SimpleRequest[CreateUserRequest])
      : ZIO[HashService, Throwable, SimpleResponse[User]]

    def addUserToSociety(personReq: SimpleRequest[CreateUserRequestByAdmin])
      : ZIO[HashService, Throwable, SimpleResponse[User]]

    def statusUpdate(
      req: SimpleRequest[UserStatusUpdateRequst],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def getAllUsers(
      req: PaginatedRequest[GetUsersRequest],
      session: SMSSession,
    ): ZIO[SMSProviderService, Throwable, PaginatedResponse[User]]

    def getAllUsersFilter(
      req: PaginatedFilteredRequest[GetUsersRequest, UserDataFilter],
      session: SMSSession,
    ): ZIO[SMSProviderService, Throwable, PaginatedResponse[User]]

    def updateUser(
      personReq: SimpleRequest[UpdateUserRequest],
      session: SMSSession,
    ): ZIO[HashService, Throwable, SimpleResponse[User]]

    def checkPasswordExpression(password: SimpleRequest[PasswordValidation])
      : Task[SimpleResponse[Boolean]]

    def getUserByUserRoleId(
      req: SimpleRequest[UserRoleIdRequest],
      session: SMSSession,
    ): Task[SimpleResponse[User]]

    def unlockUser(
      req: SimpleRequest[UserRoleIdRequest],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def toggleUserLock(req: LockUserRequest): Task[Boolean]

    def updateAdminUser(
      req: SimpleRequest[UpdateUserPermissionReq],
      session: SMSSession,
    ): Task[SimpleResponse[User]]

    def userPermissionsByUser(
      req: SimpleRequest[GetUserPermissionReq],
      session: SMSSession,
    ): Task[SimpleResponse[PermissionGroup]]

    def createPerson(
      personReq: SimpleRequest[CreateUserRequest],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield UserRepositoryImpl(provider, database._1, config)
    }
}

case class UserRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends UserRepositoryService.Service {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  def filterSocietyUsers(session: SMSSession, users: Seq[User]): Task[Seq[User]] =
    (for {
      userRoleRow <- ZIO.fromDBIO(session, Tables.UserRole.result)
      societyUsers = userRoleRow.map(_.id)
    } yield users.filter(v => v.userRoleId exists (u => societyUsers.contains(u))))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  def getUserById(id: UUID, session: SMSSession): Task[SimpleResponse[UserRole]] =
    (for {
      userRow     <- ZIO.fromMaster(Tables.Users.filter(v => v.id === id).result.headOption)
      userRoleRow <-
        ZIO.fromMaster(Tables.UserRole.filter(_.id === userRow.map(_.id)).result.headOption)
      user        <- ZIO.getOrFailWith(UserNotFound())(userRow)
      userRole    <- ZIO.getOrFailWith(UserNotFound())(userRoleRow)
    } yield (user, userRole))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .map {
        case (user, userRole) => SimpleResponse(UserRole.fromUserRoleRow(user, userRole))
        case _                => throw UserNotFoundError()
      }

  override def updateUserPassword(req: SimpleRequest[ChangePasswordRequest])
    : ZIO[HashService, Throwable, SimpleResponse[Boolean]] =
    HashService
      .hash(req.payload.password, StandardCharsets.UTF_8)
      .flatMap { hashPw =>
        (for {
          tokens <-
            ZIO.fromMaster(
              Tables.PasswordResetTokens.filter(_.token === req.payload.token).result.headOption,
            )
              .flatMap {
                case Some(v)
                    if LocalDateTime.now().isBefore(
                      MiscHelper.timestampToLocalDateTime(v.expiresAt),
                    ) =>
                  ZIO.succeed(SimpleResponse(v))
                case None => ZIO.fail(ExpiredSessionToken())
              }
          _      <- ZIO.fromMaster(
                      Tables.Users.filter(_.username === tokens.payload.username).result.headOption,
                    )
                      .flatMap {
                        case Some(value) => ZIO.succeed(value)
                        case None        => ZIO.fail(UserNotFound())
                      }
          update <- ZIO
                      .fromMaster(
                        Tables.Users
                          .filter(_.username === tokens.payload.username)
                          .map(_.secure)
                          .update(Option(hashPw.value)),
                      )
        } yield update)
          .provideLayer(dbLayer)
          .mapError(err => DatabaseSMSError(err.getMessage))
          .flatMap {
            case 0 => ZIO.attempt(SimpleResponse(false, "Cannot update Password."))
            case 1 => ZIO.attempt(SimpleResponse(true, "Password updated successfully."))
          }
          .map(update => update)
      }

  def updatePassword(
    password: String,
    session: SMSSession,
  ): ZIO[HashService, Throwable, SimpleResponse[Boolean]] =
    HashService
      .hash(password, StandardCharsets.UTF_8)
      .flatMap { hashPw =>
        (for {
          _      <- ZIO.fromMaster(Tables.Users.filter(_.id === session.userRoleId).result.headOption)
                      .flatMap {
                        case Some(value) => ZIO.succeed(value)
                        case None        => ZIO.fail(UserNotFound())
                      }
          update <- ZIO
                      .fromMaster(
                        Tables.Users
                          .filter(_.id === session.userRoleId)
                          .map(_.secure)
                          .update(Option(hashPw.value)),
                      )
        } yield update)
          .provideLayer(dbLayer)
          .mapError(err => DatabaseSMSError(err.getMessage))
          .flatMap {
            case 0 => ZIO.attempt(SimpleResponse(false, "Cannot update Password."))
            case 1 => ZIO.attempt(SimpleResponse(true, "Password updated successfully."))
          }
          .map(update => update)
      }

  override def updateUserPasswordByUserName(req: SimpleRequest[ChangePasswordByUsernameRequest])
    : ZIO[HashService, Throwable, SimpleResponse[Boolean]] =
    HashService
      .hash(req.payload.password, StandardCharsets.UTF_8)
      .flatMap { hashPw =>
        (for {
          tokens <-
            ZIO.fromMaster(
              Tables.PasswordResetTokens.filter(_.token === req.payload.token).result.headOption,
            )
              .flatMap {
                case Some(v)
                    if LocalDateTime.now().isBefore(
                      MiscHelper.timestampToLocalDateTime(v.expiresAt),
                    ) =>
                  ZIO.succeed(SimpleResponse(v))
                case None => ZIO.fail(ExpiredSessionToken())
              }
          _      <- ZIO.fromMaster(
                      Tables.Users.filter(_.username === tokens.payload.username).result.headOption,
                    )
                      .flatMap {
                        case Some(value) => ZIO.succeed(value)
                        case None        => ZIO.fail(UserRoleNotFound())
                      }
          update <- ZIO
                      .fromMaster(
                        Tables.Users
                          .filter(_.username === tokens.payload.username)
                          .map(_.secure)
                          .update(Option(hashPw.value)),
                      )
        } yield update)
          .provideLayer(dbLayer)
          .mapError(err => DatabaseSMSError(err.getMessage))
          .flatMap {
            case 0 => ZIO.attempt(SimpleResponse(false, "Cannot update Password."))
            case 1 => ZIO.attempt(SimpleResponse(true, "Password updated successfully."))
          }
          .map(update => update)
      }

  override def checkUserByUsername(username: String): Task[SimpleResponse[User]] =
    ZIO
      .fromMaster(Tables.VUser.filter(_.username === username).result)
      .map(_.headOption)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(value) =>
          ZIO.succeed(SimpleResponse(User.applyWithRow(value)))
        case None        => ZIO.fail(UserNotFound())
      }

  def getUserByRoleId(
    req: SimpleRequest[GetByUserRoleIdReq],
    session: SMSSession,
  ): Task[SimpleResponse[User]] =
    ZIO
      .fromMaster(Tables.VUser.filter(_.userRoleId === req.payload.userRoleId).result)
      .map(_.headOption)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(value) =>
          ZIO.succeed(SimpleResponse(User.applyWithRow(value)))
        case None        => ZIO.fail(UserNotFound())
      }

  override def checkPasswordExpression(password: SimpleRequest[PasswordValidation])
    : Task[SimpleResponse[Boolean]] = {
    password.payload.password.matches(
      "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@$!%*?&])([a-zA-Z0-9@$!%*?&]{8,})$",
    ) match {
      case value => ZIO.succeed(SimpleResponse(value))
      case _     => ZIO.succeed(SimpleResponse(false))
    }
  }

  def isSocietyExist(id: UUID): Task[SimpleResponse[Tables.SocietyRow]] = {
    ZIO.fromMaster(Tables.Society.filter(v => v.id === id && v.active === true).result.headOption)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(v) => ZIO.succeed(SimpleResponse(v))
        case _       => ZIO.fail(SocietyNotExistError())
      }
  }

  def isTokenExpires(id: String): Task[SimpleResponse[Tables.UserLoginTokenSessionRow]] = {
    ZIO.fromMaster(Tables.UserLoginTokenSession.filter(v =>
      v.sessionToken === id && v.valid === true,
    ).result.headOption)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(v)
            if LocalDateTime.now().isBefore(
              MiscHelper.timestampToLocalDateTime(v.sessionExpires),
            ) =>
          ZIO.succeed(SimpleResponse(v))
        case _ => ZIO.fail(ExpiredSessionToken())
      }
  }

  def getPermissionGroupForHavingToken(tenantId: UUID)
    : Task[SimpleResponse[table.Tables.DictPermissionGroupRow]] =
    ZIO.fromDBIO(
      tenantId,
      Tables.DictPermissionGroup.filter(_.code === Constants.WM_SOCIETY_ADMIN).result.headOption,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(v) => ZIO.succeed(SimpleResponse(v))
        case _       => ZIO.fail(AdminPermissionGroupNotExistError())
      }

  def checkAdminUserAssociatedToSociety(societyId: UUID): Task[SimpleResponse[Boolean]] = {
    (for {
      society            <-
        ZIO.fromMaster(Tables.SocietyHasUsers.filter(v => v.societyId === societyId).result)
      userIds             = society.map(_.userRoleId)
      userWithPermission <-
        ZIO.fromDBIO(
          societyId,
          Tables.VUserRolePermissions.filter(vu =>
            vu.userRoleId.inSet(userIds) && vu.permissionGroupCode === Constants.WM_SOCIETY_ADMIN,
          ).result,
        )
    } yield userWithPermission)
      .provideLayer(dbLayer).mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case _ :: _ => ZIO.fail(AdminAlearyExistsError())
        case Nil    => ZIO.succeed(SimpleResponse(true, "No admin found"))
      }
  }

  override def createPerson(
    personReq: SimpleRequest[CreateUserRequest],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val personId   = randomUUID
    val userRoleId = randomUUID
    val emailId    = randomUUID
    val phoneId    = randomUUID
    val personData = Tables.PersonRow(
      personId,
      None,
      personReq.payload.firstName,
      personReq.payload.lastName,
      personReq.payload.middleName,
      personReq.payload.dateOfBirth match {
        case Some(value) => Option(java.sql.Date.valueOf(value))
        case _           => None
      },
      None,
      None,
      None,
      None,
    )
    val usersRow   = (password: Option[String]) =>
      Tables.UsersRow(
        id = userRoleId,
        personId = personId,
        username = personReq.payload.username,
        secure = password,
        active = Some(true),
        locked = false,
      )

    val master = ZIO.fromMaster { implicit ec: ExecutionContext =>
      (for {
        societyOpt <- Tables.Society.filter(v =>
                        v.id === personReq.payload.token && v.active === true,
                      ).result.headOption
        society     = societyOpt.getOrElse(throw SocietyNotExistError())
        userOpt    <- Tables.VUser.filter(_.username === personReq.payload.username).result.headOption
        _           = userOpt.map(_ => throw UsernameAlreadyExist())
        ins        <- Tables.Person += personData
        _          <- Tables.Users += usersRow(None)
        emailType  <- Tables.DictEmailType.filter(_.code === "WM_WORK_EMAIL").result.head
        _          <- Tables.ContactEmail += Tables.ContactEmailRow(
                        id = emailId,
                        dictEmailTypeId = emailType.id,
                        email = Some(personReq.payload.email),
                        isPrimary = true,
                      )
        phoneType  <- Tables.DictPhoneType.filter(_.code === "WM_WORK_PHONE").result.head
        _          <- Tables.ContactPhone += Tables.ContactPhoneRow(
                        id = phoneId,
                        dictPhoneTypeId = phoneType.id,
                        phone = Some(personReq.payload.phone),
                        isPrimary = true,
                      )
        _          <- Tables.PersonHasContactEmail += Tables.PersonHasContactEmailRow(
                        personId = personId,
                        contactEmailId = emailId,
                        startDate = sqlTimestampNow(),
                        endDate = None,
                      )
        _          <- Tables.PersonHasContactPhone += Tables.PersonHasContactPhoneRow(
                        personId = personId,
                        contactPhoneId = phoneId,
                        startDate = sqlTimestampNow(),
                        endDate = None,
                      )
        _          <- Tables.SocietyHasUsers += Tables.SocietyHasUsersRow(
                        societyId = society.id,
                        userRoleId = userRoleId,
                        createdDate = sqlTimestampNow(),
                      )
      } yield SimpleResponse(ins > 0)).transactionally
    }.provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

    val client = ZIO.fromDBIO(
      session,
      Tables.UserRole += Tables.UserRoleRow(
        id = userRoleId,
        username = personReq.payload.phone,
        dictPermissionGroupId = None,
        personId = personId,
      ),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

    for {
      m <- master
      c <- client
    } yield m

  }

  override def createUser(personReq: SimpleRequest[CreateUserRequest])
    : ZIO[HashService, Throwable, SimpleResponse[User]] = {
    val personId   = randomUUID
    val userRoleId = randomUUID
    val personData = Tables.PersonRow(
      personId,
      None,
      personReq.payload.firstName,
      personReq.payload.lastName,
      personReq.payload.middleName,
      personReq.payload.dateOfBirth match {
        case Some(value) => Option(java.sql.Date.valueOf(value))
        case _           => None
      },
      None,
      None,
      None,
      None,
    )
    val usersRow   = (password: Option[String]) =>
      Tables.UsersRow(
        id = userRoleId,
        personId = personId,
        username = personReq.payload.username,
        secure = password,
        active = Some(true),
        locked = false,
      )

    val userRoleRow = (dictPermissionGroupId: Option[UUID]) =>
      Tables.UserRoleRow(
        id = userRoleId,
        username = personReq.payload.username,
        dictPermissionGroupId = dictPermissionGroupId,
        personId = personId,
      )

    val addToSociety = (society: Tables.SocietyRow) =>
      ZIO.fromMaster(Tables.SocietyHasUsers += Tables.SocietyHasUsersRow(
        societyId = society.id,
        userRoleId = userRoleId,
        createdDate = sqlTimestampNow(),
      )).provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))

    val insert = (password: Option[String]) =>
      ZIO.fromMaster { implicit ec: ExecutionContext =>
        (for {
          person <- Tables.Person += personData
          users  <- Tables.Users += usersRow(password)
        } yield (person, users)).transactionally
      }.provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))
        .flatMap {
          case value =>
            if (value._1 >= 1 && value._2 >= 1)
              checkUserByUsername(personReq.payload.username)
            else ZIO.fail(UserInsertionWMError())
          case _     => ZIO.fail(UserInsertionWMError())
        }
    for {
      society         <- isSocietyExist(personReq.payload.token)
      password        <- HashService.hash(personReq.payload.secure, StandardCharsets.UTF_8)
      _               <- checkAdminUserAssociatedToSociety(society.payload.id)
      permissionGroup <- getPermissionGroupForHavingToken(society.payload.id)
      ins             <- insert(Some(password.value))
      _               <- ZIO.fromDBIO(
                           society.payload.id,
                           Tables.UserRole += userRoleRow(Some(permissionGroup.payload.id)),
                         ).provideLayer(dbLayer)
      _               <- addToSociety(society.payload)
    } yield ins

  }

  override def addUserToSociety(personReq: SimpleRequest[CreateUserRequestByAdmin])
    : ZIO[HashService, Throwable, SimpleResponse[User]] = {
    val personId    = randomUUID
    val userRoleId  = randomUUID
    val personData  = Tables.PersonRow(
      personId,
      None,
      personReq.payload.firstName,
      personReq.payload.lastName,
      personReq.payload.middleName,
      None,
      None,
      None,
      None,
      None,
    )
    val usersData   = (password: String) =>
      Tables.UsersRow(
        id = userRoleId,
        personId = personId,
        username = personReq.payload.username,
        secure = Some(password),
        active = Some(true),
        locked = false,
      )
    val userRoleRow = (dictPermissionGroupId: UUID) =>
      Tables.UserRoleRow(
        id = userRoleId,
        username = personReq.payload.username,
        dictPermissionGroupId = Some(dictPermissionGroupId),
        personId = personId,
      )

    val addToSociety = (societyId: UUID) =>
      ZIO.fromMaster(Tables.SocietyHasUsers += Tables.SocietyHasUsersRow(
        societyId = societyId,
        userRoleId = userRoleId,
        createdDate = sqlTimestampNow(),
      )).provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))

    val insert         = (r: Tables.UserLoginTokenSessionRow, password: String) =>
      ZIO.fromMaster { implicit ec: ExecutionContext =>
        (for {
          person   <- Tables.Person += personData
          _        <- Tables.PersonHasContactEmail += Tables.PersonHasContactEmailRow(
                        personId,
                        r.contactEmailId,
                        MiscHelper.sqlTimestampNow(),
                      )
          _        <- Tables.PersonHasContactPhone += Tables.PersonHasContactPhoneRow(
                        personId,
                        r.contactPhoneId,
                        MiscHelper.sqlTimestampNow(),
                      )
          userRole <- Tables.Users += usersData(password)
        } yield (person, userRole)).transactionally
      }.provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))
        .flatMap {
          case value =>
            if (value._1 >= 1 && value._2 >= 1)
              checkUserByUsername(personReq.payload.username)
            else ZIO.fail(UserInsertionWMError())
          case _     => ZIO.fail(UserInsertionWMError())
        }
    val updateRegister = (id: UUID) =>
      ZIO.fromMaster(
        Tables.UserLoginTokenSession.filter(_.id === id).map(_.isRegistered).update(Some(true)),
      )
        .provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))
    for {
      loginTokenRow <- isTokenExpires(personReq.payload.token.toString)
      // _ <- checkAdminUserAssociatedToSociety(society.payload.societyId)
      password      <- HashService.hash(personReq.payload.password, StandardCharsets.UTF_8)
      ins           <- insert(loginTokenRow.payload, password.value)
      _             <- ZIO.fromDBIO(
                         loginTokenRow.payload.societyId,
                         Tables.UserRole += userRoleRow(loginTokenRow.payload.dictPermissionGroupId),
                       ).provideLayer(dbLayer)
      _             <- addToSociety(loginTokenRow.payload.societyId)
      _             <- updateRegister(loginTokenRow.payload.id)
    } yield ins

  }

  override def statusUpdate(
    req: SimpleRequest[UserStatusUpdateRequst],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] =
    ZIO
      .fromMaster(Tables.Users.filter(_.id === req.payload.userRoleId).map(_.active).update(Some(
        req.payload.isActive,
      )))
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case value =>
          if (value >= 1) ZIO.succeed(SimpleResponse(true, "Record updated successfully"))
          else ZIO.succeed(SimpleResponse(false, "Error in record update"))
        case _     => ZIO.fail(DictionaryNotFound())
      }

  override def getAllUsers(
    req: PaginatedRequest[GetUsersRequest],
    session: SMSSession,
  ): ZIO[SMSProviderService, Throwable, PaginatedResponse[User]] = {
    ZIO.fromMaster { implicit ec: ExecutionContext =>
      (for {
        userData <- VUser
                      .filterOpt(req.payload.activeOnly)((c, f) => c.active === f)
                      .filterOpt(req.payload.searchAll)((c, f) =>
                        c.firstName.toLowerCase.like(s"%${f.toLowerCase()}%") ||
                          c.lastName.toLowerCase.like(s"%${f.toLowerCase()}%") ||
                          c.username.toLowerCase.like(s"%${f.toLowerCase()}%") ||
                          c.email.toLowerCase.like(s"%${f.toLowerCase()}%"),
                      )
                      .sortBy(_.username.asc)
                      .drop(req.offset)
                      .take(req.limit)
                      .result

        count <- userData.length.result
      } yield PaginatedResponse.applyWithFn(
        userData.toList,
        count,
        req.offset,
        req.limit,
        p => User.applyWithRow(p),
      )).transactionally
    }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap { res =>
        filterSocietyUsers(session, res.payload)
          .map(users => res.copy(payload = users.toList))
      }

  }

  override def getAllUsersFilter(
    req: PaginatedFilteredRequest[GetUsersRequest, UserDataFilter],
    session: SMSSession,
  ): ZIO[SMSProviderService, Throwable, PaginatedResponse[User]] = {
    ZIO.fromMaster { implicit ec: ExecutionContext =>
      (for {
        users <- Tables.VUser
                   .dynamicSortBy(req.sort)
                   .filterIf(req.payload.activeOnly.getOrElse(false))(c =>
                     c.active.getOrElse(false) === true,
                   )
                   .filterOpt(req.filter.lastName)((c, f) =>
                     c.lastName.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .filterOpt(req.filter.ids)((c, f) =>
                     c.userRoleId.inSet(f),
                   )
                   .filterOpt(req.filter.userName)((c, f) =>
                     c.username.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .filterOpt(req.filter.firstName)((c, f) =>
                     c.firstName.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .filterOpt(req.filter.genderName)((c, f) =>
                     c.genderDisplayName.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .filterOpt(req.filter.email)((c, f) =>
                     c.email.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .filterOpt(req.filter.id)((c, f) => c.userRoleId === f)
                   .filterOpt(req.filter.searchAll)((c, f) =>
                     c.firstName.toLowerCase.like(s"%${f.toLowerCase()}%") ||
                       c.lastName.toLowerCase.like(s"%${f.toLowerCase()}%") ||
                       c.genderDisplayName.toLowerCase.like(s"%${f.toLowerCase()}%") ||
                       c.username.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .drop(req.offset)
                   .take(req.limit)
                   .result
        count <- Tables.VUser
                   .filterIf(req.payload.activeOnly.getOrElse(false))(c =>
                     c.active.getOrElse(false) === true,
                   )
                   .filterOpt(req.filter.lastName)((c, f) =>
                     c.lastName.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .filterOpt(req.filter.userName)((c, f) =>
                     c.username.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .filterOpt(req.filter.firstName)((c, f) =>
                     c.firstName.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .filterOpt(req.filter.genderName)((c, f) =>
                     c.genderDisplayName.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .filterOpt(req.filter.email)((c, f) =>
                     c.email.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .filterOpt(req.filter.id)((c, f) => c.userRoleId === f)
                   .filterOpt(req.filter.searchAll)((c, f) =>
                     c.firstName.toLowerCase.like(s"%${f.toLowerCase()}%") ||
                       c.lastName.toLowerCase.like(s"%${f.toLowerCase()}%") ||
                       c.genderDisplayName.toLowerCase.like(s"%${f.toLowerCase()}%") ||
                       c.username.toLowerCase.like(s"%${f.toLowerCase()}%"),
                   )
                   .length.result
      } yield PaginatedResponse.applyWithFn(
        users.toList,
        count,
        req.offset,
        req.limit,
        User.applyWithRow,
      )).transactionally
    }
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap { res =>
        filterSocietyUsers(session, res.payload)
          .map(users => res.copy(payload = users.toList))
      }
  }

  override def updateUser(
    personReq: SimpleRequest[UpdateUserRequest],
    session: SMSSession,
  ): ZIO[HashService, Throwable, SimpleResponse[User]] = {
    val updateUser = {
      ZIO.fromMaster { implicit ec: ExecutionContext =>
        (for {
          person <- Tables.Person.filter(_.id === personReq.payload.personId)
                      .map(p =>
                        (
                          p.title,
                          p.firstName,
                          p.middleName,
                          p.lastName,
                          p.dateOfBirth,
                          p.dictGenderId,
                          p.dictRaceId,
                          p.dictEducationLevelId,
                          p.dictMaritalStatusId,
                          p.dictEthnicityId,
                        ),
                      )
                      .update((
                        personReq.payload.title,
                        personReq.payload.firstName,
                        personReq.payload.middleName,
                        personReq.payload.lastName,
                        localDateToSqlDate(personReq.payload.dateOfBirth),
                        personReq.payload.dictGenderId,
                        personReq.payload.dictRaceId,
                        personReq.payload.dictEducationLevelId,
                        personReq.payload.dictMaritalStatusId,
                        personReq.payload.dictEthnicityId,
                      ))
        } yield person).transactionally
      }.provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))
    } *> {
      personReq.payload.secure match {
        case Some(value) => updatePassword(value, session)
        case None        => ZIO.succeed(SimpleResponse(true))
      }
    }
    for {
      _    <- updateUser
      user <-
        getUserByUserRoleId(SimpleRequest(UserRoleIdRequest(personReq.payload.userRoleId)), session)
    } yield user
  }

  override def updateAdminUser(
    req: SimpleRequest[UpdateUserPermissionReq],
    session: SMSSession,
  ): Task[SimpleResponse[User]] = {
    for {
      _    <- ZIO.fromDBIO(
                session,
                Tables.UserRole.filter(_.id === req.payload.userRoleId).map(v =>
                  v.dictPermissionGroupId,
                ).update(req.payload.dictPermissionGroupId),
              ).provideLayer(dbLayer)
      _    <- ZIO.fromMaster(Tables.Users.filter(_.id === req.payload.userRoleId).map(_.active).update(
                req.payload.isActive,
              )).provideLayer(dbLayer)
      user <- getUserByUserRoleId(SimpleRequest(UserRoleIdRequest(req.payload.userRoleId)), session)
    } yield user
  }

  override def getUserByUserRoleId(
    req: SimpleRequest[UserRoleIdRequest],
    session: SMSSession,
  ): Task[SimpleResponse[User]] =
    ZIO
      .fromMaster(VUser.filter(_.userRoleId === req.payload.userRoleId).result)
      .map(_.headOption)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(value) => ZIO.succeed(SimpleResponse(User.applyWithRow(value)))
        case _           => ZIO.fail(UserNotFound())
      }

  override def unlockUser(
    req: SimpleRequest[UserRoleIdRequest],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    (for {
      userMaybe <- ZIO.fromMaster(Tables.UserRole.filter(user =>
                     user.id === req.payload.userRoleId,
                   ).result.headOption)
      user      <- ZIO.fromOption(userMaybe).orElseFail(UserNotFound())
      r         <- toggleUserLock(LockUserRequest(
                     userRoleId = Option(user.id),
                     username = None,
                     tenantId = session.tenantId,
                     isLock = false,
                   ))
    } yield SimpleResponse(r))
      .provide(dbLayer)
  }

  override def toggleUserLock(req: LockUserRequest): Task[Boolean] = {
    (for {
      userMaybe <-
        ZIO.fromMaster(Tables.UserRole
          .filterOpt(req.username)((ur, un) => ur.username.toLowerCase === un.toLowerCase())
          .filterOpt(req.userRoleId)((ur, un) => ur.id === un)
          .result.headOption)
      user      <- ZIO.fromOption(userMaybe).orElseFail(UserNotFound())
      _         <- ZIO.fromDBIO(
                     req.tenantId,
                     Tables.Users.filter(_.id === user.id)
                       .map(_.locked)
                       .update(req.isLock),
                   )
    } yield true).provideLayer(dbLayer)
  }

  override def getPersonImage(
    req: SimpleRequest[PersonImageReq],
    session: SMSSession,
  ): Task[SimpleResponse[PersonImage]] = {
    ZIO.fromMaster(
      Tables.Person.filter(_.id === req.payload.personId).map(_.personImage).result.headOption,
    )
      .provideLayer(dbLayer)
      .flatMap {
        case Some(Some(img)) => ZIO.succeed(SimpleResponse(PersonImage(img)))
        case _               => ZIO.fail(PersonImageNotFound())
      }
  }

  override def updatePersonImage(
    req: SimpleRequest[PersonImageUpdateReq],
    session: SMSSession,
  ): Task[SimpleResponse[PersonImage]] =
    ZIO.fromMaster(Tables.Person.filter(_.id === req.payload.personId).map(_.personImage).update(
      Some(req.payload.img),
    ))
      .provideLayer(dbLayer) *> getPersonImage(
      SimpleRequest(PersonImageReq(req.payload.personId)),
      session,
    )

  override def userPermissionsByUser(
    req: SimpleRequest[GetUserPermissionReq],
    session: SMSSession,
  ): Task[SimpleResponse[PermissionGroup]] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          userRoleOpt        <- Tables.UserRole.filter(_.id === req.payload.userRoleId).result.headOption
          userRole            = userRoleOpt.getOrElse(throw UserNotFoundError())
          permissionGroupOpt <- Tables.DictPermissionGroup.filter(
                                  _.id === userRole.dictPermissionGroupId,
                                ).result.headOption
          permissionGroup     = permissionGroupOpt.getOrElse(throw PermissionGroupNotExistError())
          permissions        <-
            Tables.DictPermission.filter(_.dictionaryTypeId === permissionGroup.id).result
        } yield SimpleResponse(
          PermissionGroup.applyRow(permissionGroup, permissions.toList),
        )).transactionally
      },
    ).provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  }
}
