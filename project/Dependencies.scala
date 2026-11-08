import sbt._

object Dependencies {

  val ZioVersion        = "2.1.24"
  val ZioLoggingVersion = "2.5.1"
  val TapirVersion      = "1.11.50"
  val Http4sVersion     = "0.23.30"
  val BlazeVersion      = "0.23.17"
  val CirceVersion      = "0.14.14"
  val SlickVersion      = "3.6.1"
  val SlickPgVersion    = "0.23.1"
  val FlywayVersion     = "11.20.3"
  val PostgresVersion   = "42.7.8"

  val Zio = Seq(
    "dev.zio" %% "zio"         % ZioVersion,
    "dev.zio" %% "zio-streams" % ZioVersion,
  )

  val ZioTest = Seq(
    "dev.zio" %% "zio-test"     % ZioVersion % Test,
    "dev.zio" %% "zio-test-sbt" % ZioVersion % Test,
  )

  val Logging = Seq(
    "dev.zio"       %% "zio-logging"               % ZioLoggingVersion,
    "dev.zio"       %% "zio-logging-slf4j2"        % ZioLoggingVersion,
    "ch.qos.logback" % "logback-classic"           % "1.5.18",
  )

  val Circe = Seq(
    "io.circe" %% "circe-core"    % CirceVersion,
    "io.circe" %% "circe-generic" % CirceVersion,
    "io.circe" %% "circe-parser"  % CirceVersion,
  )

  val Http = Seq(
    "org.http4s"                    %% "http4s-blaze-server"     % BlazeVersion,
    "org.http4s"                    %% "http4s-dsl"              % Http4sVersion,
    "org.http4s"                    %% "http4s-circe"            % Http4sVersion,
    "dev.zio"                       %% "zio-interop-cats"        % "23.1.0.5",
    "com.softwaremill.sttp.tapir"   %% "tapir-zio"               % TapirVersion,
    "com.softwaremill.sttp.tapir"   %% "tapir-http4s-server-zio" % TapirVersion,
    "com.softwaremill.sttp.tapir"   %% "tapir-json-circe"        % TapirVersion,
    "com.softwaremill.sttp.tapir"   %% "tapir-swagger-ui-bundle" % TapirVersion,
    "com.softwaremill.sttp.client3" %% "zio"                     % "3.11.0",
  )

  val Config = Seq("com.typesafe" % "config" % "1.4.3")

  val Slick = Seq(
    "com.typesafe.slick"  %% "slick"                % SlickVersion,
    "com.github.tminglei" %% "slick-pg"             % SlickPgVersion,
    "com.github.tminglei" %% "slick-pg_jts_lt"      % SlickPgVersion,
    "com.github.tminglei" %% "slick-pg_circe-json"  % SlickPgVersion,
    "org.apache.commons"   % "commons-dbcp2"        % "2.13.0",
    "org.postgresql"       % "postgresql"           % PostgresVersion,
  )

  val SlickCodeGen = Seq("com.typesafe.slick" %% "slick-codegen" % SlickVersion)

  val Flyway = Seq(
    "org.flywaydb" % "flyway-core"                % FlywayVersion,
    "org.flywaydb" % "flyway-database-postgresql" % FlywayVersion,
  )
}
