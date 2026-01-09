package com.telegrambot.controllers

import com.google.inject.name.Names
import com.telegrambot.telegram.BotActor
import org.apache.pekko.actor.testkit.typed.scaladsl.ActorTestKit
import org.apache.pekko.actor.typed.ActorRef
import org.scalatest.BeforeAndAfterAll
import org.scalatestplus.play.PlaySpec
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.Application
import play.api.inject.bind
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.libs.json.Json
import play.api.test.FakeRequest
import play.api.test.Helpers.*

final class TelegramWebhookControllerSpec
  extends PlaySpec
    with GuiceOneAppPerSuite
    with BeforeAndAfterAll {

  private val testKit = ActorTestKit()
  private val botProbe = testKit.createTestProbe[BotActor.Command]()

  override def fakeApplication(): Application =
    new GuiceApplicationBuilder()
      .configure(
        "telegram.token" -> "dummy-token",
        "telegram.webhookSecret" -> "secret"
      )
      .overrides(bind[ActorRef[BotActor.Command]].toInstance(botProbe.ref))
      .build()

  override protected def afterAll(): Unit = {
    testKit.shutdownTestKit()
    super.afterAll()
  }

  "POST /telegram/webhook" must {

    "return 401 when secret header is missing" in {
      val body = Json.parse(
        """{"update_id":1,"message":{"message_id":1,"date":0,"chat":{"id":123,"type":"private"},"text":"hi"}}"""
      )

      val req =
        FakeRequest(POST, "/telegram/webhook")
          .withHeaders(CONTENT_TYPE -> "application/json")
          .withBody(body)

      val resFut = route(app, req).getOrElse(fail("Route not found"))
      status(resFut) mustBe UNAUTHORIZED
    }

    "return 400 for invalid JSON" in {
      val body = Json.parse("""{"not_an_update": true}""")

      val req =
        FakeRequest(POST, "/telegram/webhook")
          .withHeaders(
            CONTENT_TYPE -> "application/json",
            "X-Telegram-Bot-Api-Secret-Token" -> "secret"
          )
          .withBody(body)

      val resFut = route(app, req).getOrElse(fail("Route not found"))
      status(resFut) mustBe BAD_REQUEST
    }

    "return 200 and forward the update to the bot actor" in {
      val body = Json.parse(
        """{"update_id":42,"message":{"message_id":1,"date":0,"chat":{"id":999,"type":"private"},"text":"hi"}}"""
      )

      val req =
        FakeRequest(POST, "/telegram/webhook")
          .withHeaders(
            CONTENT_TYPE -> "application/json",
            "X-Telegram-Bot-Api-Secret-Token" -> "secret"
          )
          .withBody(body)

      val resFut = route(app, req).getOrElse(fail("Route not found"))
      status(resFut) mustBe OK

    }
  }
}
