package com.cropsakshi.config

import com.typesafe.config.{ Config, ConfigFactory }
import zio.*

final case class HttpConfig(host: String, port: Int)
final case class DbConfig(url: String, user: String, password: String, poolSize: Int, threadSize: Int, loadDemoData: Boolean)
final case class SessionConfig(sessionExpireMinutes: Int, refreshExpireHours: Int)
final case class OtpConfig(devMode: Boolean, ttlMinutes: Int, maxAttempts: Int)
final case class StorageConfig(photoDir: String)
/** The Python geo/ML service (CropSakshiML `serve`). The token is shared with it (CS_ML_SERVICE_TOKEN); never sent to browsers. */
final case class MlServiceConfig(url: String, token: Option[String], weekly: WeeklyRunConfig = WeeklyRunConfig())
/** The weekly satellite update (WeeklyRunner): every `day` at `hour` (in `zone`), each season in progress gets new
  * imagery and fresh estimates (early-season ones in its first weeks). Off unless enabled (CS_ML_WEEKLY_RUN=true). */
final case class WeeklyRunConfig(enabled: Boolean = false, day: java.time.DayOfWeek = java.time.DayOfWeek.MONDAY, hour: Int = 6,
                                 zone: java.time.ZoneId = java.time.ZoneId.of("Asia/Kolkata"))

final case class AppConfig(
  env: String,
  http: HttpConfig,
  db: DbConfig,
  session: SessionConfig,
  otp: OtpConfig,
  storage: StorageConfig,
  ml: MlServiceConfig,
) {
  def isDev: Boolean = env.equalsIgnoreCase("DEV")
}

object AppConfig {

  def fromConfig(root: Config): AppConfig = {
    val c = root.getConfig("cropsakshi")
    AppConfig(
      env = c.getString("env"),
      http = HttpConfig(c.getString("http.host"), c.getInt("http.port")),
      db = DbConfig(
        url = c.getString("db.url"),
        user = c.getString("db.user"),
        password = c.getString("db.password"),
        poolSize = c.getInt("db.pool-size"),
        threadSize = c.getInt("db.thread-size"),
        loadDemoData = c.getBoolean("db.load-demo-data"),
      ),
      session = SessionConfig(c.getInt("session.session-expire-minutes"), c.getInt("session.refresh-expire-hours")),
      otp = OtpConfig(c.getBoolean("otp.dev-mode"), c.getInt("otp.ttl-minutes"), c.getInt("otp.max-attempts")),
      storage = StorageConfig(c.getString("storage.photo-dir")),
      ml = MlServiceConfig(c.getString("ml.url").stripSuffix("/"), Some(c.getString("ml.token").trim).filter(_.nonEmpty),
        WeeklyRunConfig(
          enabled = c.getBoolean("ml.weekly.enabled"),
          day = java.time.DayOfWeek.valueOf(c.getString("ml.weekly.day").trim.toUpperCase),
          hour = c.getInt("ml.weekly.hour"),
          zone = java.time.ZoneId.of(c.getString("ml.weekly.zone")),
        )),
    )
  }

  val live: ZLayer[Any, Throwable, AppConfig] =
    ZLayer.fromZIO(ZIO.attempt(fromConfig(ConfigFactory.load())))
}
