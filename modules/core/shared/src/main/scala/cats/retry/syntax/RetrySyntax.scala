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
