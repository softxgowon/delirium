package delirium

import com.corundumstudio.socketio.{AckRequest, Configuration, SocketIOClient, SocketIOServer}
import com.corundumstudio.socketio.listener.DataListener
import com.fasterxml.jackson.databind.ObjectMapper

class SocketApi(service: DrugService, port: Int) {
  private val mapper = new ObjectMapper()

  private val server: SocketIOServer = {
    val configuration = new Configuration()
    configuration.setHostname("0.0.0.0")
    configuration.setPort(port)
    configuration.setOrigin("*")
    new SocketIOServer(configuration)
  }

  def start(): Unit = {
    on("drugs:search")(query => service.search(query))
    on("drugs:get")(slug => service.detail(slug).getOrElse(ujson.Null))
    server.start()
  }

  def stop(): Unit = server.stop()

  private def on(event: String)(handler: String => ujson.Value): Unit =
    server.addEventListener(
      event,
      classOf[String],
      new DataListener[String] {
        override def onData(client: SocketIOClient, data: String, ack: AckRequest): Unit =
          if (ack.isAckRequested) {
            val payload = mapper.readTree(ujson.write(handler(Option(data).getOrElse(""))))
            ack.sendAckData(payload)
          }
      }
    )
}
