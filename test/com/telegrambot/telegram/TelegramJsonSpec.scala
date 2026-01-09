package com.telegrambot.telegram

import org.scalatestplus.play.PlaySpec
import play.api.libs.json.*

final class TelegramJsonSpec extends PlaySpec {

  import TelegramJson.given

  "TelegramJson" must {

    "deserialize a TgUpdate with nested message/chat" in {
      val js = Json.parse(
        """{
          |  "update_id": 1,
          |  "message": {
          |    "message_id": 10,
          |    "date": 1700000000,
          |    "chat": { "id": 123, "type": "private" },
          |    "text": "hi"
          |  }
          |}""".stripMargin
      )

      val upd = js.as[TgUpdate]
      upd.update_id mustBe 1L
      upd.message.isDefined mustBe true
      upd.message.get.chat.id mustBe 123L
      upd.message.get.text mustBe Some("hi")
    }

    "fail deserialization when required fields are missing" in {
      val js = Json.parse("""{ "message": { "message_id": 1 } }""")
      js.validate[TgUpdate].isError mustBe true
    }
  }
}
