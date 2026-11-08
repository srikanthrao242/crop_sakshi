package com.sms.api.data.entity

import io.circe.generic.JsonCodec

import java.util.UUID

@JsonCodec
case class MaintenancePDFReq(societyId: UUID, blockId: UUID)

@JsonCodec
case class MaintenancePDFRes(msg: String)
