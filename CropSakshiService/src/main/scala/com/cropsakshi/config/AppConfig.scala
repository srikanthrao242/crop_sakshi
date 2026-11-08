package com.cropsakshi.config

import com.typesafe.config.{ Config, ConfigFactory }
import zio.*

final case class HttpConfig(host: String, port: Int)
final case class DbConfig(url: String, user: String, password: String, poolSize: Int, threadSize: Int, loadDemoData: Boolean)
final case class SessionConfig(sessionExpireMinutes: Int, refreshExpireHours: Int)
final case class OtpConfig(devMode: Boolean, ttlMinutes: Int, maxAttempts: Int)
final case class StorageConfig(photoDir: String)

final case class AppConfig(
  env: String,
  http: HttpConfig,
  db: DbConfig,
  session: SessionConfig,
  otp: OtpConfig,
  storage: StorageConfig,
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
    )
  }

  val live: ZLayer[Any, Throwable, AppConfig] =
    ZLayer.fromZIO(ZIO.attempt(fromConfig(ConfigFactory.load())))
}
