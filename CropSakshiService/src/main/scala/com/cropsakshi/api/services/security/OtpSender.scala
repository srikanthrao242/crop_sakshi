package com.cropsakshi.api.services.security

import com.cropsakshi.config.AppConfig
import zio.*

/** Sends OTP codes. DEV mode logs them; a real SMS gateway (e.g. state DLT-registered provider) plugs in here. */
trait OtpSender {
  def send(phone: String, code: String): Task[Unit]
}

object OtpSender {

  val live: ZLayer[AppConfig, Nothing, OtpSender] = ZLayer.fromFunction { (cfg: AppConfig) =>
    new OtpSender {
      def send(phone: String, code: String): Task[Unit] =
        if (cfg.otp.devMode) ZIO.logWarning(s"[DEV OTP] phone=$phone code=$code")
        else ZIO.fail(new IllegalStateException("No SMS gateway configured; set cropsakshi.otp.dev-mode=true for local use"))
    }
  }
}
