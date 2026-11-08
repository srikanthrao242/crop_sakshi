package schema

import com.github.tminglei.slickpg.*
import slick.basic.Capability

/** Same profile as the service's, used only to read the model for code generation. */
trait MyPostgresDriver
    extends ExPostgresProfile
    with PgArraySupport
    with PgDate2Support
    with PgPostGISSupport
    with PgCirceJsonSupport {
  def pgjson = "jsonb"

  override protected def computeCapabilities: Set[Capability] =
    super.computeCapabilities + slick.jdbc.JdbcCapabilities.insertOrUpdate

  override val api: MyAPI = new MyAPI {}

  trait MyAPI extends ExtPostgresAPI with ArrayImplicits with Date2DateTimeImplicitsDuration with PostGISImplicits
      with CirceImplicits
}

object MyPostgresDriver extends MyPostgresDriver
