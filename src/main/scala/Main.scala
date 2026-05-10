import zio._
import zio.internal.FiberMailbox

object Main extends ZIOAppDefault {

  def run =
    for {
      _ <- Console.printLine("𓂀 JAGUAR ZIO CORE ONLINE")

      // Validar carga de FiberMailbox local
      mailbox = new FiberMailbox()
      _       <- ZIO.succeed(mailbox.offer("PING"))
      msg     <- ZIO.succeed(mailbox.poll())
      _       <- Console.printLine(s"MAILBOX RESPONSE => $msg")

      // Validar participación de Semaphore local
      sem <- Semaphore.make(1)
      n   <- sem.available
      _   <- Console.printLine(s"SEMAPHORE AVAILABLE => $n")

    } yield ()
}
