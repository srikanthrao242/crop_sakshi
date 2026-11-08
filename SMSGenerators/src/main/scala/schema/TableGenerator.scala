package schema

import zio.{ ExitCode, ZIO }
import zio.stream.{ ZPipeline, ZSink, ZStream }

import java.sql.{ Connection, DatabaseMetaData }
import java.io.{ ByteArrayInputStream, FileOutputStream, InputStream }
import java.nio.charset.StandardCharsets
import java.nio.file.{ Path, Paths }

trait TableGenerator {
  val typeMapper: Map[String, String]
  val excludeTables: List[String]    = List.empty
  val payloadSchema: List[TableMeta] = List.empty

  val deleteSinkOnRun: Boolean = true
  val outputFile: String
  val payloadOutputFile: String

  def getTableMetaData(metaData: DatabaseMetaData): ZPipeline[Any, Throwable, String, TableMeta] =
    ZPipeline.mapZIO[Any, Throwable, String, TableMeta]((table: String) => {
      for {
        columns                     <- ZIO.attempt(metaData.getColumns(null, "public", table, null))
        columnList: List[ColumnMeta] = new Iterator[ColumnMeta] {
                                         def hasNext: Boolean = columns.next()

                                         def next(): ColumnMeta = {
                                           val columnName      = columns.getString("COLUMN_NAME")
                                           val schema          = columns.getString("TABLE_SCHEM")
                                           val tableName       = columns.getString("TABLE_NAME")
                                           val datatype        = columns.getString("TYPE_NAME")
                                           val dataTypeInt     = columns.getInt("DATA_TYPE")
                                           val isNullable      = columns.getString("IS_NULLABLE") match {
                                             case "NO"  => false
                                             case "YES" => true
                                           }
                                           val isAutoIncrement =
                                             columns.getString("IS_AUTOINCREMENT")
                                           ColumnMeta(
                                             tableName = tableName,
                                             columnName = columnName,
                                             dataType = datatype,
                                             isNullable = isNullable,
                                             isAutoIncrement = isAutoIncrement,
                                             schema = schema,
                                             dataTypeInt = dataTypeInt,
                                           )
                                         }
                                       }.to(List).filter(c =>
                                         !excludeTables.contains(c.tableName.toLowerCase()),
                                       )
      } yield TableMeta(table, columnList)
    })

  def getTableList(metaData: DatabaseMetaData): ZIO[Any, Throwable, List[String]] = {
    for {
      tableResultSet <- ZIO.attempt(metaData.getTables(null, "public", null, null))
      tables         <- ZIO.attempt(new Iterator[String] {
                          def hasNext: Boolean = tableResultSet.next()

                          def next(): String = tableResultSet.getString("TABLE_NAME")
                        }.to(List).filter(!_.toLowerCase().startsWith("flyway")))
    } yield tables
  }

  val generateCode: ZPipeline[Any, Throwable, TableMeta, String]

  lazy val generatePayloadCode: ZPipeline[Any, Throwable, TableMeta, String] = generateCode

  def sink(os: FileOutputStream): ZSink[Any, Throwable, String, Byte, Long] =
    ZSink.fromOutputStream(os)
      .contramapChunks[String](_.flatMap(_.getBytes))

  val generateHeader: ZStream[Any, Throwable, String] = ZStream.succeed("")

  val generateFooter: ZStream[Any, Throwable, String] = ZStream.succeed("")

  val generatePayloadHeader: ZStream[Any, Throwable, String] = ZStream.succeed("")

  val generatePayloadFooter: ZStream[Any, Throwable, String] = ZStream.succeed("")

  val getOutputStream = ZIO.attempt(new FileOutputStream(Paths.get(outputFile).toFile, true))

  def runPipelineForPayload: ZIO[Any, Throwable, ExitCode] =
    for {
      _  <- ZIO.ifZIO(ZIO.succeed(deleteSinkOnRun))(
              onTrue = ZIO.attempt(Paths.get(payloadOutputFile).toFile.delete()),
              onFalse = ZIO.succeed(()),
            )
      os <- ZIO.attempt(new FileOutputStream(Paths.get(payloadOutputFile).toFile, true))
      _  <- generatePayloadHeader.run(sink(os))
      _  <- ScalaToTypescriptConverter.generateTypeScriptInterfaces().run(sink(os))
      _  <- generatePayloadFooter.run(sink(os))
    } yield ExitCode.success

  def runPipeline(
    metaData: DatabaseMetaData,
    masterMetaData: DatabaseMetaData,
  ): ZIO[Any, Throwable, ExitCode] =
    for {
      _              <- ZIO.ifZIO(ZIO.succeed(deleteSinkOnRun))(
                          onTrue = ZIO.attempt(Paths.get(outputFile).toFile.delete()),
                          onFalse = ZIO.succeed(()),
                        )
      os             <- getOutputStream
      tables         <- getTableList(metaData)
      masterTables   <- getTableList(masterMetaData)
      remainingTables = masterTables.filterNot(v => tables.contains(v))
      _              <- generateHeader.run(sink(os))
      _              <- (ZStream.fromIterable(tables) >>> getTableMetaData(metaData) >>> ZPipeline.filter(
                          (d: TableMeta) => d.columns.nonEmpty,
                        ) >>> generateCode).run(sink(os))
      _              <-
        (ZStream.fromIterable(remainingTables) >>> getTableMetaData(
          masterMetaData,
        ) >>> ZPipeline.filter((d: TableMeta) => d.columns.nonEmpty) >>> generateCode).run(sink(os))
      _              <- generateFooter.run(sink(os))
      _              <- runPipelineForPayload
    } yield ExitCode.success
}
