package taller

import org.scalatest.funsuite.AnyFunSuite
import org.junit.runner.RunWith
import org.scalatestplus.junit.JUnitRunner

@RunWith(classOf[JUnitRunner])
class EjercicioTest extends AnyFunSuite {
  val obj = new Ejercicio()
  val datos = Array.tabulate(1000)(i => i)
  val pares: Int => Boolean = _ % 2 == 0
  val mayores: Int => Boolean = _ > 499

  // Los dos hilos de la sesión: A suma uno y B suma diez al mismo contador.
  val hiloA = List(Leer("A"), Escribir("A", a => a + 1))
  val hiloB = List(Leer("B"), Escribir("B", b => b + 10))

  // Punto 1: contarSegmento, contarSecuencial y contarParalelo

  test("contarSegmento cuenta entre desde incluido y hasta excluido") {
    assert(obj.contarSegmento(Array(1, 2, 3, 4, 5, 6), 0, 6, pares) == 3)
    assert(obj.contarSegmento(Array(1, 2, 3, 4, 5, 6), 2, 5, pares) == 1)
    assert(obj.contarSegmento(Array(1, 2, 3), 1, 1, pares) == 0)
  }

  test("contarSecuencial sobre mil elementos y sobre el arreglo vacío") {
    assert(obj.contarSecuencial(datos, pares) == 500)
    assert(obj.contarSecuencial(datos, mayores) == 500)
    assert(obj.contarSecuencial(Array(), pares) == 0)
  }

  test("contarParalelo da lo mismo que contarSecuencial") {
    assert(obj.contarParalelo(datos, pares) == 500)
    assert(obj.contarParalelo(datos, mayores) == 500)
  }

  test("contarParalelo con un arreglo de tamaño impar no pierde el del medio") {
    val impar = Array.tabulate(1001)(i => i)
    assert(obj.contarParalelo(impar, pares) == 501)
    assert(obj.contarParalelo(impar, _ == 500) == 1)
  }

  test("contarParalelo con el arreglo vacío y con un solo elemento") {
    assert(obj.contarParalelo(Array(), pares) == 0)
    assert(obj.contarParalelo(Array(8), pares) == 1)
  }

  // Punto 2: intercalar y numeroIntercalaciones

  test("dos hilos con dos pasos cada uno dan las seis intercalaciones") {
    val todas = obj.intercalar(List("A1", "A2"), List("B1", "B2"))
    assert(todas.length == 6)
    assert(todas.distinct.length == 6)
    assert(todas.contains(List("A1", "A2", "B1", "B2")))
    assert(todas.contains(List("A1", "B1", "A2", "B2")))
    assert(todas.contains(List("A1", "B1", "B2", "A2")))
    assert(todas.contains(List("B1", "A1", "A2", "B2")))
    assert(todas.contains(List("B1", "A1", "B2", "A2")))
    assert(todas.contains(List("B1", "B2", "A1", "A2")))
  }

  test("intercalar conserva el orden interno de cada hilo") {
    val todas = obj.intercalar(List(1, 2, 3), List(4, 5))
    assert(todas.length == 10)
    assert(todas.distinct.length == 10)
    assert(todas.forall(_.length == 5))
    assert(todas.forall(_.filter(_ <= 3) == List(1, 2, 3)))
    assert(todas.forall(_.filter(_ >= 4) == List(4, 5)))
  }

  test("intercalar con un hilo vacío deja el otro tal cual") {
    assert(obj.intercalar(List(), List(1, 2)) == List(List(1, 2)))
    assert(obj.intercalar(List(1, 2), List()) == List(List(1, 2)))
    assert(obj.intercalar(List[Int](), List[Int]()) == List(List()))
  }

  test("numeroIntercalaciones en los casos pequeños") {
    assert(obj.numeroIntercalaciones(2, 2) == 6)
    assert(obj.numeroIntercalaciones(3, 2) == 10)
    assert(obj.numeroIntercalaciones(1, 1) == 2)
    assert(obj.numeroIntercalaciones(5, 1) == 6)
    assert(obj.numeroIntercalaciones(0, 5) == 1)
    assert(obj.numeroIntercalaciones(0, 0) == 1)
  }

  test("numeroIntercalaciones crece rápido y coincide con intercalar") {
    assert(obj.numeroIntercalaciones(4, 4) == 70)
    assert(obj.numeroIntercalaciones(10, 10) == 184756)
    val xs = List(1, 2, 3)
    val ys = List(4, 5, 6)
    assert(obj.intercalar(xs, ys).length == obj.numeroIntercalaciones(3, 3))
    assert(obj.numeroIntercalaciones(3, 3) == 20)
  }

  // Punto 3: valorFinal, resultadosPosibles y esDeterminista

  test("valorFinal cuando los hilos no se pisan") {
    assert(obj.valorFinal(0, hiloA ++ hiloB) == 11)
    assert(obj.valorFinal(0, hiloB ++ hiloA) == 11)
  }

