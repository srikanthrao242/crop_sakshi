import org.flywaydb.core.Flyway
import org.flywaydb.core.api.Location
import org.flywaydb.core.api.configuration.ClassicConfiguration
import zio._

object Migration extends ZIOAppDefault {
  // I pulled this out of the API so we can run it without compiling the API Project.
  // This is only for local development

  private val fsLocation = new Location("filesystem:SMSService/src/main/resources/db/migration")

  private val demoLocation =
    new Location("filesystem:SMSService/src/main/resources/db/demo-data-migrations")
  private val envLocation  = new Location("filesystem:SMSService/src/main/resources/db/env/local")

  private val postMigrations =
    new Location("filesystem:SMSService/src/main/resources/db/post-migrations")

  private val migrate: Task[Unit] =
    ZIO.attempt {
      val config    = new ClassicConfiguration()
      config.setDataSource("jdbc:postgresql://localhost:5433/sms_dev", "postgres", "postgres")
      config.setLocations(fsLocation, demoLocation, envLocation, postMigrations)
      config.setBaselineOnMigrate(true)
      val newFlyway = new Flyway(config)
      newFlyway.migrate()
    }.catchAll(f => ZIO.logError(f.getMessage))
      .unit

  override def run: ZIO[Any with ZIOAppArgs with Scope, Any, Any] = migrate.exitCode
}
