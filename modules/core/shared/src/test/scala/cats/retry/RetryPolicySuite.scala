/*
 * Copyright 2018 Chris Birchall and other contributors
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

package cats.retry

import cats.Id
import cats.syntax.semigroup.*
import munit.FunSuite

import scala.concurrent.duration.*

class RetryPolicySuite extends FunSuite:

  test(
    "BoundedSemilattice append - gives up if either of the composed policies decides to give up"
  ) {
    val alwaysGiveUp = RetryPolicy.lift[Id, Any]((_, _) => PolicyDecision.GiveUp)
    val alwaysRetry  = RetryPolicies.constantDelay[Id](1.second)

    assertEquals(
      (alwaysGiveUp |+| alwaysRetry).decideNextRetry(
        (),
        RetryStatus.NoRetriesYet
      ),
      PolicyDecision.GiveUp
    )
    assertEquals(
      (alwaysRetry |+| alwaysGiveUp).decideNextRetry(
        (),
        RetryStatus.NoRetriesYet
      ),
      PolicyDecision.GiveUp
    )
  }

  test(
    "BoundedSemilattice append - chooses the maximum of the delays if both of the composed policies decides to retry"
  ) {
    val delayOneSecond =
      RetryPolicy.lift[Id, Any]((_, _) => PolicyDecision.DelayAndRetry(1.second))
    val delayTwoSeconds =
      RetryPolicy.lift[Id, Any]((_, _) => PolicyDecision.DelayAndRetry(2.seconds))

    assertEquals(
      (delayOneSecond |+| delayTwoSeconds).decideNextRetry(
        (),
        RetryStatus.NoRetriesYet
      ),
      PolicyDecision.DelayAndRetry(2.seconds)
    )
    assertEquals(
      (delayTwoSeconds |+| delayOneSecond).decideNextRetry(
        (),
        RetryStatus.NoRetriesYet
      ),
      PolicyDecision.DelayAndRetry(2.seconds)
    )
  }
end RetryPolicySuite
