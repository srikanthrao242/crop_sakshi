package com.sms.api.data.entity

import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper
import io.circe.generic.JsonCodec

import java.util.UUID
import java.time.LocalDateTime

@JsonCodec
case class AddSchedulers(
  title: String,
  description: Option[String] = None,
  createdBy: Option[UUID] = None,
  meetingTypeId: UUID,
  recurrenceRule: Option[String],
  recurrenceStart: Option[LocalDateTime] = None,
  recurrenceEnd: Option[LocalDateTime] = None,
  start: LocalDateTime,
  end: LocalDateTime,
  participants: List[UUID],
)

@JsonCodec
case class UpdateSchedulers(
  id: UUID,
  title: String,
  description: Option[String] = None,
  createdBy: Option[UUID] = None,
  meetingTypeId: UUID,
  recurrenceRule: Option[String],
  recurrenceStart: Option[LocalDateTime] = None,
  recurrenceEnd: Option[LocalDateTime] = None,
  start: LocalDateTime,
  end: LocalDateTime,
  participants: List[UUID],
)

@JsonCodec
case class GetSchedulers(
  userId: UUID,
  monthYear: Option[MonthYear],
)

@JsonCodec
case class Schedulers(
  id: Option[UUID] = None,
  title: Option[String] = None,
  description: Option[String] = None,
  start: Option[LocalDateTime] = None,
  end: Option[LocalDateTime] = None,
  recurrenceStart: Option[LocalDateTime] = None,
  recurrenceEnd: Option[LocalDateTime] = None,
  recurrenceRule: Option[String] = None,
  meetingType: Option[String] = None,
  meetingTypeId: Option[UUID] = None,
  participants: List[UUID] = List.empty,
)

object Schedulers {

  def applyRow(row: Tables.VSchedulersRow): Schedulers = Schedulers(
    id = row.meetingId,
    title = row.meetingName,
    description = row.meetingDescription,
    start = MiscHelper.timestampToLocalDateTime(row.meetingStart),
    end = MiscHelper.timestampToLocalDateTime(row.meetingEnd),
    recurrenceStart = MiscHelper.timestampToLocalDateTime(row.recurrenceStart),
    recurrenceEnd = MiscHelper.timestampToLocalDateTime(row.recurrenceEnd),
    recurrenceRule = row.recurrenceRule,
    meetingType = row.meetingType,
    meetingTypeId = row.meetingTypeId,
    participants = row.participants.flatMap(_.asArray.map(_.flatMap(js =>
      (js \\ "participant_id").headOption.flatMap(_.asString.map(UUID.fromString)),
    ).toList))
      .getOrElse(List.empty[UUID]),
  )

}

@JsonCodec
case class Proposal(
  id: UUID,
  meetingId: Option[UUID],
  title: String,
  description: Option[String],
  createdByUserName: String,
  createdBy: Option[UUID],
)

object Proposal {

  def applyRow(row: Tables.ProposalsRow, user: Option[Tables.VUserRow]): Proposal = Proposal(
    id = row.id,
    meetingId = row.meetingId,
    title = row.title,
    description = row.description,
    createdByUserName =
      s"${
          List(user.flatMap(_.firstName), user.flatMap(_.middleName), user.flatMap(_.lastName)).flatten match {
            case Nil => user.flatMap(_.username).getOrElse("")
            case l   => l.mkString(" ")
          }
        }",
    createdBy = row.createdBy,
  )
}

@JsonCodec
case class ProposalReq(
  meetingId: Option[UUID],
  id: Option[UUID],
)

@JsonCodec
case class GetAllProposalReq(
  meetingId: UUID,
)

@JsonCodec
case class AddProposal(
  meetingId: UUID,
  title: String,
  description: Option[String],
)

@JsonCodec
case class UpdateProposal(
  id: UUID,
  meetingId: UUID,
  title: String,
  description: Option[String],
)

@JsonCodec
case class Comment(
  id: UUID,
  proposalId: Option[UUID],
  content: String,
  commentedBy: Option[UUID],
  commentedUserName: String,
)

object Comment {

  def applyRow(row: Tables.ProposalsCommentsRow, user: Option[Tables.VUserRow]) = Comment(
    id = row.id,
    proposalId = row.proposalId,
    content = row.content,
    commentedBy = row.commentedBy,
    commentedUserName =
      s"${
          List(user.flatMap(_.firstName), user.flatMap(_.middleName), user.flatMap(_.lastName)).flatten match {
            case Nil => user.flatMap(_.username).getOrElse("")
            case l   => l.mkString(" ")
          }
        }",
  )
}

@JsonCodec
case class GetCommentReq(proposalId: Option[UUID], id: Option[UUID], commentedBy: Option[UUID])

@JsonCodec
case class AddComment(proposalId: UUID, content: String)

@JsonCodec
case class UpdateComment(id: UUID, content: String)

@JsonCodec
case class RatingReq(proposalId: Option[UUID], ratingId: Option[UUID], ratedBy: Option[UUID])

@JsonCodec
case class Rating(
  id: UUID,
  proposalId: Option[UUID],
  score: Int,
  ratedBy: Option[UUID],
  ratedUserName: String,
  createdAt: Option[LocalDateTime],
)

object Rating {

  def applyRow(row: Tables.ProposalsRatingsRow, user: Option[Tables.VUserRow]) = Rating(
    id = row.id,
    proposalId = row.proposalId,
    score = row.score.getOrElse(0),
    ratedBy = row.ratedBy,
    ratedUserName =
      s"${
          List(user.flatMap(_.firstName), user.flatMap(_.middleName), user.flatMap(_.lastName)).flatten match {
            case Nil => user.flatMap(_.username).getOrElse("")
            case l   => l.mkString(" ")
          }
        }",
    createdAt = MiscHelper.timestampToLocalDateTime(row.createdAt),
  )
}

@JsonCodec
case class AddRating(proposalId: UUID, score: Int)

@JsonCodec
case class UpdateRating(id: UUID, score: Int)

@JsonCodec
case class ProposalWithCommentsRatings(
  id: UUID,
  meetingId: Option[UUID],
  title: String,
  description: Option[String],
  createdByUserName: String,
  createdBy: Option[UUID],
  comments: List[Comment],
  ratings: List[Rating],
)

@JsonCodec
case class MeetingWithProposals(
  id: UUID,
  title: String,
  proposal: List[ProposalWithCommentsRatings],
)
