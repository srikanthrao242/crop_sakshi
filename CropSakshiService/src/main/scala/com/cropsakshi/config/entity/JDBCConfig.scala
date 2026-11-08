package com.cropsakshi.config.entity

import eu.timepit.refined.types.string.NonEmptyString

final case class JDBCConfig(
  connectorName: NonEmptyString,
  rootUrl: NonEmptyString,
  rootUser: NonEmptyString,
  rootPassword: NonEmptyString,
  className: NonEmptyString,
  url: NonEmptyString,
  dbName: NonEmptyString,
  user: NonEmptyString,
  password: NonEmptyString,
  poolSize: Int,
  threadSize: Int,
)

case class DatabaseConnectorsConfig(databases: Seq[JDBCConfig])
