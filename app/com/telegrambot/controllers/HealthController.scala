package com.telegrambot.controllers

import javax.inject.*
import play.api.mvc.{AbstractController, Action, AnyContent, ControllerComponents}


//Used to check application is up and ok
@Singleton
final class HealthController @Inject()(cc: ControllerComponents) extends AbstractController(cc) {
  def ok: Action[AnyContent] = Action(Ok("OK"))
}
