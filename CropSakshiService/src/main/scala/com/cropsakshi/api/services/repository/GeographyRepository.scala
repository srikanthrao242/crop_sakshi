package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.table.Tables
import zio.*

import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** District / mandal / village masters and seasons, filtered to the caller's geography scope. */
trait GeographyRepository {
  def districts(session: CSSession): Task[List[GeoUnit]]
  def mandals(session: CSSession, districtId: UUID): Task[List[GeoUnit]]
  def villages(session: CSSession, mandalId: Option[UUID]): Task[List[GeoUnit]]
  def seasons(activeOnly: Boolean): Task[List[Season]]
}

object GeographyRepository {
  val live: ZLayer[Db & ScopeRepository, Nothing, GeographyRepository] = ZLayer.fromFunction(GeographyRepositoryImpl.apply)
}

final case class GeographyRepositoryImpl(db: Db, scope: ScopeRepository) extends GeographyRepository {

  override def districts(session: CSSession): Task[List[GeoUnit]] =
    scope.villageIds(session).flatMap { vs =>
      db.run(
        (for {
          v <- Tables.Village if v.id inSet vs
          m <- Tables.Mandal if m.id === v.mandalId
          d <- Tables.District if d.id === m.districtId
        } yield d).distinct.sortBy(_.name).result,
      ).map(_.map(d => GeoUnit(d.id, d.name, d.nameTe, d.lgdCode, None, d.isDemo)).toList)
    }

  override def mandals(session: CSSession, districtId: UUID): Task[List[GeoUnit]] =
    scope.villageIds(session).flatMap { vs =>
      db.run(
        (for {
          v <- Tables.Village if v.id inSet vs
          m <- Tables.Mandal if m.id === v.mandalId && m.districtId === districtId
        } yield m).distinct.sortBy(_.name).result,
      ).map(_.map(m => GeoUnit(m.id, m.name, m.nameTe, m.lgdCode, Some(m.districtId), m.isDemo)).toList)
    }

  override def villages(session: CSSession, mandalId: Option[UUID]): Task[List[GeoUnit]] =
    scope.villageIds(session).flatMap { vs =>
      db.run(for {
        rows   <- Tables.Village.filter(_.id inSet vs).filterOpt(mandalId)(_.mandalId === _).sortBy(_.name).result
        counts <- Tables.LandParcel.filter(_.active).groupBy(_.villageId)
                    .map { case (v, ps) => (v, ps.length) }.result
      } yield {
        val n = counts.toMap
        rows.map(v => GeoUnit(v.id, v.name, v.nameTe, v.lgdCode, Some(v.mandalId), v.isDemo, Some(n.getOrElse(v.id, 0)))).toList
      })
    }

  override def seasons(activeOnly: Boolean): Task[List[Season]] =
    db.run(
      (for {
        s <- Tables.CropSeason if s.active || !activeOnly
        t <- Tables.DictSeasonType if t.id === s.dictSeasonTypeId
      } yield (s, t)).sortBy(_._1.startDate.desc).result,
    ).map(_.map { case (s, t) =>
      Season(s.id, t.code, t.displayName, t.displayNameTe, s.agriYear, s.startDate.toLocalDate, s.endDate.toLocalDate, s.bookingOpen, s.active)
    }.toList)
}
