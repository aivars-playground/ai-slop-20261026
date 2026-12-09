ThisBuild / scalaVersion := "2.13.18"


fork := true
javaOptions ++= Seq("-Dio.netty.tryReflectionSetAccessible=true")

libraryDependencies += "org.apache.spark" %% "spark-connect-client-jvm" % "4.3.0" excludeAll ExclusionRule(organization = "com.google.guava")

lazy val root = (project in file("."))
  .settings(
    name := "spark-connect-example",
  )
