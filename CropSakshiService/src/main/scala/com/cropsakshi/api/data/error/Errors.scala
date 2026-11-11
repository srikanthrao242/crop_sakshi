package com.cropsakshi.api.data.error

import io.circe.generic.auto.*
import sttp.model.StatusCode
import sttp.tapir.EndpointOutput
import sttp.tapir.generic.auto.*
import sttp.tapir.json.circe.jsonBody
import sttp.tapir.ztapir.{ oneOf, oneOfVariant }
import zio.*

/** Domain errors raised by repositories (water_measure's SMSError equivalent). */
sealed abstract class CSError(val code: String, message: String, val field: Option[String] = None)
    extends Exception(message)

object CSError {
  final case class InvalidCredentials()          extends CSError("E-AUTH-001", "Invalid username or password")
  final case class SessionExpired()              extends CSError("E-AUTH-002", "Session expired")
  final case class InvalidOtp(msg: String)       extends CSError("E-AUTH-003", msg)
  final case class Forbidden(msg: String = "You do not have permission for this action")
      extends CSError("E-AUTH-004", msg)
  final case class OutOfScope(entity: String)    extends CSError("E-AUTH-005", s"$entity is outside your assigned area")
  final case class NotFound(entity: String)      extends CSError("E-404", s"$entity not found")
  final case class Validation(msg: String, f: Option[String] = None) extends CSError("E-422", msg, f)
  final case class Conflict(msg: String)         extends CSError("E-409", msg)
}

/** Wire-level errors (water_measure's ClientError), one HTTP status each. */
sealed trait ClientError {
  def message: String
  def code: String
  def field: Option[String]
}

object ClientError {
  final case class BadRequest(message: String, code: String, field: Option[String])          extends ClientError
  final case class Unauthorized(message: String, code: String, field: Option[String])        extends ClientError
  final case class Forbidden(message: String, code: String, field: Option[String])           extends ClientError
  final case class NotFound(message: String, code: String, field: Option[String])            extends ClientError
  final case class Conflict(message: String, code: String, field: Option[String])            extends ClientError
  final case class Unprocessable(message: String, code: String, field: Option[String])       extends ClientError
  final case class InternalServerError(message: String, code: String, field: Option[String]) extends ClientError

  val httpErrors: EndpointOutput.OneOf[ClientError, ClientError] = oneOf[ClientError](
    oneOfVariant(StatusCode.Unauthorized, jsonBody[Unauthorized]),
    oneOfVariant(StatusCode.Forbidden, jsonBody[Forbidden]),
    oneOfVariant(StatusCode.NotFound, jsonBody[NotFound]),
    oneOfVariant(StatusCode.Conflict, jsonBody[Conflict]),
    oneOfVariant(StatusCode.UnprocessableEntity, jsonBody[Unprocessable]),
    oneOfVariant(StatusCode.BadRequest, jsonBody[BadRequest]),
    oneOfVariant(StatusCode.InternalServerError, jsonBody[InternalServerError]),
  )

  def fromThrowable(t: Throwable): ClientError = t match {
    case e: (CSError.InvalidCredentials | CSError.SessionExpired | CSError.InvalidOtp) =>
      Unauthorized(e.getMessage, e.code, e.field)
    case e: (CSError.Forbidden | CSError.OutOfScope) => Forbidden(e.getMessage, e.code, e.field)
    case e: CSError.NotFound                          => NotFound(e.getMessage, e.code, e.field)
    case e: CSError.Conflict                          => Conflict(e.getMessage, e.code, e.field)
    case e: CSError.Validation                        => Unprocessable(e.getMessage, e.code, e.field)
    case e: java.sql.SQLException if e.getSQLState == "23505" =>
      Conflict("Record already exists", "E-409", None)
    case _                                            => InternalServerError("Unexpected server error", "E-500", None)
  }

  extension [R, A](zio: ZIO[R, Throwable, A])
    def mapToClientError: ZIO[R, ClientError, A] =
      zio.tapErrorCause(c => ZIO.logErrorCause("Request failed", c).when(!c.failureOption.exists(_.isInstanceOf[CSError])))
        .mapError(fromThrowable)
}
