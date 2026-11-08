package com.cropsakshi.api.services.hash

import com.cropsakshi.api.data.error.SMSError.UserPasswordSMSError
import zio._

import java.nio.charset.Charset
import java.security.{ MessageDigest => JMessageDigest }
import java.util.Base64
import scala.annotation.implicitNotFound
import scala.util.Try

case class MessageDigest[T](value: T) extends AnyVal

object HashService {
  sealed trait HashAlgorithm

  trait Secure[-Algorithm]

  private object ByteHelpers {

    def toB64String(decoded: Chunk[Byte]): String =
      Base64.getEncoder.encodeToString(decoded.toArray)

    def fromB64String(encoded: String): Option[Chunk[Byte]] =
      Try(Base64.getDecoder.decode(encoded)).toOption.map(Chunk.fromArray)
  }

  object HashAlgorithm {

    case object SHA256 extends HashAlgorithm {
      implicit val secure: Secure[SHA256] = new Secure[SHA256] {}
      implicit val self: SHA256           = SHA256
    }

    case object SHA512 extends HashAlgorithm {
      implicit val secure: Secure[SHA512] = new Secure[SHA512] {}
      implicit val self: SHA512           = SHA512
    }

    case object MD5 extends HashAlgorithm {
      implicit val self: MD5 = MD5
    }

    case object SHA1 extends HashAlgorithm {
      implicit val self: SHA1 = SHA1
    }

    type SHA256 = SHA256.type
    type SHA512 = SHA512.type
    type MD5    = MD5.type
    type SHA1   = SHA1.type
  }

  type HashService = Service

  trait Service {

    def hash[Alg <: HashAlgorithm](m: Chunk[Byte])(implicit
      secure: Secure[Alg],
      alg: Alg,
    ): Task[MessageDigest[Chunk[Byte]]]

    def verify[Alg <: HashAlgorithm](m: Chunk[Byte], digest: MessageDigest[Chunk[Byte]])(implicit
      secure: Secure[Alg],
      alg: Alg,
    ): Task[Boolean]

    def hash[Alg <: HashAlgorithm](m: String, charset: Charset)(implicit
      secure: Secure[Alg],
      alg: Alg,
    ): Task[MessageDigest[String]]

    def verify[Alg <: HashAlgorithm](m: String, digest: MessageDigest[String], charset: Charset)(
      implicit
      secure: Secure[Alg],
      alg: Alg,
    ): Task[Boolean]
  }

  val make: ULayer[HashService] = ZLayer.succeed(new Service {

    private def getAlgorithmName(alg: HashAlgorithm) = alg match {
      case HashAlgorithm.MD5    => "MD5"
      case HashAlgorithm.SHA1   => "SHA-1"
      case HashAlgorithm.SHA256 => "SHA-256"
      case HashAlgorithm.SHA512 => "SHA-512"
    }

    override def hash[Alg <: HashAlgorithm](m: String, charset: Charset)(implicit
      secure: Secure[Alg],
      alg: Alg,
    ): Task[MessageDigest[String]] = {

      for {
        c    <- ZIO.attempt(Chunk.fromArray(m.getBytes(charset)))
        hash <- hash(c)
        b64  <- ZIO.attempt(ByteHelpers.toB64String(hash.value))

      } yield MessageDigest(b64)
    }

    override def verify[Alg <: HashAlgorithm](
      m: String,
      digest: MessageDigest[String],
      charset: Charset,
    )(implicit secure: Secure[Alg], alg: Alg): Task[Boolean] =
      for {
        digest <- ZIO.fromOption(
                    ByteHelpers.fromB64String(digest.value).map(MessageDigest.apply),
                  ).orElseFail(UserPasswordSMSError("Unable to get digest."))
        pw     <- ZIO.attempt(Chunk.fromArray(m.getBytes(charset)))
        v      <- verify(pw, digest)
      } yield v

    override def hash[Alg <: HashAlgorithm](m: Chunk[Byte])(implicit
      secure: Secure[Alg],
      alg: Alg,
    ): Task[MessageDigest[Chunk[Byte]]] =
      ZIO.succeed(MessageDigest(
        Chunk.fromArray(
          JMessageDigest
            // May throw NoSuchAlgorithmException
            .getInstance(getAlgorithmName(alg))
            .digest(m.toArray),
        ),
      ))

    override def verify[Alg <: HashAlgorithm](
      m: Chunk[Byte],
      digest: MessageDigest[Chunk[Byte]],
    )(implicit secure: Secure[Alg], alg: Alg): Task[Boolean] = {
      for {
        h <- hash(m)
        e <- ZIO.attempt(JMessageDigest.isEqual(h.value.toArray, digest.value.toArray))
      } yield e
//      JMessageDigest.isEqual(hash(m).value.toArray, digest.value.toArray)
    }
  })

