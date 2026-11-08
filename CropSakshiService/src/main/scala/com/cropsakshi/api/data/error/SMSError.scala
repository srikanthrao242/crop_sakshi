package com.cropsakshi.api.data.error

import com.cropsakshi.api.data.error.ClientError.{ BadRequest, InternalServerError, NotFound, UnauthorizedRequest }
import sttp.model.StatusCode
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe.jsonBody
import sttp.tapir.ztapir.oneOf
import sttp.tapir.{ EndpointOutput, oneOfVariant }

import java.util.UUID

sealed trait SMSError extends Throwable with ClientErrorCode {
  val error: Boolean = true
}

object SMSError {

  val httpErrors: EndpointOutput.OneOf[ClientError, ClientError] = oneOf(
    oneOfVariant(StatusCode.InternalServerError, jsonBody[InternalServerError]),
    oneOfVariant(StatusCode.Unauthorized, jsonBody[UnauthorizedRequest]),
    oneOfVariant(StatusCode.BadRequest, jsonBody[BadRequest]),
    oneOfVariant(StatusCode.NotFound, jsonBody[NotFound]),
  )

  final case class ExpiredSessionToken(code: String = "E-001", modelState: Option[String] = None)
      extends Throwable(s"Session token is expired.")
      with SMSError

  final case class InvalidRefreshToken(code: String = "E-002", modelState: Option[String] = None)
      extends Throwable(s"Refresh token is invalid.")
      with SMSError

  final case class UserPasswordSMSError(code: String = "E-003", modelState: Option[String] = None)
      extends Throwable(s"Invalid password")
      with SMSError

  final case class SessionNotFound(code: String = "E-004", modelState: Option[String] = None)
      extends Throwable(s"Session not found")
      with SMSError

  final case class DatabaseSMSError(code: String = "E-005", modelState: Option[String] = None)
      extends Throwable(s"Error in db")
      with SMSError

  final case class UserNotFoundError(code: String = "E-006", modelState: Option[String] = None)
      extends Throwable(s"User Not found")
      with SMSError

  final case class UserPermissionError(code: String = "E-007", modelState: Option[String] = None)
      extends Throwable(s"User Permission Not found")
      with SMSError

  final case class DictionaryTypeNotFound(code: String = "E-008", modelState: Option[String] = None)
      extends Throwable(s"Dictionary type not found")
      with SMSError

  final case class DictionaryNotFound(code: String = "E-009", modelState: Option[String] = None)
      extends Throwable(s"Dictionary not found")
      with SMSError

  final case class TenantSMSError(
    code: String = "E-010",
    modelState: Option[String] = None,
    tenantId: Option[String] = None,
  ) extends Throwable(s"Error in tenant id ${tenantId.getOrElse("")}")
      with SMSError

  final case class UserDoesntHavePermission(
    code: String = "E-011",
    modelState: Option[String] = None,
  ) extends Throwable(s"User does not have permissions")
      with SMSError

  final case class PermissionInsertionSMSError(
    code: String = "E-012",
    modelState: Option[String] = None,
  ) extends Throwable(s"Insert permissions error")
      with SMSError

  final case class AddSocietyFail(code: String = "E-013", modelState: Option[String] = None)
      extends Throwable(s"Insert Society error")
      with SMSError

  final case class UserNotFound(code: String = "E-014", modelState: Option[String] = None)
      extends Throwable(s"User not found")
      with SMSError

  final case class UserRoleNotFound(code: String = "E-015", modelState: Option[String] = None)
      extends Throwable(s"User Role not found")
      with SMSError

  final case class UserInsertionWMError(code: String = "E-016", modelState: Option[String] = None)
      extends Throwable(s"Error while inserting row")
      with SMSError

  final case class SocietyNotExistError(code: String = "E-017", modelState: Option[String] = None)
      extends Throwable(s"Society not exists with given token")
      with SMSError

  final case class AdminPermissionGroupNotExistError(
    code: String = "E-018",
    modelState: Option[String] = None,
  ) extends Throwable(s"Admin Permission group not exists")
      with SMSError

  final case class AdminAlearyExistsError(code: String = "E-019", modelState: Option[String] = None)
      extends Throwable(s"Admin already exists for society")
      with SMSError

  final case class HouseNotExistsError(code: String = "E-020", modelState: Option[String] = None)
      extends Throwable(s"House not exist in society")
      with SMSError

  final case class AddWaterReadingError(code: String = "E-021", modelState: Option[String] = None)
      extends Throwable(s"Error in adding water reading")
      with SMSError

  final case class GetWaterReadingError(code: String = "E-022", modelState: Option[String] = None)
      extends Throwable(s"Error in getting water reading")
      with SMSError

