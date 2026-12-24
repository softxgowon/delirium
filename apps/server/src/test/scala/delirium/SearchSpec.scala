package delirium

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class SearchSpec extends AnyFlatSpec with Matchers {
  "normalize" should "приводить регистр и заменять ё на е" in {
    Search.normalize("  ГалоПеридол Ё ") shouldBe "галоперидол е"
  }

  it should "возвращать пустую строку для null" in {
    Search.normalize(null) shouldBe ""
  }

  "haystack" should "объединять названия и торговые названия" in {
    Search.haystack("Сертралин", "Sertraline", Seq("Золофт")) shouldBe "сертралин sertraline золофт"
  }

  "escapeLike" should "экранировать служебные символы like" in {
    Search.escapeLike("50%_x\\") shouldBe "50\\%\\_x\\\\"
  }
}
