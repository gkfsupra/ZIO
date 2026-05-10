import zio._
import zio.internal.FiberMailbox

object ContentionBenchmark extends ZIOAppDefault {

  val TotalMessages = 5_000_000
  val Producers     = 8

  def run =
    for {

      mailbox <- ZIO.succeed(new FiberMailbox())

      _ <- Console.printLine(
        s"𓂀 CONTENDED MAILBOX TEST ($Producers producers)"
      )

      start <- Clock.nanoTime

      consumerFiber <- ZIO.attempt {

        var received = 0

        while (received < TotalMessages) {

          val msg = mailbox.poll()

          if (msg != null)
            received += 1
        }

      }.fork

      _ <- ZIO.foreachPar(1 to Producers) { p =>

        ZIO.attempt {

          var i = 0

          val msgsPerProducer =
            TotalMessages / Producers

          while (i < msgsPerProducer) {

            mailbox.offer(Integer.valueOf(i + (p * 1000000)))

            i += 1
          }
        }
      }

      _ <- consumerFiber.join

      end <- Clock.nanoTime

      elapsedMs = (end - start) / 1_000_000.0

      throughput =
        (TotalMessages.toDouble / elapsedMs) * 1000

      _ <- Console.printLine(s"Messages      : $TotalMessages")

      _ <- Console.printLine(f"Elapsed (ms)  : $elapsedMs%.2f")

      _ <- Console.printLine(
        f"Throughput    : $throughput%.2f msg/sec"
      )

    } yield ()
}
