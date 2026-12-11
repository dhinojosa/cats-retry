scalaVersion      := "3.3.6"
semanticdbEnabled := true
publish / skip    := true

libraryDependencies ++= Seq(
  "com.github.cb372" %% "cats-retry"     % "4.0.0",
  "com.github.cb372" %% "cats-retry-mtl" % "4.0.0"
)

scalafmtConfig :=
  baseDirectory.value.getParentFile / ".scalafmt.conf"
