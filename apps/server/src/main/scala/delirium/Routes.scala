package delirium

import java.net.URLDecoder
import java.nio.charset.StandardCharsets

object Routes {
  def handle(service: DrugService, method: String, path: String, query: Map[String, String]): (Int, ujson.Value) = {
    val segments = path.stripPrefix("/api").split('/').filter(_.nonEmpty).toList
    (method, segments) match {
      case ("OPTIONS", _) => (204, ujson.Null)
      case ("GET", List("health")) => (200, JsonView.obj("status" -> ujson.Str("ok")))
      case ("GET", List("drugs")) => (200, service.search(query.getOrElse("q", "")))
      case ("GET", List("drugs", slug)) =>
        service.detail(decode(slug)) match {
          case Some(found) => (200, found)
          case None => (404, JsonView.obj("error" -> ujson.Str("препарат не найден")))
        }
      case ("GET", List("elements")) => (200, service.elements())
      case _ => (404, JsonView.obj("error" -> ujson.Str("маршрут не найден")))
    }
  }

  def parseQuery(raw: String): Map[String, String] =
    Option(raw).filter(_.nonEmpty).toList.flatMap(_.split('&')).flatMap { pair =>
      pair.split("=", 2) match {
        case Array(key, value) => Some(decode(key) -> decode(value))
        case Array(key) => Some(decode(key) -> "")
        case _ => None
      }
    }.toMap

  private def decode(value: String): String = URLDecoder.decode(value, StandardCharsets.UTF_8)
}
