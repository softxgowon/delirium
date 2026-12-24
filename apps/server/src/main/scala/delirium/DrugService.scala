package delirium

class DrugService(repository: DrugRepository) {
  def search(query: String, limit: Int = 100): ujson.Arr =
    ujson.Arr(repository.search(Search.normalize(query), limit).map(JsonView.summary)*)

  def detail(slug: String): Option[ujson.Obj] =
    repository.find(slug).map(JsonView.detail)

  def elements(): ujson.Obj = {
    val result = ujson.Obj()
    repository.elements().foreach((symbol, info) => result.value.put(symbol, info))
    result
  }
}
