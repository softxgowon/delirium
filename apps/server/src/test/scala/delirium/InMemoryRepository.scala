package delirium

import scala.collection.mutable

class InMemoryRepository extends DrugRepository {
  private val store = mutable.LinkedHashMap.empty[String, DrugRecord]
  private var elementMap = Map.empty[String, ujson.Value]

  def isEmpty: Boolean = store.isEmpty

  def search(term: String, limit: Int): Seq[DrugRow] =
    store.values.map(_.drug).filter(d => Search.haystack(d.name, d.nameLat, d.aliases).contains(term)).take(limit).toSeq

  def find(slug: String): Option[DrugRecord] = store.get(slug)

  def elements(): Map[String, ujson.Value] = elementMap

  def insert(record: DrugRecord): Unit = store.put(record.drug.slug, record)

  def saveElements(items: Map[String, ujson.Value]): Unit = elementMap = items
}

object Fixtures {
  val water: DrugRecord = DrugRecord(
    DrugRow("water", "Вода", "Aqua", Seq("H2O", "Ёлка"), "H2O", "растворитель", 18.015, 5.0, ujson.Obj("mechanism" -> ujson.Str("тест"))),
    Molecule(
      Seq(Atom(1, "H", 0.96, 0, 0), Atom(0, "O", 0, 0, 0), Atom(2, "H", -0.24, 0.93, 0)),
      Seq(Bond(0, 1, 1), Bond(0, 2, 1))
    )
  )

  def repository(): InMemoryRepository = {
    val repository = new InMemoryRepository
    repository.insert(water)
    repository.saveElements(Map("O" -> ujson.Obj("name" -> ujson.Str("Кислород"))))
    repository
  }
}