  final case class GetWaterReadingSettingsError(
    code: String = "E-023",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in getting water reading settings")
      with SMSError

  final case class AddWaterReadingSettingsError(
    code: String = "E-024",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in adding water reading settings")
      with SMSError

  final case class GetHouseBillsError(code: String = "E-025", modelState: Option[String] = None)
      extends Throwable(s"Error in getting house bills")
      with SMSError

  final case class BillingNotFoundError(code: String = "E-026", modelState: Option[String] = None)
      extends Throwable(s"Billing Not Found")
      with SMSError

  final case class BlockNotFoundError(code: String = "E-027", modelState: Option[String] = None)
      extends Throwable(s"Block Not Found")
      with SMSError

  final case class InvoiceNotFound(code: String = "E-028", modelState: Option[String] = None)
      extends Throwable(s"Invoice Not Found")
      with SMSError

  final case class PermissionInsertionError(
    code: String = "E-029",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in permission insert")
      with SMSError

  final case class TaskAssignmentFailure(code: String = "E-030", modelState: Option[String] = None)
      extends Throwable(s"Error in Task assignment")
      with SMSError

  final case class SocietyNotRegisteredWithUser(
    code: String = "E-031",
    modelState: Option[String] = None,
  ) extends Throwable(s"Society is not registered with user")
      with SMSError

  final case class EmailSendFailure(code: String = "E-032", modelState: Option[String] = None)
      extends Throwable(s"Failed to send email")
      with SMSError

  final case class NoUserLoginTokenFound(code: String = "E-033", modelState: Option[String] = None)
      extends Throwable(s"Failed to get data")
      with SMSError

  final case class PersonImageNotFound(code: String = "E-034", modelState: Option[String] = None)
      extends Throwable(s"No image found for given person id")
      with SMSError

  final case class HouseInsertUpdateFail(code: String = "E-035", modelState: Option[String] = None)
      extends Throwable(s"Error in inserting/updating house")
      with SMSError

  final case class MessageSendFail(code: String = "E-036", modelState: Option[String] = None)
      extends Throwable(s"Error in sending message")
      with SMSError

  final case class NoTransactionFound(code: String = "E-037", modelState: Option[String] = None)
      extends Throwable(s"No Transaction found")
      with SMSError

  final case class PermissionGroupNotExistError(
    code: String = "E-038",
    modelState: Option[String] = None,
  ) extends Throwable(s"Permission group not exists")
      with SMSError

  final case class UsernameAlreadyExist(code: String = "E-039", modelState: Option[String] = None)
      extends Throwable(s"Username already exist")
      with SMSError

  final case class UserDoesNotHavePermissionToApprovalError(
    code: String = "E-040",
    modelState: Option[String] = None,
  ) extends Throwable(s"User does not have permission to approve")
      with SMSError

  final case class AddSocietyBankFails(
    code: String = "E-041",
    modelState: Option[String] = None,
  ) extends Throwable(s"Adding bank details failed")
      with SMSError

  final case class InsertGeoFenceError(
    code: String = "E-042",
    modelState: Option[String] = None,
  ) extends Throwable(s"Adding Geofence details failed")
      with SMSError

  final case class UpdateGeoFenceError(
    code: String = "E-043",
    modelState: Option[String] = None,
  ) extends Throwable(s"Updating Geofence details failed")
      with SMSError

  final case class GetHouseMaintenanceSettingsError(
    code: String = "E-044",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in getting house maintenance settings")
      with SMSError

  final case class AddHouseMaintenanceSettingsError(
    code: String = "E-045",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in adding house maintenance settings")
      with SMSError

  final case class AddNotificationsError(
    code: String = "E-046",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in adding notifications")
      with SMSError

  final case class UpdateNotificationsError(
    code: String = "E-047",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in update notifications")
      with SMSError

  final case class StreamNotificationsError(
    code: String = "E-048",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in stream notifications")
      with SMSError

  final case class HouseTenantsUpdateError(
    code: String = "E-049",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in update house tenants")
      with SMSError

  final case class HouseSalesError(
    code: String = "E-050",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in house sales")
      with SMSError

  final case class ProposalError(
    code: String = "E-051",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in proposal")
      with SMSError

  final case class RatingsError(
    code: String = "E-052",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in ratings")
      with SMSError

  final case class SchedulerError(
    code: String = "E-053",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in schedulers")
      with SMSError

  final case class FileNotFoundError(
    code: String = "E-054",
    modelState: Option[String] = None,
  ) extends Throwable(s"File not found")
      with SMSError

  final case class FileAccessDenied(
    code: String = "E-055",
    modelState: Option[String] = None,
  ) extends Throwable(s"File Access denied")
      with SMSError

  final case class FileStatusNotFound(
    code: String = "E-056",
    modelState: Option[String] = None,
  ) extends Throwable(s"File status not found")
      with SMSError

  final case class ParkingSlotError(
    code: String = "E-057",
    modelState: Option[String] = None,
  ) extends Throwable(s"Error in Parking slot")
      with SMSError

  final case class NoParkingSlotError(
    code: String = "E-058",
    modelState: Option[String] = None,
  ) extends Throwable(s"No parking slot available with given Id")
      with SMSError
}
