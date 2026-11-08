package com.cropsakshi.api.system.transactor

import com.cropsakshi.api.util.Constants.DEV_DB
import com.cropsakshi.config.entity.TenantConfig
import com.cropsakshi.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import eu.timepit.refined.types.string.NonEmptyString
import org.flywaydb.core.Flyway
import org.flywaydb.core.api.Location
import org.flywaydb.core.api.configuration.ClassicConfiguration
import zio._

import java.sql.DriverManager
import java.util.UUID

object Migration extends ZIOAppDefault {

  private val cpLocation     = new Location("classpath:db/migration")
  private val baseMigrations = new Location("filesystem:db/migration")
  private val postMigrations = new Location("classpath:db/post-migrations")
  private val demoMigrations = new Location("classpath:db/demo-data-migrations")

  private val masterInitialLocation = new Location("classpath:db/master-migrations")
  private val commonMigration       = new Location("classpath:db/common-migrations")
  private val masterPostMigrations  = new Location("classpath:db/post-master-migration")

  private val createDatabase: (String, String, String, String) => ZIO[Any, Throwable, Boolean] =
    (url: String, username: String, password: String, database: String) => {
      val createSql = s"CREATE DATABASE $database;"
      ZIO.scoped(ZIO.attempt(DriverManager.getConnection(url, username, password)))
        .flatMap(conn =>
          for {
            stmt <- ZIO.succeed(conn.createStatement())
            rs   <- ZIO.attempt(stmt.execute(createSql))
                      .catchAll(e =>
                        ZIO.logInfo(e.getMessage).as(false),
                      )
            _    <- ZIO.logInfo(s"Created database $database : $rs")
            _     = conn.close()
          } yield rs,
        )
    }

  private def createTenantDatabases(tenants: Seq[TenantConfig]): Task[Seq[Boolean]] =
    for {
      create <- ZIO.foreach(tenants) { t =>
                  createDatabase(
                    s"${t.database.rootUrl.value}/postgres",
                    t.database.rootUser.value,
                    t.database.rootPassword.value,
                    t.database.dbName.value,
                  )
                }
    } yield create

  val migrateTenants: (String, Seq[TenantConfig]) => ZIO[Any, Throwable, Seq[Unit]] =
    (env: String, tenants: Seq[TenantConfig]) => {

      for {
        create <- ZIO.foreach(tenants) { tenant =>
                    {
                      ZIO.logInfo(s"This is the tenant: $tenant") *>
                      ZIO.attempt {
                        Flyway.configure()
                          .driver(tenant.database.className.value)
                          .dataSource(
                            s"${tenant.database.url.value}/${tenant.database.dbName.value}",
                            tenant.database.user.value,
                            tenant.database.password.value,
                          )
                          .locations(
                            (tenant.tenantCode.value match {
                              case "sms-master" =>
                                List(commonMigration, masterInitialLocation, masterPostMigrations)
                              case DEV_DB if env.equalsIgnoreCase("DEV") =>
                                List(cpLocation, commonMigration, baseMigrations, postMigrations, demoMigrations)
                              case _                                     =>
                                List(cpLocation, commonMigration, baseMigrations, postMigrations)
                            }).toArray: _*,
                          )
                          .baselineOnMigrate(true)
                          .load()
                          .migrate()
                      }.catchAll { f =>
                        f.printStackTrace()
                        ZIO.logError(f.getMessage)
                      }
                        .unit
                    }
                  }
      } yield create
    }

  val migrate: RIO[SMSApplicationConfigService, Unit] = {
    (for {
      config                   <- ZIO.service[SMSApplicationConfigService]
      env                       = config.applicationConfig.environmentConfig.env
      enabledTenants: Seq[UUID] =
        config.applicationConfig.tenantsConfig.enabledTenants.getOrElse(env, List.empty)
      tenants                   = config.applicationConfig.tenantsConfig.tenants.filter(t =>
                                    enabledTenants.contains(t.tenantId),
                                  )
      _                        <- createTenantDatabases(tenants)
      _                        <- migrateTenants(env, tenants)
      _                        <- ZIO.logInfo("Initial Migrations done loading large terminologies")
    } yield ())
      .catchAllCause(cause => ZIO.logCause(cause))
  }

  val addSociety = (id: UUID) => {
    (for {
      config <- ZIO.service[SMSApplicationConfigService]
      env     = config.applicationConfig.environmentConfig.env
      tenants = config.applicationConfig.tenantsConfig.tenants.filter(t =>
                  t.tenantCode.value.equalsIgnoreCase(DEV_DB),
                ).map { v =>
                  v.copy(
                    tenantId = id,
                    database = v.database.copy(dbName =
                      NonEmptyString.unsafeFrom(s"sms_${id.toString.replaceAll("-", "_")}"),
                    ),
                  )
                }
      _      <- createTenantDatabases(tenants)
      _      <- migrateTenants(env, tenants)
      _      <- ZIO.logInfo("Initial Migrations done loading large terminologies")
    } yield ())
      .catchAllCause(cause => ZIO.logCause(cause))
  }

  override def run: ZIO[Any with ZIOAppArgs with Scope, Any, Any] = ???
  //    migrate.exitCode
}
