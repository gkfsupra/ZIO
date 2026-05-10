import zio._
import java.util.concurrent.ConcurrentLinkedQueue

object BaselineBenchmark extends ZIOAppDefault {

  val TotalMessages = 5_000_000
  val Producers     = 8

  def run =
    for {

      queue <- ZIO.succeed(
        new ConcurrentLinkedQueue[AnyRef]()
      )

      _ <- Console.printLine(
        s"--- BASELINE CLQ TEST ($Producers producers) ---"
      )

      start <- Clock.nanoTime

      consumerFiber <- ZIO.attempt {

        var received = 0

        while (received < TotalMessages) {

          val msg = queue.poll()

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

            queue.offer(
              Integer.valueOf(i + (p * 1000000))
            )

            i += 1
          }
        }
      }

      _ <- consumerFiber.join

      end <- Clock.nanoTime

      elapsedMs =
        (end - start) / 1_000_000.0

      throughput =
        (TotalMessages.toDouble / elapsedMs) * 1000

      _ <- Console.printLine(
        s"Messages      : $TotalMessages"
      )

      _ <- Console.printLine(
        f"Elapsed (ms)  : $elapsedMs%.2f"
      )

      _ <- Console.printLine(
        f"Throughput    : $throughput%.2f msg/sec"
      )

    } yield ()
}
