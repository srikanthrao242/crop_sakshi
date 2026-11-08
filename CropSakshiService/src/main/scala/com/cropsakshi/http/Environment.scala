package com.cropsakshi.http

import com.cropsakshi.api.http.HttpClient
import com.cropsakshi.api.http.HttpClient.HttpClientService
import com.cropsakshi.api.services.email.EmailService
import com.cropsakshi.api.services.email.EmailService.EmailService
import com.cropsakshi.api.services.hash.{ HashService, JwtService }
import com.cropsakshi.api.services.hash.HashService.HashService
import com.cropsakshi.api.services.hash.JwtService.JwtService
import com.cropsakshi.api.services.notification.WebSocketManager
import com.cropsakshi.api.services.notification.WebSocketManager.WebSocketService
import com.cropsakshi.api.services.payment.RazorpayService
import com.cropsakshi.api.services.payment.RazorpayService.RazorService
import com.cropsakshi.api.services.persistence.SMSDatabaseProviderService
import com.cropsakshi.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.cropsakshi.api.services.repository.BalanceRepository.BalanceService
import com.cropsakshi.api.services.repository.BillingRepository.BillingService
import com.cropsakshi.api.services.repository.BlockRepository.BlockService
import com.cropsakshi.api.services.repository.ChatRepository.ChatService
import com.cropsakshi.api.services.repository.CommonRepository.CommonService
import com.cropsakshi.api.services.repository.ContactRepositoryServices.ContactRepositoryServices
import com.cropsakshi.api.services.repository.DashboardRepository.DashboardService
import com.cropsakshi.api.services.repository.DictionaryRepositoryService.DictionaryRepositoryService
import com.cropsakshi.api.services.repository.ExpensesRepository.ExpensesService
import com.cropsakshi.api.services.repository.FloorRepository.FloorService
import com.cropsakshi.api.services.repository.GeofenceRepository.GeofenceService
import com.cropsakshi.api.services.repository.HouseMaintenanceSettingsRepository.HouseMaintenanceSettingsService
import com.cropsakshi.api.services.repository.HouseRepository.HouseService
import com.cropsakshi.api.services.repository.MaintenancePDFRepository.MaintenancePDFService
import com.cropsakshi.api.services.repository.MeetingsRepository.MeetingsService
import com.cropsakshi.api.services.repository.PermissionRepository.PermissionService
import com.cropsakshi.api.services.repository.{ BalanceRepository, BillingRepository, BlockRepository, ChatRepository, CommonRepository, ContactRepositoryServices, DashboardRepository, DictionaryRepositoryService, DocumentRepository, ExpensesRepository, FloorRepository, GeofenceRepository, HouseMaintenanceSettingsRepository, HouseRepository, MaintenancePDFRepository, MeetingsRepository, PermissionRepository, SessionRepository, SocietyBankRepository, SocietyRepository, SubscriptionRepository, TaskAssignmentRepository, TransactionRepository, UserLoginRepository, UserNotificationsRepository, UserRepositoryService, UserTasksRepository, WaterReadingSettingsRepository, WaterReadingsRepository }
import com.cropsakshi.api.services.repository.SessionRepository.SessionRepositoryService
import com.cropsakshi.api.services.repository.SocietyBankRepository.SocietyBankService
import com.cropsakshi.api.services.repository.SocietyRepository.SocietyService
import com.cropsakshi.api.services.repository.SubscriptionRepository.SubscriptionService
import com.cropsakshi.api.services.repository.TaskAssignmentRepository.TaskAssignmentService
import com.cropsakshi.api.services.repository.TransactionRepository.TransactionService
import com.cropsakshi.api.services.repository.UserLoginRepository.UserLoginService
import com.cropsakshi.api.services.repository.UserNotificationsRepository.UserNotificationsService
import com.cropsakshi.api.services.repository.UserRepositoryService.UserRepositoryService
import com.cropsakshi.api.services.repository.UserTasksRepository.UserTaskService
import com.cropsakshi.api.services.repository.WaterReadingSettingsRepository.WaterReadingSettingsService
import com.cropsakshi.api.services.repository.WaterReadingsRepository.WaterReadingsService
import com.cropsakshi.api.services.repository.DocumentRepository.DocumentService
import com.cropsakshi.config.service.SMSApplicationConfigService
import com.cropsakshi.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import zio._
import zio.macros._

object Environment {

  type AppEnv = SMSApplicationConfigService
    with EmailService
    with HttpClientService
    with SMSProviderService
    with HashService
    with SessionRepositoryService
    with DictionaryRepositoryService
    with SocietyService
    with UserRepositoryService
    with ContactRepositoryServices
    with BlockService
    with HouseService
    with ExpensesService
    with FloorService
    with SubscriptionService
    with BalanceService
    with DashboardService
    with WaterReadingsService
    with WaterReadingSettingsService
    with BillingService
    with TransactionService
    with CommonService
    with PermissionService
    with MaintenancePDFService
    with UserTaskService
    with TaskAssignmentService
    with UserLoginService
    with ChatService
    with RazorService
    with WebSocketService
    with JwtService
    with SocietyBankService
    with GeofenceService
    with HouseMaintenanceSettingsService
    with UserNotificationsService
    with MeetingsService
    with DocumentService

  val productionEnvironment = ZLayer.make[AppEnv](
    HttpClient.make,
    SMSApplicationConfigService.make,
    EmailService.live,
    SMSDatabaseProviderService.reloadable,
    HashService.make,
    SessionRepository.make,
    DictionaryRepositoryService.make,
    SocietyRepository.make,
    UserRepositoryService.make,
    ContactRepositoryServices.make,
    BlockRepository.make,
    HouseRepository.make,
    ExpensesRepository.make,
    FloorRepository.make,
    SubscriptionRepository.make,
    BalanceRepository.make,
    DashboardRepository.make,
    WaterReadingsRepository.make,
    WaterReadingSettingsRepository.make,
    BillingRepository.make,
    TransactionRepository.make,
    CommonRepository.make,
    PermissionRepository.make,
    MaintenancePDFRepository.make,
    UserTasksRepository.make,
    TaskAssignmentRepository.make,
    UserLoginRepository.make,
    ChatRepository.make,
    RazorpayService.make,
    WebSocketManager.live,
    JwtService.live,
    SocietyBankRepository.make,
    GeofenceRepository.make,
    HouseMaintenanceSettingsRepository.make,
    UserNotificationsRepository.make,
    MeetingsRepository.make,
    DocumentRepository.make,
  )
}
