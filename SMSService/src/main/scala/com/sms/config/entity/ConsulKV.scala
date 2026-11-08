package com.sms.config.entity

import io.circe.generic.JsonCodec

@JsonCodec
case class ConsulKV(
  CreateIndex: Int,
  ModifyIndex: Int,
  LockIndex: Int,
  Key: String,
  Flags: Int,
  Value: String,
)
