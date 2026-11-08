package com.sms.http.routes

import com.sms.api.data.entity.{ AddComment, AddProposal, AddRating, AddSchedulers, Comment, GetAllProposalReq, GetCommentReq, GetSchedulers, MeetingWithProposals, Proposal, ProposalReq, Rating, RatingReq, Schedulers, UpdateComment, UpdateProposal, UpdateRating, UpdateSchedulers }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.repository.{ MeetingsRepository, SessionRepository }
import com.sms.api.util.Permissions
import com.sms.http.Environment.AppEnv
import io.circe.syntax._
import com.sms.api.data.error.ClientError._
import sttp.tapir.generic.auto.schemaForCaseClass
import sttp.tapir.json.circe._
import sttp.tapir.ztapir._

object MeetingRoutes {

  def getSchedulers = {
    val route = "scheduler" / "get" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetSchedulers]])
      .out(jsonBody[SimpleResponse[Seq[Schedulers]]])
      .tag("Meetings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_SCHEDULER),
          ).mapToClientError *>
            MeetingsRepository.getAllSchedulers(req, session).mapToClientError,
      )
  }

  def addSchedulers = {
    val route = "scheduler" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddSchedulers]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Meetings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_CREATE_SCHEDULER),
          ).mapToClientError *>
            MeetingsRepository.addMeeting(req, session).mapToClientError,
      )
  }

  def updateSchedulers = {
    val route = "scheduler" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateSchedulers]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Meetings")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SCHEDULER),
          ).mapToClientError *>
            MeetingsRepository.updateMeeting(req, session).mapToClientError,
      )
  }

  def addProposal = {
    val route = "proposal" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddProposal]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Proposals")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SCHEDULER_PROPOSALS),
          ).mapToClientError *>
            MeetingsRepository.addProposal(req, session).mapToClientError,
      )
  }

  def updateProposal = {
    val route = "proposal" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateProposal]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Proposals")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_SCHEDULER_PROPOSALS),
          ).mapToClientError *>
            MeetingsRepository.updateProposal(req, session).mapToClientError,
      )
  }

  def getProposal = {
    val route = "proposal" / "get"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[ProposalReq]])
      .out(jsonBody[SimpleResponse[Seq[Proposal]]])
      .tag("Proposals")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_SCHEDULER_PROPOSALS),
          ).mapToClientError *>
            MeetingsRepository.proposals(req, session).mapToClientError,
      )
  }

  def addRatings = {
    val route = "proposal" / "ratings" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddRating]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Proposals")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_PROPOSALS_RATINGS),
          ).mapToClientError *>
            MeetingsRepository.addRating(req, session).mapToClientError,
      )
  }

  def updateRatings = {
    val route = "proposal" / "ratings" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateRating]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Proposals")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_PROPOSALS_RATINGS),
          ).mapToClientError *>
            MeetingsRepository.updateRating(req, session).mapToClientError,
      )
  }

  def getRatings = {
    val route = "proposal" / "ratings" / "get"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[RatingReq]])
      .out(jsonBody[SimpleResponse[Seq[Rating]]])
      .tag("Proposals")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_PROPOSALS_RATINGS),
          ).mapToClientError *>
            MeetingsRepository.ratings(req, session).mapToClientError,
      )
  }

  def addComments = {
    val route = "proposal" / "comments" / "add"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[AddComment]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Proposals")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_PROPOSALS_COMMENTS),
          ).mapToClientError *>
            MeetingsRepository.addComment(req, session).mapToClientError,
      )
  }

  def updateComments = {
    val route = "proposal" / "comments" / "update"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[UpdateComment]])
      .out(jsonBody[SimpleResponse[Boolean]])
      .tag("Proposals")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_EDIT_PROPOSALS_COMMENTS),
          ).mapToClientError *>
            MeetingsRepository.updateComment(req, session).mapToClientError,
      )
  }

  def getComments = {
    val route = "proposal" / "comments" / "get"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetCommentReq]])
      .out(jsonBody[SimpleResponse[Seq[Comment]]])
      .tag("Proposals")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(Permissions.WM_VIEW_PROPOSALS_COMMENTS),
          ).mapToClientError *>
            MeetingsRepository.comments(req, session).mapToClientError,
      )
  }

  def getProposalsAndDetails = {
    val route = "proposal" / "all"
    SessionRoutes.secureEndpoint
      .post
      .in(route)
      .in(jsonBody[SimpleRequest[GetAllProposalReq]])
      .out(jsonBody[SimpleResponse[MeetingWithProposals]])
      .tag("Proposals")
      .serverLogic(session =>
        req =>
          SessionRepository.checkPermissionWithCodes(
            session,
            route,
            List(
              Permissions.WM_VIEW_PROPOSALS_COMMENTS,
              Permissions.WM_VIEW_PROPOSALS_RATINGS,
              Permissions.WM_VIEW_SCHEDULER_PROPOSALS,
            ),
          ).mapToClientError *>
            MeetingsRepository.proposalsDetails(req, session).mapToClientError,
      )
  }

  lazy val routes: Seq[ZServerEndpoint[AppEnv, Any]] = List(
    getSchedulers.widen[AppEnv],
    addSchedulers.widen[AppEnv],
    updateSchedulers.widen[AppEnv],
    addProposal.widen[AppEnv],
    updateProposal.widen[AppEnv],
    getProposal.widen[AppEnv],
    addRatings.widen[AppEnv],
    updateRatings.widen[AppEnv],
    getRatings.widen[AppEnv],
    addComments.widen[AppEnv],
    updateComments.widen[AppEnv],
    getComments.widen[AppEnv],
    getProposalsAndDetails.widen[AppEnv],
  )

}
