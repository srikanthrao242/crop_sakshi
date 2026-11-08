package schema.extensions

object Extentions {

  implicit class SpacedString(spacedString: String) {

    def toCamelCase: String = {
      val first :: rest = spacedString.split(Array(' ', '_')).toList.map(_.toLowerCase)
      val changedRest   = rest.map(w => w.take(1).toUpperCase + w.drop(1))
      val reunited      = first :: changedRest
      reunited.mkString
    }

    def toProperCase: String = {
      val str         = spacedString.split(Array(' ', '_')).toList.map(_.toLowerCase)
      val changedRest = str.map(w => w.take(1).toUpperCase + w.drop(1))
      changedRest.mkString
    }
  }
}
