ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.3.7"

val PekkoVersion = "1.0.3"

lazy val root = (project in file("."))
  .enablePlugins(play.sbt.PlayScala)
  .settings(
    name := "telegram-bot-pekko-play",
    libraryDependencies ++= Seq(
      guice,
      ws,
      "org.scalatestplus.play" %% "scalatestplus-play" % "7.0.2" % Test,
      "org.apache.pekko" %% "pekko-actor-testkit-typed" % PekkoVersion % Test,
      "org.mockito" % "mockito-core" % "5.3.0" % Test,
    ),
    scalacOptions ++= Seq(
      "-deprecation",
      "-feature",
      "-unchecked"
    )
  )
