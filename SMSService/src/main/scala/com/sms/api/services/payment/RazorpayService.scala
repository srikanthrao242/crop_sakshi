package com.sms.api.services.payment

import com.sms.api.data.entity.{ FundAccountDeactivateRequest, FundAccountRequest, FundAccountResponse, PaymentOrder, PaymentStatus, PaymentWebhookEvent, PayoutRequest, RazorpayPaymentResponse, RazorpayPayoutResponse, VerifyPaymentReq }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.http.HttpClient.HttpClientService
import com.sms.api.services.payment.RazorpayService.Service
import com.sms.config.entity.Configuration
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import io.circe._
import io.circe.syntax.EncoderOps
import org.http4s.Method.POST
import zio.{ Task, ZIO, ZLayer }
import zio.macros.accessible
import org.http4s.client.dsl.io._
import org.http4s.circe._
import org.http4s._
import org.http4s.implicits._
import zio.interop.catz._

@accessible
object RazorpayService {

  type RazorService = Service

  trait Service {
    def createPaymentOrder(order: PaymentOrder): ZIO[Any, Throwable, RazorpayPaymentResponse]

    def createPayout(payout: PayoutRequest): ZIO[Any, Throwable, RazorpayPayoutResponse]

    def checkPaymentStatus(payload: VerifyPaymentReq): ZIO[Any, Throwable, PaymentStatus]

    def createFundAccount(payload: FundAccountRequest): ZIO[Any, Throwable, FundAccountResponse]

    def deactivateFundAccount(payload: FundAccountDeactivateRequest)
      : ZIO[Any, Throwable, FundAccountResponse]

  }

  val make: ZLayer[SMSApplicationConfigService with HttpClientService, Nothing, Service] = {
    ZLayer {
      for {
        config <- ZIO.service[SMSApplicationConfigService]
        http   <- ZIO.service[HttpClientService]
      } yield RazorpayServiceImpl(config.applicationConfig, http)
    }
  }

}

case class RazorpayServiceImpl(applicationConfig: Configuration, http: HttpClientService)
    extends Service {

  override def createPaymentOrder(order: PaymentOrder)
    : ZIO[Any, Throwable, RazorpayPaymentResponse] = {
    implicit val decoder = jsonOf[Task, RazorpayPaymentResponse]

    for {
      url      <- ZIO.attempt(Uri.unsafeFromString(s"${applicationConfig.razorPay.url}/v1/orders"))
      payload  <- ZIO.succeed(order.asJson)
      req      <- ZIO.attempt(Request[Task](Method.POST, url).withEntity(payload).withHeaders(
                    Header(
                      "Authorization",
                      s"Basic ${java.util.Base64.getEncoder.encodeToString(
                          s"${applicationConfig.razorPay.apiKey}:${applicationConfig.razorPay.apiSecret}".getBytes,
                        )}",
                    ),
                    Header("Content-Type", "application/json"),
                  ))
      response <- http.client.expect[RazorpayPaymentResponse](req)
                    .catchAll {
                      case h: Throwable =>
                        throw h
                    }
    } yield response
  }

  override def createPayout(payout: PayoutRequest): ZIO[Any, Throwable, RazorpayPayoutResponse] = {
    implicit val decoder = jsonOf[Task, RazorpayPayoutResponse]

    for {
      url      <- ZIO.attempt(Uri.unsafeFromString(s"${applicationConfig.razorPay.url}/v1/payouts"))
      payload  <- ZIO.succeed(payout.asJson)
      req      <- ZIO.attempt(Request[Task](Method.POST, url).withEntity(payload).withHeaders(
                    Header(
                      "Authorization",
                      s"Basic ${java.util.Base64.getEncoder.encodeToString(
                          s"${applicationConfig.razorPay.apiKey}:${applicationConfig.razorPay.apiSecret}".getBytes,
                        )}",
                    ),
                    Header("Content-Type", "application/json"),
                  ))
      response <- http.client.expect[RazorpayPayoutResponse](req)
    } yield response
  }

  override def checkPaymentStatus(payload: VerifyPaymentReq): ZIO[Any, Throwable, PaymentStatus] = {
    implicit val decoder = jsonOf[Task, PaymentStatus]
    for {
      url      <- ZIO.attempt(
                    Uri.unsafeFromString(
                      s"${applicationConfig.razorPay.url}/v1/payments/${payload.payment_id}",
                    ),
                  )
      req      <- ZIO.attempt(Request[Task](Method.GET, url).withHeaders(
                    Header(
                      "Authorization",
                      s"Basic ${java.util.Base64.getEncoder.encodeToString(
                          s"${applicationConfig.razorPay.apiKey}:${applicationConfig.razorPay.apiSecret}".getBytes,
                        )}",
                    ),
                    Header("Content-Type", "application/json"),
                  ))
      response <- http.client.expect[PaymentStatus](req)
    } yield response
  }

  override def createFundAccount(payload: FundAccountRequest)
    : ZIO[Any, Throwable, FundAccountResponse] = {
    implicit val decoder = jsonOf[Task, FundAccountResponse]
    for {
      url      <- ZIO.attempt(
                    Uri.unsafeFromString(
                      s"${applicationConfig.razorPay.url}/v1/fund_accounts",
                    ),
                  )
      reqBody  <- ZIO.succeed(payload.asJson)
      req      <- ZIO.attempt(Request[Task](Method.POST, url).withEntity(reqBody).withHeaders(
                    Header(
                      "Authorization",
                      s"Basic ${java.util.Base64.getEncoder.encodeToString(
                          s"${applicationConfig.razorPay.apiKey}:${applicationConfig.razorPay.apiSecret}".getBytes,
                        )}",
                    ),
                    Header("Content-Type", "application/json"),
                  ))
      response <- http.client.expect[FundAccountResponse](req)
    } yield response
  }

  override def deactivateFundAccount(payload: FundAccountDeactivateRequest)
    : ZIO[Any, Throwable, FundAccountResponse] = {
    implicit val decoder = jsonOf[Task, FundAccountResponse]
    for {
      url      <- ZIO.attempt(
                    Uri.unsafeFromString(
                      s"${applicationConfig.razorPay.url}/v1/fund_accounts/${payload.id}",
                    ),
                  )
      reqBody  <- ZIO.succeed(payload.asJson)
      req      <- ZIO.attempt(Request[Task](Method.PATCH, url).withEntity(reqBody).withHeaders(
                    Header(
                      "Authorization",
                      s"Basic ${java.util.Base64.getEncoder.encodeToString(
                          s"${applicationConfig.razorPay.apiKey}:${applicationConfig.razorPay.apiSecret}".getBytes,
                        )}",
                    ),
                    Header("Content-Type", "application/json"),
                  ))
      response <- http.client.expect[FundAccountResponse](req)
    } yield response
  }
}
