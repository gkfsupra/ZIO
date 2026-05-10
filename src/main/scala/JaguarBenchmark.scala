import zio._
import zio.internal.FiberMailbox

object JaguarBenchmark extends ZIOAppDefault {

  val Iterations = 5_000_000

  def run =
    for {
      mailbox <- ZIO.succeed(new FiberMailbox())

      start <- Clock.nanoTime

      _ <- ZIO.attempt {
        var i = 0

        while (i < Iterations) {
          mailbox.offer(i.asInstanceOf[AnyRef])
          mailbox.poll()
          i += 1
        }
      }

      end <- Clock.nanoTime

      elapsedMs = (end - start) / 1_000_000.0
      opsPerSec = (Iterations.toDouble / elapsedMs) * 1000

      _ <- Console.printLine(s"Iterations   : $Iterations")
      _ <- Console.printLine(f"Elapsed (ms) : $elapsedMs%.2f")
      _ <- Console.printLine(f"Ops/sec      : $opsPerSec%.2f")

    } yield ()
}
