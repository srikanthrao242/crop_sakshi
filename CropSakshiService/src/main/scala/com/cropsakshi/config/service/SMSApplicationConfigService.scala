package com.cropsakshi.config.service

import com.cropsakshi.api.http.HttpClient
import com.cropsakshi.api.http.HttpClient.HttpClientService
import com.cropsakshi.config.entity.{ Configuration, Consul, ConsulKV, TenantConfig }
import pureconfig.{ ConfigSource, ConfigObjectSource }
import pureconfig.generic.auto._
import zio._
import eu.timepit.refined.pureconfig._
import org.http4s.circe.CirceEntityCodec.circeEntityDecoder
import zio.interop.catz._
import io.circe.Json
import org.http4s.{ Method, Request, Uri }
import java.nio.charset.StandardCharsets
import java.util.{ Base64, UUID }

object SMSApplicationConfigService {
  type SMSApplicationConfigService = Service

  trait Service {
    val applicationConfig: Configuration

    def getTenantById(tenantId: UUID): Task[Option[TenantConfig]]
  }

  private val basePath     = "sms.backend"
  private val consulPath   = "consul"
  private val consulSource = ConfigSource.default.at(consulPath)

  val make: ZLayer[Any with HttpClientService, Throwable, SMSApplicationConfigService] = {
    ZLayer {
      for {
        // Convert default ConfigSource to ConfigObjectSource
        defaultConfigSource <- ZIO.attempt(ConfigSource.default)

        // Attempt to load Consul configuration
        consulConfigSourceOpt <- (for {
                                   consul                        <- ZIO.attempt(consulSource.loadOrThrow[Consul])
                                   url                           <-
                                     ZIO.attempt(
                                       Uri.unsafeFromString(
                                         s"http://${consul.host}:${consul.port}/v1/kv/${consul.key}",
                                       ),
                                     )
                                   req                           <- ZIO.attempt(Request[Task](Method.GET, url))
                                   httpClient: HttpClientService <- ZIO.service[HttpClientService]
                                   response                      <- httpClient.client.run(req).use(_.as[List[ConsulKV]])
                                   config64                      <- ZIO.attempt(new String(
                                                                      Base64.getDecoder.decode(response.head.Value),
                                                                      StandardCharsets.UTF_8,
                                                                    ))
                                   consulConfigSource            <- ZIO.attempt(ConfigSource.string(config64))
                                 } yield Some(consulConfigSource))
                                   .catchAll(_ =>
                                     ZIO.none,
                                   ) // Fallback to None if Consul config isn't available

        // Combine Consul config (if available) with default config (env vars, system props, application.conf)
        finalConfigSource     <- ZIO.attempt {
                                   consulConfigSourceOpt match {
                                     case Some(consulConfigSource) =>
                                       // Merge consul config with default overrides (env vars and system properties)
                                       ConfigSource.defaultOverrides
                                         .withFallback(defaultConfigSource)
                                         .withFallback(consulConfigSource)
                                     case None                     =>
                                       // Use default config if no consul config available
                                       ConfigSource.defaultOverrides.withFallback(defaultConfigSource)
                                   }
                                 }

        // Load the final configuration
        finalConfig           <- ZIO.attempt(finalConfigSource.at(basePath).loadOrThrow[Configuration])

      } yield new Service {
        override val applicationConfig: Configuration = finalConfig

        override def getTenantById(tenantId: UUID): Task[Option[TenantConfig]] =
          ZIO.attempt {
            applicationConfig.tenantsConfig.tenants.find(t => t.tenantId == tenantId)
          }
      }
    }
  }
}
