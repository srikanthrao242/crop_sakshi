package schema

import slick.jdbc.JdbcBackend.Database
import slick.jdbc.meta.MTable
import zio.*

import scala.concurrent.Await
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.duration.Duration

/** Regenerates CropSakshiService/.../api/table/Tables.scala from the migrated local database.
  * sbt "CropSakshiGenerators/runMain schema.SchemaGenerator"
  */
object SchemaGenerator extends ZIOAppDefault {

  private val excluded = Set("flyway_schema_history", "spatial_ref_sys", "geography_columns", "geometry_columns")

  val generator: Task[Unit] = ZIO.scoped {
    for {
      db    <- ZIO.acquireRelease(ZIO.attempt(Database.forURL(GenConfig.url, GenConfig.user, GenConfig.password)))(db =>
                 ZIO.succeed(db.close()),
               )
      tables = MTable.getTables(None, Some("public"), None, Some(Seq("TABLE", "VIEW"))).map(_.filterNot(t =>
                 excluded.contains(t.name.name),
               ))
      model <- ZIO.attempt(Await.result(db.run(MyPostgresDriver.createModel(Some(tables))), Duration.Inf))
      _     <- ZIO.attempt(
                 new CustomSourceCodeGenerator(model).writeToFile(
                   profile = "com.cropsakshi.api.services.persistence.MyPostgresDriver",
                   folder = GenConfig.serviceSrc,
                   pkg = "com.cropsakshi.api.table",
                   container = "Tables",
                   fileName = "Tables.scala",
                 ),
               )
      _     <- ZIO.logInfo(s"Generated Tables.scala with ${model.tables.size} tables/views")
    } yield ()
  }

  override def run: ZIO[ZIOAppArgs & Scope, Any, Any] = generator
}
