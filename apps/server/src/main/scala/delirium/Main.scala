package delirium

object Main {
  def main(args: Array[String]): Unit = {
    val config = Config.fromEnv()
    val source = Database.connect(config)
    Database.migrate(source)
    val repository = new JdbcDrugRepository(source)
    val seeded = Seeder.seedIfEmpty(repository, config.dataPath)
    println(s"загружено препаратов: $seeded")
    val service = new DrugService(repository)
    val http = new HttpApi(service, config.httpPort)
    val sockets = new SocketApi(service, config.socketPort)
    http.start()
    sockets.start()
    sys.addShutdownHook {
      sockets.stop()
      http.stop()
      source.close()
    }
  }
}
