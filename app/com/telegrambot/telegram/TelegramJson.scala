package com.telegrambot.telegram

import play.api.libs.json.*


/**
 * This object teaches Play JSON how to:
 * - read JSON into our case classes (Reads)
 * - write our case classes back into JSON (Writes)
 * OFormat = both Reads + Writes.
 */

object TelegramJson {
  given OFormat[TgChat] = Json.format[TgChat]
  given OFormat[TgMessage] = Json.format[TgMessage]
  given OFormat[TgUpdate] = Json.format[TgUpdate]
}

export TelegramJson.given
