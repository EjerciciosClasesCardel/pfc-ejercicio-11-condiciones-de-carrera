package taller

import common._

/** Una operación de un hilo sobre el contador compartido.
  *
  * `Leer(h)` copia el valor del contador al registro del hilo `h`.
  * `Escribir(h, f)` escribe en el contador `f` aplicada a lo que `h` leyó.
  * Estas definiciones se quedan como están; las pruebas las construyen.
  */
sealed trait Operacion
case class Leer(hilo: String) extends Operacion
case class Escribir(hilo: String, f: Int => Int) extends Operacion

class Ejercicio {

  // Tal como está todo devuelve un valor fijo y las pruebas quedan en rojo.

  // Punto 1. Contar repartiendo el arreglo, sin nada compartido.

  // Cuántos elementos entre desde (incluido) y hasta (excluido) cumplen p.
  def contarSegmento(datos: Array[Int], desde: Int, hasta: Int,
                     p: Int => Boolean): Int = {
    0 // Completar
  }

  // Cuántos elementos del arreglo completo cumplen p, en secuencial.
  def contarSecuencial(datos: Array[Int], p: Int => Boolean): Int = {
    0 // Completar
  }

  // El mismo conteo, con las dos mitades del arreglo corriendo a la vez
  // gracias a parallel, que viene en common.
  def contarParalelo(datos: Array[Int], p: Int => Boolean): Int = {
    0 // Completar
  }

  // Punto 2. Todas las intercalaciones de dos secuencias de pasos.

  // Todas las formas de mezclar xs con ys sin cambiar el orden interno
  // de ninguna de las dos.
  def intercalar[A](xs: List[A], ys: List[A]): List[List[A]] = {
    List() // Completar
  }

  // Cuántas intercalaciones hay entre un hilo de n pasos y otro de m,
  // sin construirlas.
  def numeroIntercalaciones(n: Int, m: Int): Int = {
    0 // Completar
  }

  // Punto 3. El valor que deja una ejecución y los que pueden salir.

  // El valor del contador después de ejecutar las operaciones en el orden
  // dado, partiendo de inicial. Un hilo que escribe sin haber leído
  // trabaja con 0 en su registro.
  def valorFinal(inicial: Int, ejecucion: List[Operacion]): Int = {
    0 // Completar
  }

  // El conjunto de valores finales que puede dejar la pareja de hilos,
  // uno por cada intercalación posible.
  def resultadosPosibles(inicial: Int, hiloA: List[Operacion],
                         hiloB: List[Operacion]): Set[Int] = {
    Set() // Completar
  }

  // Si todas las intercalaciones dejan el mismo valor.
  def esDeterminista(inicial: Int, hiloA: List[Operacion],
                     hiloB: List[Operacion]): Boolean = {
    false // Completar
  }

  // Punto 4. Medir la ganancia en vez de suponerla.

  // Evalúa el bloque y devuelve su resultado junto con los milisegundos
  // que tardó.
  def cronometrar[A](bloque: => A): (A, Double) = {
    (bloque, -1.0) // Completar
  }

  // Cuántas veces más rápido fue el paralelo que el secuencial.
  def aceleracion(tiempoSecuencial: Double, tiempoParalelo: Double): Double = {
    0.0 // Completar
  }

  // Qué fracción de la aceleración lineal con p procesadores se alcanzó.
  def eficiencia(tiempoSecuencial: Double, tiempoParalelo: Double,
                 p: Int): Double = {
    0.0 // Completar
  }

  // El techo de la aceleración según la ley de Amdahl: fraccionParalela es
  // la parte del programa que se reparte, entre 0 y 1, y p el número de
  // procesadores.
  def amdahl(fraccionParalela: Double, p: Int): Double = {
    0.0 // Completar
  }
}
