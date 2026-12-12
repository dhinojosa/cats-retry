import _root_.scalafix.sbt.BuildInfo

ThisBuild / scalaVersion   := "3.3.8"
ThisBuild / publish / skip := true
ThisBuild / scalafmtConfig := (ThisBuild / baseDirectory).value.getParentFile / ".scalafmt.conf"

lazy val root = project
  .in(file("."))
  .aggregate(rules, input, output, tests)

lazy val rules = project
  .in(file("rules"))
  .settings(
    libraryDependencies +=
      ("ch.epfl.scala" %% "scalafix-core" % BuildInfo.scalafixVersion)
        .cross(CrossVersion.for3Use2_13)
  )

lazy val input = project
  .in(file("input"))
  .settings(
    semanticdbEnabled := true,
    libraryDependencies ++= Seq(
      "com.github.cb372" %% "cats-retry"     % "4.0.0",
      "com.github.cb372" %% "cats-retry-mtl" % "4.0.0"
    )
  )

lazy val output = project
  .in(file("output"))
  .settings(
    libraryDependencies ++= Seq(
      "org.typelevel" %% "cats-retry"     % "5.0.0",
      "org.typelevel" %% "cats-retry-mtl" % "5.0.0"
    )
  )

lazy val tests = project
  .in(file("tests"))
  .dependsOn(rules)
  .enablePlugins(ScalafixTestkitPlugin)
  .settings(
    scalafixTestkitInputScalaVersion       := (input / scalaVersion).value,
    scalafixTestkitInputScalacOptions      := (input / Compile / scalacOptions).value,
    scalafixTestkitInputClasspath          := (input / Compile / fullClasspath).value,
    scalafixTestkitInputSourceDirectories  := (input / Compile / unmanagedSourceDirectories).value,
    scalafixTestkitOutputSourceDirectories := (output / Compile / unmanagedSourceDirectories).value
  )
