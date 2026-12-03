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

package uk.gov.hmrc.incometaxpenaltiesappealsfrontend.services.mocks

import org.scalamock.scalatest.MockFactory
import org.scalatest.TestSuite
import uk.gov.hmrc.http.HeaderCarrier
import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.models.audit.AuditModel
import uk.gov.hmrc.incometaxpenaltiesappealsfrontend.services.AuditService
import scala.annotation.unused

trait MockAuditService extends MockFactory { this: TestSuite =>

  val stubAuditService: AuditService = stub[AuditService]
  
  val mockAuditService: AuditService = mock[AuditService]


  def stubAuditEvent(): Unit =
    (stubAuditService.audit(_: AuditModel)(_: HeaderCarrier)).when(*, *).returns(())


  def verifyAuditEvent(model: AuditModel): Unit =
    (stubAuditService.audit(_: AuditModel)(_:HeaderCarrier)).verify(model, *).once()

  def mockAudit(@unused auditModel: AuditModel): Unit =
    (mockAuditService.audit(_: AuditModel)(_: HeaderCarrier)).expects(*,*).returning(())
}
