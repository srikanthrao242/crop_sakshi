package com.sms.api.services.repository

import com.itextpdf.text.pdf.PdfWriter
import com.itextpdf.text.pdf.codec.Base64
import com.sms.api.data.entity.{ MaintenancePDFReq, MaintenancePDFRes, SMSSession }
import com.sms.api.data.error.SMSError.DatabaseSMSError
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.MaintenancePDFRepository.MaintenancePDFService
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio.{ Task, ULayer, ZIO, ZLayer }
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.table.Tables
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import org.xhtmlrenderer.pdf.{ ITextRenderer, PDFEncryption }

import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.sql.ResultSet

@accessible
object MaintenancePDFRepository {

  type MaintenancePDFService = Service

  trait Service {

    def generateMaintenancePdf(
      req: SimpleRequest[MaintenancePDFReq],
      session: SMSSession,
    ): Task[SimpleResponse[MaintenancePDFRes]]
  }

  val make
    : ZLayer[SMSProviderService with SMSApplicationConfigService, Nothing, MaintenancePDFService] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
      } yield MaintenancePDFRepositoryImpl(provider, database._1, config)
    }

}

case class MaintenancePDFRepositoryImpl(
  db: SMSProviderService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends MaintenancePDFService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  def getResult(
    resultSet: ResultSet,
    list: List[Map[String, String]] = Nil,
  ): List[Map[String, String]] = {
    if (resultSet.next()) {
      val metadata                 = resultSet.getMetaData
      val map: Map[String, String] = (1 to metadata.getColumnCount).map { i =>
        metadata.getColumnName(i) -> resultSet.getString(i)
      }.toMap
      getResult(resultSet, map :: list)
    } else {
      list
    }
  }

  def generatePdf(html: String): String = {
    val renderer      = new ITextRenderer()
    renderer.setDocumentFromString(html)
    renderer.layout()
    val pdfEncryption = new PDFEncryption(
      null,
      "owner".getBytes(StandardCharsets.UTF_8),
      PdfWriter.ALLOW_PRINTING,
      PdfWriter.STANDARD_ENCRYPTION_128,
    )

    renderer.setPDFEncryption(pdfEncryption)
    val baos = new ByteArrayOutputStream()
    renderer.createPDF(baos)
    Base64.encodeBytes(baos.toByteArray)
  }

  override def generateMaintenancePdf(
    req: SimpleRequest[MaintenancePDFReq],
    session: SMSSession,
  ): Task[SimpleResponse[MaintenancePDFRes]] = {
    (for {
      res          <- ZIO.fromDBIO(
                        session,
                        Tables.MaintenancePdf.filter(_.societyId === session.society.id).result.headOption,
                      )
      template      = res.getOrElse(throw new Exception("No pdf data found"))
      conn         <- ZIO.getDBCon(session)
      se            = conn.createSession()
      re: ResultSet = se.conn.createStatement().executeQuery(template.sqlQuery)
      list          = getResult(re)
      htmlContent   = template.htmlContent.getOrElse(throw new Exception(""))
      text          = template.parameters match {
                        case Some(js) =>
                          val map = js.asObject.map(_.toMap).getOrElse(Map.empty) // 1
                          map.toList.map { v =>
                            val replaceValue = v._1
                            htmlContent.replaceAll(
                              s"@$replaceValue@",
                              (v._2.asString match {
                                case Some(str) =>
                                  list.map(l => {
                                    l.toList.foldLeft(str) { (acc, mp) =>
                                      val r  = mp._1
                                      val vl = mp._2
                                      acc.replaceAll(s"@$r@", vl)
                                    }
                                  })
                                case None      => List.empty[String]
                              }).mkString("\n"),
                            )
                          }.mkString("\n")
                        case None     => htmlContent
                      }
      pdf           = generatePdf(text)
      response     <- ZIO.succeed(SimpleResponse(MaintenancePDFRes(pdf)))
      _             = se.close()
    } yield response)
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

  }
}
