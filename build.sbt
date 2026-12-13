inThisBuild(
  Seq(
    scalaVersion       := "3.3.8",
    crossScalaVersions := Seq(scalaVersion.value),
    tlJdkRelease       := Some(17),
    tlBaseVersion      := "5.0",
    organization       := "org.typelevel",
    licenses           := Seq(License.Apache2),
    startYear          := Some(2018),
    homepage           := Some(url("https://typelevel.org/cats-retry/")),
    developers         := List(
      Developer(
        id = "cb372",
        name = "Chris Birchall",
        email = "chris.birchall@gmail.com",
        url = url("https://github.com/cb372")
      ),
      Developer(
        id = "LukaJCB",
        name = "Luka Jacobowitz",
        email = "luka.jacobowitz@gmail.com",
        url = url("https://github.com/LukaJCB")
      ),
      Developer(
        id = "AlejandroBudy",
        name = "Alejandro Torres",
        email = "alejandro.torres@xebia.com",
        url = url("https://github.com/AlejandroBudy")
      ),
      Developer(
        id = "ccantarero91",
        name = "Cristian Cantarero Dávila",
        email = "cristian.cantarero@xebia.com",
        url = url("https://github.com/ccantarero91")
      )
    ),
    githubWorkflowJavaVersions := Seq(JavaSpec.temurin("17")),
    githubWorkflowTargetTags   := Seq("v5.*"),
    tlCiReleaseBranches        := Seq("main"),
    tlSitePublishBranch        := None,
    tlCiHeaderCheck            := false
  )
)

// The migration rule has its own sbt build. Run it once in the JVM job.
ThisBuild / githubWorkflowBuild += WorkflowStep.Run(
  List("sbt verifyMigration"),
  name = Some("Test the cats-retry 4.x to 5.x migration"),
  cond = Some("matrix.project == 'rootJVM'")
)

val catsVersion             = "2.13.0"
val catsEffectVersion       = "3.7.1"
val catsMtlVersion          = "1.7.0"
val munitVersion            = "1.3.1"
val munitCatsEffectVersion  = "2.2.1"
val disciplineVersion       = "2.0.0"
val scalacheckEffectVersion = "2.1.0"

lazy val copyrightHeader = headerLicense := startYear.value.map { year =>
  HeaderLicense.ALv2(year.toString, "Chris Birchall and other contributors")
}

lazy val sharedTestSettings = Seq(
  libraryDependencies ++= Seq(
    "org.scalameta" %%% "munit-scalacheck"  % munitVersion           % Test,
    "org.typelevel" %%% "munit-cats-effect" % munitCatsEffectVersion % Test
  )
)

// Native artifacts were first added after 5.0.0.
lazy val nativeCompatibilitySettings = Seq(
  tlMimaPreviousVersions ~= (_ - "5.0.0")
)

lazy val core = crossProject(JVMPlatform, JSPlatform, NativePlatform)
  .crossType(CrossType.Full)
  .in(file("modules/core"))
  .settings(copyrightHeader, sharedTestSettings)
  .settings(
    name := "cats-retry",
    libraryDependencies ++= Seq(
      "org.typelevel" %%% "cats-core"         % catsVersion,
      "org.typelevel" %%% "cats-effect"       % catsEffectVersion,
      "org.typelevel" %%% "cats-laws"         % catsVersion             % Test,
      "org.typelevel" %%% "discipline-munit"  % disciplineVersion       % Test,
      "org.typelevel" %%% "scalacheck-effect" % scalacheckEffectVersion % Test
    )
  )
  .nativeSettings(nativeCompatibilitySettings)

lazy val mtl = crossProject(JVMPlatform, JSPlatform, NativePlatform)
  .crossType(CrossType.Full)
  .in(file("modules/mtl"))
  .dependsOn(core)
  .settings(copyrightHeader, sharedTestSettings)
  .settings(
    name                                    := "cats-retry-mtl",
    libraryDependencies += "org.typelevel" %%% "cats-mtl" % catsMtlVersion
  )
  .nativeSettings(nativeCompatibilitySettings)

lazy val docs = project
  .in(file("modules/docs"))
  .enablePlugins(TypelevelSitePlugin, NoPublishPlugin)
  .settings(copyrightHeader)
  .dependsOn(core.jvm, mtl.jvm)
  .settings(
    name := "cats-retry",
    Compile / scalacOptions ~= (_.filterNot(_.startsWith("-Wunused"))),
    moduleName                                     := "cats-retry-docs",
    libraryDependencies += "software.amazon.awssdk" % "dynamodb" % "2.29.43"
  )

lazy val root = tlCrossRootProject.aggregate(core, mtl)

lazy val verifyMigration = taskKey[Unit]("Test the Scalafix migration and compile its expected output")

verifyMigration := {
  val migrationBuild = baseDirectory.value / "scalafix"
  val command        = Seq("sbt", "tests / test", "output / compile")
  if (scala.sys.process.Process(command, migrationBuild).! != 0)
    sys.error("Scalafix migration verification failed")
}

Global / tlCommandAliases ++= Map(
  "format" -> List("scalafmtAll", "scalafmtSbt"),
  "verify" -> List(
    "headerCheckAll",
    "scalafmtCheckAll",
    "scalafmtSbtCheck",
    "githubWorkflowCheck",
    "test",
    "mimaReportBinaryIssues",
    "doc",
    "docs/tlSite",
    "verifyMigration"
  )
)
