package com.telegrambot.telegram

import org.apache.pekko.actor.testkit.typed.scaladsl.ActorTestKit
import org.mockito.ArgumentMatchers.*
import org.mockito.Mockito
import org.scalatest.BeforeAndAfterAll
import org.scalatestplus.play.PlaySpec

import scala.concurrent.{ExecutionContext, Future}

final class sBotActorSpec extends PlaySpec with BeforeAndAfterAll {

  private val testKit = ActorTestKit()
  private given ExecutionContext = testKit.system.executionContext

  override protected def afterAll(): Unit = {
    testKit.shutdownTestKit()
    super.afterAll()
  }

  "BotActor" must {

    "echo message text back to the same chat" in {
      val client = Mockito.mock(classOf[TelegramClient])
      Mockito.when(client.sendMessage(123L, "Echo: hi")).thenReturn(Future.successful(()))

      val bot = testKit.spawn(BotActor.apply(client))

      bot ! BotActor.ProcessUpdate(
        TgUpdate(
          update_id = 1L,
          message = Some(
            TgMessage(
              message_id = 1L,
              date = 0L,
              chat = TgChat(id = 123L, `type` = "private"),
              text = Some("hi")
            )
          )
        )
      )

      Mockito.verify(client, Mockito.timeout(1000)).sendMessage(123L, "Echo: hi")
    }

    "do nothing when update has no message" in {
      val client = Mockito.mock(classOf[TelegramClient])
      val bot = testKit.spawn(BotActor.apply(client))

      bot ! BotActor.ProcessUpdate(TgUpdate(1L, None))

      Mockito.verify(client, Mockito.timeout(300).times(0)).sendMessage(anyLong(), anyString())
    }
  }
}
