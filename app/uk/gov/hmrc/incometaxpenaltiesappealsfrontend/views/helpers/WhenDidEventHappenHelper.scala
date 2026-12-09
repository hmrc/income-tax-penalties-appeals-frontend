/*
 * Copyright 2025 HM Revenue & Customs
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

package uk.gov.hmrc.incometaxpenaltiesappealsfrontend.views.helpers

import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.controllers.auth.models.CurrentUserRequestWithAnswers
import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.models.ReasonableExcuse
import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.models.ReasonableExcuse.{Health, Other}
import scala.annotation.unused

trait WhenDidEventHappenHelper {

  def healthHeading(isLPP: Boolean)(implicit @unused user: CurrentUserRequestWithAnswers[?]): String = {
    s"whenDidEventHappen.health${if(isLPP) ".lpp" else ".lsp"}.headingAndTitle"
  }

  def messageKeyPrefix(reason: ReasonableExcuse, isLPP: Boolean)(implicit @unused user: CurrentUserRequestWithAnswers[?]): String = {
    // messageKeyPrefix is used in WhenDidEventHappenForm and in WhenDidEventHappenSummary, the form needs to have a different message key for the error messages than the summary does for the label when the reason is Other or Health, as the summary needs to use the heading and title message key which includes the reason in it
    if (reason != Other && reason != Health) s"whenDidEventHappen.$reason" else {
      s"whenDidEventHappen.$reason${if (isLPP) ".lpp" else ".lsp"}"
    }
  }
}

object WhenDidEventHappenHelper extends WhenDidEventHappenHelper
