package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.table.Tables
import com.cropsakshi.api.util.Time.*
import io.circe.Json
import io.circe.parser.parse
import zio.*

import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

trait ParcelRepository {
  def search(session: CSSession, q: ParcelSearch, f: ParcelFilter, limit: Int, offset: Int): Task[(List[ParcelSummary], Int)]
  def map(session: CSSession, req: ParcelMapReq): Task[Json]
  def detail(session: CSSession, req: ParcelSeasonReq): Task[ParcelDetail]
  def mine(session: CSSession, seasonId: UUID): Task[Json]
}

object ParcelRepository {

  /** Active survey numbers in the given villages, keyed for matching an uploaded file row: (village, SY, SUBDIVISION)
    * upper-cased and trimmed. area_ha is kept equal to ST_Area(geom::geography) / 10000 by the trg_land_parcel_area trigger. */
  def matchKeys(villageIds: Iterable[UUID]): DBIO[Map[(UUID, String, String), Seq[(UUID, String, String, UUID, Option[BigDecimal])]]] =
    Tables.LandParcel.filter(p => p.active && p.villageId.inSet(villageIds))
      .map(p => (p.villageId, p.surveyNumber, p.subdivision, p.id, p.areaHa)).result
      .map(_.map { case (v, sy, sub, id, area) => (v, sy.trim.toUpperCase, sub.trim.toUpperCase, id, area) }.groupBy(r => (r._1, r._2, r._3)))

  /** Active crops by every name a file may use for them: code, English and Telugu name (upper-cased). */
  val cropIdsByName: DBIO[Map[String, UUID]] =
    Tables.DictCrop.filter(_.active).map(c => (c.id, c.code, c.displayName, c.displayNameTe)).result
      .map(_.flatMap { case (id, code, en, te) => (List(code, en) ++ te.toList).map(_.trim.toUpperCase -> id) }.toMap)
  val live: ZLayer[Db & ScopeRepository & TaskRepository, Nothing, ParcelRepository] =
    ZLayer.fromFunction(ParcelRepositoryImpl.apply)

  def summary(s: Tables.VParcelSeasonStatusRow, p: Tables.VLandParcelRow): ParcelSummary =
    ParcelSummary(
      id = s.parcelId.get,
      villageId = s.villageId.get,
      villageName = p.villageName.getOrElse(""),
      villageNameTe = p.villageNameTe,
      surveyNumber = s.surveyNumber.getOrElse(""),
      subdivision = s.subdivision.getOrElse(""),
      areaHa = s.areaHa,
      isDemo = s.isDemo.getOrElse(false),
      farmerCropCode = s.farmerCropCode,
      farmerCropCodes = s.farmerCropCodes,
      predictedCropCode = s.predictedCropCode,
      predictedConfidence = s.predictedConfidence,
      predictionStatusCode = s.predictionStatusCode,
      predictionIsIllustrative = s.predictionIsIllustrative,
      farmerVerifiedCropCode = s.farmerVerifiedCropCode,
      officerCropCode = s.officerCropCode,
      registerCropCode = s.registerCropCode,
      registerStatus = s.registerStatus.getOrElse("NO_DATA"),
      openTaskCount = s.openTaskCount.getOrElse(0L),
      centroidLat = p.centroidLat,
      centroidLon = p.centroidLon,
    )
}

