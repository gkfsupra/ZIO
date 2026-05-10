package zio.internal
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicReference

final class FiberMailbox {
  private[this] val s1 = new AtomicReference[AnyRef](null)
  private[this] val s2 = new AtomicReference[AnyRef](null)
  private[this] val s3 = new AtomicReference[AnyRef](null)
  private[this] val s4 = new AtomicReference[AnyRef](null)
  private[this] val overflow = new ConcurrentLinkedQueue[AnyRef]()

  def offer(msg: AnyRef): Unit = {
    if (s1.compareAndSet(null, msg)) ()
    else if (s2.compareAndSet(null, msg)) ()
    else if (s3.compareAndSet(null, msg)) ()
    else if (s4.compareAndSet(null, msg)) ()
    else overflow.offer(msg)
  }

  def poll(): AnyRef = {
    val m1 = s1.getAndSet(null); if (m1 != null) return m1
    val m2 = s2.getAndSet(null); if (m2 != null) return m2
    val m3 = s3.getAndSet(null); if (m3 != null) return m3
    val m4 = s4.getAndSet(null); if (m4 != null) return m4
    overflow.poll()
  }

  def isEmpty(): Boolean =
    s1.get() == null && s2.get() == null && s3.get() == null && s4.get() == null && overflow.isEmpty
}
