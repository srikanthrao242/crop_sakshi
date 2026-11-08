package com.cropsakshi.api.services.persistence

import com.cropsakshi.api.data.error.SMSError.DatabaseSMSError
import com.cropsakshi.api.services.persistence
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.Constants.{ DEV_DB, MASTER_DB }
import com.cropsakshi.config.entity.{ JDBCConfig, TenantConfig }
import com.cropsakshi.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import eu.timepit.refined.types.string.NonEmptyString
import org.apache.commons.dbcp2.BasicDataSource
import slick.jdbc.{ JdbcBackend, JdbcProfile }
import zio._
import zio.macros._
import zio.managed._

object SMSDatabaseProviderService {
  type SMSCoreProviderService = Service
  type SMSProviderService     = Reloadable[SMSCoreProviderService]

  trait Service {
    def databases: UIO[Map[String, (JdbcProfile, JdbcBackend#Database)]]

    def coreSMS: UIO[(JdbcProfile, JdbcBackend#Database)]

    def shutdown(): Unit
  }

  def getDatabaseConnectionPool(config: JDBCConfig): BasicDataSource =
    new BasicDataSource {
      setDriverClassName(config.className.value)
      setUsername(config.user.value)
      setPassword(config.password.value)
      setUrl(s"${config.url.value}/${config.dbName.value}")
      setMaxIdle(10)
      setValidationQuery("SELECT 1")
      setInitialSize(config.poolSize)
    }

  def getProfile(className: String): JdbcProfile =
    className match {
      case "org.postgresql.Driver"    => MyPostgresDriver.api.slickProfile
      case "com.mysql.cj.jdbc.Driver" => slick.jdbc.MySQLProfile
    }

  val masterWaterMeasure =
    for {
      mainConfig           <- ZIO.service[SMSApplicationConfigService]
      config                = mainConfig.applicationConfig.tenantsConfig.tenants.filter(
                                _.tenantCode.value.equalsIgnoreCase(MASTER_DB),
                              ).head
      profile: JdbcProfile <- ZIO.from(getProfile(config.database.className.value)).mapError(v =>
                                DatabaseSMSError(v.getMessage),
                              )
      ds                   <- ZIO.from(getDatabaseConnectionPool(config.database)).mapError(v =>
                                DatabaseSMSError(v.getMessage),
                              )
      db                   <- ZIO.from(profile.backend.Database.forDataSource(ds, Option(config.database.threadSize)))
                                .mapError(v => DatabaseSMSError(v.getMessage))
    } yield (profile, db)

  val make: ZLayer[SMSApplicationConfigService, Throwable, SMSCoreProviderService] = {

    val societyTenants = masterWaterMeasure.flatMap {
      case (jdbcProfile, db) =>
        import jdbcProfile.api._
        for {
          config    <- ZIO.service[SMSApplicationConfigService]
          devConfig  = config.applicationConfig.tenantsConfig.tenants.filter(
                         _.tenantCode.value.equalsIgnoreCase(DEV_DB),
                       ).head
          societies <- ZIO.fromFuture { _ =>
                         val results = db.run(Tables.Society.filter(_.active === true).result)
                         db.close()
                         results
                       }.provideLayer(ZLayer.succeed(db))
                         .mapError(err => DatabaseSMSError(err.getMessage))
        } yield societies.map { v =>
          devConfig.copy(
            tenantId = v.id,
            database = devConfig.database.copy(
              connectorName = NonEmptyString.unsafeFrom(v.title),
              dbName = NonEmptyString.unsafeFrom(s"sms_${v.id.toString.replaceAll("-", "_")}"),
            ),
          )
        }
    }

    val getJdbcDef = (tenants: Seq[TenantConfig]) =>
      tenants.map { t =>
        val profile = getProfile(t.database.className.value)
        val ds      = getDatabaseConnectionPool(t.database)
        Map(
          t.tenantId.toString -> (profile, profile.backend.Database
            .forDataSource(ds, Option(t.database.threadSize))),
        )
      }
        .foldLeft[Map[String, (JdbcProfile, JdbcBackend#JdbcDatabaseDef)]](Map.empty)((acc, item) =>
          acc ++ item,
        )

    val tenants: ZIO[SMSApplicationConfigService, Throwable, Map[
      String,
      (JdbcProfile, JdbcBackend#JdbcDatabaseDef),
    ]] = for {
      config       <- ZIO.service[SMSApplicationConfigService]
      masterTenants = config.applicationConfig.tenantsConfig.tenants
                        .filter(_.tenantCode.value.equalsIgnoreCase(MASTER_DB))
      socTenants   <- societyTenants.foldZIO(
                        _ => ZIO.succeed(Seq.empty[TenantConfig]),
                        success => ZIO.succeed(success),
                      )
    } yield getJdbcDef(masterTenants ++ socTenants)

    val coreWaterMeasure
      : ZIO[SMSApplicationConfigService, Throwable, (JdbcProfile, JdbcBackend#JdbcDatabaseDef)] =
      for {
        config               <- ZIO.service[SMSApplicationConfigService]
        profile: JdbcProfile <-
          ZIO.from(getProfile(config.applicationConfig.dbConfig.className.value)).mapError(v =>
            DatabaseSMSError(v.getMessage),
          )
        ds                   <- ZIO.from(getDatabaseConnectionPool(config.applicationConfig.dbConfig)).mapError(v =>
                                  DatabaseSMSError(v.getMessage),
                                )
        db                   <- ZIO.from(profile.backend.Database.forDataSource(
                                  ds,
                                  Option(config.applicationConfig.dbConfig.threadSize),
                                ))
                                  .mapError(v => DatabaseSMSError(v.getMessage))
      } yield (profile, db)
    ZLayer {
      for {
        dbs    <- tenants
        coreDb <- coreWaterMeasure
      } yield new Service {
        override def databases: UIO[Map[String, (JdbcProfile, JdbcBackend#JdbcDatabaseDef)]] =
          ZIO.succeed(dbs)

        override def coreSMS: UIO[(JdbcProfile, JdbcBackend#JdbcDatabaseDef)] = ZIO.succeed(coreDb)

        override def shutdown(): Unit =
          ZIO.scoped(databases.map(d => d.foreach(d => d._2._2.close())))
      }
    }
  }

  val reloadable
    : ZLayer[SMSApplicationConfigService, Throwable, Reloadable[SMSCoreProviderService]] =
    make.reloadableManual
}
