package com.cropsakshi.api.util

import zio.logging.LogFormat._
import zio.logging.{ LogColor, LogFilter, console }

object LogFormat {

  val myLogFormat =
    label("timestamp", timestamp.fixed(32)).color(LogColor.BLUE) |-|
      spans.color(LogColor.MAGENTA).highlight |-|
      label("level", level).highlight |-|
      label("thread", fiberId).color(LogColor.WHITE) |-|
      label("message", quoted(line)).highlight +
      (space + label("cause", cause).highlight).filter(LogFilter.causeNonEmpty)

  val myConsoleLogger = console(myLogFormat)

}
