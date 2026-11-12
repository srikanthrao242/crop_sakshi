package com.cropsakshi.api.services.repository

import com.cropsakshi.api.data.entity.*
import com.cropsakshi.api.data.error.CSError
import com.cropsakshi.api.services.persistence.Db
import com.cropsakshi.api.services.persistence.MyPostgresDriver.api.*
import com.cropsakshi.api.services.persistence.PlainSql.{ given, * }
import com.cropsakshi.config.AppConfig
import io.circe.Json
import io.circe.parser.parse
import io.circe.syntax.*
import zio.*

import java.net.URI
import java.net.http.{ HttpClient, HttpRequest, HttpResponse }
import java.time.Duration
import java.util.UUID
import scala.concurrent.ExecutionContext.Implicits.global

/** Lets officers start a satellite update or a training run from the web instead of the command line.
  *
  * browser --(session, permission)--> this backend --(X-ML-TOKEN)--> CropSakshiML service (`serve`, port 9200)
  *
  * The ML service does the work in a background thread and records it as a processing_job (shown on Processing jobs);
  * it signs in to this backend as `ml.operator`. Here we only check the caller's permission and area, record who asked
  * (audit ML_RUN_STARTED), and translate the service's answers into plain messages. One job at a time (service returns 409). */
trait MlServiceRepository {
  def status: Task[MlServiceStatus]
  def runSeason(session: CSSession, req: SeasonRunReq): Task[MlRun]
  def train(session: CSSession, req: TrainRunReq): Task[MlRun]
  def run(id: String): Task[MlRun]
}

object MlServiceRepository {
  val live: ZLayer[AppConfig & Db & ScopeRepository & AuditRepository, Nothing, MlServiceRepository] =
    ZLayer.fromFunction(MlServiceRepositoryImpl.apply)
}

