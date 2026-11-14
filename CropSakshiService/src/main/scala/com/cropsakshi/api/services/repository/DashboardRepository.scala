package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.table.Tables
import zio.*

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
        (Tables.Village.filter(_.id inSet mine) join Tables.Mandal on (_.mandalId === _.id))
          .filterOpt(req.districtId) { case ((_, m), d) => m.districtId === d }
          .filterOpt(req.mandalId) { case ((v, _), m) => v.mandalId === m }
          .filterOpt(req.villageId) { case ((v, _), id) => v.id === id }
          .map(_._1.id).result,
      ).map(_.toSet)

      narrow.flatMap { villages =>
        val st     = Tables.VParcelSeasonStatus.filter(r => r.seasonId === req.seasonId && r.villageId.inSet(villages))
        val parcel = Tables.LandParcel.filter(_.villageId inSet villages)
        def byCrop(q: Query[(Rep[Option[String]], Rep[Option[BigDecimal]]), (Option[String], Option[BigDecimal]), Seq]) =
          q.groupBy(_._1).map { case (code, g) => (code, g.map(_._2).sum) }.result
            .map(_.collect { case (Some(c), ha) => c -> ha.getOrElse(BigDecimal(0)) }.toMap)
        db.run(for {
          total        <- st.length.result
          area         <- st.map(_.areaHa).sum.result
          demo         <- st.filter(_.isDemo === true).length.result
          // a farmer "reported" by booking a crop OR by answering the satellite estimate on the phone
          booked       <- st.filter(r => r.farmerCropCode.isDefined || r.farmerVerifiedCropCode.isDefined).length.result
          predicted    <- st.filter(_.predictionStatusCode.isDefined).length.result
          illustrative <- st.filter(_.predictionIsIllustrative === true).length.result
          open         <- st.map(_.openTaskCount).sum.result
          predSt       <- st.groupBy(_.predictionStatusCode).map { case (c, g) => (c, g.length) }.result
          regSt        <- st.groupBy(_.registerStatus).map { case (c, g) => (c, g.length) }.result
          alerts       <- (for {
                            a  <- Tables.CropStressAlert if a.seasonId === req.seasonId
                            p  <- parcel if p.id === a.parcelId
                            as <- Tables.DictAlertStatus if as.id === a.dictAlertStatusId && as.code === "NEW"
                          } yield a.id).length.result
          booking      <- byCrop(for {
                            b <- Tables.VLatestBooking if b.seasonId === req.seasonId
                            p <- parcel if b.parcelId === p.id
                            i <- Tables.CropBookingItem if b.id === i.cropBookingId
                            c <- Tables.DictCrop if c.id === i.dictCropId
                          } yield (c.code.?, i.areaHa.?))
          // no booking, but the farmer answered on the phone: count the mapped area for that crop
          phone        <- byCrop(st.filter(r => r.farmerCropCode.isEmpty).map(r => (r.farmerVerifiedCropCode, r.areaHa)))
          predArea     <- byCrop(st.filter(_.predictionStatusCode === "PREDICTED").map(r => (r.predictedCropCode, r.areaHa)))
          register     <- byCrop(st.map(r => (r.registerCropCode, r.areaHa)))
        } yield {
          val zero  = BigDecimal(0)
          val codes = (booking.keySet ++ phone.keySet ++ predArea.keySet ++ register.keySet).toList
          val crops = codes.map { c =>
            CropArea(c, booking.getOrElse(c, zero) + phone.getOrElse(c, zero), predArea.getOrElse(c, zero), register.getOrElse(c, zero))
          }.sortBy(c => -(c.registerHa + c.predictedHa + c.farmerReportedHa))
          def counts(rows: Seq[(Option[String], Int)]) =
            rows.collect { case (Some(c), n) => CountByCode(c, n.toLong) }.sortBy(-_.count).toList
          DashboardSummary(
            totalParcels = total.toLong,
            totalAreaHa = area.getOrElse(zero),
            demoParcels = demo.toLong,
            parcelsWithBooking = booked.toLong,
            parcelsWithPrediction = predicted.toLong,
            predictionStatus = counts(predSt),
            registerStatus = counts(regSt),
            openTasks = open.getOrElse(0L),
            newStressAlerts = alerts.toLong,
            cropAreas = crops,
            illustrativePredictions = illustrative.toLong,
          )
        })
      }
    }
}
