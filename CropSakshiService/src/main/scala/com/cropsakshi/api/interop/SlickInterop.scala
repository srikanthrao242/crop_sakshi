package com.cropsakshi.api.interop

import com.cropsakshi.api.data.entity.SMSSession
import com.cropsakshi.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.cropsakshi.api.util.Constants.MASTER_DB_ID
import com.cropsakshi.api.util.MiscHelper.getDbs
import slick.dbio.DBIO
import slick.jdbc.JdbcBackend
import zio.{ Reloadable, ZIO }

import java.util.UUID
import scala.concurrent.ExecutionContext

object syntax {

  implicit class ZIOObjOps(private val obj: ZIO.type) extends AnyVal {

    def fromDBIO[R](
      session: SMSSession,
      f: ExecutionContext => DBIO[R],
    ): ZIO[SMSProviderService, Throwable, R] =
      for {
        db <- getDbs()
        r  <- ZIO.fromFuture(ec => db(session.tenantId.toString)._2.run(f(ec)))
      } yield r

    def fromMaster[R](dbio: => DBIO[R]): ZIO[SMSProviderService, Throwable, R] =
      for {
        db <- getDbs()
        r  <- ZIO.fromFuture(_ => db(MASTER_DB_ID.toString)._2.run(dbio))
      } yield r

    def fromMaster[R](f: ExecutionContext => DBIO[R]): ZIO[SMSProviderService, Throwable, R] =
      for {
        db <- getDbs()
        r  <- ZIO.fromFuture(ec => db(MASTER_DB_ID.toString)._2.run(f(ec)))
      } yield r

    def fromDBIO[R](session: SMSSession, dbio: => DBIO[R]): ZIO[SMSProviderService, Throwable, R] =
      for {
        db <- getDbs()
        r  <- ZIO.fromFuture(_ => db(session.tenantId.toString)._2.run(dbio))
      } yield r

    def fromDBIO[R](
      tenantId: UUID,
      f: ExecutionContext => DBIO[R],
    ): ZIO[SMSProviderService, Throwable, R] =
      for {
        db <- getDbs()
        r  <- ZIO.fromFuture(ec => db(tenantId.toString)._2.run(f(ec)))
      } yield r

    def fromDBIO[R](tenantId: UUID, dbio: => DBIO[R]): ZIO[SMSProviderService, Throwable, R] =
      for {
        db <- getDbs()
        r  <- ZIO.fromFuture(_ => db(tenantId.toString)._2.run(dbio))
      } yield r

    def getDBCon(session: SMSSession)
      : ZIO[SMSProviderService, Nothing, JdbcBackend#JdbcDatabaseDef] =
      for {
        db <- getDbs()
      } yield db(session.tenantId.toString)._2

    def fromDBIO[R](
      session: Either[SMSSession, UUID],
      f: ExecutionContext => DBIO[R],
    ): ZIO[SMSProviderService, Throwable, R] =
      session match {
        case Left(value)  => fromDBIO(value, f)
        case Right(value) => fromDBIO(value, f)
      }

    def fromDBIO[R](
      session: Either[SMSSession, UUID],
      dbio: => DBIO[R],
    ): ZIO[SMSProviderService, Throwable, R] =
      session match {
        case Left(value)  => fromDBIO(value, dbio)
        case Right(value) => fromDBIO(value, dbio)
      }

    def fromDBIOCore[R](f: ExecutionContext => DBIO[R]): ZIO[SMSProviderService, Throwable, R] =
      for {
        core <- ZIO.environmentWithZIO[SMSProviderService](_.get.get)
        db   <- core.coreSMS
        r    <- ZIO.fromFuture(ec => db._2.run(f(ec)))
      } yield r

    def fromDBIOCore[R](dbio: => DBIO[R]): ZIO[SMSProviderService, Throwable, R] =
      for {
        core <- ZIO.environmentWithZIO[SMSProviderService](_.get.get)
        db   <- core.coreSMS
        r    <- ZIO.fromFuture(_ => db._2.run(dbio))
      } yield r
  }
}
