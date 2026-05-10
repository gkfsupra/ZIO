package zio
import java.util.concurrent.atomic.{AtomicLong, AtomicBoolean}
import java.util.concurrent.ConcurrentLinkedQueue

abstract class Semaphore extends Serializable {
  def acquireN(n: Long)(implicit trace: Trace): UIO[Unit]
  def available(implicit trace: Trace): UIO[Long]
  def releaseN(n: Long)(implicit trace: Trace): UIO[Unit]
  def awaiting(implicit trace: Trace): UIO[Long]
  protected def tryAcquireN(n: Long)(implicit trace: Trace): UIO[Boolean]
  def withPermits[R, E, A](n: Long)(task: ZIO[R, E, A])(implicit trace: Trace): ZIO[R, E, A] =
    ZIO.uninterruptibleMask { restore => acquireN(n) *> restore(task).ensuring(releaseN(n)) }
}

object Semaphore {
  def make(n: Long)(implicit trace: Trace): UIO[Semaphore] = ZIO.succeed(new Semaphore713(n))
  private final class Semaphore713(initialPermits: Long) extends Semaphore {
    private val state = new AtomicLong(initialPermits)
    private val waiters = new ConcurrentLinkedQueue[Waiter]()
    private val isDraining = new AtomicBoolean(false)
    private final class Waiter(val promise: Promise[Nothing, Unit], val needed: Long) { @volatile var cancelled = false }
    def awaiting(implicit trace: Trace): UIO[Long] = ZIO.succeed(waiters.size().toLong)
    def available(implicit trace: Trace): UIO[Long] = ZIO.succeed(math.max(0L, state.get()))
    def acquireN(n: Long)(implicit trace: Trace): UIO[Unit] = ZIO.suspendSucceed {
      if (tryAcquireSafe(n)) ZIO.unit else Promise.make[Nothing, Unit].flatMap { p => val w = new Waiter(p, n)
      waiters.add(w); triggerDrain(); p.await.onInterrupt(ZIO.succeed { w.cancelled = true; triggerDrain() }) } }
    private def tryAcquireSafe(n: Long): Boolean = { var c = state.get(); while (c >= n) { if (state.compareAndSet(c, c - n)) return true; c = state.get() }; false }
    protected def tryAcquireN(n: Long)(implicit trace: Trace): UIO[Boolean] = ZIO.succeed(tryAcquireSafe(n))
    def releaseN(n: Long)(implicit trace: Trace): UIO[Unit] = ZIO.succeed { state.addAndGet(n); triggerDrain() }
    private def triggerDrain(): Unit = { if (isDraining.compareAndSet(false, true)) { try { var keepGoing = true
      while (keepGoing) { val w = waiters.peek(); if (w == null) keepGoing = false else if (w.cancelled) waiters.poll()
      else { val s = state.get(); if (s >= w.needed) { if (state.compareAndSet(s, s - w.needed)) { waiters.poll(); Unsafe.unsafe { implicit u => w.promise.unsafe.done(Exit.unit) } } } else keepGoing = false } }
      } finally { isDraining.set(false); if (!waiters.isEmpty && state.get() > 0 && isDraining.compareAndSet(false, true)) { isDraining.set(false); triggerDrain() } } } }
  }
}
