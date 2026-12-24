package delirium

final case class Config(
    databaseUrl: String,
    dbUser: String,
    dbPassword: String,
    dataPath: String,
    httpPort: Int,
    socketPort: Int
)

object Config {
  def fromEnv(env: Map[String, String] = sys.env): Config =
    Config(
      databaseUrl = env.getOrElse("DATABASE_URL", "jdbc:postgresql://localhost:5432/delirium"),
      dbUser = env.getOrElse("DB_USER", "delirium"),
      dbPassword = env.getOrElse("DB_PASSWORD", "delirium"),
      dataPath = env.getOrElse("DATA_PATH", "../../data/drugs.json"),
      httpPort = env.get("HTTP_PORT").flatMap(_.toIntOption).getOrElse(3000),
      socketPort = env.get("SOCKET_PORT").flatMap(_.toIntOption).getOrElse(9092)
    )
}