final case class MlServiceRepositoryImpl(config: AppConfig, db: Db, scope: ScopeRepository, audit: AuditRepository) extends MlServiceRepository {
  private val http    = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build()
  private val base    = config.ml.url
  private val notUp   = s"The satellite/ML service is not running at $base. Start it with: python -m cropsakshi_ml serve"
  private val noToken = "CS_ML_SERVICE_TOKEN is not set on the backend, so it cannot call the satellite/ML service"

  private def call(method: String, path: String, body: Option[Json]): Task[(Int, Json)] =
    ZIO.attemptBlocking {
      val b = HttpRequest.newBuilder(URI.create(base + path)).timeout(Duration.ofSeconds(20)).header("Content-Type", "application/json")
      config.ml.token.foreach(t => b.header("X-ML-TOKEN", t))
      val req = body.fold(b.method(method, HttpRequest.BodyPublishers.noBody()))(j => b.method(method, HttpRequest.BodyPublishers.ofString(j.noSpaces)))
      val res = http.send(req.build(), HttpResponse.BodyHandlers.ofString())
      (res.statusCode(), parse(res.body()).getOrElse(Json.obj("detail" -> Json.fromString(res.body().take(300)))))
    }.catchSome { case _: java.net.ConnectException | _: java.net.http.HttpConnectTimeoutException => ZIO.fail(CSError.Conflict(notUp)) }

  private def detail(j: Json) = j.hcursor.get[String]("detail").getOrElse(j.noSpaces.take(300))

  private def toRun(j: Json): MlRun = {
    val c = j.hcursor
    MlRun(c.get[String]("id").getOrElse(""), c.get[String]("kind").getOrElse(""), c.get[String]("state").getOrElse(""),
      c.get[String]("startedAt").toOption, c.get[String]("finishedAt").toOption, c.get[String]("error").toOption, c.downField("result").focus)
  }

  private def start(path: String, body: Json): Task[MlRun] =
    ZIO.fail(CSError.Conflict(noToken)).when(config.ml.token.isEmpty) *>
      call("POST", path, Some(body)).flatMap {
        case (200, j) => ZIO.succeed(toRun(j))
        case (409, _) => ZIO.fail(CSError.Conflict("Another satellite or training job is still running. Wait for it to finish (see the list below)."))
        case (401, _) => ZIO.fail(CSError.Conflict("The satellite/ML service rejected the backend's token: CS_ML_SERVICE_TOKEN differs between the two"))
        case (503, j) => ZIO.fail(CSError.Conflict(s"The satellite/ML service is not configured: ${detail(j)}"))
        case (s, j)   => ZIO.fail(CSError.Validation(s"The satellite/ML service answered $s: ${detail(j)}"))
      }

  override def status: Task[MlServiceStatus] =
    if (config.ml.token.isEmpty) ZIO.succeed(MlServiceStatus(false, false, false, noToken))
    else
      call("GET", "/health", None).map { case (_, j) =>
        val busy = j.hcursor.get[Boolean]("busy").getOrElse(false)
        MlServiceStatus(true, true, busy, if (busy) "A job is running" else "Ready")
      }.catchAll(e => ZIO.succeed(MlServiceStatus(true, false, false, e.getMessage)))

  private def audited(session: CSSession, kind: String, params: Json)(run: MlRun): Task[MlRun] =
    db.run(audit.action(session, "ML_RUN_STARTED", "processing_job", None, Json.obj("kind" -> Json.fromString(kind),
      "runId" -> Json.fromString(run.id), "params" -> params))).as(run)

  override def runSeason(session: CSSession, r: SeasonRunReq): Task[MlRun] =
    for {
      season  <- db.run(sql"SELECT end_date < current_date FROM crop_season WHERE id = ${r.seasonId}".as[Boolean].headOption)
                   .someOrFail(CSError.NotFound("Season"))
      mine    <- scope.villageIds(session)
      _       <- ZIO.fail(CSError.OutOfScope("Village")).when(r.villageIds.exists(_.exists(v => !mine.contains(v))))
      // No villages given = every village in the caller's area that has mapped survey numbers.
      vids    <- r.villageIds.filter(_.nonEmpty).fold(
                   db.run(sql"""SELECT DISTINCT village_id FROM land_parcel WHERE active AND village_id = ANY(#${uuidArray(mine)})""".as[UUID]).map(_.toList),
                 )(ZIO.succeed(_))
      _       <- ZIO.fail(CSError.Validation("No mapped survey numbers in the chosen area")).when(vids.isEmpty)
      _       <- ZIO.fail(CSError.Validation(s"${vids.size} villages at once is too many for one run; pick a mandal or fewer villages (max 200)")).when(vids.size > 200)
      // A finished season gets imagery only (it's for training); predictions are for the running season.
      predict  = r.predict.getOrElse(!season)
      body     = Json.obj("seasonId" -> r.seasonId.toString.asJson, "villageIds" -> vids.map(_.toString).asJson,
                   "reprocess" -> r.reprocess.getOrElse(false).asJson, "ingest" -> true.asJson, "predict" -> predict.asJson)
      run     <- start("/runs/season", body).flatMap(audited(session, "season", body))
    } yield run

  override def train(session: CSSession, r: TrainRunReq): Task[MlRun] = {
    val body = Json.obj("seasonIds" -> r.seasonIds.filter(_.nonEmpty).map(_.map(_.toString)).asJson,
      "includeRecords" -> r.includeRecords.getOrElse(false).asJson, "includeFarmerConfirmed" -> r.includeFarmerConfirmed.getOrElse(false).asJson)
    start("/runs/train", body).flatMap(audited(session, "train", body))
  }

  override def run(id: String): Task[MlRun] =
    ZIO.fail(CSError.Validation("Bad run id")).unless(id.matches("^[0-9a-f-]{36}$")) *>
      call("GET", s"/runs/$id", None).flatMap {
        case (200, j) => ZIO.succeed(toRun(j))
        case (404, _) => ZIO.fail(CSError.NotFound("Run (the ML service may have restarted; see Processing jobs)"))
        case (s, j)   => ZIO.fail(CSError.Validation(s"The satellite/ML service answered $s: ${detail(j)}"))
      }
}
