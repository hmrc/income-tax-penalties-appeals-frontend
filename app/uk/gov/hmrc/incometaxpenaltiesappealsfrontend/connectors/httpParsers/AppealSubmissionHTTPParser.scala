/*
 * Copyright 2023 HM Revenue & Customs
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

package uk.gov.hmrc.incometaxpenaltiesappealsfrontend.connectors.httpParsers

import play.api.http.Status.{CONFLICT, MULTI_STATUS, OK}
import play.api.Logging
import play.api.libs.json.JsSuccess
import uk.gov.hmrc.http.{HttpReads, HttpResponse}
import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.models.appeals.AppealSubmissionResponseModel
import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.utils.PagerDutyHelper
import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.utils.PagerDutyHelper.PagerDutyKeys._

object AppealSubmissionHTTPParser extends Logging {
  type AppealSubmissionResponse = Either[ErrorResponse, AppealSubmissionResponseModel]

  implicit object AppealSubmissionReads extends HttpReads[AppealSubmissionResponse] {
    val startOfLogging = "[AppealSubmissionParser][AppealSubmissionReads] -"

    def read(method: String, url: String, response: HttpResponse): AppealSubmissionResponse = {
      response.status match {
        case OK | MULTI_STATUS =>
          logger.debug(s"$startOfLogging Received ${response.status} Response from penalties backend")
          response.json.validate[AppealSubmissionResponseModel] match {
            case JsSuccess(model, _) => Right(model)
            case _ =>
              logger.error(s"$startOfLogging Failed to parse appeal submission response")
              PagerDutyHelper.log("AppealSubmissionReads", "read", INVALID_JSON_RECEIVED_FROM_PENALTIES)
              Left(InvalidJson)
          }
        case CONFLICT =>
          logger.warn(s"$startOfLogging Conflict status has been returned")
          Left(UnexpectedFailure(CONFLICT, response.body))
        case status =>
          PagerDutyHelper.logStatusCode("AppealSubmissionReads", "read", status)(RECEIVED_4XX_FROM_PENALTIES, RECEIVED_5XX_FROM_PENALTIES)
          logger.error(s"$startOfLogging Unexpected response, status $status returned")
          Left(UnexpectedFailure(status, response.body))
      }
    }
  }
}
