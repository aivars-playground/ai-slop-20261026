ThisBuild / scalaVersion := "2.13.18"

lazy val root = (project in file("."))
  .settings(
    name := "spark-session-wordcount",
    libraryDependencies ++= Seq(
      "org.apache.spark" %% "spark-sql" % "4.3.0"
    )
  )
