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

package cats.retry.syntax

import cats.effect.Temporal
import cats.retry.*

extension [F[_], A](action: => F[A])

  def retryingOnFailures(
      policy: RetryPolicy[F, A],
      valueHandler: ValueHandler[F, A]
  )(using T: Temporal[F]): F[Either[A, A]] =
    cats.retry.retryingOnFailures(action)(
      policy = policy,
      valueHandler = valueHandler
    )

  def retryingOnErrors(
      policy: RetryPolicy[F, Throwable],
      errorHandler: ErrorHandler[F, A]
  )(using T: Temporal[F]): F[A] =
    cats.retry.retryingOnErrors(action)(
      policy = policy,
      errorHandler = errorHandler
    )

  def retryingOnFailuresAndErrors(
      policy: RetryPolicy[F, Either[Throwable, A]],
      errorOrValueHandler: ErrorOrValueHandler[F, A]
  )(using T: Temporal[F]): F[Either[A, A]] =
    cats.retry.retryingOnFailuresAndErrors(action)(
      policy = policy,
      errorOrValueHandler = errorOrValueHandler
    )
