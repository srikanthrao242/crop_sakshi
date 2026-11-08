package com.cropsakshi.api.services.hash

import com.cropsakshi.api.services.hash.JwtService.{ JwtService, JwtToken, TokenContent }
import com.cropsakshi.config.entity.SessionConfig
import com.cropsakshi.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import io.circe.generic.JsonCodec
import org.joda.time.DateTime
import pdi.jwt.{ Jwt, JwtAlgorithm, JwtClaim }
import zio._
import io.circe._
import io.circe.parser.decode

import scala.util.Try

object JwtService {

  @JsonCodec
  case class JwtToken(value: String)

  @JsonCodec
  case class TokenContent(tenantId: String, userId: String)

  trait JwtService {
    def generateSessionToken(tenantId: String, userId: String): Task[JwtToken]
    def generateRefreshToken(tenantId: String, userId: String): Task[JwtToken]
    def verifySessionToken(token: JwtToken): Task[Option[TokenContent]]
    def verifyRefreshToken(token: JwtToken): Task[Option[TokenContent]]
  }

  val live: ZLayer[SMSApplicationConfigService, Nothing, JwtService] = {
    ZLayer {
      for {
        config <- ZIO.service[SMSApplicationConfigService]
      } yield JwtServiceImpl(config.applicationConfig.sessionConfig)
    }
  }
}

case class JwtServiceImpl(config: SessionConfig) extends JwtService {

  private val sessionTokenExpiration = config.sessionExpireHours * 60 * 60
  private val refreshTokenExpiration = config.refreshExpireHours

  // Function to generate a JWT token
  private def generateToken(
    tenantId: String,
    userId: String,
    expirationTime: Long,
  ): Task[JwtToken] = {
    val claim = JwtClaim(
      content = s"""{"userId": "$userId", "tenantId": "$tenantId"}""",
      expiration = Some(new DateTime().getMillis / 1000 + expirationTime),
    )
    val token = Jwt.encode(claim, config.secretKey, JwtAlgorithm.HS256)
    ZIO.succeed(JwtToken(token))
  }

  // Decoding and validating token, checking expiration
  private def tenantUserIdFromToken(token: String): Task[TokenContent] = {
    ZIO.fromEither {
      Jwt.decode(token, config.secretKey, Seq(JwtAlgorithm.HS256))
        .toEither
        .left.map(_ => new RuntimeException("Invalid token"))
        .flatMap { claim =>
          if (claim.isValid(java.time.Clock.systemUTC())) {
            decode[TokenContent](claim.content).left.map(_ =>
              new RuntimeException("Invalid token content"),
            )
          } else {
            Left(new RuntimeException("Token expired"))
          }
        }
    }
  }

  // Generate session and refresh tokens
  override def generateSessionToken(tenantId: String, userId: String): Task[JwtToken] =
    generateToken(tenantId, userId, sessionTokenExpiration)

  override def generateRefreshToken(tenantId: String, userId: String): Task[JwtToken] =
    generateToken(tenantId, userId, refreshTokenExpiration)

  // Verifying tokens (session and refresh) with content extraction
  private def verifyToken(token: JwtToken): Task[TokenContent] =
    tenantUserIdFromToken(token.value)

  override def verifySessionToken(token: JwtToken): Task[Option[TokenContent]] =
    verifyToken(token).map(Some(_)).orElse(ZIO.none)

  override def verifyRefreshToken(token: JwtToken): Task[Option[TokenContent]] =
    verifyToken(token).map(Some(_)).orElse(ZIO.none)
}
