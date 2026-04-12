ThisBuild / version := "0.1.0-SNAPSHOT"

ThisBuild / scalaVersion := "3.3.7"

libraryDependencies += "com.lihaoyi" %% "ujson" % "3.1.3"

libraryDependencies += "com.lihaoyi" %% "upickle" % "3.1.0"

lazy val root = (project in file("."))
  .settings(
    name := "MuseumHeist"
  )
libraryDependencies += "org.scalafx" % "scalafx_3" % "22.0.0-R33"