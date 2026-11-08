package com.sms.api.services.repository

import com.sms.api.data.entity.{ DocumentDelete, DocumentDownload, DocumentDownloadResponse, DocumentEdit, DocumentGet, DocumentGetById, DocumentShareReq, DocumentUpload, SMSSession }
import com.sms.api.data.error.SMSError.{ DatabaseSMSError, FileAccessDenied, FileNotFoundError, FileStatusNotFound }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.DocumentRepository.DocumentService
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import sttp.model.Part
import sttp.tapir.TapirFile
import zio._
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.util.{ Constants, MiscHelper }

import java.nio.ByteBuffer
import java.nio.file.Files
import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object DocumentRepository {

  type DocumentService = Service

  trait Service {

    def createDocument(
      req: DocumentUpload,
      session: SMSSession,
    ): Task[SimpleResponse[Seq[DocumentGet]]]

    def downloadDocument(
      req: SimpleRequest[DocumentDownload],
      session: SMSSession,
    ): Task[SimpleResponse[DocumentDownloadResponse]]

    def editDocument(
      req: SimpleRequest[DocumentEdit],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def shareDocument(
      req: SimpleRequest[DocumentShareReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def deleteDocument(
      req: SimpleRequest[DocumentDelete],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def getDocuments(
      req: SimpleRequest[DocumentGetById],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[DocumentGet]]]

  }

  val make: ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, Service] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield DocumentRepositoryImpl(provider, database._1, config)
    }

}

case class DocumentRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends DocumentService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  def getDocuments(
    req: SimpleRequest[DocumentGetById],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[DocumentGet]]] = {
    ZIO.fromDBIO(
      session,
      Tables.Files.filter(_.active)
        .join(Tables.FilePermissions)
        .on {
          case (files, permissions) => files.fileId === permissions.fileId
        }
        .filterOpt(req.payload.fileId) {
          case ((f, _), id) => f.fileId === id
        }
        .filterOpt(req.payload.ownerId) {
          case ((_, p), id) => p.userId === id
        }.map(_._1)
        .distinctOn(_.fileId)
        .result,
    )
      .provideLayer(dbLayer).mapBoth(
        err => DatabaseSMSError(err.getMessage),
        {
          v =>
            {
              SimpleResponse(
                v.map(doc => {
                  DocumentGet(
                    fileId = doc.fileId,
                    ownerId = doc.ownerId,
                    status = Some(doc.status),
                    active = Some(doc.active),
                    title = Some(doc.title),
                    fileName = Some(doc.fileName),
                    displayName = Some(doc.displayname),
                    createdAt = MiscHelper.timestampToLocalDateTime(doc.createdAt),
                  )
                }),
              )
            }
        },
      )
  }

  private def getStatusByCode(code: String, session: SMSSession) =
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        for {
          statusOpt <- Tables.DictDocumentStatusType.filter(_.code === code).result.headOption
        } yield statusOpt.getOrElse(throw FileStatusNotFound())
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  override def createDocument(
    req: DocumentUpload,
    session: SMSSession,
  ): Task[SimpleResponse[Seq[DocumentGet]]] = {
    for {
      // Convert file to Path and read its contents
      file      <- ZIO.attempt(req.fileName)
      filePath  <- ZIO.attempt(file.body.toPath.toFile.toPath)
      fileBytes <- ZIO.attempt(Files.readAllBytes(filePath))
      fileName  <- ZIO.attempt(filePath.getFileName.toFile.getName)
      status    <- getStatusByCode(Constants.WM_DOC_COMPLETED, session)

      // Generate a new file ID
      fileId <- ZIO.attempt(UUID.randomUUID())

      // Calculate total chunks
      chunkSize   = 1 * 1024 * 1024 // 1MB chunks
      totalChunks = Math.ceil(fileBytes.length.toDouble / chunkSize).toInt

      // Prepare rows for insertion
      filesRow           = Tables.FilesRow(
                             fileId = fileId,
                             fileName = fileName,
                             displayname = req.displayName.getOrElse(fileName),
                             title = req.title.getOrElse(fileName),
                             active = req.active,
                             status = status.id,
                             ownerId = session.userRoleId,
                             totalChunks = totalChunks,
                             createdAt = Some(MiscHelper.sqlTimestampNow()),
                           )
      filePermissionsRow = Tables.FilePermissionsRow(
                             permissionId = MiscHelper.randomUUID,
                             fileId = fileId,
                             userId = session.userRoleId,
                             accessLevel = "read_write",
                           )

      fileChunksRows = (0 until totalChunks).map { chunkNumber =>
                         val chunkStart = chunkNumber * chunkSize
                         val chunkEnd   = Math.min(chunkStart + chunkSize, fileBytes.length)
                         val chunkData  = fileBytes.slice(chunkStart, chunkEnd)

                         Tables.FileChunksRow(
                           chunkId = UUID.randomUUID(),
                           fileId = fileId,
                           chunkNumber = chunkNumber,
                           chunkData = chunkData,
                         )
                       }

      // Bundle operations in a transaction
      _             <- ZIO.fromDBIO(
                         session, {
                           (Tables.Files += filesRow) andThen
                           (Tables.FileChunks ++= fileChunksRows) andThen
                           (Tables.FilePermissions += filePermissionsRow)
                         }.transactionally,
                       ).provideLayer(dbLayer)
                         .mapError(err => DatabaseSMSError(err.getMessage))
      res           <- getDocuments(
                         SimpleRequest(DocumentGetById(fileId = None, ownerId = Some(session.userRoleId))),
                         session,
                       )
    } yield res
  }

  override def downloadDocument(
    req: SimpleRequest[DocumentDownload],
    session: SMSSession,
  ): Task[SimpleResponse[DocumentDownloadResponse]] = {
    for {
      // Retrieve file metadata from the database
      file        <- ZIO.fromDBIO(
                       session,
                       Tables.Files.filter(_.fileId === req.payload.fileId).result.headOption,
                     )
                       .provideLayer(dbLayer)
                       .mapError(err => DatabaseSMSError(err.getMessage))
                       .flatMap {
                         case Some(file) => ZIO.succeed(file)
                         case None       => ZIO.fail(FileNotFoundError())
                       }

      // Check if the session user has access
      _           <- ZIO.fromDBIO(
                       session,
                       Tables.FilePermissions.filter(fp =>
                         fp.fileId === req.payload.fileId && fp.userId === session.userRoleId,
                       ).exists.result,
                     )
                       .provideLayer(dbLayer)
                       .mapError(err => DatabaseSMSError(err.getMessage))
                       .flatMap(ZIO.fail(FileAccessDenied()).unless(_))

      // Retrieve file chunks
      chunks      <- ZIO.fromDBIO(
                       session,
                       Tables.FileChunks.filter(_.fileId === file.fileId).sortBy(_.chunkNumber).result,
                     )
                       .provideLayer(dbLayer)
                       .mapError(err => DatabaseSMSError(err.getMessage))

      // Reconstruct file content
      fileContent <- ZIO.attempt(chunks.flatMap(_.chunkData).toArray)

      // Encode file content to Base64
      fileBase64 <- ZIO.attempt(java.util.Base64.getEncoder.encodeToString(fileContent))

    } yield SimpleResponse(
      DocumentDownloadResponse(
        fileBase64 = Some(fileBase64),
        fileName = Some(file.fileName),
        fileMetaData =
          Some(s"Owner: ${file.ownerId}, CreatedAt: ${file.createdAt.getOrElse("Unknown")}"),
        fileChunkSize = Some(file.totalChunks),
      ),
    )
  }

  override def editDocument(
    req: SimpleRequest[DocumentEdit],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      Tables.Files.filter(_.fileId === req.payload.fileId)
        .map(v => (v.title, v.displayname))
        .update((req.payload.title, req.payload.displayName)),
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows updated Successfully"))
        case _           => ZIO.fail(FileNotFoundError())
      }
  }

  override def deleteDocument(
    req: SimpleRequest[DocumentDelete],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          files  <- Tables.Files
                      .join(Tables.FilePermissions)
                      .on {
                        case (files, permissions) =>
                          files.fileId === permissions.fileId && files.fileId === req.payload.fileId && permissions.accessLevel.inSet(
                            List("write", "read_write"),
                          )
                      }.map(_._1).result
          delete <- Tables.Files.filter(_.fileId.inSet(files.map(_.fileId))).delete
        } yield delete).transactionally
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows updated Successfully"))
        case _           => ZIO.fail(FileNotFoundError())
      }
  }

  override def shareDocument(
    req: SimpleRequest[DocumentShareReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val fileId = req.payload.fileId
    val rows   = req.payload.shareWith.map(users => {
      Tables.FilePermissionsRow(
        permissionId = MiscHelper.randomUUID,
        fileId = fileId,
        userId = users.userId,
        accessLevel = users.access,
      )
    })
    ZIO.fromDBIO(
      session,
      { implicit ec: ExecutionContext =>
        (for {
          owner   <- Tables.Files.filter(_.fileId === fileId).result.headOption
          ownerId  = owner.getOrElse(throw FileNotFoundError())
          _       <- Tables.FilePermissions.filter(_.fileId === fileId).delete
          ownerRow = Tables.FilePermissionsRow(
                       permissionId = MiscHelper.randomUUID,
                       fileId = fileId,
                       userId = ownerId.ownerId,
                       accessLevel = "read_write",
                     )
          insert  <- Tables.FilePermissions ++= (ownerRow :: rows)
        } yield insert.sum).transactionally
      },
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows updated Successfully"))
        case _           => ZIO.fail(FileNotFoundError())
      }
  }
}
