package com.sms.api.services.repository

import com.sms.api.data.entity.{ AddSocietyBankDetailsReq, BankAccount, FundAccountDeactivateRequest, FundAccountRequest, GetSocietyBankDetailsReq, SMSSession, SocietyBankDetails, UpdateSocietyBankDetailsReq }
import com.sms.api.data.error.SMSError.{ AddSocietyBankFails, DatabaseSMSError }
import com.sms.api.data.request.SimpleRequest
import com.sms.api.data.response.SimpleResponse
import com.sms.api.services.persistence.SMSDatabaseProviderService.SMSProviderService
import com.sms.api.services.repository.SocietyBankRepository.SocietyBankService
import com.sms.api.util.MiscHelper.getDbsCoreSMS
import com.sms.config.service.SMSApplicationConfigService.SMSApplicationConfigService
import slick.jdbc.JdbcProfile
import zio._
import zio.macros.accessible
import com.sms.api.interop.syntax._
import com.sms.api.services.payment.RazorpayService.RazorService
import com.sms.api.table.Tables
import com.sms.api.util.{ CryptoUtil, MiscHelper }

import java.util.UUID
import scala.concurrent.ExecutionContext

@accessible
object SocietyBankRepository {

  type SocietyBankService = Service

  trait Service {

    def addBankDetails(
      req: SimpleRequest[AddSocietyBankDetailsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def updateBankDetails(
      req: SimpleRequest[UpdateSocietyBankDetailsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Boolean]]

    def getBankDetails(
      req: SimpleRequest[GetSocietyBankDetailsReq],
      session: SMSSession,
    ): Task[SimpleResponse[Seq[SocietyBankDetails]]]

  }

  val make: ZLayer[
    SMSApplicationConfigService with SMSProviderService with RazorService,
    Nothing,
    SocietyBankRepositoryImpl,
  ] =
    ZLayer {
      for {
        (provider, database) <- getDbsCoreSMS()
        config               <- ZIO.service[SMSApplicationConfigService]
        razor                <- ZIO.service[RazorService]
      } yield SocietyBankRepositoryImpl(provider, razor, database._1, config)
    }

}

case class SocietyBankRepositoryImpl(
  db: SMSProviderService,
  razor: RazorService,
  profile: JdbcProfile,
  config: SMSApplicationConfigService,
) extends SocietyBankService {

  import profile.api._

  val dbLayer: ULayer[SMSProviderService] = ZLayer.succeed(db)

  override def addBankDetails(
    req: SimpleRequest[AddSocietyBankDetailsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {
    val id  = UUID.randomUUID()
    val row = Tables.SocietyBankAccountRow(
      id = id,
      bankName = req.payload.bankName,
      accountNumberEncrypted = CryptoUtil.encrypt(req.payload.accountNumber),
      ifscEncrypted = CryptoUtil.encrypt(req.payload.ifsc),
      addedBy = session.userRoleId,
      updatedBy = session.userRoleId,
      createdAt = MiscHelper.sqlTimestampNow(),
      updatedAt = MiscHelper.sqlTimestampNow(),
    )
    razor.createFundAccount(FundAccountRequest(
      contact_id = id.toString,
      account_type = "bank_account",
      bank_account = BankAccount(
        name = session.userRoleId.toString,
        ifsc = req.payload.ifsc,
        account_number = req.payload.accountNumber,
      ),
    ))
      .flatMap { response =>
        val bankPayoutDetails = Tables.AccountHolderDetailsRow(
          id = UUID.randomUUID(),
          name = session.userRoleId.toString,
          contact = id.toString,
          `type` = "bank_account",
          accountType = "bank_account",
          referenceId = id.toString,
          razorContactId = "",
          fundAccountId = response.id,
          notes = None,
          createdAt = MiscHelper.sqlTimestampNow(),
        )
        ZIO.fromDBIO(
          session,
          { implicit ec: ExecutionContext =>
            (for {
              sb <- Tables.SocietyBankAccount += row
              _  <- Tables.AccountHolderDetails += bankPayoutDetails
            } yield sb).transactionally
          },
        )
          .flatMap {
            case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows Updated Successfully"))
            case _           => ZIO.fail(AddSocietyBankFails())
          }.provideLayer(dbLayer)
          .mapError(err => DatabaseSMSError(err.getMessage))
      }
  }

  override def updateBankDetails(
    req: SimpleRequest[UpdateSocietyBankDetailsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Boolean]] = {

    val sba = ZIO.fromDBIO(
      session,
      Tables.SocietyBankAccount.filter(v => v.id === req.payload.id).result.headOption,
    )
      .provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
      .flatMap {
        case Some(v) => ZIO.succeed(v)
        case None    => ZIO.fail(AddSocietyBankFails())
      }

    val fundAccount = (referenceId: String) =>
      ZIO.fromDBIO(
        session,
        Tables.AccountHolderDetails.filter(_.referenceId === referenceId).result.headOption,
      )
        .provideLayer(dbLayer)
        .mapError(err => DatabaseSMSError(err.getMessage))
        .flatMap {
          case Some(Tables.AccountHolderDetailsRow(
                _,
                _,
                _,
                _,
                _,
                _,
                _,
                fundAccountId,
                _,
                _,
              )) => ZIO.succeed(fundAccountId)
          case None => ZIO.fail(AddSocietyBankFails())
        }

    val deactivateFundAccount = (faId: String) =>
      razor.deactivateFundAccount(FundAccountDeactivateRequest(id = faId, active = false))

    val createNewFundAccount = () => {
      razor.createFundAccount(FundAccountRequest(
        contact_id = req.payload.id.toString,
        account_type = "bank_account",
        bank_account = BankAccount(
          name = session.userRoleId.toString,
          ifsc = req.payload.ifsc,
          account_number = req.payload.accountNumber,
        ),
      ))
    }

    val updateSba = ZIO.fromDBIO(
      session,
      Tables.SocietyBankAccount.filter(v => v.id === req.payload.id)
        .map(v => (v.bankName, v.accountNumberEncrypted, v.ifscEncrypted, v.updatedBy))
        .update((
          req.payload.bankName,
          CryptoUtil.encrypt(req.payload.accountNumber),
          CryptoUtil.encrypt(req.payload.ifsc),
          session.userRoleId,
        )),
    ).flatMap {
      case v if v >= 1 => ZIO.succeed(SimpleResponse(true, "Rows Updated Successfully"))
      case _           => ZIO.fail(AddSocietyBankFails())
    }.provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))

    for {
      sbAcc  <- sba
      fa     <- fundAccount(sbAcc.id.toString)
      _      <- deactivateFundAccount(fa)
      _      <- createNewFundAccount()
      update <- updateSba
    } yield update

  }

  override def getBankDetails(
    req: SimpleRequest[GetSocietyBankDetailsReq],
    session: SMSSession,
  ): Task[SimpleResponse[Seq[SocietyBankDetails]]] = {
    ZIO.fromDBIO(
      session,
      Tables.SocietyBankAccount
        .filterOpt(req.payload.id)((f, v) => f.id === v)
        .filterOpt(req.payload.bankName)((f, v) => f.bankName === v)
        .result,
    ).flatMap {
      case v => ZIO.succeed(SimpleResponse(v.map(SocietyBankDetails.applyRow)))
      case _ => ZIO.fail(AddSocietyBankFails())
    }.provideLayer(dbLayer)
      .mapError(err => DatabaseSMSError(err.getMessage))
  }
}
