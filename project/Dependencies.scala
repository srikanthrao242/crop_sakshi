import sbt._

object Dependencies {

  val CatsVersion = "3.2.5"
  val TapirVersion = "1.2.10"
  val CirceVersion = "0.14.4"
  val Http4sVersion = "0.23.18"
  val BlazeVersion = "0.23.13"
  val ZioVersion = "2.1.3"
  val LoggingVersion = "2.1.9"
  val PureConfigVersion = "0.17.7"
  val ApacheCommonEmailVersion = "1.6.0"
  val SlickVersion = "3.5.1"
  val DbcpVersion = "2.12.0"
  val FlywayVersion = "10.4.1"
  val CalibanVersion = "2.9.0"
  val PostgresVersion = "42.7.4"

  val Postgres = Seq("org.postgresql" % "postgresql" % PostgresVersion)

  val ZioLibrary = Seq("dev.zio" %% "zio" % ZioVersion,
    "dev.zio" %% "zio-streams" % ZioVersion,
    "dev.zio" %% "zio-macros" % ZioVersion)

  val Logging = Seq("dev.zio" %% "zio-logging" % LoggingVersion,
    "ch.qos.logback" % "logback-classic" % "1.4.8",
    "dev.zio" %% "zio-logging-slf4j" % LoggingVersion exclude("org.slf4j", "slf4j-api"),
    "dev.zio" %% "zio-logging-slf4j-bridge" % LoggingVersion exclude("org.slf4j", "slf4j-api"))

  val CirceLibrary = Seq("io.circe" %% "circe-core" % CirceVersion,
    "io.circe" %% "circe-generic" % CirceVersion,
    "io.circe" %% "circe-generic-extras" % "0.14.3",
    "io.circe" %% "circe-parser" % CirceVersion)

  val Http4sServer = Seq("org.http4s" %% "http4s-blaze-server" % BlazeVersion,
    "org.http4s" %% "http4s-server" % BlazeVersion,
    "org.http4s" %% "http4s-circe" % Http4sVersion,
    "org.http4s" %% "http4s-dsl" % Http4sVersion)
  val BlazeClient = Seq("org.http4s" %% "http4s-blaze-client" % BlazeVersion)

  val TapirLibrary = Seq("com.softwaremill.sttp.tapir" %% "tapir-core" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-zio" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-http4s-server-zio" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-openapi-docs" % TapirVersion,
    "com.softwaremill.sttp.shared" %% "zio" % "1.3.13",
    "com.softwaremill.sttp.tapir" %% "tapir-json-circe" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-swagger-ui-bundle" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-swagger-ui" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-refined" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-enumeratum" % TapirVersion)

  val TapirZioLibrary = Seq("com.softwaremill.sttp.tapir" %% "tapir-core" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-zio-http-server" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-zio" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-openapi-docs" % TapirVersion,
    "com.softwaremill.sttp.shared" %% "zio" % "1.3.13",
    "com.softwaremill.sttp.tapir" %% "tapir-swagger-ui-bundle" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-swagger-ui" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-refined" % TapirVersion,
    "com.softwaremill.sttp.tapir" %% "tapir-enumeratum" % TapirVersion)

  val ReactiveStreamInterop = Seq("dev.zio" %% "zio-interop-reactivestreams" % "2.0.1")

  val CatsInterop = Seq("org.typelevel" %% "cats-effect" % CatsVersion,
    "dev.zio" %% "zio-interop-cats" % "23.0.0.0")

  val SamlLibrary = Seq("com.onelogin" % "java-saml" % "2.9.0")

  val JwtLibrary = Seq("com.github.jwt-scala" %% "jwt-circe" % "10.0.1")
  val PureConfigLibrary = Seq("com.github.pureconfig" %% "pureconfig" % PureConfigVersion,
    "com.github.pureconfig" %% "pureconfig-circe" % PureConfigVersion)

  val Config = Seq("com.github.pureconfig" %% "pureconfig" % PureConfigVersion,
    "eu.timepit" %% "refined-pureconfig" % "0.11.2")

  val SlickLibrary = Seq("com.typesafe.slick" %% "slick" % SlickVersion,
    "com.github.tminglei" %% "slick-pg" % "0.22.2",
    "com.github.tminglei" %% "slick-pg_jts" % "0.22.2",
    "com.github.tminglei" %% "slick-pg_circe-json" % "0.22.2")

  val SlickCodeGen = Seq("com.typesafe.slick" %% "slick" % SlickVersion,
    "com.typesafe.slick" %% "slick-codegen" % SlickVersion,
    "com.github.tminglei" %% "slick-pg" % "0.22.2",
    "com.github.tminglei" %% "slick-pg_jts" % "0.22.2",
    "com.github.tminglei" %% "slick-pg_circe-json" % "0.22.2")

  val Http4sCirce = Seq("org.http4s" %% "http4s-circe" % Http4sVersion)

  val JdbcPoolLibrary = Seq("org.apache.commons" % "commons-dbcp2" % DbcpVersion)

  val FlywayLibrary = Seq("org.flywaydb" % "flyway-database-postgresql" % FlywayVersion)

  val CalibanLibraryTapir = Seq("com.github.ghostdogpr" %% "caliban" % CalibanVersion,
    "com.github.ghostdogpr" %% "caliban-tapir" % CalibanVersion)

  val FlyingSaucerPdf = Seq("org.xhtmlrenderer" % "flying-saucer-pdf-itext5" % "9.3.1")
  val ApacheCommonEmail = Seq("org.apache.commons" % "commons-email" % ApacheCommonEmailVersion)
}