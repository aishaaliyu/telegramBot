package com.telegrambot.modules

import com.google.inject.AbstractModule
import play.api.libs.concurrent.PekkoGuiceSupport
import com.telegrambot.telegram.BotActor

/**
 * Allows workers (actors) to be created when the app starts.
 */
final class AppModule extends AbstractModule with PekkoGuiceSupport {
  override def configure(): Unit = {
    bindTypedActor(BotActor, "telegram-bot")
  }
}
