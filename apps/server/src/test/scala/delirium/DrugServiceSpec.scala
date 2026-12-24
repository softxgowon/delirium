package delirium

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class DrugServiceSpec extends AnyFlatSpec with Matchers {
  private val service = new DrugService(Fixtures.repository())

  "search" should "находить препарат по торговому названию с буквой ё" in {
    val result = service.search("елка")
    result.arr.map(_("slug").str).toList shouldBe List("water")
  }

  it should "возвращать пустой список, если совпадений нет" in {
    service.search("нетакого").arr shouldBe empty
  }

  "detail" should "собирать карточку с молекулой, отсортированной по номерам атомов" in {
    val detail = service.detail("water").get
    detail("mechanism").str shouldBe "тест"
    detail("molarMass").num shouldBe 18.015
    detail("molecule")("atoms").arr.map(_(0).str).toList shouldBe List("O", "H", "H")
    detail("molecule")("bonds").arr should have size 2
  }

  it should "возвращать None для неизвестного препарата" in {
    service.detail("unknown") shouldBe None
  }

  "elements" should "отдавать словарь элементов" in {
    service.elements()("O")("name").str shouldBe "Кислород"
  }
}
