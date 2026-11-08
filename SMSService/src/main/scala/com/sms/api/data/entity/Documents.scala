package com.sms.api.data.entity

import io.circe.generic.JsonCodec
import sttp.model.Part
import sttp.tapir.TapirFile

import java.time.LocalDateTime

case class DocumentUpload(
  active: Boolean,
  title: Option[String],
  fileName: Part[TapirFile],
  displayName: Option[String],
)

@JsonCodec case class DocumentDownloadResponse(
  fileBase64: Option[String],
  fileName: Option[String],
  fileMetaData: Option[String],
  fileChunkSize: Option[Int],
)

@JsonCodec case class DocumentDownload(
  fileId: java.util.UUID,
)

@JsonCodec case class DocumentEdit(
  fileId: java.util.UUID,
  displayName: String,
  title: String,
)

@JsonCodec case class DocumentDelete(
  fileId: java.util.UUID,
)

@JsonCodec case class ShareUsers(userId: java.util.UUID, access: String)

@JsonCodec case class DocumentShareReq(
  fileId: java.util.UUID,
  shareWith: List[ShareUsers],
)

@JsonCodec case class DocumentGetById(
  fileId: Option[java.util.UUID],
  ownerId: Option[java.util.UUID],
)

@JsonCodec case class DocumentGet(
  fileId: java.util.UUID,
  ownerId: java.util.UUID,
  status: Option[java.util.UUID] = None,
  active: Option[Boolean] = None,
  title: Option[String],
  fileName: Option[String],
  displayName: Option[String],
  createdAt: Option[LocalDateTime],
)
