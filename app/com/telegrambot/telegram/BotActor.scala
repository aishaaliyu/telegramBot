package com.telegrambot.telegram

import com.google.inject.Provides
import org.apache.pekko.actor.typed.Behavior
import org.apache.pekko.actor.typed.scaladsl.Behaviors
import play.api.libs.concurrent.ActorModule

import scala.concurrent.ExecutionContext
import scala.util.{Failure, Success, Try}

object BotActor extends ActorModule {

  sealed trait Command
  final case class ProcessUpdate(update: TgUpdate) extends Command
  private final case class SendDone(result: Try[Unit]) extends Command

  override type Message = Command

  @Provides
  def apply(client: TelegramClient)(implicit ec: ExecutionContext): Behavior[Command] =
    Behaviors.setup { ctx =>
      Behaviors.receiveMessage {
        case ProcessUpdate(update) =>
          update.message match {
            case Some(msg) =>
              msg.text.foreach { text =>
                ctx.pipeToSelf(client.sendMessage(msg.chat.id, s"Echo: $text")) {
                  case Success(_) => SendDone(Success(()))
                  case Failure(e) => SendDone(Failure(e))
                }
              }
            case None => ()
          }
          Behaviors.same

        case SendDone(_) =>
          Behaviors.same
      }
    }
}

