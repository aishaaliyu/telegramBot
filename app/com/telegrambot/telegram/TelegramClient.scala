package com.telegrambot.telegram

import javax.inject.*
import play.api.Configuration
import play.api.libs.json.Json
import play.api.libs.ws.WSClient

import play.api.libs.ws.JsonBodyWritables.writeableOf_JsValue

import scala.concurrent.{ExecutionContext, Future}

@Singleton
final class TelegramClient @Inject()(
                                      ws: WSClient,
                                      config: Configuration
                                    )(implicit ec: ExecutionContext) {

  //get telegram token
  private val token: String = config.get[String]("telegram.token")
  private val baseUrl: String = config.getOptional[String]("telegram.apiBaseUrl").getOrElse("https://api.telegram.org")

  private def api(method: String) =
    ws.url(s"$baseUrl/bot$token/$method")
      .addHttpHeaders("Content-Type" -> "application/json")

  
  //calls sendMessage endpoint and sends a message to the chat bot
  def sendMessage(chatId: Long, text: String): Future[Unit] = {
    val body = Json.obj("chat_id" -> chatId, "text" -> text)
    api("sendMessage").post(body).map(_ => ())
  }
}
