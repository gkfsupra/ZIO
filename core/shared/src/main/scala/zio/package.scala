package object zio {
  type UIO[+A] = A
  trait Trace
  
  // Agregamos ZIO y Scope por si el Semaphore los pide
  type ZIO[-R, +E, +A] = A
  type Scope = Any
  
  implicit val trace: Trace = new Trace {}
}
