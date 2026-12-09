package cats.retry.mtl.syntax

import cats.effect.Temporal
import cats.mtl.Handle
import cats.retry.{ResultHandler, RetryPolicy}

extension [F[_], A](action: F[A])
  def retryingOnMtlErrors[E](
      policy: RetryPolicy[F, E],
      errorHandler: ResultHandler[F, E, A]
  )(using T: Temporal[F], AH: Handle[F, E]): F[A] =
    cats.retry.mtl.retryingOnErrors(action)(
      policy = policy,
      errorHandler = errorHandler
    )
