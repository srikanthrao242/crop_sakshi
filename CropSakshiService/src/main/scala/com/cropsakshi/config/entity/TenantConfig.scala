package com.cropsakshi.config.entity

import eu.timepit.refined.types.string.NonEmptyString

import java.util.UUID

final case class TenantConfig(
  tenantId: UUID,
  tenantCode: NonEmptyString,
  tenantName: NonEmptyString,
  database: JDBCConfig,
  url: NonEmptyString,
)

case class TenantsConfig(tenants: Seq[TenantConfig], enabledTenants: Map[String, Seq[UUID]])
