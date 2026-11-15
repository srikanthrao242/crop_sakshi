package com.cropsakshi.http

import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.repository.*
import com.cropsakshi.api.services.security.OtpSender
import com.cropsakshi.config.AppConfig
import zio.*

type AppEnv = AppConfig & Db & SessionRepository & PermissionRepository & AuditRepository & ScopeRepository &
  DictionaryRepository & UserRepository & GeographyRepository & ParcelRepository & CropRepository & TaskRepository &
  DashboardRepository & MlRepository & InsightRepository & FarmerRepository & SeasonRepository & CropRecordRepository & MlServiceRepository & InsuranceUploadRepository & WeeklyRunner

object AppEnv {
  val live: ZLayer[Any, Throwable, AppEnv] = ZLayer.make[AppEnv](
    AppConfig.live,
    Db.live,
    OtpSender.live,
    SessionRepository.live,
    PermissionRepository.live,
    AuditRepository.live,
    ScopeRepository.live,
    DictionaryRepository.live,
    UserRepository.live,
    GeographyRepository.live,
    ParcelRepository.live,
    CropRepository.live,
    TaskRepository.live,
    DashboardRepository.live,
    MlRepository.live,
    InsightRepository.live,
    FarmerRepository.live,
    SeasonRepository.live,
    CropRecordRepository.live,
    MlServiceRepository.live,
    InsuranceUploadRepository.live,
    WeeklyRunner.live,
  )
}
