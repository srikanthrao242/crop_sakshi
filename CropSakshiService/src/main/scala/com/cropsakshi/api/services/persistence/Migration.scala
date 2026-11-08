package com.cropsakshi.api.services.persistence

import com.cropsakshi.config.AppConfig
import org.flywaydb.core.Flyway
import zio.*

/** Runs on startup, like water_measure's Migration.migrate. Demo data only when db.load-demo-data = true. */
object Migration {

  val migrate: RIO[AppConfig, Unit] =
    for {
      cfg      <- ZIO.service[AppConfig]
      locations = List("classpath:db/migration") ++ (if (cfg.db.loadDemoData) List("classpath:db/demo-data") else Nil)
      result   <- ZIO.attempt(
                    Flyway.configure()
                      .dataSource(cfg.db.url, cfg.db.user, cfg.db.password)
                      .locations(locations*)
                      .load()
                      .migrate(),
                  )
      _        <- ZIO.logInfo(s"Flyway applied ${result.migrationsExecuted} migrations (demo data: ${cfg.db.loadDemoData})")
    } yield ()
}
