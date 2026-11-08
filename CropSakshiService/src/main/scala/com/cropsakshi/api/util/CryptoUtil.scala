package com.cropsakshi.api.util

import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object CryptoUtil {
  private val key = "SocietyManagement-System" // should be 16, 24, or 32 characters long

  def encryptToString(text: String): String = {
    val encryptedBytes = encrypt(text)
    Base64.getEncoder.encodeToString(encryptedBytes)
  }

  def decryptToString(encrypted: String): String = {
    val encryptedBytes = Base64.getDecoder.decode(encrypted)
    decrypt(encryptedBytes)
  }

  def encrypt(text: String): Array[Byte] = {
    val secretKey = new SecretKeySpec(key.getBytes("UTF-8"), "AES")
    val cipher    = Cipher.getInstance("AES")
    cipher.init(Cipher.ENCRYPT_MODE, secretKey)
    cipher.doFinal(text.getBytes("UTF-8"))
  }

  def decrypt(encrypted: Array[Byte]): String = {
    val secretKey = new SecretKeySpec(key.getBytes("UTF-8"), "AES")
    val cipher    = Cipher.getInstance("AES")
    cipher.init(Cipher.DECRYPT_MODE, secretKey)
    new String(cipher.doFinal(encrypted))
  }
}
