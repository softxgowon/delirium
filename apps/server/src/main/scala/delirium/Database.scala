package delirium

import com.zaxxer.hikari.{HikariConfig, HikariDataSource}
import scala.util.{Failure, Success, Try}

object Database {
  val schema: Seq[String] = Seq(
    """CREATE TABLE IF NOT EXISTS drugs (
      |  id BIGSERIAL PRIMARY KEY,
      |  slug TEXT NOT NULL UNIQUE,
      |  name TEXT NOT NULL,
      |  name_lat TEXT NOT NULL,
      |  aliases JSONB NOT NULL,
      |  search_text TEXT NOT NULL,
      |  formula TEXT NOT NULL,
      |  drug_class TEXT NOT NULL,
      |  molar_mass DOUBLE PRECISION NOT NULL,
      |  max_daily_mg DOUBLE PRECISION NOT NULL,
      |  details JSONB NOT NULL
      |)""".stripMargin,
    """CREATE TABLE IF NOT EXISTS atoms (
      |  drug_id BIGINT NOT NULL REFERENCES drugs(id) ON DELETE CASCADE,
      |  idx INT NOT NULL,
      |  element VARCHAR(3) NOT NULL,
      |  x DOUBLE PRECISION NOT NULL,
      |  y DOUBLE PRECISION NOT NULL,
      |  z DOUBLE PRECISION NOT NULL,
      |  PRIMARY KEY (drug_id, idx)
      |)""".stripMargin,
    """CREATE TABLE IF NOT EXISTS bonds (
      |  drug_id BIGINT NOT NULL REFERENCES drugs(id) ON DELETE CASCADE,
      |  a INT NOT NULL,
      |  b INT NOT NULL,
      |  ord SMALLINT NOT NULL,
      |  PRIMARY KEY (drug_id, a, b),
      |  FOREIGN KEY (drug_id, a) REFERENCES atoms(drug_id, idx) ON DELETE CASCADE,
      |  FOREIGN KEY (drug_id, b) REFERENCES atoms(drug_id, idx) ON DELETE CASCADE
      |)""".stripMargin,
    "CREATE INDEX IF NOT EXISTS bonds_by_second_atom ON bonds (drug_id, b)",
    """CREATE TABLE IF NOT EXISTS elements (
      |  symbol VARCHAR(3) PRIMARY KEY,
      |  info JSONB NOT NULL
      |)""".stripMargin
  )

  private def create(config: Config): HikariDataSource = {
    val hikari = new HikariConfig()
    hikari.setJdbcUrl(config.databaseUrl)
    hikari.setUsername(config.dbUser)
    hikari.setPassword(config.dbPassword)
    hikari.setMaximumPoolSize(8)
    new HikariDataSource(hikari)
  }

  @annotation.tailrec
  def connect(config: Config, attempts: Int = 30): HikariDataSource =
    Try(create(config)) match {
      case Success(source) => source
      case Failure(_) if attempts > 1 =>
        Thread.sleep(2000)
        connect(config, attempts - 1)
      case Failure(error) => throw error
    }

  def migrate(source: javax.sql.DataSource): Unit = {
    val connection = source.getConnection
    try {
      val statement = connection.createStatement()
      try schema.foreach(sql => statement.execute(sql)) finally statement.close()
    } finally connection.close()
  }
}
