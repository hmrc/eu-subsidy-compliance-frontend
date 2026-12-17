import scoverage.ScoverageKeys
import uk.gov.hmrc.DefaultBuildSettings

val appName = "eu-subsidy-compliance-frontend"

ThisBuild / majorVersion := 0
ThisBuild / scalaVersion := "3.3.7"

PlayKeys.playDefaultPort := 9093

val routesSettings: Seq[Setting[_]] = Seq(
  routesImport ++= Seq(
    "uk.gov.hmrc.eusubsidycompliancefrontend.models.types._",
    "uk.gov.hmrc.eusubsidycompliancefrontend.models.types.EmailStatus._"
  )
)

lazy val microservice = Project(appName, file("."))
  .enablePlugins(play.sbt.PlayScala, SbtDistributablesPlugin)
  .disablePlugins(JUnitXmlReportPlugin) // Required to prevent https://github.com/scalatest/scalatest/issues/1427
  .settings(
    libraryDependencies ++= AppDependencies.compile ++ AppDependencies.test,
    excludeDependencies ++= Seq(
      ExclusionRule("com.rabbitmq", "amqp-client"),
      ExclusionRule("io.netty", "netty-codec-base"),
      ExclusionRule("io.netty", "netty-handler")
    ),
    Assets / pipelineStages := Seq(gzip),
    scalacOptions += "-Wconf:src=routes/.*:s",
    scalacOptions += "-Wconf:src=target/.*:s"
  )
  .settings(routesSettings: _*)
  .settings(
    TwirlKeys.templateImports ++= Seq(
      "uk.gov.hmrc.govukfrontend.views.html.components._",
      "uk.gov.hmrc.hmrcfrontend.views.html.components._"
    ),
    ScoverageKeys.coverageExcludedFiles := "<empty>;Reverse.*;.*filters.*;.*handlers.*;.*components.*;.*repositories.*;.*config.*;" +
      ".*BuildInfo.*;.*javascript.*;.*Routes.*;.*GuiceInjector;" +
      ".*ControllerConfiguration;.*testonly.*;.*models.*;.*views.*;.*job.*;.*connectors.EuropaConnector;.*connectors.ProxiedHttpClient;.*controllers.test.*;.*journeys.NilReturnJourney;.*journeys.UndertakingJourney;.*util.TimeProvider;.*persistence.*;",
    ScoverageKeys.coverageMinimumStmtTotal := 30,
    ScoverageKeys.coverageFailOnMinimum := false,
    ScoverageKeys.coverageHighlighting := true
  )

lazy val it = project
  .enablePlugins(PlayScala)
  .dependsOn(microservice % "test->test")
  .settings(DefaultBuildSettings.itSettings())

lazy val testSettings = Seq(
  fork := true,
  javaOptions ++= Seq(
    // Uncomment this to use a separate conf for tests
    // "-Dconfig.resource=test.application.conf",
    "-Dlogger.resource=logback-test.xml"
  )
)

//Check both integration and normal scopes so formatAndTest can be applied when needed more easily.
Test / test := (Test / test)
  .dependsOn(scalafmtCheckAll)
  .value

addCommandAlias("precommit", ";scalafmt;test:scalafmt;it/Test/scalafmt;coverage;test;it/test;coverageReport")
