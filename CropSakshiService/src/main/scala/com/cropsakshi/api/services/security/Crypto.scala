package com.cropsakshi.api.services.security

import java.security.{ MessageDigest, SecureRandom }
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Salted PBKDF2 password hashing + opaque session tokens (stored hashed). */
object Crypto {
  private val random     = new SecureRandom()
  private val Iterations = 120000
  private val KeyBytes   = 32
  private val b64        = Base64.getEncoder
  private val b64d       = Base64.getDecoder

  /** Format: pbkdf2_sha256$<iterations>$<salt b64>$<hash b64> */
  def hashPassword(password: String): String = {
    val salt = new Array[Byte](16)
    random.nextBytes(salt)
    val hash = pbkdf2(password, salt, Iterations)
    s"pbkdf2_sha256$$$Iterations$$${b64.encodeToString(salt)}$$${b64.encodeToString(hash)}"
  }

  def verifyPassword(password: String, stored: String): Boolean =
    stored.split('$') match {
      case Array("pbkdf2_sha256", it, salt, hash) =>
        val expected = b64d.decode(hash)
        MessageDigest.isEqual(pbkdf2(password, b64d.decode(salt), it.toInt), expected)
      case _                                      => false
    }

  private def pbkdf2(password: String, salt: Array[Byte], iterations: Int): Array[Byte] =
    SecretKeyFactory
      .getInstance("PBKDF2WithHmacSHA256")
      .generateSecret(new PBEKeySpec(password.toCharArray, salt, iterations, KeyBytes * 8))
      .getEncoded

  def newToken(): String = {
    val bytes = new Array[Byte](32)
    random.nextBytes(bytes)
    Base64.getUrlEncoder.withoutPadding().encodeToString(bytes)
  }

  def sha256(value: String): String =
    b64.encodeToString(MessageDigest.getInstance("SHA-256").digest(value.getBytes("UTF-8")))

  def newOtp(): String = f"${random.nextInt(1000000)}%06d"
}
