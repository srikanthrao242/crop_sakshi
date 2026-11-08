package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity._
import com.cropsakshi.api.data.error.SMSError._
import com.cropsakshi.api.data.request.{ PaginatedFilteredRequest, PaginatedRequest, SimpleRequest }
import com.cropsakshi.api.data.response.{ PaginatedResponse, SimpleResponse }
import com.cropsakshi.api.interop.syntax._
import com.cropsakshi.api.services.repository.DictionaryRepositoryService.Service
import com.cropsakshi.api.table
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.MiscHelper.{ getDbsCoreSMS, timestampToLocalDate }
import com.cropsakshi.api.data.entity.SMSSession
import com.cropsakshi.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import slick.jdbc.JdbcProfile
import zio._
import zio.macros.accessible

import java.sql.Timestamp
import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object DictionaryRepositoryService {
  type DictionaryRepositoryService = Service

  trait Service {

    def getDictionaryByIdOrCode(
      req: SimpleRequest[DictionaryIdOrCode],
      session: SMSSession,
    ): Task[SimpleResponse[Dictionary]]

    def getDictionaryTypeById(
      req: SimpleRequest[UUID],
      session: SMSSession,
    ): Task[SimpleResponse[DictionaryType]]

    def getAllDictionaryType(session: SMSSession): Task[SimpleResponse[Seq[DictionaryType]]]

    def getDictionaryById(
      req: SimpleRequest[UUID],
      session: SMSSession,
    ): Task[SimpleResponse[DictionaryAndDictionaryTypeJoin]]

    def getAllDictionaryById(
      req: PaginatedRequest[UUID],
      session: SMSSession,
    ): ZIO[SMSProviderService, Throwable, PaginatedResponse[DictionaryAndDictionaryTypeJoin]]

    def searchDictionaryByColumn(
      req: PaginatedFilteredRequest[DictionarySearchRequest, DictionarySearch],
      session: SMSSession,
    ): ZIO[SMSProviderService, Throwable, PaginatedResponse[Dictionary]]

    def searchDictionaryTypeByColumn(
      req: PaginatedRequest[DictionaryTypeSearch],
      session: SMSSession,
    ): ZIO[SMSProviderService, Throwable, PaginatedResponse[DictionaryType]]

    def getDictionaryTypeByCode(
      req: SimpleRequest[DictionaryTypeCode],
      session: SMSSession,
    ): ZIO[SMSProviderService, Throwable, SimpleResponse[Option[DictionaryType]]]

    def getDictionaryByTypeCode(
      req: PaginatedRequest[DictionaryTypeCode],
      session: SMSSession,
    ): Task[PaginatedResponse[Dictionary]]

    def searchDictionaryByTextIndex(
      req: PaginatedRequest[DictionaryTextIndexSearch],
      session: SMSSession,
    ): ZIO[SMSProviderService, Throwable, PaginatedResponse[Dictionary]]

    def createDictionaryType(
      req: SimpleRequest[CreateDictionaryType],
      session: SMSSession,
    ): Task[SimpleResponse[DictionaryType]]

    def updateDictionaryType(
      req: SimpleRequest[DictionaryType],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def createDictionary(
      req: SimpleRequest[Dictionary],
      session: SMSSession,
    ): Task[SimpleResponse[DictionaryAndDictionaryTypeJoin]]

    def updateDictionary(
      req: SimpleRequest[Dictionary],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

  }

  val make: ZLayer[SMSProviderService, Nothing, Service] = ZLayer {
    for {
      (provider, database) <- getDbsCoreSMS()
    } yield DictionaryRepositoryImpl(provider, database._1)
  }
}

case class DictionaryRepositoryImpl(db: SMSProviderService, profile: JdbcProfile) extends Service {

  import profile.api._

  val dbLayer = ZLayer.succeed(db)

  override def getDictionaryByIdOrCode(
    req: SimpleRequest[DictionaryIdOrCode],
    session: SMSSession,
  ): Task[SimpleResponse[Dictionary]] = {
    val query      = (dictTypeId: UUID) =>
      ZIO.fromDBIO(
        session,
        Tables.Dictionary
          .filter(_.dictionaryTypeId === dictTypeId)
          .filterOpt(req.payload.code)((e, v) => e.code === v)
          .filterOpt(req.payload.id)((e, v) => e.id === v)
          .result
          .headOption,
      )
        .provide(dbLayer)
    val dictTypeId =
      ZIO.fromDBIO(
        session,
        Tables.DictionaryType.filter(_.code === req.payload.dictionaryTypeCode).map(
          _.id,
        ).result.headOption,
      )
        .provide(dbLayer)

    for {
      dictType <- dictTypeId
      dType    <- ZIO.fromOption(dictType)
                    .orElseFail(DictionaryTypeNotFound())
      dictOpt  <- query(dType)
      dict     <- ZIO.fromOption(dictOpt).orElseFail(DictionaryNotFound())
    } yield SimpleResponse(Dictionary(
      id = dict.id,
      code = dict.code,
      description = dict.description,
      displayName = dict.displayName,
      dictionaryTypeId = dict.dictionaryTypeId,
      active = dict.active,
      inactivateDate = timestampToLocalDate(dict.inactivateDate),
    ))
  }

  override def getDictionaryTypeById(
    req: SimpleRequest[UUID],
    session: SMSSession,
  ): Task[SimpleResponse[DictionaryType]] =
    ZIO
      .fromDBIO(
        session,
        Tables.DictionaryType
          .filter(dict => dict.id === req.payload)
          .result,
      )
      .map(_.headOption)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(value) =>
          ZIO.succeed(SimpleResponse(DictionaryType.applyFromDictionaryTypeRow(value)))
        case None        => ZIO.fail(DictionaryTypeNotFound())
      }

  override def getAllDictionaryType(session: SMSSession)
    : Task[SimpleResponse[Seq[DictionaryType]]] =
    ZIO
      .fromDBIO(
        session,
        Tables.DictionaryType
          .sortBy(_.code)
          .result,
      )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        value => ZIO.succeed(SimpleResponse(DictionaryType.applyFromDictionaryTypeRows(value)))
      }

  override def getDictionaryById(
    req: SimpleRequest[UUID],
    session: SMSSession,
  ): Task[SimpleResponse[DictionaryAndDictionaryTypeJoin]] = {
    // filter by req payload before join
    val filterDic      = Tables.Dictionary.filter(_.id === req.payload)
    // join dictionary (dic) to dictionary_type (dict)
    val joinDicAndDict = for {
      dict <- Tables.DictionaryType
      dic  <- filterDic
      if dic.dictionaryTypeId === dict.id
    } yield (dic, dict)

    ZIO
      .fromDBIO(session, joinDicAndDict.result)
      .provideLayer(dbLayer)
      .mapBoth(err => DatabaseSMSError(err.getMessage), _.headOption)
      .flatMap {
        case Some(value) =>
          ZIO.succeed(
            SimpleResponse(
              DictionaryAndDictionaryTypeJoin.applyFromDictionaryAndDictionaryTypeJoinRow(value),
            ),
          )
        case _           => ZIO.fail(DictionaryNotFound())
      }
  }

  override def getAllDictionaryById(
    req: PaginatedRequest[UUID],
    session: SMSSession,
  ): ZIO[SMSProviderService, Throwable, PaginatedResponse[DictionaryAndDictionaryTypeJoin]] = {
    val filterDic      = Tables.Dictionary.filter(_.dictionaryTypeId === req.payload)
    val joinDicAndDict = for {
      dict <- Tables.DictionaryType
      dic  <- filterDic
      if dic.dictionaryTypeId === dict.id
    } yield (dic, dict)

    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          dicAndDict <- joinDicAndDict
                          .sortBy(_._2.code)
                          .drop(req.offset)
                          .take(req.limit)
                          .result
          count      <- joinDicAndDict.length.result
        } yield PaginatedResponse.applyWithFn(
          dicAndDict.toList,
          count,
          req.offset,
          req.limit,
          DictionaryAndDictionaryTypeJoin.applyFromDictionaryAndDictionaryTypeJoinRow,
        )).transactionally
      },
    )
  }

  override def searchDictionaryByColumn(
    req: PaginatedFilteredRequest[DictionarySearchRequest, DictionarySearch],
    session: SMSSession,
  ): ZIO[SMSProviderService, Throwable, PaginatedResponse[Dictionary]] =
    ZIO
      .fromDBIO(
        session,
        Tables.DictionaryType.filter(_.code === req.filter.dictionaryTypeCode).result.headOption,
      )
      .flatMap(dt =>
        ZIO
          .fromOption(dt)
          .orElseFail(DictionaryTypeNotFound())
          .flatMap(dictionaryType =>
            ZIO.fromDBIO(
              session,
              { implicit ec: ExecutionContext =>
                (for {
                  dic   <- Tables.Dictionary
                             .filter(d => {
                               req.filter.active match {
                                 case Some(a) =>
                                   d.active === a && d.dictionaryTypeId === dictionaryType.id
                                 case _       => d.dictionaryTypeId === dictionaryType.id
                               }
                             })
                             .filterOpt(req.filter match {
                               case DictionarySearch(_, None, _, _, None, _) =>
                                 None
                               case DictionarySearch(_, code, _, _, desc, _) =>
                                 Some(code, desc)
                               case _                                        => None
                             })((c, f) => {
                               f match {
                                 case (Some(code), Some(desc)) =>
                                   c.code.toLowerCase.like(
                                     s"%${code.toLowerCase()}%",
                                   ) || c.description.toLowerCase.like(s"%${desc.toLowerCase()}%")
                                 case (None, Some(desc))       =>
                                   c.description.toLowerCase.like(s"%${desc.toLowerCase()}%")
                                 case (Some(code), None)       =>
                                   c.code.toLowerCase.like(s"%${code.toLowerCase()}%")
                               }
                             })
                             .filterOpt(req.filter.displayName)((c, f) =>
                               c.displayName.toLowerCase.like(s"%${f.toLowerCase()}%"),
                             )
                             .filterOpt(req.filter.dictType)((c, f) =>
                               c.code.toLowerCase.like(s"%${f.toLowerCase()}%"),
                             )
                             .drop(req.offset)
                             .take(req.limit)
                             .result
                  count <- Tables.Dictionary
                             .filter(d => {
                               req.filter.active match {
                                 case Some(a) =>
                                   d.active === a && d.dictionaryTypeId === dictionaryType.id
                                 case _       => d.dictionaryTypeId === dictionaryType.id
                               }
                             })
                             .filterOpt(req.filter match {
                               case DictionarySearch(_, None, _, _, None, _) =>
                                 None
                               case DictionarySearch(_, code, _, _, desc, _) =>
                                 Some(code, desc)
                               case _                                        => None
                             })((c, f) => {
                               f match {
                                 case (Some(code), Some(desc)) =>
                                   c.code.toLowerCase.like(
                                     s"%${code.toLowerCase()}%",
                                   ) || c.code.toLowerCase.like(s"%${desc.toLowerCase()}%")
                                 case (None, Some(desc))       =>
                                   c.code.toLowerCase.like(s"%${desc.toLowerCase()}%")
                                 case (Some(code), None)       =>
                                   c.code.toLowerCase.like(s"%${code.toLowerCase()}%")
                               }
                             })
                             .filterOpt(req.filter.displayName)((c, f) =>
                               c.displayName.toLowerCase.like(s"%${f.toLowerCase()}%"),
                             )
                             .filterOpt(req.filter.dictType)((c, f) =>
                               c.code.toLowerCase.like(s"%${f.toLowerCase()}%"),
                             )
                             .length
                             .result
                } yield PaginatedResponse.applyWithFn(
                  dic.toList,
                  count,
                  req.offset,
                  req.limit,
                  Dictionary.applyFromDictionaryRow,
                )).transactionally
              },
            ),
          ),
      )

  override def searchDictionaryTypeByColumn(
    req: PaginatedRequest[DictionaryTypeSearch],
    session: SMSSession,
  ): ZIO[SMSProviderService, Throwable, PaginatedResponse[DictionaryType]] =
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          dic   <- Tables.DictionaryType
                     .filterOpt(req.payload.code)((d, c) =>
                       d.code.toLowerCase.like(s"%${c.toLowerCase}%"),
                     )
                     .filterOpt(req.payload.displayName)((d, c) =>
                       d.displayName.toLowerCase.like(s"%${c.toLowerCase}%"),
                     )
                     .filterOpt(req.payload.description)((d, c) =>
                       d.description.toLowerCase.like(s"%${c.toLowerCase}%"),
                     )
                     .drop(req.offset)
                     .take(req.limit)
                     .result
          count <- Tables.DictionaryType
                     .length
                     .result
        } yield PaginatedResponse.applyWithFn(
          dic.toList,
          count,
          req.offset,
          req.limit,
          DictionaryType.applyFromDictionaryTypeRow,
        )).transactionally
      },
    )

  override def getDictionaryByTypeCode(
    req: PaginatedRequest[DictionaryTypeCode],
    session: SMSSession,
  ): Task[PaginatedResponse[Dictionary]] = {
    val isAll = (d: table.Tables.Dictionary, id: Option[UUID]) =>
      req.payload.isAll match {
        case Some(is) if is => d.dictionaryTypeId === id
        case _              => d.active === true && d.dictionaryTypeId === id
      }
    ZIO
      .fromDBIO(
        session,
        { implicit ec: ExecutionContext =>
          (for {
            id    <-
              Tables.DictionaryType.filter(_.code === req.payload.code).map(_.id).result.headOption
            d     <- Tables.Dictionary
                       .filter(isAll(_, id))
                       .drop(req.offset)
                       .take(req.limit)
                       .result
            count <- Tables.Dictionary.filter(isAll(_, id)).length.result
          } yield PaginatedResponse
            .applyWithFn(
              d.toList,
              count,
              req.offset,
              req.limit,
              Dictionary.applyFromDictionaryRow,
            )).transactionally
        },
      )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }

  override def getDictionaryTypeByCode(
    req: SimpleRequest[DictionaryTypeCode],
    session: SMSSession,
  ): ZIO[SMSProviderService, Throwable, SimpleResponse[Option[DictionaryType]]] =
    ZIO
      .fromDBIO(
        session,
        { implicit ec: ExecutionContext =>
          (for {
            dictType <- Tables.DictionaryType.filter(_.code === req.payload.code).result.headOption
          } yield SimpleResponse(
            DictionaryType.applyFromDictionaryTypeOptionRow(dictType),
          )).transactionally
        },
      )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  override def searchDictionaryByTextIndex(
    req: PaginatedRequest[DictionaryTextIndexSearch],
    session: SMSSession,
  ): ZIO[SMSProviderService, Throwable, PaginatedResponse[Dictionary]] = {
    import com.cropsakshi.api.services.persistence.MyPostgresDriver.api._
    val queryString = if (req.payload.searchString.length > 0)
      req.payload.searchString.split(" ").map(_ + ":*").mkString("&")
    else ""
    ZIO
      .fromDBIO(
        session,
        Tables.DictionaryType.filter(_.code === req.payload.dictionaryTypeCode)
          .map(_.id)
          .result.headOption,
      )
      .flatMap(dt =>
        ZIO
          .fromOption(dt)
          .orElseFail(DictionaryTypeNotFound())
          .flatMap { dictionaryType =>
            val query = Tables.Dictionary
              .filter(r =>
                if (req.payload.favorites.getOrElse(false))
                  r.dictionaryTypeId === dictionaryType
                  && r.active === true
                else
                  r.dictionaryTypeId === dictionaryType
                  && r.active === true,
              )
              .filter(r => r.code.toLowerCase.like(req.payload.searchString.toLowerCase + "%"))
              .drop(req.offset)
              .take(req.limit)
              .result

            val queryCount = Tables.Dictionary
              .filter(r =>
                if (req.payload.favorites.getOrElse(false))
                  r.dictionaryTypeId === dictionaryType
                  && r.active === true
                else
                  r.dictionaryTypeId === dictionaryType
                  && r.active === true,
              )
              .length
              .result
            ZIO.fromDBIO(
              session,
              { implicit ec: ExecutionContext =>
                (for {
                  dic   <- query
                  d     <- query.map(d => d.map(Dictionary.applyFromDictionaryRow))
                  count <- queryCount
                } yield PaginatedResponse(
                  d.toList,
                  count,
                  req.offset,
                  req.limit,
                )).transactionally
              },
            )
          },
      )
  }

  override def createDictionaryType(
    req: SimpleRequest[CreateDictionaryType],
    session: SMSSession,
  ): Task[SimpleResponse[DictionaryType]] = {
    val reqPayload         = req.payload
    val dictionaryTypeId   = UUID.randomUUID()
    val dictionaryTypeData = Tables.DictionaryTypeRow(
      dictionaryTypeId,
      reqPayload.code,
      reqPayload.description,
      reqPayload.displayName,
      Timestamp.valueOf(reqPayload.createdDate.atStartOfDay()),
      reqPayload.systemGenerated,
      reqPayload.startDate match {
        case Some(value) => Option(java.sql.Date.valueOf(value))
        case _           => None
      },
      reqPayload.endDate match {
        case Some(value) => Option(java.sql.Date.valueOf(value))
        case _           => None
      },
      s"dict_${reqPayload.displayName.getOrElse("").replace(" ", "_")}",
    )
    val tableName          = s"dict_${reqPayload.displayName.getOrElse("").replace(" ", "_").toLowerCase}"

    /*val ddl                   =
      sqlu"""create table #$tableName
    (
    id UUID primary key,
        CONSTRAINT dictionary_type_dict_authentication_method CHECK (dictionary_type_id = '#$dictionaryTypeId')
    )
        INHERITS (dictionary);
      """*/
    val insertDictionaryType = ZIO.fromDBIO(
      session,
      Tables.DictionaryType
        .returning(Tables.DictionaryType.map(_.id)) += dictionaryTypeData,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case value => getDictionaryTypeById(SimpleRequest(value), session)
        case _     => ZIO.fail(DatabaseSMSError())
      }
    /*val createDictionaryTable = ZIO.fromDBIO(session, ddl)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))*/
    for {
      insertDictionaryType <- insertDictionaryType
      // createDictionaryTable <- createDictionaryTable
    } yield insertDictionaryType
  }

  override def updateDictionaryType(
    req: SimpleRequest[DictionaryType],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] =
    ZIO
      .fromDBIO(
        session,
        Tables.DictionaryType
          .filter(dict => dict.id === req.payload.id)
          .map(d => (d.description, d.displayName))
          .update((req.payload.description, req.payload.displayName)),
      )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case value =>
          if (value >= 1) ZIO.succeed(SimpleResponse(true)) else ZIO.succeed(SimpleResponse(false))
        case _     => ZIO.fail(DictionaryTypeNotFound())
      }

  override def createDictionary(
    req: SimpleRequest[Dictionary],
    session: SMSSession,
  ): Task[SimpleResponse[DictionaryAndDictionaryTypeJoin]] = {
    val reqPayload     = req.payload
    val dictionaryData = Tables.DictionaryRow(
      UUID.randomUUID(),
      reqPayload.code,
      reqPayload.description,
      reqPayload.displayName,
      reqPayload.dictionaryTypeId,
      reqPayload.active,
      reqPayload.inactivateDate match {
        case Some(value) => Option(Timestamp.valueOf(value.atStartOfDay))
        case _           => None
      },
    )
    ZIO
      .fromDBIO(
        session,
        Tables.Dictionary
          .returning(Tables.Dictionary.map(_.id)) += dictionaryData,
      )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case value => getDictionaryById(SimpleRequest(value), session)
        case _     => ZIO.fail(DatabaseSMSError())
      }
  }

  override def updateDictionary(
    req: SimpleRequest[Dictionary],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val reqPayload       = req.payload
    val dictionaryData   = (
      reqPayload.code,
      reqPayload.description,
      reqPayload.displayName,
      reqPayload.dictionaryTypeId,
      reqPayload.active,
    )
    val updateDictionary = ZIO
      .fromDBIO(
        session,
        Tables.Dictionary
          .filter(dic => dic.id === req.payload.id)
          .map(dic =>
            (dic.code, dic.description, dic.displayName, dic.dictionaryTypeId, dic.active),
          )
          .update(dictionaryData),
      )
    (for {
      ud <- updateDictionary
    } yield ud)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case value =>
          if (value >= 1) ZIO.succeed(SimpleResponse(true)) else ZIO.succeed(SimpleResponse(false))
        case _     => ZIO.fail(DictionaryNotFound())
      }
  }
}
