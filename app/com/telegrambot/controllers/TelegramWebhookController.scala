package com.telegrambot.controllers

import javax.inject.*
import org.apache.pekko.actor.typed.ActorRef
import play.api.Configuration
import play.api.libs.json.{JsError, JsSuccess, JsValue}
import play.api.mvc.*
import com.telegrambot.telegram.TelegramJson.given_OFormat_TgUpdate
import com.telegrambot.telegram.*
import org.apache.pekko.http.scaladsl.model.HttpCharsetRange.*

import scala.concurrent.ExecutionContext

@Singleton
final class TelegramWebhookController @Inject()(
   cc: ControllerComponents,
   bot: ActorRef[BotActor.Command],
   config: Configuration
 )(implicit ec: ExecutionContext)
  extends AbstractController(cc) {

  private val secretHeader = "X-Telegram-Bot-Api-Secret-Token"
  private val expectedSecretOpt: Option[String] = config.getOptional[String]("telegram.webhookSecret")

  def webhook: Action[JsValue] = Action(parse.json) { request =>
    val secretOk = expectedSecretOpt.forall { expected =>
      request.headers.get(secretHeader).contains(expected)
    }
    if (!secretOk) Unauthorized
    else {
      request.body.validate[TgUpdate] match {
        case JsSuccess(update, _) =>
          bot ! BotActor.ProcessUpdate(update)
          Ok("received")
        case JsError(_) =>
          BadRequest
      }
    }
  }
}
