ThisBuild / scalaVersion     := Version.scala3Version
ThisBuild / version          := Version.version
ThisBuild / organization     := "com.cropsakshi"
ThisBuild / organizationName := "cropsakshi"

lazy val commonSettings = Seq(
  scalacOptions ++= Seq("-deprecation", "-feature", "-unchecked", "-Wunused:imports", "-Xmax-inlines", "64"),
  testFrameworks += new TestFramework("zio.test.sbt.ZTestFramework"),
  run / fork := true,
  run / javaOptions += "-Dconfig.override_with_env_vars=true",
)

lazy val root = project
  .in(file("."))
  .aggregate(CropSakshiService, CropSakshiGenerators)
  .settings(publish / skip := true)

// Dev tooling: local Flyway runner, Slick Tables.scala generator, TypeScript schema generator.
// Deliberately does NOT depend on the service, so Tables.scala can be regenerated when the service doesn't compile.
lazy val CropSakshiGenerators = project
  .settings(
    commonSettings,
    run / baseDirectory := (ThisBuild / baseDirectory).value,
    run / javaOptions += "-Dorg.slf4j.simpleLogger.defaultLogLevel=warn",
    libraryDependencies ++= Dependencies.Zio ++ Dependencies.Slick ++ Dependencies.SlickCodeGen ++
      Dependencies.Flyway :+ ("org.slf4j" % "slf4j-simple" % "2.0.17"),
  )

lazy val CropSakshiService = project
  .settings(
    commonSettings,
    assembly / assemblyJarName := "CropSakshiService.jar",
    assembly / mainClass       := Some("com.cropsakshi.http.Main"),
    Compile / mainClass        := Some("com.cropsakshi.http.Main"),
    assembly / assemblyMergeStrategy := {
      case PathList("META-INF", "maven", "org.webjars", "swagger-ui", "pom.properties") => MergeStrategy.singleOrError
      case PathList("META-INF", "resources", "webjars", "swagger-ui", _*)             => MergeStrategy.singleOrError
      case PathList("META-INF", "services", _*)                                       => MergeStrategy.concat
      case PathList("META-INF", _*)                                                   => MergeStrategy.discard
      case "module-info.class"                                                        => MergeStrategy.discard
      case "reference.conf"                                                           => MergeStrategy.concat
      case _                                                                          => MergeStrategy.first
    },
    libraryDependencies ++= Dependencies.Zio ++ Dependencies.ZioTest ++ Dependencies.Logging ++
      Dependencies.Circe ++ Dependencies.Http ++ Dependencies.Config ++
      Dependencies.Slick ++ Dependencies.Flyway,
  )
