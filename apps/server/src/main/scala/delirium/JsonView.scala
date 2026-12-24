package delirium

object JsonView {
  def obj(pairs: (String, ujson.Value)*): ujson.Obj = {
    val result = ujson.Obj()
    pairs.foreach((key, value) => result.value.put(key, value))
    result
  }

  def summary(d: DrugRow): ujson.Obj =
    obj(
      "slug" -> ujson.Str(d.slug),
      "name" -> ujson.Str(d.name),
      "nameLat" -> ujson.Str(d.nameLat),
      "aliases" -> ujson.Arr(d.aliases.map(a => ujson.Str(a))*),
      "formula" -> ujson.Str(d.formula),
      "drugClass" -> ujson.Str(d.drugClass)
    )

  def molecule(m: Molecule): ujson.Obj =
    obj(
      "atoms" -> ujson.Arr(
        m.atoms.sortBy(_.idx).map(a => ujson.Arr(ujson.Str(a.element), ujson.Num(a.x), ujson.Num(a.y), ujson.Num(a.z)))*
      ),
      "bonds" -> ujson.Arr(m.bonds.map(b => ujson.Arr(ujson.Num(b.a), ujson.Num(b.b), ujson.Num(b.order)))*)
    )

  def detail(record: DrugRecord): ujson.Obj = {
    val result = ujson.Obj()
    record.drug.details.obj.foreach((key, value) => result.value.put(key, value))
    summary(record.drug).value.foreach((key, value) => result.value.put(key, value))
    result.value.put("molarMass", ujson.Num(record.drug.molarMass))
    result.value.put("maxDailyMg", ujson.Num(record.drug.maxDailyMg))
    result.value.put("molecule", molecule(record.molecule))
    result
  }
}
