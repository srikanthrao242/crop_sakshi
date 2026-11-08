package com.cropsakshi.api.data.error

import com.cropsakshi.api.data.error.SMSError.ExpiredSessionToken
import io.circe.Json
import io.circe.generic.JsonCodec
import sttp.model.StatusCode.Unauthorized
import zio.{ Cause, ZIO }
import sttp.tapir.generic.auto._

trait ClientErrorCode {
  def code: String

  def modelState: Option[String]
}

sealed trait ClientError extends Throwable with Product with Serializable with ClientErrorCode {
  val error: Boolean = true
}

object ClientError {

  @JsonCodec case class InternalServerError(
    message: String,
    code: String,
    modelState: Option[String],
  ) extends ClientError

  @JsonCodec final case class BadRequest(message: String, code: String, modelState: Option[String])
      extends ClientError

  @JsonCodec final case class UnauthorizedRequest(
    message: String,
    code: String,
    modelState: Option[String],
  ) extends ClientError

  @JsonCodec final case class NotFound(message: String, code: String, modelState: Option[String])
      extends ClientError

  @JsonCodec final case class ApiError(message: String, code: String, modelState: Option[String])
      extends ClientError

  implicit class mapError[R, E, A](private val f: ZIO[R, E, A]) extends AnyVal {

    def mapToClientError: ZIO[R, ClientError, A] =
      f.tapError(error => ZIO.logError(s"Error processing request: $error"))
        .mapErrorCause { cause =>
          val clientFailure = cause.failureOrCause match {
            case Left(r: SMSError)        => r match {
                case r: ExpiredSessionToken =>
                  UnauthorizedRequest(r.getMessage, r.code, r.modelState)
                case r: SMSError            => BadRequest(r.getMessage, r.code, r.modelState)
              }
            case Left(r: BadRequest)      => r
            case Right(r: Cause[Nothing]) =>
              InternalServerError(r.prettyPrint, "Unhandled Error", None)
          }
          Cause.fail(clientFailure)
        }
  }
}
