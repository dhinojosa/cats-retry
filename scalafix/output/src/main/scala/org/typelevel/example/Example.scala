package org.typelevel.example

import cats.effect.Temporal
import cats.mtl.Handle
import cats.retry.*
import cats.retry.syntax.*
import cats.retry.mtl.syntax.*

object Example:
  val initialStatus: RetryStatus = cats.retry.RetryStatus.NoRetriesYet

  def retryErrors[F[_]: Temporal, A](
      action: F[A],
      policy: RetryPolicy[F, Throwable],
      handler: ErrorHandler[F, A]
  ): F[A] =
    action.retryingOnErrors(policy, handler)

  def retryMtlErrors[F[_]: Temporal, E, A](
      action: F[A],
      policy: RetryPolicy[F, E],
      handler: ResultHandler[F, E, A]
  )(using Handle[F, E]): F[A] =
    action.retryingOnMtlErrors[E](policy, handler)

  def nextAttempt(retry: Option[Int]): Int =
    retry.getOrElse(0) + 1
