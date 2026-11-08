package com.sms.http

import com.sms.api.http.HttpClient
import com.sms.api.http.HttpClient.HttpClientService
import com.sms.api.services.email.EmailService
import com.sms.api.services.email.EmailService.EmailService
import com.sms.api.services.hash.{ HashService, JwtService }
import com.sms.api.services.hash.HashService.HashService
import com.sms.api.services.hash.JwtService.JwtService
import com.sms.api.services.notification.WebSocketManager
import com.sms.api.services.notification.WebSocketManager.WebSocketService
import com.sms.api.services.payment.RazorpayService
import com.sms.api.services.payment.RazorpayService.RazorService
import com.sms.api.services.persistence.SMSDatabaseProviderService
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.BalanceRepository.BalanceService
import com.sms.api.services.repository.BillingRepository.BillingService
import com.sms.api.services.repository.BlockRepository.BlockService
import com.sms.api.services.repository.ChatRepository.ChatService
import com.sms.api.services.repository.CommonRepository.CommonService
import com.sms.api.services.repository.ContactRepositoryServices.ContactRepositoryServices
import com.sms.api.services.repository.DashboardRepository.DashboardService
import com.sms.api.services.repository.DictionaryRepositoryService.DictionaryRepositoryService
import com.sms.api.services.repository.ExpensesRepository.ExpensesService
import com.sms.api.services.repository.FloorRepository.FloorService
import com.sms.api.services.repository.GeofenceRepository.GeofenceService
import com.sms.api.services.repository.HouseMaintenanceSettingsRepository.HouseMaintenanceSettingsService
import com.sms.api.services.repository.HouseRepository.HouseService
import com.sms.api.services.repository.MaintenancePDFRepository.MaintenancePDFService
import com.sms.api.services.repository.MeetingsRepository.MeetingsService
import com.sms.api.services.repository.PermissionRepository.PermissionService
import com.sms.api.services.repository.{ BalanceRepository, BillingRepository, BlockRepository, ChatRepository, CommonRepository, ContactRepositoryServices, DashboardRepository, DictionaryRepositoryService, DocumentRepository, ExpensesRepository, FloorRepository, GeofenceRepository, HouseMaintenanceSettingsRepository, HouseRepository, MaintenancePDFRepository, MeetingsRepository, PermissionRepository, SessionRepository, SocietyBankRepository, SocietyRepository, SubscriptionRepository, TaskAssignmentRepository, TransactionRepository, UserLoginRepository, UserNotificationsRepository, UserRepositoryService, UserTasksRepository, WaterReadingSettingsRepository, WaterReadingsRepository }
import com.sms.api.services.repository.SessionRepository.SessionRepositoryService
import com.sms.api.services.repository.SocietyBankRepository.SocietyBankService
import com.sms.api.services.repository.SocietyRepository.SocietyService
import com.sms.api.services.repository.SubscriptionRepository.SubscriptionService
import com.sms.api.services.repository.TaskAssignmentRepository.TaskAssignmentService
import com.sms.api.services.repository.TransactionRepository.TransactionService
import com.sms.api.services.repository.UserLoginRepository.UserLoginService
import com.sms.api.services.repository.UserNotificationsRepository.UserNotificationsService
import com.sms.api.services.repository.UserRepositoryService.UserRepositoryService
import com.sms.api.services.repository.UserTasksRepository.UserTaskService
import com.sms.api.services.repository.WaterReadingSettingsRepository.WaterReadingSettingsService
import com.sms.api.services.repository.WaterReadingsRepository.WaterReadingsService
import com.sms.api.services.repository.DocumentRepository.DocumentService
import com.sms.config.service.SMSApplicationConfigService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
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
