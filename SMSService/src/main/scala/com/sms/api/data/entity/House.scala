package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.time.{ LocalDate, LocalDateTime }
import java.util.UUID

@JsonCodec
case class HouseFilter(
  id: Option[UUID],
  name: Option[String],
  number: Option[Int],
  blockId: Option[UUID],
  blockName: Option[String],
  occupiedByUser: Option[String],
  ownerUser: Option[String],
  floorNumber: Option[Int],
)

@JsonCodec
case class GerHousesBySocietyId()

@JsonCodec
case class GerHousesByUsername(username: String)

@JsonCodec
case class GerHousesById(id: UUID)

@JsonCodec
case class GerHousesByBlockId(id: UUID)

@JsonCodec
case class DeleteHousesById(id: UUID)

@JsonCodec
case class ParkingSlots(
  id: UUID,
  houseId: UUID,
  parkingSlot: String,
  parkingType: Option[UUID],
  parkingTypeDisplayName: Option[String],
  parkingTypeCode: Option[String],
  vehicleNumber: Option[String],
  ownerId: UUID,
  ownerName: String,
  occupiedBy: UUID,
  occupiedUsername: String,
  status: Option[UUID],
  statusDisplayName: String,
  statusCode: String,
  active: Boolean,
  updatedAt: LocalDateTime,
  createdAt: LocalDateTime,
)

object ParkingSlots {

  def applyRow(
    row: Tables.ParkingRow,
    statusRow: Tables.DictParkingStatusRow,
    parkingType: Tables.DictParkingTypesRow,
    users: Seq[Tables.VUserRow],
  ) =
    ParkingSlots(
      id = row.id,
      houseId = row.houseId,
      parkingSlot = row.parkingSlot,
      parkingType = row.parkingType,
      parkingTypeDisplayName = Some(parkingType.displayName),
      parkingTypeCode = Some(parkingType.code),
      vehicleNumber = row.vehicleNumber,
      ownerId = row.ownerId,
      ownerName = users.find(_.userRoleId.exists(_ == row.ownerId)).toList.flatMap(v =>
        List(v.firstName, v.middleName, v.lastName).flatten,
      ).mkString(" "),
      occupiedBy = row.occupiedBy,
      occupiedUsername = users.find(_.userRoleId.exists(_ == row.occupiedBy)).toList.flatMap(v =>
        List(v.firstName, v.middleName, v.lastName).flatten,
      ).mkString(" "),
      status = row.status,
      statusDisplayName = statusRow.displayName,
      statusCode = statusRow.code,
      active = row.active.getOrElse(true),
      updatedAt = MiscHelper.timestampToLocalDateTime(row.updatedDate),
      createdAt = MiscHelper.timestampToLocalDateTime(row.createdDate),
    )
}

@JsonCodec
case class House(
  id: Option[java.util.UUID],
  name: Option[String],
  number: Option[Int],
  houseGroup: Option[java.util.UUID],
  floor: Option[java.util.UUID],
  area: Option[String],
  areaUnits: Option[java.util.UUID],
  blockId: Option[java.util.UUID],
  occupiedBy: Option[java.util.UUID],
  ownerId: Option[java.util.UUID],
  active: Option[Boolean],
  createdDate: Option[LocalDateTime],
  floorNumber: Option[Int],
  dictAreaUnitsDisplayName: Option[String],
  blockName: Option[String],
  occupiedByUser: Option[String],
  ownerUser: Option[String],
  dictHouseStatusId: Option[java.util.UUID],
  dictHouseStatusDisplayName: Option[String],
  dictHouseStatusDescription: Option[String],
  dictHouseStatusCode: Option[String],
  parking: Seq[ParkingSlots] = Seq.empty,
)

@JsonCodec
case class AddHouseReq(
  name: Option[String],
  number: Int,
  houseGroup: UUID,
  floor: Option[UUID],
  area: Option[String],
  areaUnits: Option[UUID],
  blockId: Option[UUID],
  occupiedBy: Option[UUID],
  ownerId: UUID,
  active: Option[Boolean] = Some(true),
)

@JsonCodec
case class UpdateHouseReq(
  id: UUID,
  name: Option[String],
  number: Int,
  houseGroup: UUID,
  floor: Option[UUID],
  area: Option[String],
  areaUnits: Option[UUID],
  blockId: Option[UUID],
  occupiedBy: Option[UUID],
  ownerId: UUID,
  active: Option[Boolean] = Some(true),
)

@JsonCodec
case class HouseRentalRequest(
  houseId: UUID,
  rentalPrice: BigDecimal,
  availableFrom: LocalDate,
  leaseStartDate: LocalDate,
  leaseEndDate: Option[LocalDate] = None,
  securityDeposit: Option[BigDecimal] = None,
  tenantId: Option[UUID] = None,
)

@JsonCodec
case class CreateHouseSalesRequest(
  houseId: UUID,
  availableFrom: Option[LocalDate],
  saleDate: Option[LocalDate],
  buyerId: Option[UUID],
)

@JsonCodec
case class UpdateHouseSalesRequest(
  id: UUID,
  houseId: UUID,
  availableFrom: Option[LocalDate],
  saleDate: Option[LocalDate],
  buyerId: Option[UUID] = None,
)

