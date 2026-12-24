package delirium

final case class DrugRow(
    slug: String,
    name: String,
    nameLat: String,
    aliases: Seq[String],
    formula: String,
    drugClass: String,
    molarMass: Double,
    maxDailyMg: Double,
    details: ujson.Value
)

final case class Atom(idx: Int, element: String, x: Double, y: Double, z: Double)

final case class Bond(a: Int, b: Int, order: Int)

final case class Molecule(atoms: Seq[Atom], bonds: Seq[Bond])

final case class DrugRecord(drug: DrugRow, molecule: Molecule)