  /**
   * Hashes the message `m` using the algorithm `alg`.
   *
   * @param m
   *   the message to HashService.
   * @return
   *   the computed HashService.
   */
  def hash[Alg <: HashAlgorithm](m: Chunk[Byte])(implicit
    @implicitNotFound(
      "You're using an unsecure algorithm! If this is what you want, use the `unsecure` function as follows: \n  " +
        "unsecure(implicit secure => Hash.HashService(m))",
    ) secure: Secure[Alg],
    alg: Alg,
  ): RIO[HashService, MessageDigest[Chunk[Byte]]] = ZIO.serviceWithZIO(_.hash(m))

  /**
   * Verifies that the HashService `digest` is the valid HashService of the message `m`. Returns
   * true if `HashService(m)` matches `digest`.
   *
   * @param m
   *   the message that you'd like to check
   * @param digest
   *   the digest to test for m
   * @return
   *   a boolean indiciating whether `HashService(m) == digest`
   */
  def verify[Alg <: HashAlgorithm](
    m: Chunk[Byte],
    digest: MessageDigest[Chunk[Byte]],
  )(implicit
    @implicitNotFound(
      "You're using an unsecure algorithm! If this is what you want, use the `unsecure` function as follows: \n  " +
        "unsecure(implicit secure => Hash.verify(m))",
    )
    secure: Secure[Alg],
    alg: Alg,
  ): RIO[HashService, Boolean] =
    ZIO.serviceWithZIO(_.verify(m, digest))

  /**
   * Hashes the message `m` using the algorithm `alg`.
   *
   * @param m
   *   the message to HashService. Encoded using `charset`.
   * @return
   *   the computed HashService.
   */
  def hash[Alg <: HashAlgorithm](m: String, charset: Charset)(implicit
    @implicitNotFound(
      "You're using an unsecure algorithm! If this is what you want, use the `unsecure` function as follows: \n  " +
        "unsecure(implicit secure => Hash.HashService(m))",
    ) secure: Secure[Alg],
    alg: Alg,
  ): RIO[HashService, MessageDigest[String]] = ZIO.serviceWithZIO(_.hash(m, charset))

  /**
   * Verifies that the HashService `digest` is the valid HashService of the message `m`. Returns
   * true if `HashService(m)` matches `digest`.
   *
   * @param m
   *   the message that you'd like to check, encoded using `charset`.
   * @param digest
   *   the digest to test for m
   * @return
   *   a boolean indiciating whether `HashService(m) == digest`
   */
  def verify[Alg <: HashAlgorithm](m: String, digest: MessageDigest[String], charset: Charset)(
    implicit
    @implicitNotFound(
      "You're using an unsecure algorithm! If this is what you want, use the `unsecure` function as follows: \n  " +
        "unsecure(implicit secure => Hash.verify(m))",
    )
    secure: Secure[Alg],
    alg: Alg,
  ): RIO[HashService, Boolean] =
    ZIO.serviceWithZIO(_.verify(m, digest, charset))

}
