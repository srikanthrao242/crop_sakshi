package com.cropsakshi.config.entity

case class Configuration(
  httpServer: HttpServerConfig,
  dbConfig: JDBCConfig,
  sessionConfig: SessionConfig,
  environmentConfig: EnvironmentConfig,
  tenantsConfig: TenantsConfig,
  smsEmail: SMSEmail,
  userLoginTokenSession: UserLoginTokenSession,
  razorPay: RazorPayConfig,
)

case class Consul(
  host: String,
  port: Int,
  key: String,
)