@JsonCodec
case class HouseSales(
  id: UUID,
  houseId: UUID,
  availableFrom: Option[LocalDate],
  saleDate: Option[LocalDate],
  buyerId: Option[UUID] = None,
  buyerUsername: Option[String] = None,
)

@JsonCodec
case class GetParkingSlotReq(
  houseId: UUID,
)

@JsonCodec
case class AddParkingSlotReq(
  houseId: UUID,
  parkingSlot: String,
  parkingType: Option[UUID] = None,
  vehicleNumber: Option[String] = None,
  ownerId: Option[UUID],
  occupiedBy: Option[UUID],
  status: Option[UUID] = None,
)

@JsonCodec
case class UpdateParkingSlotReq(
  id: UUID,
  houseId: UUID,
  parkingSlot: String,
  parkingType: Option[UUID] = None,
  vehicleNumber: Option[String] = None,
  ownerId: Option[UUID],
  occupiedBy: Option[UUID],
  status: Option[UUID] = None,
  active: Boolean,
)

@JsonCodec
case class UpdateParkingSlotStatusReq(
  id: UUID,
  status: UUID,
)

@JsonCodec
case class DeleteParkingSlotReq(
  id: UUID,
)

object HouseSales {

  def applyRow(row: Tables.HouseSalesDetailsRow, userRole: Option[Tables.UserRoleRow]) =
    HouseSales(
      id = row.id,
      houseId = row.houseId,
      availableFrom = MiscHelper.timestampToLocalDate(row.availableFrom),
      saleDate = MiscHelper.timestampToLocalDate(row.saleDate),
      buyerId = row.buyerId,
      buyerUsername = userRole.map(_.username),
    )
}

@JsonCodec
case class UpdateHouseRentalRequest(
  id: UUID,
  houseId: UUID,
  rentalPrice: BigDecimal,
  availableFrom: LocalDate,
  leaseStartDate: LocalDate,
  leaseEndDate: Option[LocalDate] = None,
  securityDeposit: Option[BigDecimal] = None,
  tenantId: Option[UUID] = None,
)

@JsonCodec
case class UpdateHouseStatusReq(
  dictHouseStatusId: UUID,
  houseId: UUID,
  houseRental: Option[HouseRentalRequest],
)

@JsonCodec
case class GetAllTenantsFilter(
)

@JsonCodec
case class GetAllTenantsReq(
  houseId: UUID,
)

@JsonCodec
case class GetAllSalesFilter(
)

@JsonCodec
case class GetAllSalesHistoryReq(
  houseId: UUID,
)

@JsonCodec
case class HouseTenants(
  id: UUID,
  houseId: UUID,
  rentalPrice: BigDecimal,
  availableFrom: Option[LocalDate],
  leaseStartDate: LocalDate,
  leaseEndDate: Option[LocalDate] = None,
  securityDeposit: Option[BigDecimal] = None,
  tenantId: Option[UUID] = None,
  createdDate: LocalDateTime,
  tenantUsername: Option[String],
)

object HouseTenants {

  def applyRow(row: Tables.HouseRentalDetailsRow, user: Option[Tables.UserRoleRow]) =
    HouseTenants(
      id = row.id,
      houseId = row.houseId,
      rentalPrice = row.rentalPrice,
      availableFrom = MiscHelper.timestampToLocalDate(row.availableFrom),
      leaseStartDate = MiscHelper.timestampToLocalDate(row.leaseStartDate),
      leaseEndDate = MiscHelper.timestampToLocalDate(row.leaseEndDate),
      securityDeposit = row.securityDeposit,
      tenantId = row.tenantId,
      createdDate = MiscHelper.timestampToLocalDateTime(row.createdDate),
      tenantUsername = user.map(_.username),
    )
}

@JsonCodec
case class AddHouseSubscriptionReq(
  subscriptionId: UUID,
  houseId: UUID,
)

@JsonCodec
case class GetHouseSubscriptionReq(
  subscriptionId: Option[UUID],
  houseId: UUID,
)

@JsonCodec
case class DeleteHouseSubscriptionReq(
  subscriptionId: UUID,
  houseId: UUID,
)

object House {

  def applyRow(
    row: Tables.VHouseRow,
    parkingSlots: Seq[ParkingSlots] = Seq.empty,
  ): House =
    House(
      id = row.id,
      name = row.name,
      number = row.number,
      houseGroup = row.houseGroup,
      floor = row.floor,
      area = row.area,
      areaUnits = row.areaUnits,
      blockId = row.blockId,
      occupiedBy = row.occupiedBy,
      ownerId = row.ownerId,
      active = row.active,
      createdDate = MiscHelper.timestampToLocalDateTime(row.createdDate),
      floorNumber = row.floorNumber,
      dictAreaUnitsDisplayName = row.dictAreaUnitsDisplayName,
      blockName = row.blockName,
      occupiedByUser = row.occupiedByUser,
      ownerUser = row.ownerUser,
      dictHouseStatusId = row.dictHouseStatusId,
      dictHouseStatusDisplayName = row.dictHouseStatusDisplayName,
      dictHouseStatusDescription = row.dictHouseStatusDescription,
      dictHouseStatusCode = row.dictHouseStatusCode,
      parking = parkingSlots.filter(v => row.id.contains(v.houseId)),
    )
}
