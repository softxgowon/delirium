package delirium

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class RoutesSpec extends AnyFlatSpec with Matchers {
  private val service = new DrugService(Fixtures.repository())

  "Routes" should "отвечать на health" in {
    val (status, body) = Routes.handle(service, "GET", "/api/health", Map.empty)
    status shouldBe 200
    body("status").str shouldBe "ok"
  }

  it should "искать препараты по параметру q" in {
    val (status, body) = Routes.handle(service, "GET", "/api/drugs", Map("q" -> "aqua"))
    status shouldBe 200
    body.arr should have size 1
  }

  it should "отдавать карточку препарата" in {
    val (status, body) = Routes.handle(service, "GET", "/api/drugs/water", Map.empty)
    status shouldBe 200
    body("slug").str shouldBe "water"
  }

  it should "возвращать 404 для неизвестного препарата и маршрута" in {
    Routes.handle(service, "GET", "/api/drugs/none", Map.empty)._1 shouldBe 404
    Routes.handle(service, "GET", "/api/nothing", Map.empty)._1 shouldBe 404
  }

  it should "отвечать 204 на preflight-запрос" in {
    Routes.handle(service, "OPTIONS", "/api/drugs", Map.empty)._1 shouldBe 204
  }

  "parseQuery" should "разбирать и декодировать параметры" in {
    Routes.parseQuery("q=%D0%B3%D0%B0%D0%BB%D0%BE&x=1") shouldBe Map("q" -> "гало", "x" -> "1")
    Routes.parseQuery(null) shouldBe Map.empty
  }
}