final case class ParcelRepositoryImpl(db: Db, scope: ScopeRepository, tasks: TaskRepository) extends ParcelRepository {

  private def statusQuery(seasonId: UUID) =
    for {
      s <- Tables.VParcelSeasonStatus if s.seasonId === seasonId
      p <- Tables.VLandParcel if p.id === s.parcelId
    } yield (s, p)

  override def search(session: CSSession, q: ParcelSearch, f: ParcelFilter, limit: Int, offset: Int): Task[(List[ParcelSummary], Int)] =
    scope.villageIds(session).flatMap { villages =>
      val query = statusQuery(q.seasonId)
        .filter(_._1.villageId inSet villages)
        .filterOpt(q.villageId)(_._1.villageId === _)
        .filterOpt(q.mandalId)(_._1.mandalId === _)
        .filterOpt(q.surveyNumber.map(_.trim).filter(_.nonEmpty))((r, sn) => r._1.surveyNumber.like(s"$sn%"))
        .filterOpt(f.registerStatus)(_._1.registerStatus === _)
        .filterOpt(f.predictionStatusCode)(_._1.predictionStatusCode === _)
        .filterOpt(f.cropCode)((r, c) => r._1.registerCropCode === c || r._1.predictedCropCode === c || r._1.farmerCropCode === c)
      db.run(for {
        rows  <- query.sortBy(r => (r._2.villageName, r._1.surveyNumber, r._1.subdivision)).drop(offset).take(limit).result
        count <- query.length.result
      } yield (rows.map(ParcelRepository.summary.tupled).toList, count))
    }

  private def featureCollection(rows: Seq[(Tables.VParcelSeasonStatusRow, Tables.VLandParcelRow)]): Json = {
    import io.circe.syntax.*
    import io.circe.generic.auto.*
    Json.obj(
      "type"     -> Json.fromString("FeatureCollection"),
      "features" -> Json.fromValues(rows.flatMap { case (s, p) =>
        p.geojson.flatMap(g => parse(g).toOption).map { geometry =>
          Json.obj(
            "type"       -> Json.fromString("Feature"),
            "id"         -> Json.fromString(s.parcelId.get.toString),
            "geometry"   -> geometry,
            "properties" -> ParcelRepository.summary(s, p).asJson,
          )
        }
      }),
    )
  }

  override def map(session: CSSession, req: ParcelMapReq): Task[Json] =
    scope.requireVillageAccess(session, req.villageId) *>
      db.run(statusQuery(req.seasonId).filter(_._1.villageId === req.villageId).result).map(featureCollection)

  override def mine(session: CSSession, seasonId: UUID): Task[Json] =
    for {
      farmerId <- ZIO.fromOption(session.farmerId).orElseFail(CSError.Forbidden("Only farmers have linked parcels"))
      ids      <- scope.farmerParcelIds(farmerId)
      rows     <- db.run(statusQuery(seasonId).filter(_._1.parcelId inSet ids).result)
    } yield featureCollection(rows)

  private def maskPhone(p: Option[String]) = p.map(n => n.take(5) + "*****" + n.takeRight(2))

  override def detail(session: CSSession, req: ParcelSeasonReq): Task[ParcelDetail] =
    for {
      _      <- scope.requireParcelAccess(session, req.parcelId)
      base   <- db.run(statusQuery(req.seasonId).filter(_._1.parcelId === req.parcelId).result.headOption)
                  .someOrFail(CSError.NotFound("Parcel"))
      (s, p)  = base
      data   <- db.run(for {
                  farmers  <- (for {
                                l  <- Tables.FarmerLandLink if l.parcelId === req.parcelId && l.validTo.isEmpty
                                f  <- Tables.Farmer if f.id === l.farmerId
                                pr <- Tables.Person if pr.id === f.personId
                                ls <- Tables.DictLinkSource if ls.id === l.dictLinkSourceId
                              } yield (f.id, pr.fullName, pr.fullNameTe, pr.phone, ls.code, l.shareFraction)).result
                  bookings <- Tables.CropBooking.filter(b => b.parcelId === req.parcelId && b.seasonId === req.seasonId)
                                .joinLeft(Tables.VUser).on(_.reportedBy === _.id)
                                .joinLeft(Tables.DictIrrigation).on(_._1.dictIrrigationId === _.id)
                                .sortBy(_._1._1.createdAt.desc).result
                  items    <- (for {
                                i <- Tables.CropBookingItem if i.cropBookingId inSet bookings.map(_._1._1.id)
                                c <- Tables.DictCrop if c.id === i.dictCropId
                              } yield (i.cropBookingId, c.code, i.areaHa, i.isIntercrop)).result
                  preds    <- (for {
                                cp <- Tables.CropPrediction if cp.parcelId === req.parcelId && cp.seasonId === req.seasonId
                                st <- Tables.DictPredictionStatus if st.id === cp.dictPredictionStatusId
                                mv <- Tables.ModelVersion if mv.id === cp.modelVersionId
                              } yield (cp, st.code, mv)).joinLeft(Tables.DictCrop).on(_._1.dictCropId === _.id)
                                .sortBy(r => (r._1._1.evidenceCutoff.desc, r._1._1.createdAt.desc)).result // same order as v_latest_prediction
                  verifs   <- (for {
                                v  <- Tables.CropVerification if v.parcelId === req.parcelId && v.seasonId === req.seasonId
                                es <- Tables.DictEvidenceSource if es.id === v.dictEvidenceSourceId
                                dd <- Tables.DictVerificationDecision if dd.id === v.dictVerificationDecisionId
                                c  <- Tables.DictCrop if c.id === v.dictCropId
                              } yield (v, es.code, dd.code, c.code, v.location.y, v.location.x))
                                .joinLeft(Tables.VUser).on(_._1.verifiedBy === _.id)
                                .sortBy(_._1._1.createdAt.desc).result
                } yield (farmers, bookings, items, preds, verifs))
      (farmers, bookings, items, preds, verifs) = data
      tenure   <- db.run(
                    (Tables.FarmerLandLink.filter(l => l.parcelId === req.parcelId && l.validTo.isEmpty)
                      joinLeft Tables.DictTenure on (_.dictTenureId === _.id))
                      .map { case (l, t) => (l.farmerId, t.map(_.code)) }.result,
                  ).map(_.toMap)
      names    <- db.run(
                    (for {
                      f <- Tables.Farmer
                      if f.id in Tables.CropBooking.filter(b => b.parcelId === req.parcelId && b.seasonId === req.seasonId).map(_.farmerId)
                      p <- Tables.Person if p.id === f.personId
                    } yield (f.id, p.fullName)).result,
                  ).map(_.toMap)
      taskList <- tasks.forParcel(req.parcelId, req.seasonId)
      alerts   <- tasks.stressForParcel(req.parcelId, req.seasonId)
      sourceCode <- ZIO.succeed(p.sourceCode.getOrElse(""))
    } yield ParcelDetail(
      summary = ParcelRepository.summary(s, p),
      sourceCode = sourceCode,
      geometryStatusCode = p.geometryStatusCode.getOrElse(""),
      geojson = p.geojson.flatMap(g => parse(g).toOption),
      farmers = farmers.map { case (id, name, nameTe, phone, src, share) =>
        ParcelFarmer(id, name, nameTe, if (session.isFarmer) phone else maskPhone(phone), src, share, tenure.get(id).flatten)
      }.toList,
      bookings = bookings.map { case ((b, u), irr) =>
        BookingDto(
          b.id, b.parcelId, b.seasonId, b.reportedBy, u.flatMap(_.fullName), b.farmerId, b.farmerId.flatMap(names.get),
          b.sowingDate.map(_.toLocalDate), irr.map(_.code), b.notes, b.supersededBy.isDefined,
          items.filter(_._1 == b.id).map { case (_, c, a, ic) => BookingItemDto(c, a, ic) }.toList,
          b.createdAt.instant,
        )
      }.toList,
      predictions = preds.map { case ((cp, st, mv), crop) =>
        PredictionDto(
          cp.id, crop.map(_.code), cp.confidence, cp.probabilities, st, cp.statusReason, cp.evidenceCutoff.toLocalDate,
          cp.observationCount, cp.validPixelCount, cp.isIllustrative, mv.name, mv.version, mv.isExperimental, cp.createdAt.instant,
        )
      }.toList,
      verifications = verifs.map { case ((v, src, dec, crop, lat, lon), u) =>
        VerificationDto(
          v.id, src, dec, crop, v.sownAreaHa, v.verifiedBy, u.flatMap(_.fullName), v.notes, lat.map(_.toDouble), lon.map(_.toDouble), v.gpsAccuracyM,
          v.capturedAt.map(_.instant), v.uploadedAt.instant, v.taskId,
        )
      }.toList,
      tasks = taskList,
      stressAlerts = alerts,
    )
}
