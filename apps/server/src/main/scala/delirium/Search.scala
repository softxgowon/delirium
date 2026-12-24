package delirium

import java.util.Locale

object Search {
  def normalize(value: String): String =
    Option(value).getOrElse("").trim.toLowerCase(Locale.ROOT).replace('ё', 'е')

  def haystack(name: String, nameLat: String, aliases: Seq[String]): String =
    normalize((Seq(name, nameLat) ++ aliases).mkString(" "))

  def escapeLike(term: String): String =
    term.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
}
