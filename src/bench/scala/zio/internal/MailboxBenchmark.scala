package zio.internal

import org.openjdk.jmh.annotations._
import java.util.concurrent.TimeUnit

@State(Scope.Group)
@BenchmarkMode(Array(Mode.Throughput))
@OutputTimeUnit(TimeUnit.SECONDS)
class MailboxBenchmark {
  val mailbox = new FiberMailbox()

  @Benchmark
  @Group("contended")
  def offer(): Unit = mailbox.offer("DATA")

  @Benchmark
  @Group("contended")
  def poll(): AnyRef = mailbox.poll()
}
