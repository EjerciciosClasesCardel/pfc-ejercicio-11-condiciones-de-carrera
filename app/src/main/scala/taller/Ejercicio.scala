package taller

import common._

class Ejercicio {

  // Tal como está todo devuelve 0 y las pruebas quedan en rojo.

  /** Cuenta cuántos elementos del segmento cumplen el predicado.
    *
    * Es la pieza secuencial sobre la que se apoya el resto.
    */
  def contarSegmento(datos: Array[Int], desde: Int, hasta: Int,
                     p: Int => Boolean): Int = {
    0 // Completar
  }

  /** Cuenta sobre el arreglo completo, de forma secuencial. */
  def contarSecuencial(datos: Array[Int], p: Int => Boolean): Int = {
    0 // Completar
  }

  /** Lo mismo repartido en dos con `parallel`.
    *
    * Cada rama trabaja sobre su propio segmento y devuelve su conteo. No hay
    * nada compartido que escribir, y por eso no hay condición de carrera.
    */
  def contarParalelo(datos: Array[Int], p: Int => Boolean): Int = {
    0 // Completar
  }

  /** La aceleración observada: tiempo secuencial entre tiempo paralelo.
    *
    * Recibe los dos tiempos ya medidos, en nanosegundos.
    */
  def aceleracion(tiempoSecuencial: Double, tiempoParalelo: Double): Double = {
    0.0 // Completar
  }

  /** El techo de la aceleración según la ley de Amdahl.
    *
    * `fraccionParalela` es la parte del programa que sí se puede repartir,
    * entre 0 y 1, y `p` el número de procesadores.
    */
  def amdahl(fraccionParalela: Double, p: Int): Double = {
    0.0 // Completar
  }
}
