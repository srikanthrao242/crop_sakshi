package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddComment, AddProposal, AddRating, AddSchedulers, Comment, GetAllProposalReq, GetCommentReq, GetSchedulers, MeetingWithProposals, Proposal, ProposalReq, ProposalWithCommentsRatings, Rating, RatingReq, SMSSession, Schedulers, UpdateComment, UpdateProposal, UpdateRating, UpdateSchedulers }
import com.sms.api.data.error.SMSError.{ DatabaseSMSError, ProposalError, RatingsError, SchedulerError }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.MeetingsRepository.MeetingsService
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper.{ getDbsCoreSMS, sqlTimestampNow }
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio.{ Task, ULayer, ZIO, ZLayer }
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.util.{ Constants, MiscHelper }

import scala.concurrent.ExecutionContext

@accessible
object MeetingsRepository {

  type MeetingsService = Service

  trait Service {

    def addMeeting(
      meeting: SimpleRequest[AddSchedulers],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateMeeting(
      meeting: SimpleRequest[UpdateSchedulers],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def getAllSchedulers(
      meeting: SimpleRequest[GetSchedulers],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Schedulers]]]

    def addProposal(
      proposal: SimpleRequest[AddProposal],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateProposal(
      proposal: SimpleRequest[UpdateProposal],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def addRating(
      rating: SimpleRequest[AddRating],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateRating(
      rating: SimpleRequest[UpdateRating],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def ratings(
      rating: SimpleRequest[RatingReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Rating]]]

    def addComment(
      req: SimpleRequest[AddComment],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateComment(
      rating: SimpleRequest[UpdateComment],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def comments(
      rating: SimpleRequest[GetCommentReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Comment]]]

    def proposals(
      rating: SimpleRequest[ProposalReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[Proposal]]]

    def proposalsDetails(
      req: SimpleRequest[GetAllProposalReq],
      session: SMSSession,
    ): Task[SimpleResponse[MeetingWithProposals]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, MeetingsService] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield MeetingsRepositoryImpl(provider, database._1, config)
    }

}

case class MeetingsRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends MeetingsService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  def addProposal(
    proposal: SimpleRequest[AddProposal],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = proposal.payload
    val row     = Tables.ProposalsRow(
      id = MiscHelper.randomUUID,
      meetingId = Some(payload.meetingId),
      title = payload.title,
      createdBy = Some(session.userRoleId),
      description = payload.description,
      createdDate = MiscHelper.sqlTimestampNow(),
    )
    ZIO.fromDBIO(session, Tables.Proposals += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case i if i >= 1 => ZIO.succeed(SimpleResponse(true, "Record updated successfully"))
        case _           => ZIO.fail(ProposalError())
      }
  }

  def updateProposal(
    proposal: SimpleRequest[UpdateProposal],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      Tables.Proposals.filter(_.id === proposal.payload.id)
        .map(v => (v.title, v.description))
        .update((proposal.payload.title, proposal.payload.description)),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case i if i >= 1 => ZIO.succeed(SimpleResponse(true, "Record updated successfully"))
        case _           => ZIO.fail(ProposalError())
      }
  }

  // Add a rating (score) for a proposal (agree/disagree)
  def addRating(
    rating: SimpleRequest[AddRating],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = rating.payload
    val row     = Tables.ProposalsRatingsRow(
      id = MiscHelper.randomUUID,
      proposalId = Some(payload.proposalId),
      score = Some(payload.score),
      ratedBy = Some(session.userRoleId),
      createdAt = Some(MiscHelper.sqlTimestampNow()),
    )
    ZIO.fromDBIO(session, Tables.ProposalsRatings += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case i if i >= 1 => ZIO.succeed(SimpleResponse(true, "Record updated successfully"))
        case _           => ZIO.fail(RatingsError())
      }
  }

  def updateRating(
    rating: SimpleRequest[UpdateRating],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = rating.payload
    ZIO.fromDBIO(
      session,
      Tables.ProposalsRatings.filter(_.id === payload.id)
        .map(_.score).update(Some(payload.score)),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case i if i >= 1 => ZIO.succeed(SimpleResponse(true, "Record updated successfully"))
        case _           => ZIO.fail(RatingsError())
      }
  }

  def ratings(
    rating: SimpleRequest[RatingReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Rating]]] = {
    val ratings = ZIO.fromDBIO(
      session,
      Tables.ProposalsRatings
        .filterOpt(rating.payload.ratingId)((f, v) => f.id === v)
        .filterOpt(rating.payload.proposalId)((f, v) => f.proposalId === v)
        .filterOpt(rating.payload.ratedBy)((f, v) => f.ratedBy === v)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

    for {
      rat: Seq[Tables.ProposalsRatingsRow] <- ratings
      users                                <-
        ZIO.fromMaster(Tables.VUser.filter(_.userRoleId.inSet(rat.flatMap(_.ratedBy))).result)
          .provideLayer(dbLayer)
          .mapError(err => DatabaseSMSError(err.getMessage))
    } yield {
      SimpleResponse(rat.map(v =>
        Rating.applyRow(v, users.find(_.userRoleId == v.ratedBy)),
      ))
    }
  }

  override def addMeeting(
    meeting: SimpleRequest[AddSchedulers],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = meeting.payload
    val row     = Tables.SchedulersRow(
      id = MiscHelper.randomUUID,
      name = payload.title,
      description = payload.description,
      createdBy = Some(payload.createdBy.getOrElse(session.userRoleId)),
      meetingTypeId = payload.meetingTypeId,
      recurrenceRule = payload.recurrenceRule.getOrElse(""),
      recurrenceStart = MiscHelper.localDateTimeToTimeStamp(payload.recurrenceStart),
      recurrenceEnd = MiscHelper.localDateTimeToTimeStamp(payload.recurrenceEnd),
      startDateTime = MiscHelper.localDateTimeToTimeStamp(payload.start),
      endDateTime = MiscHelper.localDateTimeToTimeStamp(payload.end),
      createdDate = MiscHelper.sqlTimestampNow(),
    )

    val participantsRow = (session.userRoleId :: payload.participants).distinct.map(v =>
      Tables.ParticipantsRow(
        id = MiscHelper.randomUUID,
        meetingId = Some(row.id),
        userId = Some(v),
        dictMeetingParticipantRoleId = if (v == session.userRoleId) {
          Constants.ORG_PARTICIPANT_ROLE_ID
        } else { Constants.ATTENDEE_PARTICIPANT_ROLE_ID },
        dictParticipantJoinStatusId = Constants.PARTICIPANT_JOIN_STATUS,
        joinedAt = None,
        createdDate = Some(MiscHelper.sqlTimestampNow()),
      ),
    )

    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          add <- Tables.Schedulers += row
          _   <- Tables.Participants ++= participantsRow
        } yield add).transactionally
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case i if i >= 1 => ZIO.succeed(SimpleResponse(true, "Record updated successfully"))
        case _           => ZIO.fail(SchedulerError())
      }
  }

  override def getAllSchedulers(
    meeting: SimpleRequest[GetSchedulers],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Schedulers]]] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          meetings <-
            Tables.Participants.filter(v =>
              v.userId === meeting.payload.userId,
            ).join(Tables.VSchedulers
              .filterOpt(meeting.payload.monthYear.map(_.month))((e, f) =>
                MiscHelper.extractOptMonth(profile)(e.meetingStart) === f,
              )
              .filterOpt(meeting.payload.monthYear.map(_.year))((e, f) =>
                MiscHelper.extractOptYear(profile)(e.meetingStart) === f,
              ))
              .on {
                case (p, vs) => p.meetingId === vs.meetingId
              }.result
        } yield meetings.map(_._2)
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap(v => ZIO.succeed(SimpleResponse(v.map(Schedulers.applyRow))))
  }

  override def updateMeeting(
    meeting: SimpleRequest[UpdateSchedulers],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload         = meeting.payload
    val participantsRow = (session.userRoleId :: payload.participants).distinct.map(v =>
      Tables.ParticipantsRow(
        id = MiscHelper.randomUUID,
        meetingId = Some(payload.id),
        userId = Some(v),
        dictMeetingParticipantRoleId = if (v == session.userRoleId) {
          Constants.ORG_PARTICIPANT_ROLE_ID
        } else { Constants.ATTENDEE_PARTICIPANT_ROLE_ID },
        dictParticipantJoinStatusId = Constants.PARTICIPANT_JOIN_STATUS,
        joinedAt = None,
        createdDate = Some(MiscHelper.sqlTimestampNow()),
      ),
    )
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          meeting <- Tables.Schedulers.filter(_.id === meeting.payload.id)
                       .map(v =>
                         (
                           v.meetingTypeId,
                           v.description,
                           v.recurrenceRule,
                           v.recurrenceStart,
                           v.recurrenceEnd,
                           v.startDateTime,
                           v.endDateTime,
                           v.name,
                         ),
                       )
                       .update((
                         payload.meetingTypeId,
                         payload.description,
                         payload.recurrenceRule.getOrElse(""),
                         MiscHelper.localDateTimeToTimeStamp(payload.recurrenceStart),
                         MiscHelper.localDateTimeToTimeStamp(payload.recurrenceEnd),
                         MiscHelper.localDateTimeToTimeStamp(payload.start),
                         MiscHelper.localDateTimeToTimeStamp(payload.end),
                         payload.title,
                       ))
          _       <- Tables.Participants.filter(_.meetingId === payload.id).delete
          _       <- Tables.Participants ++= participantsRow
        } yield meeting).transactionally
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case i if i >= 1 => ZIO.succeed(SimpleResponse(true, "Record updated successfully"))
        case _           => ZIO.fail(SchedulerError())
      }
  }

  override def proposals(
    rating: SimpleRequest[ProposalReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Proposal]]] = {
    val ratings = ZIO.fromDBIO(
      session,
      Tables.Proposals
        .filterOpt(rating.payload.id)((f, v) => f.id === v)
        .filterOpt(rating.payload.meetingId)((f, v) => f.meetingId === v)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

    for {
      rat: Seq[Tables.ProposalsRow] <- ratings
      users                         <-
        ZIO.fromMaster(Tables.VUser.filter(_.userRoleId.inSet(rat.flatMap(_.createdBy))).result)
          .provideLayer(dbLayer)
          .mapError(err => DatabaseSMSError(err.getMessage))
    } yield {
      SimpleResponse(rat.map(v =>
        Proposal.applyRow(v, users.find(_.userRoleId == v.createdBy)),
      ))
    }
  }

  override def addComment(
    req: SimpleRequest[AddComment],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val payload = req.payload
    val row     = Tables.ProposalsCommentsRow(
      id = MiscHelper.randomUUID,
      proposalId = Some(payload.proposalId),
      content = payload.content,
      commentedBy = Some(session.userRoleId),
      createdAt = Some(MiscHelper.sqlTimestampNow()),
    )

    ZIO.fromDBIO(session, Tables.ProposalsComments += row)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case i if i >= 1 => ZIO.succeed(SimpleResponse(true, "Record created successfully"))
        case _           => ZIO.fail(SchedulerError())
      }

  }

  override def updateComment(
    req: SimpleRequest[UpdateComment],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      Tables.ProposalsComments.filter(_.id === req.payload.id).map(_.content).update(
        req.payload.content,
      ),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case i if i >= 1 => ZIO.succeed(SimpleResponse(true, "Record updated successfully"))
        case _           => ZIO.fail(SchedulerError())
      }
  }

  override def comments(
    req: SimpleRequest[GetCommentReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[Comment]]] = {
    val commentsData = ZIO.fromDBIO(
      session,
      Tables.ProposalsComments
        .filterOpt(req.payload.id)((f, v) => f.id === v)
        .filterOpt(req.payload.proposalId)((f, v) => f.proposalId === v)
        .filterOpt(req.payload.commentedBy)((f, v) => f.commentedBy === v)
        .result,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

    for {
      comm: Seq[Tables.ProposalsCommentsRow] <- commentsData
      users                                  <-
        ZIO.fromMaster(Tables.VUser.filter(_.userRoleId.inSet(comm.flatMap(_.commentedBy))).result)
          .provideLayer(dbLayer)
          .mapError(err => DatabaseSMSError(err.getMessage))
    } yield {
      SimpleResponse(comm.map(v =>
        Comment.applyRow(v, users.find(_.userRoleId == v.commentedBy)),
      ))
    }

  }

  override def proposalsDetails(
    req: SimpleRequest[GetAllProposalReq],
    session: SMSSession,
  ): Task[SimpleResponse[MeetingWithProposals]] = {
    val scheduler =
      ZIO.fromDBIO(session, Tables.Schedulers.filter(_.id === req.payload.meetingId).result)
        .provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))

    for {
      schedule             <- scheduler
      meeting               = schedule.headOption.getOrElse(throw SchedulerError())
      proposalList         <-
        ZIO.foreach(schedule.map(_.id)) { id =>
          proposals(
            SimpleRequest(ProposalReq(meetingId = Some(id), id = None)),
            session,
          )
        }.map(_.flatMap(_.payload))
      proposalsWithDetails <- ZIO.foreach(proposalList) { proposal =>
                                for {
                                  commentList <- comments(
                                                   SimpleRequest(GetCommentReq(
                                                     proposalId = Some(proposal.id),
                                                     id = None,
                                                     commentedBy = None,
                                                   )),
                                                   session,
                                                 )
                                                   .map(_.payload)
                                  ratingList  <- ratings(
                                                   SimpleRequest(RatingReq(
                                                     proposalId = Some(proposal.id),
                                                     ratingId = None,
                                                     ratedBy = None,
                                                   )),
                                                   session,
                                                 )
                                                   .map(_.payload)
                                } yield ProposalWithCommentsRatings(
                                  id = proposal.id,
                                  meetingId = proposal.meetingId,
                                  title = proposal.title,
                                  createdBy =
                                    proposal.createdBy, // Map user ID to string; adjust if username is required
                                  description = proposal.description,
                                  createdByUserName = proposal.createdByUserName,
                                  comments = commentList.toList,
                                  ratings = ratingList.toList,
                                )
                              }
    } yield SimpleResponse(
      MeetingWithProposals(
        id = meeting.id,
        title = meeting.name,
        proposal = proposalsWithDetails.toList,
      ),
    )
  }
}
