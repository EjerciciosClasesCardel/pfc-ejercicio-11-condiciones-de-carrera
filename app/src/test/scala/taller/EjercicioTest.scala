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

  test("Contar en un segmento") {
    assert(obj.contarSegmento(Array(1, 2, 3, 4, 5, 6), 0, 6, pares) == 3)
    assert(obj.contarSegmento(Array(1, 2, 3, 4, 5, 6), 2, 5, pares) == 1)
    assert(obj.contarSegmento(Array(1, 2, 3), 1, 1, pares) == 0)
  }

  test("Contar secuencial") {
    assert(obj.contarSecuencial(datos, pares) == 500)
    assert(obj.contarSecuencial(datos, mayores) == 500)
    assert(obj.contarSecuencial(Array(), pares) == 0)
  }

  test("Contar en paralelo da lo mismo que en secuencial") {
    assert(obj.contarParalelo(datos, pares) == 500)
    assert(obj.contarParalelo(datos, mayores) == 500)
  }

  test("El paralelo aguanta un arreglo de tamaño impar") {
    val impar = Array.tabulate(1001)(i => i)
    assert(obj.contarParalelo(impar, pares) == 501)
  }

  test("El paralelo con el arreglo vacío") {
    assert(obj.contarParalelo(Array(), pares) == 0)
  }

  test("Aceleración") {
    assert(obj.aceleracion(100.0, 50.0) == 2.0)
    assert(obj.aceleracion(100.0, 100.0) == 1.0)
    assert(obj.aceleracion(120.0, 30.0) == 4.0)
  }

  test("Ley de Amdahl: sin parte secuencial la aceleración es el número de procesadores") {
    assert(obj.amdahl(1.0, 4) == 4.0)
    assert(obj.amdahl(1.0, 8) == 8.0)
  }

  test("Ley de Amdahl: sin parte paralela no hay aceleración") {
    assert(obj.amdahl(0.0, 8) == 1.0)
  }

  test("Ley de Amdahl: con la mitad paralela y cuatro procesadores") {
    assert(math.abs(obj.amdahl(0.5, 4) - 1.6) < 0.0001)
  }

  test("Ley de Amdahl: el techo con noventa por ciento paralelo") {
    assert(math.abs(obj.amdahl(0.9, 1000) - 9.91) < 0.01)
  }
}
