package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PlainSql.uuidArray
import zio.*

import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** Season KPIs for the caller's scope. Predicted area counts only PREDICTED status, and illustrative output is reported separately. */
trait DashboardRepository {
  def summary(session: CSSession, req: DashboardReq): Task[DashboardSummary]
}

object DashboardRepository {
  val live: ZLayer[Db & ScopeRepository, Nothing, DashboardRepository] = ZLayer.fromFunction(DashboardRepositoryImpl.apply)
}

final case class DashboardRepositoryImpl(db: Db, scope: ScopeRepository) extends DashboardRepository {

  override def summary(session: CSSession, req: DashboardReq): Task[DashboardSummary] =
    scope.villageIds(session).flatMap { mine =>
      // Narrow to the requested district/mandal/village but never beyond the caller's scope.
      val narrow = db.run(
        sql"""SELECT v.id FROM village v JOIN mandal m ON m.id = v.mandal_id
              WHERE v.id = ANY(#${uuidArray(mine)})
                AND (#${req.districtId.fold("TRUE")(d => s"m.district_id = '$d'")})
                AND (#${req.mandalId.fold("TRUE")(m => s"v.mandal_id = '$m'")})
                AND (#${req.villageId.fold("TRUE")(v => s"v.id = '$v'")})""".as[String],
      ).map(_.map(UUID.fromString).toSet)

      narrow.flatMap { villages =>
        val vs = uuidArray(villages)
        val s  = s"'${req.seasonId}'::uuid"
        db.run(for {
          totals   <- sql"""SELECT count(*), coalesce(sum(area_ha), 0), count(*) FILTER (WHERE is_demo),
                                   -- a farmer "reported" by booking a crop OR by answering the satellite estimate on the phone
                                   count(*) FILTER (WHERE farmer_crop_code IS NOT NULL OR farmer_verified_crop_code IS NOT NULL),
                                   count(*) FILTER (WHERE prediction_status_code IS NOT NULL),
                                   count(*) FILTER (WHERE prediction_is_illustrative),
                                   coalesce(sum(open_task_count), 0)
                            FROM v_parcel_season_status WHERE season_id = #$s AND village_id = ANY(#$vs)"""
                        .as[(Long, BigDecimal, Long, Long, Long, Long, Long)].head
          predSt   <- sql"""SELECT prediction_status_code, count(*) FROM v_parcel_season_status
                            WHERE season_id = #$s AND village_id = ANY(#$vs) AND prediction_status_code IS NOT NULL
                            GROUP BY 1 ORDER BY 2 DESC""".as[(String, Long)]
          regSt    <- sql"""SELECT register_status, count(*) FROM v_parcel_season_status
                            WHERE season_id = #$s AND village_id = ANY(#$vs) GROUP BY 1 ORDER BY 2 DESC""".as[(String, Long)]
          alerts   <- sql"""SELECT count(*) FROM crop_stress_alert a JOIN land_parcel p ON p.id = a.parcel_id
                            JOIN dict_alert_status st ON st.id = a.dict_alert_status_id
                            WHERE a.season_id = #$s AND p.village_id = ANY(#$vs) AND st.code = 'NEW'""".as[Long].head
          crops    <- sql"""WITH farmer AS (
                              SELECT c.code, sum(i.area_ha) ha FROM v_latest_booking b
                              JOIN land_parcel p ON p.id = b.parcel_id
                              JOIN crop_booking_item i ON i.crop_booking_id = b.id
                              JOIN dict_crop c ON c.id = i.dict_crop_id
                              WHERE b.season_id = #$s AND p.village_id = ANY(#$vs) GROUP BY 1
                              UNION ALL
                              -- no booking, but the farmer answered on the phone: count the mapped area for that crop
                              SELECT farmer_verified_crop_code, sum(area_ha) FROM v_parcel_season_status
                              WHERE season_id = #$s AND village_id = ANY(#$vs) AND farmer_crop_code IS NULL
                                AND farmer_verified_crop_code IS NOT NULL GROUP BY 1),
                            farmer_sum AS (SELECT code, sum(ha) ha FROM farmer GROUP BY 1),
                            predicted AS (
                              SELECT predicted_crop_code code, sum(area_ha) ha FROM v_parcel_season_status
                              WHERE season_id = #$s AND village_id = ANY(#$vs) AND prediction_status_code = 'PREDICTED'
                              GROUP BY 1),
                            register AS (
                              SELECT register_crop_code code, sum(area_ha) ha FROM v_parcel_season_status
                              WHERE season_id = #$s AND village_id = ANY(#$vs) AND register_crop_code IS NOT NULL GROUP BY 1)
                            SELECT c.code, coalesce(f.ha, 0), coalesce(p.ha, 0), coalesce(r.ha, 0)
                            FROM dict_crop c
                            LEFT JOIN farmer_sum f ON f.code = c.code
                            LEFT JOIN predicted p ON p.code = c.code
                            LEFT JOIN register r ON r.code = c.code
                            WHERE coalesce(f.ha, p.ha, r.ha) IS NOT NULL
                            ORDER BY coalesce(r.ha, 0) + coalesce(p.ha, 0) + coalesce(f.ha, 0) DESC"""
                        .as[(String, BigDecimal, BigDecimal, BigDecimal)]
        } yield {
          val (total, area, demo, booked, predicted, illustrative, open) = totals
          DashboardSummary(
            totalParcels = total,
            totalAreaHa = area,
            demoParcels = demo,
            parcelsWithBooking = booked,
            parcelsWithPrediction = predicted,
            predictionStatus = predSt.map(CountByCode.apply.tupled).toList,
            registerStatus = regSt.map(CountByCode.apply.tupled).toList,
            openTasks = open,
            newStressAlerts = alerts,
            cropAreas = crops.map(CropArea.apply.tupled).toList,
            illustrativePredictions = illustrative,
          )
        })
      }
    }
}
