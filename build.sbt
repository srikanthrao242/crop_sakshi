ThisBuild / scalaVersion := Version.scala3Version
ThisBuild / version := Version.version
ThisBuild / organization := "com.sms"
ThisBuild / organizationName := "societymanagement"

lazy val commonSettings = Seq(
  assembly / assemblyMergeStrategy := {
    case PathList("org", "apache", "commons", "codec", xs@_*) => MergeStrategy.last
    case PathList("META-INF", "io.netty.versions.properties") => MergeStrategy.first
    case PathList("META-INF", "maven", "org.webjars", "swagger-ui", "pom.properties") => MergeStrategy.singleOrError
    case PathList(ps@_*) if ps.last.endsWith("module-info.class") => MergeStrategy.discard
    case PathList(ps@_*) if ps.last.endsWith("nowarn.class") => MergeStrategy.first
    case x =>
      val oldStrategy = (assembly / assemblyMergeStrategy).value
      oldStrategy(x)
  },
  excludeDependencies ++= Seq(
    ExclusionRule("org.bouncycastle", "bcprov-jdk15on")
  ),
  scalaVersion := Version.scala2Version,
  testFrameworks += new TestFramework("zio.test.sbt.ZTestFramework"),
  version := Version.version,
  organization := "com.sms",
  organizationName := "societymanagement",
  addCompilerPlugin(("org.typelevel" %% "kind-projector" % "0.13.2").cross(CrossVersion.full)),
  addCompilerPlugin("com.olegpy" %% "better-monadic-for" % "0.3.1"),
  scalacOptions ++= Seq("-Ymacro-annotations"),
  run / javaOptions += "-Dconfig.override_with_env_vars=true"
)

lazy val root = project
  .in(file("."))
  .aggregate(
    SMSGenerators,
    SMSService
  )

lazy val SMSGenerators = project
  .settings(
    commonSettings,
    libraryDependencies ++=
      Dependencies.ZioLibrary ++
        Dependencies.FlywayLibrary ++
        Dependencies.SlickCodeGen ++
        Dependencies.Logging ++
        Dependencies.Postgres
  ).dependsOn(SMSService)


lazy val SMSService = project
  .settings(
    assembly / assemblyJarName := "SMSService.jar",
    assembly / packageOptions += Package.ManifestAttributes(
      "Main-Class" -> "com.sms.http.Main"
    ),
    compile / mainClass := Some("com.sms.http.Main"),
    commonSettings,
    excludeDependencies ++= Seq(ExclusionRule("org.bouncycastle", "bcprov-jdk15on")),
    libraryDependencies ++=
      Dependencies.ZioLibrary ++
        Dependencies.Config ++
        Dependencies.CirceLibrary ++
        Dependencies.Http4sServer ++
        Dependencies.JwtLibrary ++
        Dependencies.SlickLibrary ++
        Dependencies.BlazeClient ++
        Dependencies.Http4sCirce ++
        Dependencies.CatsInterop ++
        Dependencies.TapirLibrary ++
        Dependencies.JdbcPoolLibrary ++
        Dependencies.FlywayLibrary ++
        Dependencies.SamlLibrary ++
        Dependencies.Logging ++
        Dependencies.CalibanLibraryTapir ++
        Dependencies.FlyingSaucerPdf ++
        Dependencies.ApacheCommonEmail ++
        Dependencies.Postgres
  )