  test("valorFinal cuando los dos leen antes de que alguno escriba") {
    assert(obj.valorFinal(0, List(Leer("A"), Leer("B"),
      Escribir("A", a => a + 1), Escribir("B", b => b + 10))) == 10)
    assert(obj.valorFinal(0, List(Leer("A"), Leer("B"),
      Escribir("B", b => b + 10), Escribir("A", a => a + 1))) == 1)
    assert(obj.valorFinal(0, List(Leer("B"), Leer("A"),
      Escribir("A", a => a + 1), Escribir("B", b => b + 10))) == 10)
    assert(obj.valorFinal(0, List(Leer("B"), Leer("A"),
      Escribir("B", b => b + 10), Escribir("A", a => a + 1))) == 1)
  }

  test("valorFinal con un solo hilo, con solo lecturas y sin operaciones") {
    val dosVeces = List(Leer("A"), Escribir("A", a => a + 1),
      Leer("A"), Escribir("A", a => a + 1))
    assert(obj.valorFinal(0, dosVeces) == 2)
    assert(obj.valorFinal(4, List(Leer("A"))) == 4)
    assert(obj.valorFinal(7, Nil) == 7)
  }

  test("resultadosPosibles del contador de la sesión no es un solo número") {
    assert(obj.resultadosPosibles(0, hiloA, hiloB) == Set(1, 10, 11))
    assert(obj.resultadosPosibles(100, hiloA, hiloB) == Set(101, 110, 111))
    assert(obj.resultadosPosibles(0, hiloA, hiloB).max == 11)
    assert(obj.resultadosPosibles(0, hiloA, hiloB).min == 1)
  }

  test("resultadosPosibles con dos incrementos por hilo") {
    val dosVeces = List(Leer("A"), Escribir("A", a => a + 1),
      Leer("A"), Escribir("A", a => a + 1))
    val unaVez = List(Leer("B"), Escribir("B", b => b + 1))
    val dosVecesB = List(Leer("B"), Escribir("B", b => b + 1),
      Leer("B"), Escribir("B", b => b + 1))
    assert(obj.resultadosPosibles(0, dosVeces, unaVez) == Set(1, 2, 3))
    assert(obj.resultadosPosibles(0, dosVeces, dosVecesB) == Set(2, 3, 4))
  }

  test("resultadosPosibles cuando el orden importa aunque nada se pierda") {
    val duplica = List(Leer("B"), Escribir("B", b => b * 2))
    assert(obj.resultadosPosibles(1, hiloA, duplica) == Set(2, 3, 4))
    val escribeCinco = List(Escribir("A", _ => 5))
    val escribeSiete = List(Escribir("B", _ => 7))
    assert(obj.resultadosPosibles(0, escribeCinco, escribeSiete) == Set(5, 7))
  }

  test("esDeterminista solo cuando todas las intercalaciones coinciden") {
    assert(!obj.esDeterminista(0, hiloA, hiloB))
    assert(obj.esDeterminista(0, hiloA, List(Leer("B"))))
    assert(obj.resultadosPosibles(0, hiloA, List(Leer("B"))) == Set(1))
    assert(obj.esDeterminista(3, Nil, hiloB))
    assert(obj.resultadosPosibles(3, Nil, hiloB) == Set(13))
  }

  // Punto 4: cronometrar, aceleracion, eficiencia y amdahl

  test("cronometrar devuelve el resultado y un tiempo no negativo") {
    val (secuencial, tiempoSec) = obj.cronometrar(obj.contarSecuencial(datos, pares))
    val (paralelo, tiempoPar) = obj.cronometrar(obj.contarParalelo(datos, pares))
    assert(secuencial == 500)
    assert(paralelo == 500)
    assert(tiempoSec >= 0.0)
    assert(tiempoPar >= 0.0)
  }

  test("aceleracion es el cociente de los dos tiempos") {
    assert(obj.aceleracion(100.0, 50.0) == 2.0)
    assert(obj.aceleracion(100.0, 100.0) == 1.0)
    assert(obj.aceleracion(120.0, 30.0) == 4.0)
  }

  test("aceleracion con los tiempos de la sesión y con un caso más lento") {
    assert(obj.aceleracion(42.0, 24.0) == 1.75)
    assert(math.abs(obj.aceleracion(42.0, 15.0) - 2.8) < 0.000001)
    assert(obj.aceleracion(50.0, 100.0) == 0.5)
  }

  test("eficiencia compara la aceleración con la lineal") {
    assert(obj.eficiencia(42.0, 24.0, 2) == 0.875)
    assert(math.abs(obj.eficiencia(42.0, 15.0, 4) - 0.7) < 0.000001)
    assert(obj.eficiencia(100.0, 25.0, 4) == 1.0)
  }

  test("amdahl con todo paralelo da p y con nada paralelo da 1") {
    assert(obj.amdahl(1.0, 4) == 4.0)
    assert(obj.amdahl(1.0, 8) == 8.0)
    assert(obj.amdahl(0.0, 8) == 1.0)
  }

  test("amdahl con la mitad paralela y con el noventa por ciento") {
    assert(math.abs(obj.amdahl(0.5, 4) - 1.6) < 0.0001)
    assert(math.abs(obj.amdahl(0.9, 1000) - 9.91) < 0.01)
  }
}
