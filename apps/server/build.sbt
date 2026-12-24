ThisBuild / scalaVersion := "3.3.4"
ThisBuild / version := "1.0.0"

lazy val root = (project in file("."))
  .settings(
    name := "delirium-server",
    libraryDependencies ++= Seq(
      "com.lihaoyi" %% "ujson" % "4.0.2",
      "org.postgresql" % "postgresql" % "42.7.4",
      "com.zaxxer" % "HikariCP" % "5.1.0",
      "com.corundumstudio.socketio" % "netty-socketio" % "2.0.9",
      "ch.qos.logback" % "logback-classic" % "1.5.8",
      "org.scalatest" %% "scalatest" % "3.2.19" % Test
    ),
    scalacOptions ++= Seq("-deprecation", "-feature"),
    assembly / mainClass := Some("delirium.Main"),
    assembly / assemblyJarName := "delirium.jar",
    assembly / assemblyMergeStrategy := {
      case PathList("META-INF", "services", _*) => MergeStrategy.concat
      case PathList("META-INF", "versions", _*) => MergeStrategy.first
      case PathList("META-INF", _*)             => MergeStrategy.discard
      case "module-info.class"                  => MergeStrategy.discard
      case _                                    => MergeStrategy.first
    }
  )
