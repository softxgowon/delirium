package delirium

trait DrugRepository {
  def isEmpty: Boolean
  def search(term: String, limit: Int): Seq[DrugRow]
  def find(slug: String): Option[DrugRecord]
  def elements(): Map[String, ujson.Value]
  def insert(record: DrugRecord): Unit
  def saveElements(elements: Map[String, ujson.Value]): Unit
}
