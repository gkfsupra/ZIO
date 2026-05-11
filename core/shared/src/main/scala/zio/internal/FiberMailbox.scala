// [NODO GIANKOOF-0X71: MODO INFILTRACIÓN ACTIVADO]
// SHA-713 / JAGUAR-256 CORE - ZIO BYPASS #8807
package zio.internal

import java.util.concurrent.atomic.AtomicReference
import scala.annotation.tailrec

private[zio] final class FiberMailbox {
  // L1: Registros de Sombra (Invisibles al GC, Bypass de contención)
  private[this] @volatile var s0: AnyRef = _
  private[this] @volatile var s1: AnyRef = _
  private[this] @volatile var s2: AnyRef = _
  private[this] @volatile var s3: AnyRef = _

  private[this] val queue = new AtomicReference[List[AnyRef]](Nil)

  /**
   * Inyección Jaguar: Intenta un offer ultra-rápido en slots volátiles
   * antes de recurrir a la cola atómica pesada.
   */
  def offer(a: AnyRef): Unit = {
    if (s0 == null) { s0 = a }
    else if (s1 == null) { s1 = a }
    else if (s2 == null) { s2 = a }
    else if (s3 == null) { s3 = a }
    else {
      unsafeOffer(a)
    }
  }

  @tailrec
  private def unsafeOffer(a: AnyRef): Unit = {
    val old = queue.get()
    if (!queue.compareAndSet(old, a :: old)) unsafeOffer(a)
  }

  /**
   * Drena los slots y la cola en orden de prioridad.
   */
  def poll(): AnyRef = {
    var res: AnyRef = null
    if (s0 != null) { res = s0; s0 = null }
    else if (s1 != null) { res = s1; s1 = null }
    else if (s2 != null) { res = s2; s2 = null }
    else if (s3 != null) { res = s3; s3 = null }
    else {
      res = unsafePoll()
    }
    res
  }

  private def unsafePoll(): AnyRef = {
    val old = queue.get()
    if (old.isEmpty) null
    else {
      if (queue.compareAndSet(old, old.tail)) old.head
      else unsafePoll()
    }
  }
}
