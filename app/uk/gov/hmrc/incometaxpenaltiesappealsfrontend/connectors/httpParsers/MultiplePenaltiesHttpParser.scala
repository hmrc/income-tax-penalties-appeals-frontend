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

import play.api.http.Status._
import play.api.libs.json.JsSuccess
import uk.gov.hmrc.http.{HttpReads, HttpResponse}
import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.models.appeals.MultiplePenaltiesData
import play.api.Logging
import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.utils.PagerDutyHelper
import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.utils.PagerDutyHelper.PagerDutyKeys._


object MultiplePenaltiesHttpParser  extends Logging {
  type MultiplePenaltiesResponse = Either[ErrorResponse, MultiplePenaltiesData]


  implicit object MultiplePenaltiesResponseReads extends HttpReads[MultiplePenaltiesResponse] {
    val startOfLogging = "[MultiplePenaltiesHttpParser][MultiplePenaltiesResponseReads] -"

    def read(method: String, url: String, response: HttpResponse): MultiplePenaltiesResponse = {
      response.status match {
        case OK =>
          logger.debug(s"$startOfLogging Received $OK Response from penalties backend")
          response.json.validate[MultiplePenaltiesData](using MultiplePenaltiesData.format) match {
            case JsSuccess(model, _) => Right(model)
            case _ =>
              logger.error(s"$startOfLogging Failed to parse multiple penalties response")
              PagerDutyHelper.log("MultiplePenaltiesResponseReads", "read", INVALID_JSON_RECEIVED_FROM_PENALTIES)
              Left(InvalidJson)
          }
        case NO_CONTENT =>
          logger.debug(s"$startOfLogging $NO_CONTENT returned from penalties backend")
          Left(NoContent)
        case CONFLICT =>
          logger.warn(s"$startOfLogging Conflict status has been returned")
          Left(UnexpectedFailure(CONFLICT, response.body))
        case status =>
          PagerDutyHelper.logStatusCode("MultiplePenaltiesResponseReads", "read", status)(RECEIVED_4XX_FROM_PENALTIES, RECEIVED_5XX_FROM_PENALTIES)
          logger.error(s"$startOfLogging Unexpected response, status $status returned")
          Left(UnexpectedFailure(status, s"Unexpected response, status $status returned"))
      }
    }
  }
}
