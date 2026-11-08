package com.sms.config.entity

final case class SessionConfig(secretKey: String, sessionExpireHours: Int, refreshExpireHours: Int)
