package delirium

import java.nio.file.{Files, Paths}

object Seeder {
  private val reserved = Set("slug", "name", "nameLat", "aliases", "formula", "drugClass", "molarMass", "maxDailyMg", "molecule")

  def seedIfEmpty(repository: DrugRepository, path: String): Int =
    if (!repository.isEmpty) 0
    else {
      val root = ujson.read(Files.readString(Paths.get(path)))
      repository.saveElements(root("elements").obj.toMap)
      val drugs = root("drugs").arr.toSeq
      drugs.foreach(d => repository.insert(parse(d)))
      drugs.size
    }

  def parse(value: ujson.Value): DrugRecord = {
    val o = value.obj
    val details = ujson.Obj()
    o.foreach((key, item) => if (!reserved.contains(key)) details.value.put(key, item))
    val molecule = o("molecule")
    val atoms = molecule("atoms").arr.toSeq.zipWithIndex.map { (atom, index) =>
      val t = atom.arr
      Atom(index, t(0).str, t(1).num, t(2).num, t(3).num)
    }
    val bonds = molecule("bonds").arr.toSeq.map { bond =>
      val t = bond.arr
      Bond(t(0).num.toInt, t(1).num.toInt, t(2).num.toInt)
    }
    DrugRecord(
      DrugRow(
        slug = o("slug").str,
        name = o("name").str,
        nameLat = o("nameLat").str,
        aliases = o("aliases").arr.map(_.str).toSeq,
        formula = o("formula").str,
        drugClass = o("drugClass").str,
        molarMass = o("molarMass").num,
        maxDailyMg = o("maxDailyMg").num,
        details = details
      ),
      Molecule(atoms, bonds)
    )
  }
}
