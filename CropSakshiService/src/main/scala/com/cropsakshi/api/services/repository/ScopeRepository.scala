package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.CSSession
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.table.Tables
import zio.*


import java.util.UUID

/** Server-side geography scoping. Officers see villages in their user_geo_scope; farmers see linked parcels only. */
trait ScopeRepository {
  def villageIds(session: CSSession): Task[Set[UUID]]
  def requireParcelAccess(session: CSSession, parcelId: UUID): Task[Unit]
  def requireVillageAccess(session: CSSession, villageId: UUID): Task[Unit]
  def farmerParcelIds(farmerId: UUID): Task[Set[UUID]]
}

object ScopeRepository {
  val live: ZLayer[Db, Nothing, ScopeRepository] = ZLayer.fromFunction(ScopeRepositoryImpl.apply)

  /** Villages a user role may see: STATE = all, DISTRICT / MANDAL = the villages under it, VILLAGE = that village.
    * Same rule as the SQL function cs_user_village_ids, as a Slick query so it can sit inside other queries. */
  def villageIdsOf(userRoleId: Rep[UUID]): Query[Rep[UUID], UUID, Seq] =
    for {
      s <- Tables.UserGeoScope if s.userRoleId === userRoleId
      l <- Tables.DictGeoLevel if l.id === s.dictGeoLevelId
      v <- Tables.Village
      m <- Tables.Mandal if m.id === v.mandalId
      if l.code === "STATE" ||
        (l.code === "DISTRICT" && s.districtId === m.districtId) ||
        (l.code === "MANDAL" && s.mandalId === v.mandalId) ||
        (l.code === "VILLAGE" && s.villageId === v.id)
    } yield v.id
}

final case class ScopeRepositoryImpl(db: Db) extends ScopeRepository {

  override def villageIds(session: CSSession): Task[Set[UUID]] =
    db.run(ScopeRepository.villageIdsOf(session.userRoleId).result).map(_.toSet)

  override def farmerParcelIds(farmerId: UUID): Task[Set[UUID]] =
    db.run(
      Tables.FarmerLandLink
        .filter(l => l.farmerId === farmerId && (l.validTo.isEmpty || l.validTo >= java.sql.Date.valueOf(java.time.LocalDate.now())))
        .map(_.parcelId)
        .result,
    ).map(_.toSet)

  override def requireParcelAccess(session: CSSession, parcelId: UUID): Task[Unit] =
    if (session.isFarmer)
      ZIO.fromOption(session.farmerId).orElseFail(CSError.Forbidden())
        .flatMap(farmerParcelIds)
        .flatMap(ids => ZIO.fail(CSError.OutOfScope("Parcel")).unless(ids.contains(parcelId)).unit)
    else
      for {
        villageId <- db.run(Tables.LandParcel.filter(_.id === parcelId).map(_.villageId).result.headOption)
                       .someOrFail(CSError.NotFound("Parcel"))
        _         <- requireVillageAccess(session, villageId)
      } yield ()

  override def requireVillageAccess(session: CSSession, villageId: UUID): Task[Unit] =
    villageIds(session).flatMap(ids => ZIO.fail(CSError.OutOfScope("Village")).unless(ids.contains(villageId)).unit)
}
