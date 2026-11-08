package com.sms.api.services.email

import com.sms.api.data.error.SMSError.EmailSendFailure
import com.sms.api.services.email.EmailService.EmailService
import com.sms.config.entity.SMSEmail
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import org.apache.commons.mail.{ DefaultAuthenticator, EmailAttachment, HtmlEmail, MultiPartEmail }
import zio._
import zio.macros.accessible

@accessible
object EmailService {
  type EmailService = Service

  trait Service {

    def sendmail(
      to: String,
      subject: String,
      body: String,
      contentType: String,
      attachments: List[String] = List.empty,
    ): Task[Boolean]
  }

  val live: ZLayer[SMSApplicationConfigService, Nothing, Service] = {
    ZLayer {
      for {
        config <- ZIO.service[SMSApplicationConfigService]
      } yield EmailServiceImpl(config.applicationConfig.smsEmail)
    }
  }
}

case class EmailServiceImpl(config: SMSEmail) extends EmailService {

  private def normalizeEmail(value: String): String =
    value.trim

  private def normalizePassword(value: String): String =
    value.replaceAll("\\s", "")

  def getAttachment(files: List[String]) =
    files.map { v =>
      val path       = this.getClass.getResource(v).getPath
      val attachment = new EmailAttachment()
      attachment.setPath(path)
      attachment.setDisposition(EmailAttachment.ATTACHMENT)
      attachment.setDescription("File Attachment")
      attachment.setName("sms.txt")
      attachment
    }

  override def sendmail(
    to: String,
    subject: String,
    body: String,
    contentType: String,
    attachments: List[String] = List.empty,
  ): Task[Boolean] =
    (for {
      cEmail    <- ZIO.fromOption(config.email.map(normalizeEmail).filter(_.nonEmpty)).orElseFail(EmailSendFailure())
      cPassword <- ZIO.fromOption(config.password.map(normalizePassword).filter(_.nonEmpty)).orElseFail(EmailSendFailure())
      email     <- ZIO.attempt {
                     if (contentType.equalsIgnoreCase("text/html")) new HtmlEmail()
                     else new MultiPartEmail()
                   }
      _         <- ZIO.attempt(email.setHostName("smtp.gmail.com"))
      _         <- ZIO.attempt(email.setSmtpPort(587))
      _         <- ZIO.attempt(email.setAuthenticator(new DefaultAuthenticator(cEmail, cPassword)))
      _         <- ZIO.attempt(email.setSSLOnConnect(true))
      _         <- ZIO.attempt(email.setCharset("UTF-8"))
      _         <- ZIO.attempt(email.setFrom(cEmail))
      _         <- ZIO.attempt(email.setSubject(subject))
      _         <- ZIO.attempt {
                     email match {
                       case html: HtmlEmail => html.setHtmlMsg(body)
                       case _               => email.setMsg(body)
                     }
                   }
      _         <- ZIO.attempt(email.addTo(to))
      _         <- ZIO.attempt(getAttachment(attachments).map(email.attach))
      response  <- ZIO.attempt(email.send())
      _         <- ZIO.logInfo(s"Response Body: $response")
    } yield true).catchAllCause(c => ZIO.logCause(c) *> ZIO.fail(EmailSendFailure()))

}
