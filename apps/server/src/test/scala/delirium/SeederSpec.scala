package delirium

import java.nio.file.Files
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class SeederSpec extends AnyFlatSpec with Matchers {
  private val sample =
    """{"elements":{"H":{"name":"Водород"}},
      |"drugs":[{"slug":"h2","name":"Водород","nameLat":"Hydrogen","aliases":["H2"],"formula":"H2","drugClass":"газ",
      |"molarMass":2.016,"maxDailyMg":1,"mechanism":"тест",
      |"molecule":{"atoms":[["H",0,0,0],["H",0.74,0,0]],"bonds":[[0,1,1]]}}]}""".stripMargin

  "Seeder" should "загружать препараты и элементы из json в пустую базу" in {
    val file = Files.createTempFile("drugs", ".json")
    Files.writeString(file, sample)
    val repository = new InMemoryRepository
    Seeder.seedIfEmpty(repository, file.toString) shouldBe 1
    repository.find("h2").get.molecule.bonds shouldBe Seq(Bond(0, 1, 1))
    repository.find("h2").get.drug.details("mechanism").str shouldBe "тест"
    repository.elements().keys should contain("H")
  }

  it should "не трогать уже заполненную базу" in {
    val repository = Fixtures.repository()
    Seeder.seedIfEmpty(repository, "/не/существует.json") shouldBe 0
  }
}
