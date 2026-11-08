package com.cropsakshi.api.services.persistence

import com.cropsakshi.config.AppConfig
import org.apache.commons.dbcp2.BasicDataSource
import slick.dbio.DBIO
import slick.jdbc.JdbcBackend
import zio.*

/** Single PostGIS database (water_measure used one DB per society; CropSakshi scopes by geography instead). */
final case class Db(database: JdbcBackend.Database) {
  import MyPostgresDriver.api.*

  def run[R](action: DBIO[R]): Task[R] = ZIO.fromFuture(_ => database.run(action))

  def tx[R](action: DBIO[R]): Task[R] = ZIO.fromFuture(_ => database.run(action.transactionally))
}

object Db {

  val live: ZLayer[AppConfig, Throwable, Db] = ZLayer.scoped {
    for {
      cfg <- ZIO.service[AppConfig].map(_.db)
      ds  <- ZIO.attempt {
               val ds = new BasicDataSource()
               ds.setDriverClassName("org.postgresql.Driver")
               ds.setUrl(cfg.url)
               ds.setUsername(cfg.user)
               ds.setPassword(cfg.password)
               ds.setInitialSize(2)
               ds.setMaxTotal(cfg.poolSize)
               ds.setValidationQuery("SELECT 1")
               ds
             }
      db  <- ZIO.acquireRelease(
               ZIO.attempt(
                 JdbcBackend.Database.forDataSource(ds, Some(cfg.poolSize), MyPostgresDriver.api.AsyncExecutor("cs-db", cfg.poolSize, cfg.poolSize, 1000, cfg.poolSize)),
               ),
             )(db => ZIO.succeed(db.close()) *> ZIO.succeed(ds.close()))
    } yield Db(db)
  }

  def run[R](action: DBIO[R]): RIO[Db, R] = ZIO.serviceWithZIO[Db](_.run(action))
}
