package schema

/** Local dev database used by the generators (docker/docker-compose.yml). Override with env vars. */
object GenConfig {
  val url: String      = sys.env.getOrElse("CS_DB_URL", "jdbc:postgresql://localhost:5434/cropsakshi")
  val user: String     = sys.env.getOrElse("CS_DB_USER", "postgres")
  val password: String = sys.env.getOrElse("CS_DB_PASSWORD", "postgres")

  val serviceSrc = "CropSakshiService/src/main/scala"
  val migrations = "CropSakshiService/src/main/resources/db/migration"
  val demoData   = "CropSakshiService/src/main/resources/db/demo-data"
  val webSchema  = "CropSakshiWeb/src/api/Schema.ts"
}
