package schema

import slick.jdbc.JdbcBackend.Database
import slick.jdbc.meta._
import slick.model.{ Model, Table }
import zio.logging.LogFormat._
import zio.logging.slf4j.bridge.Slf4jBridge
import zio.logging.{ LogColor, LogFilter, console }
import zio.{ Scope, Task, ZIO, ZIOAppArgs, ZIOAppDefault, ZLayer }

import scala.concurrent.Await
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.duration.Duration

object SchemaGenerator extends ZIOAppDefault {

  val myLogFormat =
    label("timestamp", timestamp.fixed(32)).color(LogColor.BLUE) |-|
      spans.color(LogColor.MAGENTA).highlight |-|
      label("level", level).highlight |-|
      label("thread", fiberId).color(LogColor.WHITE) |-|
      label("message", quoted(line)).highlight +
      (space + label("cause", cause).highlight).filter(LogFilter.causeNonEmpty)

  val myConsoleLogger = console(myLogFormat)

  override val bootstrap: ZLayer[ZIOAppArgs, Any, Any] =
    zio.Runtime.removeDefaultLoggers >>> myConsoleLogger >>> Slf4jBridge.initialize

  val generator: Task[Unit] = {
    for {
      smsDb           <- ZIO.attempt(Database.forURL(
                           "jdbc:postgresql://localhost:5433/sms_3bb22867_c723_455e_8625_be258ed33684",
                           "postgres",
                           "postgres",
                         ))
      masterDb        <- ZIO.attempt(Database.forURL(
                           "jdbc:postgresql://localhost:5433/sms_master",
                           "postgres",
                           "postgres",
                         ))
      mtable          <- ZIO.attempt(MTable.getTables(None, None, None, Some(Seq("TABLE", "VIEW"))))
      modelAction     <- ZIO.attempt(MyPostgresDriver.createModel(Some(mtable)))
      devModel: Model <- ZIO.attempt(Await.result(smsDb.run(modelAction), Duration.Inf))
      masterModel     <- ZIO.attempt(Await.result(masterDb.run(modelAction), Duration.Inf))
      finalModels      = devModel.tables.filterNot(v =>
                           masterModel.tables.exists(_.name.table.equalsIgnoreCase(v.name.table)),
                         )
      codeGen         <- ZIO.attempt(new CustomSourceCodeGenerator(devModel.copy(tables =
                           finalModels ++ masterModel.tables,
                         )))
      _               <- ZIO.attempt(
                           codeGen.writeToFile(
                             profile = "com.cropsakshi.api.services.persistence.MyPostgresDriver",
                             folder = "SMSService/src/main/scala",
                             pkg = "com.cropsakshi.api.table",
                             container = "Tables",
                             fileName = "Tables.scala",
                           ),
                         ).mapError { e =>
                           e.printStackTrace()
                           throw new Exception(e.getMessage)
                         }
    } yield ()
  }

  override def run: ZIO[Any with ZIOAppArgs with Scope, Any, Any] = generator.exitCode
}
