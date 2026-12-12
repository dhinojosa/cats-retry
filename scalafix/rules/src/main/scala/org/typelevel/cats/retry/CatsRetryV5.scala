package org.typelevel.cats.retry

import scala.meta.*
import scalafix.v1.*

class CatsRetryV5 extends SemanticRule("CatsRetryV5"):
  override def fix(implicit doc: SemanticDocument): Patch =
    doc.tree.collect {
      case name @ Term.Name("retry") if name.symbol == Symbol("retry/") =>
        Patch.addLeft(name, "cats.")
    }.asPatch
