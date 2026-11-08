package com.cropsakshi.api.util

import java.util.UUID

object StringUtils {

  implicit class ChannelMentions(string: String) {

    def asHashTagMention: String =
      (List("#") ++ string
        .split("\\s")
        .map(_.replaceAll("[^a-zA-Z0-9]", ""))
        .map(_.capitalize)
        .mkString)
        .mkString

    def asAtMention: String =
      (List("@") ++ string
        .split("\\s")
        .map(_.replaceAll("[^a-zA-Z0-9]", ""))
        .map(_.capitalize)
        .mkString)
        .mkString

  }

  def uuidToNumber(uuid: UUID): String = {
    val s = uuid.toString.replaceAll("-", "")
    BigInt(s, 16).toInt.abs.toString()
  }

}
