package schema

import zio.stream.{ ZPipeline, ZStream }
import schema.extensions.Extentions._
import zio.{ Scope, ZIO, ZIOAppArgs, ZIOAppDefault }

import java.sql.{ Connection, DatabaseMetaData, DriverManager }

object TypescriptTableGenerator extends TableGenerator with ZIOAppDefault {
  val outputFile: String                   = "SMSWeb/src/api/Schema.tsx"
  val payloadOutputFile: String            = "SMSWeb/src/api/Payload.tsx"
  override val excludeTables: List[String] = List()

  val typeMapper: Map[String, String] =
    Map(
      "uuid"      -> "string",
      "timestamp" -> "Date",
      "jsonb"     -> "object",
      "varchar"   -> "string",
      "bool"      -> "boolean",
      "bytea"     -> "string",
      "int4"      -> "number",
      "float8"    -> "number",
      "_uuid"     -> "Array<string>",
      "date"      -> "Date",
    )

  val generateCode
    : ZPipeline[Any, Throwable, TableMeta, String] = ZPipeline.map[TableMeta, String](meta => {
    s"""
       |export interface I${meta.tableName.toProperCase} {
       |${
        meta.columns.map { c =>
          if (!typeMapper.contains(c.dataType)) {
            println(
              s"Typescript: ${c.dataType} - [${c.dataTypeInt}]  ${c.columnName} - ${c.tableName} not found default to string",
            )
          }
          s"\t${c.columnName.toCamelCase}${if (c.isNullable) "?" else ""}: ${typeMapper.getOrElse(c.dataType, "string")}"

        }.mkString(",\n")
      }
       |}
       |""".stripMargin
  })

  override val generateHeader: ZStream[Any, Throwable, String] = ZStream.succeed(
    """
      |""".stripMargin,
  )

  override def run: ZIO[Any with ZIOAppArgs with Scope, Any, Any] = {
    val connection: Connection           = DriverManager.getConnection(
      "jdbc:postgresql://localhost:5433/sms_3bb22867_c723_455e_8625_be258ed33684",
      "postgres",
      "postgres",
    )
    val metaData: DatabaseMetaData       = connection.getMetaData
    val masterConnection: Connection     = DriverManager.getConnection(
      "jdbc:postgresql://localhost:5433/sms_master",
      "postgres",
      "postgres",
    )
    val masterMetaData: DatabaseMetaData = masterConnection.getMetaData
    runPipeline(metaData, masterMetaData)
  }
}
