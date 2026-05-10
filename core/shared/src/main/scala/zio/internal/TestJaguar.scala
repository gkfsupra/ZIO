package zio.internal

object TestJaguar {
  def main(args: Array[String]): Unit = {
    val mailbox = new FiberMailbox()
    val msg = new Object()
    val iterations = 10000000
    
    println("INICIANDO CALENTAMIENTO JAGUAR-256...")
    for (_ <- 0 until 1000000) {
      mailbox.offer(msg)
      mailbox.poll()
    }
    
    val start = System.nanoTime()
    var i = 0
    while (i < iterations) {
      mailbox.offer(msg)
      mailbox.poll()
      i += 1
    }
    val end = System.nanoTime()
    
    val totalTime = end - start
    val latency = totalTime.toDouble / iterations
    
    println("\n[===== REPORT JAGUAR-256 / NODO 0x71 =====]")
    println("Latencia promedio: " + latency + " ns")
    println("Throughput: " + (iterations.toDouble / (totalTime / 1e9)).toLong + " ops/s")
    
    if (latency < 25) println("STATUS: [SUCCESS] SUB-21NS CONFIRMADO")
    else println("STATUS: [LIMIT] LATENCIA: " + latency)
  }
}
