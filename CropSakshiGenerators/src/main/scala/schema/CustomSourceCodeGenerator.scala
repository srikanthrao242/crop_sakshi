package schema

import slick.SlickException
import slick.codegen.SourceCodeGenerator
import slick.model.Model
import slick.sql.SqlProfile.ColumnOption

class CustomSourceCodeGenerator(model: Model) extends SourceCodeGenerator(model) {

  override def Table = new Table(_) {
    table =>

    override def TableClass = new TableClass {

      override def body: Seq[Seq[String]] =
        if (model.name.table.startsWith("v_")) {
          val s              = "\noverride val sortColumns: Map[String, Rep[_]] = Map(\n"
          val m: Seq[String] = table.columns.map(c =>
            s"${'"'}${c.name}${'"'} -> this.${c.name},",
          ) :+ ")"
          super.body ++ Seq(Seq(s)) ++ Seq(m)
        } else
          super.body

      override def parents: Seq[String] = {
        if (model.name.table.startsWith("v_"))
          Seq("QueryExtender.HasSortColumns")
        else
          Seq.empty[String]
      }
    }

    override def Column = new Column(_) {
      column =>

      override def options: Iterable[String] = {
        if (column.rawType == "com.github.tminglei.slickpg.TsVector") {
          super.options ++ Seq("O.AutoInc")
        } else
          super.options
      }

      override def defaultCode = {
        case Some(v)                                      => s"Some(${defaultCode(v)})"
        case s: String if rawType == "java.sql.Timestamp" => s
        case s: String                                    => "\"" + s.replaceAll("\"", """\\"""") + "\""
        case None                                         => s"None"
        case v: Byte                                      => s"$v"
        case v: java.util.UUID                            => s"""java.util.UUID.fromString("$v")"""
        case v: Int                                       => s"$v"
        case v: Long                                      => s"${v}L"
        case v: Float                                     => s"${v}F"
        case v: Double                                    => s"$v"
        case v: Boolean                                   => s"$v"
        case v: Short                                     => s"$v"
        case v: Char                                      => s"'$v'"
        case v: BigDecimal                                => s"""scala.math.BigDecimal(\"$v\")"""
        case v: java.sql.Timestamp                        => s"""java.sql.Timestamp.valueOf("$v")"""
        case v                                            =>
          throw new SlickException(
            s"Dont' know how to generate code for default value $v of ${v.getClass}." +
              s" Override def defaultCode to render the value.",
          )
      }

      override def rawType: String = {
        model.options.find(_.isInstanceOf[ColumnOption.SqlType]).flatMap {
          tpe =>
            tpe.asInstanceOf[ColumnOption.SqlType].typeName match {
              case "jsonb"    => Option("io.circe.Json")
              case "geometry" => Option("com.vividsolutions.jts.geom.Geometry")
              case _          => None
            }
        }.getOrElse {
          model.tpe match {
            case _ =>
              super.rawType
          }
        }
      }
    }
  }

  override def packageCode(
    profile: String,
    pkg: String,
    container: String,
    parentType: Option[String],
  ): String =
    s"""
package $pkg
import com.cropsakshi.api.util.QueryExtender
// AUTO-GENERATED Slick data model
/** Stand-alone Slick data model for immediate use */
object $container extends {
  val profile = $profile
} with $container

/** Slick data model trait for extension, choice of backend or usage in the cake pattern. (Make sure to initialize this late.) */
trait $container${parentType.map(t => s" extends $t").getOrElse("")} {
  val profile: $profile
  import profile.api._
  ${indent(code)}
}
      """.trim()
}
