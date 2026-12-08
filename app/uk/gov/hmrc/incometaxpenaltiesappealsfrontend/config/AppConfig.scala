/*
 * Copyright 2024 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.incometaxpenaltiesappealsfrontend.config

import play.api.Configuration
import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.featureswitch.core.config.{EnableTimeMachineBanner, FeatureSwitching, UseStubForBackend, UseStubForMessageFrontend}
import play.api.Logging
import uk.gov.hmrc.play.bootstrap.config.ServicesConfig

import java.time.LocalDate
import javax.inject.{Inject, Singleton}
import scala.concurrent.duration.{Duration, FiniteDuration}
import scala.util.Try

@Singleton
class AppConfig @Inject()(val config: Configuration, servicesConfig: ServicesConfig) extends FeatureSwitching with Logging {

  val appConfig: AppConfig = this

  val welshLanguageSupportEnabled: Boolean = config.getOptional[Boolean]("features.welsh-language-support").getOrElse(false)

  lazy val ITSAPenaltiesAppealsHomeUrl: Boolean => String = isAgent => {
    s"/appeal-penalty/self-assessment${if (isAgent) "/agent-appeal-start" else "/appeal-start"}"
  }
  val alphaBannerUrl: String = servicesConfig.getString("alpha-banner-url")

  def getFeatureSwitchValue(feature: String): Boolean = config.get[Boolean](feature)

  def getCheckboxFeatureSwitchValues(checkboxList: String): Seq[String] = config.get[Seq[String]](checkboxList)

  def selfUrl: String = servicesConfig.baseUrl("income-tax-penalties-appeals-frontend")

  def incomeTaxPenaltiesFrontendBaseUrl: String = servicesConfig.baseUrl("income-tax-penalties-frontend")

  def penaltiesServiceBaseUrl: String =
    if (isEnabled(UseStubForBackend)) s"${servicesConfig.baseUrl("income-tax-penalties-stubs")}/income-tax-penalties-stubs"
    else s"${servicesConfig.baseUrl("penalties")}/penalties"

  def messagesFrontendBaseUrl: String =
    if (isEnabled(UseStubForMessageFrontend)) s"${servicesConfig.baseUrl("income-tax-penalties-stubs")}/income-tax-penalties-stubs"
    else servicesConfig.baseUrl("message-frontend")

  def upscanInitiateBaseUrl: String = servicesConfig.baseUrl("upscan-initiate")

  def btaBaseUrl: String = servicesConfig.baseUrl("business-tax-account")

  def incomeTaxSessionDataBaseUrl: String = servicesConfig.baseUrl("income-tax-session-data")

  val appName: String = servicesConfig.getString("appName")

  def appealLPPDataForPenaltyUrl(penaltyId: String, nino: String, isAdditional: Boolean): String =
    s"$penaltiesServiceBaseUrl/ITSA/appeals-data/late-payments/NINO/$nino?penaltyId=$penaltyId&isAdditional=$isAdditional"

  def appealLSPDataForPenaltyUrl(penaltyId: String, nino: String): String =
    s"$penaltiesServiceBaseUrl/ITSA/appeals-data/late-submissions/NINO/$nino?penaltyId=$penaltyId"

  def multiplePenaltyDataUrl(penaltyId: String, nino: String): String =
    s"$penaltiesServiceBaseUrl/ITSA/appeals-data/multiple-penalties/NINO/$nino?penaltyId=$penaltyId"

  def submitAppealUrl(nino: String, isLPP: Boolean, penaltyNumber: String, correlationId: String, isMultiAppeal: Boolean): String =
    s"$penaltiesServiceBaseUrl/ITSA/appeals/submit-appeal/NINO/$nino?isLPP=$isLPP&penaltyNumber=$penaltyNumber&correlationId=$correlationId&isMultiAppeal=$isMultiAppeal"

  lazy val signInUrl: String = config.get[String]("signIn.url")
  lazy val signOutUrl: String = config.get[String]("signOut.url")

  lazy val surveyOrigin: String = servicesConfig.getString("exit-survey-origin")
  lazy val survey = s"""${servicesConfig.getString("feedback-frontend-host")}/feedback/$surveyOrigin"""

  lazy val penaltiesHomePage: Boolean => String = isAgent => {
    val url = config.get[String]("urls.incomeTaxPenaltiesHome")
    s"$url${if(isAgent) "/agent" else ""}"
  }

  lazy val cessationRedirectUrl: Boolean => String = isAgent => {
    if (isAgent) {
      viewAndChangeBaseUrl + "/manage-self-assessment/businesses/agents/manage-your-businesses"
    } else {
      viewAndChangeBaseUrl + "/manage-self-assessment/businesses/manage-your-businesses"
    }
  }

  lazy val mongoTTL: Duration = config.get[Duration]("mongodb.ttl")

  lazy val numberOfCharsInTextArea: Int = config.get[Int]("constants.numberOfCharsInTextArea")
  lazy val lateDays: Int = config.get[Int]("constants.lateDays")
  lazy val bereavementLateDays: Int = config.get[Int]("constants.bereavementLateDays")

  lazy val host: String = config.get[String]("income-tax-penalties-appeals-frontend-host")
  lazy val upscanCallbackBaseUrl: String = config.get[String]("upscan.callback.base")

  lazy val upscanMinFileSize: Int = config.get[Int]("upscan.minFileSize")
  lazy val upscanMaxFileSize: Int = config.get[Int]("upscan.maxFileSize")
  lazy val upscanMaxFileSizeMB: Int = upscanMaxFileSize / 1024 / 1024
  lazy val upscanMaxNumberOfFiles: Int = config.get[Int]("upscan.maxNumberOfFiles")
  lazy val upscanAcceptedMimeTypes: String = config.get[String]("upscan.acceptedMimeTypes")
  lazy val upscanCheckInterval: FiniteDuration = config.get[FiniteDuration]("upscan.checkInterval")
  lazy val upscanTimeout: FiniteDuration = config.get[FiniteDuration]("upscan.timeout")

  lazy val viewAndChangeBaseUrl: String = config.get[String]("urls.viewAndChangeBaseUrl")

  lazy val viewAndChangeSAHomepageUrl: Boolean => String = isAgent => {
    if (isAgent) {
      viewAndChangeBaseUrl + "/report-quarterly/income-and-expenses/view/agents/client-income-tax"
    } else {
      viewAndChangeBaseUrl + "/report-quarterly/income-and-expenses/view"
    }
  }

  lazy val enterClientUTRVandCUrl: String = config.get[String]("income-tax-view-change.enterClientUTR.url")

  lazy val timeMachineEnabled: Boolean =
    config.get[Boolean]("timemachine.enabled")

  lazy val timeMachineDate: String =
    config.get[String]("timemachine.date")

  def isTimeMachineBannerEnabled: Boolean = {
    if (isEnabled(EnableTimeMachineBanner)) {
      logger.info(s"Time machine banner is enabled - current time machine date is ${optCurrentDate.getOrElse(LocalDate.now())}")
      true
    } else {
      logger.info(s"Time machine banner is disabled - current time machine date is ${optCurrentDate.getOrElse(LocalDate.now())}")
      false
    }
  }

  def optCurrentDate: Option[LocalDate] = {
    if(timeMachineEnabled) {
      val optDateString = sys.props.get(TIME_MACHINE_NOW).getOrElse(timeMachineDate)
      Try(LocalDate.parse(optDateString, timeMachineDateFormatter)).toOption
    } else {
      None
    }
  }

  // Service Navigation Links
  lazy val ptaFrontendBase: String = servicesConfig.getString("urls.personalTaxAccountBaseUrl")
  lazy val btaFrontendBase: String = servicesConfig.getString("urls.businessTaxAccountBaseUrl")
  lazy val helpAndContactBase: String = servicesConfig.getString("urls.helpAndContactFrontendBaseUrl")
  lazy val trackingBase: String = servicesConfig.getString("urls.trackingFrontendBaseUrl")

  lazy val businessTaxAccountManageAccountUrl: String = s"$btaFrontendBase/manage-account"
  lazy val businessTaxAccountMessagesUrl: String = s"$btaFrontendBase/messages"
  lazy val businessTaxAccountHelpUrl: String = s"$helpAndContactBase/business-account/help"

  lazy val personalTaxAccountMessagesUrl: String = s"$ptaFrontendBase/messages"
  lazy val personalTaxAccountCheckProgressUrl: String = s"$trackingBase/track"
  lazy val personalTaxAccountProfileUrl: String = s"$ptaFrontendBase/profile-and-settings"
  lazy val personalTaxAccountBtaUrl: String = s"$btaFrontendBase"
  
  val reasonableExcuseUrl: String = "https://www.gov.uk/tax-appeals/reasonable-excuses"

  val agentGuidanceUrl: String = "https://www.gov.uk/guidance/choose-agents-for-making-tax-digital-for-income-tax"

}
