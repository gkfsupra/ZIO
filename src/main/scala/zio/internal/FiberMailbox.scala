package zio.internal
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicReferenceArray

class FiberMailbox {
  // Jaguar Path: 4 slots rápidos (Capa 0)
  private[this] val fastSlots = new AtomicReferenceArray[AnyRef](4)
  private[this] val overflow = new ConcurrentLinkedQueue[AnyRef]()

  def offer(msg: AnyRef): Unit = {
    var i = 0
    var placed = false
    while (i < 4 && !placed) {
      if (fastSlots.compareAndSet(i, null, msg)) placed = true
      i += 1
    }
    if (!placed) overflow.offer(msg)
  }

  def poll(): AnyRef = {
    var i = 0
    var msg: AnyRef = null
    while (i < 4 && (msg == null)) {
      msg = fastSlots.getAndSet(i, null)
      i += 1
    }
    if (msg == null) overflow.poll() else msg
  }
}
