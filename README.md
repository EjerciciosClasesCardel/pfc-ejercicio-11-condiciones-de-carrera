# Ejercicio 11 — Concurrencia: repartir sin compartir

Fundamentos de Programación Funcional y Concurrente
Escuela de Ingeniería de Sistemas y Computación, Universidad del Valle
Carlos Andrés Delgado Saavedra

Contar cuántos elementos de un arreglo cumplen una condición, primero en
secuencial y después repartido. Y calcular cuánto se puede ganar antes de
medir si se ganó.

## Por qué este conteo no tiene condiciones de carrera

La forma imperativa de contar en paralelo es tener un contador compartido que
cada hilo incrementa. Eso es una condición de carrera: incrementar no es una
operación atómica —es leer, sumar y escribir— y dos hilos pueden leer el
mismo valor y perder una de las dos sumas.

La forma funcional evita el problema en lugar de protegerlo: cada rama cuenta
sobre **su propio segmento**, devuelve su número, y al final se suman los dos
resultados. Nadie escribe donde otro lee, así que no hay nada que sincronizar.

Esa es la idea de fondo del bloque: el paralelismo es seguro cuando las
partes son independientes, no cuando se le ponen cerrojos a la memoria
compartida.

## Lo que hay que resolver

Todo va en `app/src/main/scala/taller/Ejercicio.scala`.

### El conteo

```scala
def contarSegmento(datos: Array[Int], desde: Int, hasta: Int, p: Int => Boolean): Int
def contarSecuencial(datos: Array[Int], p: Int => Boolean): Int
def contarParalelo(datos: Array[Int], p: Int => Boolean): Int
```

`contarSegmento` cuenta entre `desde` (incluida) y `hasta` (excluida).
`contarParalelo` parte el arreglo en dos mitades y las cuenta con `parallel`,
que viene en `common`:

```scala
import common._
val (a, b) = parallel(contarSegmento(datos, 0, mitad, p),
                      contarSegmento(datos, mitad, datos.length, p))
a + b
```

Hay una prueba con un arreglo de 1001 elementos: es la que descubre una
división que pierde o repite el elemento del medio.

### La medida

```scala
def aceleracion(tiempoSecuencial: Double, tiempoParalelo: Double): Double
```

La aceleración es el cociente entre los dos tiempos. Si el secuencial tarda
100 y el paralelo 50, la aceleración es 2.

```scala
def amdahl(fraccionParalela: Double, p: Int): Double
```

La ley de Amdahl acota lo que se puede ganar. Si una fracción `f` del
programa se puede repartir entre `p` procesadores y el resto no, el techo de
la aceleración es

```
1 / ((1 - f) + f/p)
```

| `f` | `p` | Techo |
|---|---|---|
| 1.0 | 4 | 4.0 |
| 0.0 | 8 | 1.0 |
| 0.5 | 4 | 1.6 |
| 0.9 | 1000 | 9.91 |

La última fila es la que conviene mirar despacio: con el noventa por ciento
del programa paralelizable y **mil** procesadores, la aceleración no pasa de
diez. El diez por ciento que no se reparte fija el techo, y agregar máquinas
no lo mueve.

## Cómo está organizado el proyecto

```
app/src/main/scala/common/package.scala   parallel y task
app/src/main/scala/taller/
    App.scala          programa de arranque
    Ejercicio.scala    aquí va el ejercicio

app/src/test/scala/taller/
    AppSuite.scala        comprueba que el entorno quedó bien
    EjercicioTest.scala   los casos de arriba
```

Su código va en `main`. Las pruebas viven aparte y no se tocan.

## Cómo se ejecuta

```bash
./gradlew test    # corre las pruebas
```

Las pruebas arrancan en rojo y el trabajo es ponerlas en verde. El informe
completo queda en `app/build/reports/tests/test/index.html`.

## Cómo se trabaja

1. Haga fork de este repositorio.
2. En su fork, abra la pestaña **Actions** y habilítelas. GitHub las deja
   desactivadas en las copias hasta que el dueño lo confirme.
3. Clone, resuelva, haga commit y suba a `main`.
4. Verifique en **Actions** que la última ejecución quedó en verde.

## Restricciones

Este curso trabaja sin estado mutable: nada de `var`, `while`, `return` ni
variables que cambien. El resultado correcto por el camino equivocado no
cuenta como resultado correcto.
