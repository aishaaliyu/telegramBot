package com.telegrambot.telegram

/*Represents message updates*/
final case class TgUpdate(
  update_id: Long,
  message: Option[TgMessage]
)

/*Represents message*/
final case class TgMessage(
  message_id: Long,
  date: Long,
  chat: TgChat,
  text: Option[String]
)

/*Represents chat*/
final case class TgChat(
  id: Long,
  `type`: String
)
