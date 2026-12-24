package delirium

import java.sql.{Connection, PreparedStatement, ResultSet}
import javax.sql.DataSource
import scala.collection.mutable.ArrayBuffer

class JdbcDrugRepository(source: DataSource) extends DrugRepository {
  private val drugColumns = "slug, name, name_lat, aliases::text, formula, drug_class, molar_mass, max_daily_mg, details::text"

  private def withConnection[A](work: Connection => A): A = {
    val connection = source.getConnection
    try work(connection) finally connection.close()
  }

  private def rows[A](connection: Connection, sql: String)(bind: PreparedStatement => Unit)(read: ResultSet => A): Seq[A] = {
    val statement = connection.prepareStatement(sql)
    try {
      bind(statement)
      val resultSet = statement.executeQuery()
      try {
        val buffer = ArrayBuffer.empty[A]
        while (resultSet.next()) buffer += read(resultSet)
        buffer.toSeq
      } finally resultSet.close()
    } finally statement.close()
  }

  private def readDrug(rs: ResultSet, offset: Int): DrugRow =
    DrugRow(
      slug = rs.getString(offset),
      name = rs.getString(offset + 1),
      nameLat = rs.getString(offset + 2),
      aliases = ujson.read(rs.getString(offset + 3)).arr.map(_.str).toSeq,
      formula = rs.getString(offset + 4),
      drugClass = rs.getString(offset + 5),
      molarMass = rs.getDouble(offset + 6),
      maxDailyMg = rs.getDouble(offset + 7),
      details = ujson.read(rs.getString(offset + 8))
    )

  def isEmpty: Boolean =
    withConnection(c => rows(c, "SELECT COUNT(*) FROM drugs")(_ => ())(_.getLong(1)).head == 0L)

  def search(term: String, limit: Int): Seq[DrugRow] =
    withConnection { c =>
      rows(c, s"SELECT $drugColumns FROM drugs WHERE search_text LIKE ? ORDER BY name LIMIT ?") { ps =>
        ps.setString(1, s"%${Search.escapeLike(term)}%")
        ps.setInt(2, limit)
      }(rs => readDrug(rs, 1))
    }

  def find(slug: String): Option[DrugRecord] =
    withConnection { c =>
      val found = rows(c, s"SELECT id, $drugColumns FROM drugs WHERE slug = ?")(_.setString(1, slug))(rs => (rs.getLong(1), readDrug(rs, 2)))
      found.headOption.map { (id, drug) =>
        val atoms = rows(c, "SELECT idx, element, x, y, z FROM atoms WHERE drug_id = ? ORDER BY idx")(_.setLong(1, id))(rs =>
          Atom(rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getDouble(4), rs.getDouble(5))
        )
        val bonds = rows(c, "SELECT a, b, ord FROM bonds WHERE drug_id = ? ORDER BY a, b")(_.setLong(1, id))(rs =>
          Bond(rs.getInt(1), rs.getInt(2), rs.getInt(3))
        )
        DrugRecord(drug, Molecule(atoms, bonds))
      }
    }

  def elements(): Map[String, ujson.Value] =
    withConnection(c => rows(c, "SELECT symbol, info::text FROM elements")(_ => ())(rs => rs.getString(1) -> ujson.read(rs.getString(2))).toMap)

  def saveElements(items: Map[String, ujson.Value]): Unit =
    withConnection { c =>
      val statement = c.prepareStatement("INSERT INTO elements (symbol, info) VALUES (?, ?::jsonb) ON CONFLICT (symbol) DO UPDATE SET info = EXCLUDED.info")
      try {
        items.foreach { (symbol, info) =>
          statement.setString(1, symbol)
          statement.setString(2, ujson.write(info))
          statement.addBatch()
        }
        statement.executeBatch()
      } finally statement.close()
    }

  def insert(record: DrugRecord): Unit =
    withConnection { c =>
      c.setAutoCommit(false)
      try {
        val d = record.drug
        val drugStatement = c.prepareStatement(
          "INSERT INTO drugs (slug, name, name_lat, aliases, search_text, formula, drug_class, molar_mass, max_daily_mg, details) VALUES (?, ?, ?, ?::jsonb, ?, ?, ?, ?, ?, ?::jsonb) RETURNING id"
        )
        val id =
          try {
            drugStatement.setString(1, d.slug)
            drugStatement.setString(2, d.name)
            drugStatement.setString(3, d.nameLat)
            drugStatement.setString(4, ujson.write(ujson.Arr(d.aliases.map(a => ujson.Str(a))*)))
            drugStatement.setString(5, Search.haystack(d.name, d.nameLat, d.aliases))
            drugStatement.setString(6, d.formula)
            drugStatement.setString(7, d.drugClass)
            drugStatement.setDouble(8, d.molarMass)
            drugStatement.setDouble(9, d.maxDailyMg)
            drugStatement.setString(10, ujson.write(d.details))
            val rs = drugStatement.executeQuery()
            try { rs.next(); rs.getLong(1) } finally rs.close()
          } finally drugStatement.close()

        val atomStatement = c.prepareStatement("INSERT INTO atoms (drug_id, idx, element, x, y, z) VALUES (?, ?, ?, ?, ?, ?)")
        try {
          record.molecule.atoms.foreach { a =>
            atomStatement.setLong(1, id)
            atomStatement.setInt(2, a.idx)
            atomStatement.setString(3, a.element)
            atomStatement.setDouble(4, a.x)
            atomStatement.setDouble(5, a.y)
            atomStatement.setDouble(6, a.z)
            atomStatement.addBatch()
          }
          atomStatement.executeBatch()
        } finally atomStatement.close()

        val bondStatement = c.prepareStatement("INSERT INTO bonds (drug_id, a, b, ord) VALUES (?, ?, ?, ?)")
        try {
          record.molecule.bonds.foreach { b =>
            bondStatement.setLong(1, id)
            bondStatement.setInt(2, b.a)
            bondStatement.setInt(3, b.b)
            bondStatement.setInt(4, b.order)
            bondStatement.addBatch()
          }
          bondStatement.executeBatch()
        } finally bondStatement.close()
        c.commit()
      } catch {
        case e: Throwable =>
          c.rollback()
          throw e
      }
    }
}
