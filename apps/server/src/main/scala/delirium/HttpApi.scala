package delirium

import com.sun.net.httpserver.{HttpExchange, HttpServer}
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors

class HttpApi(service: DrugService, port: Int) {
  private val server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0)

  def start(): Unit = {
    server.createContext("/api", (exchange: HttpExchange) => respond(exchange))
    server.setExecutor(Executors.newFixedThreadPool(8))
    server.start()
  }

  def stop(): Unit = server.stop(1)

  private def respond(exchange: HttpExchange): Unit = {
    val (status, body) =
      try Routes.handle(service, exchange.getRequestMethod, exchange.getRequestURI.getPath, Routes.parseQuery(exchange.getRequestURI.getRawQuery))
      catch {
        case e: Exception => (500, JsonView.obj("error" -> ujson.Str(Option(e.getMessage).getOrElse("внутренняя ошибка"))))
      }
    val headers = exchange.getResponseHeaders
    headers.add("Access-Control-Allow-Origin", "*")
    headers.add("Access-Control-Allow-Headers", "Content-Type")
    if (status == 204) {
      exchange.sendResponseHeaders(204, -1)
    } else {
      val bytes = ujson.write(body).getBytes(StandardCharsets.UTF_8)
      headers.add("Content-Type", "application/json; charset=utf-8")
      exchange.sendResponseHeaders(status, bytes.length.toLong)
      val out = exchange.getResponseBody
      try out.write(bytes) finally out.close()
    }
    exchange.close()
  }
}
