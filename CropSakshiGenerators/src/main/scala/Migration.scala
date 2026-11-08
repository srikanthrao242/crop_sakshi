import org.flywaydb.core.Flyway
import schema.GenConfig
import zio.*

/** Local-only Flyway run straight from the source tree (no service compile needed).
  * sbt "CropSakshiGenerators/runMain Migration"
  */
object Migration extends ZIOAppDefault {

  override def run: ZIO[ZIOAppArgs & Scope, Any, Any] =
    ZIO.attempt {
      Flyway
        .configure()
        .dataSource(GenConfig.url, GenConfig.user, GenConfig.password)
        .locations(s"filesystem:${GenConfig.migrations}", s"filesystem:${GenConfig.demoData}")
        .load()
        .migrate()
    }.flatMap(r => ZIO.logInfo(s"Applied ${r.migrationsExecuted} migrations"))
}
