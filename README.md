# Ejercicio 11 — Condiciones de carrera

Fundamentos de Programación Funcional y Concurrente
Escuela de Ingeniería de Sistemas y Computación, Universidad del Valle
Carlos Andrés Delgado Saavedra

Cuatro puntos sobre lo que pasa cuando dos flujos corren a la vez: repartir
un conteo sin que nadie comparta nada, enumerar los órdenes en que pueden
intercalarse dos hilos, calcular qué deja cada uno de esos órdenes sobre un
contador compartido, y medir cuánto se gana al repartir y cuánto se puede
ganar a lo sumo.

## Dos hilos y un contador

En la sesión se vio este programa, con `x = 0` al comienzo:

```scala
var x = 0
val A = thread { val a = x; x = a + 1  }
val B = thread { val b = x; x = b + 10 }
A.join(); B.join()
println(x)
```

Cada hilo hace dos pasos: lee el contador y escribe un valor calculado a
partir de lo que leyó. Con dos hilos listos, el planificador del sistema
operativo decide a cuál le toca y por cuánto tiempo, así que la ejecución
completa es una intercalación de los cuatro pasos, y hay varias. Incrementar
no es una operación indivisible: entre la lectura de A y su escritura puede
meterse B, leer el mismo `0`, y una de las dos sumas se pierde. Eso es una
condición de carrera.

Ese código lleva `var` y en este curso no se escribe. Lo que se hace aquí es
estudiarlo: cada paso se representa como un valor, se construyen todas las
intercalaciones y se calcula qué deja cada una. Un programa concurrente es
correcto cuando **todas** sus intercalaciones dan un resultado aceptable;
correrlo diez mil veces sin ver un error no lo demuestra.

La otra cara es el conteo repartido del punto 1. Ahí no hay carrera porque
no hay nada compartido: cada mitad cuenta sobre su propio segmento y
devuelve su número. El modelo de memoria de la JVM dice que dos hilos que
escriben en ubicaciones distintas no necesitan sincronizarse, y eso es lo
que se aprovecha. Para lanzar las dos mitades a la vez está `parallel`, que
viene en `common`:

```scala
import common._
val (a, b) = parallel(contarSegmento(datos, 0, mitad, p),
                      contarSegmento(datos, mitad, datos.length, p))
a + b
```

`parallel` corre la segunda expresión en otro hilo del `ForkJoinPool`,
evalúa la primera en el hilo actual y espera a la segunda con `join`. Ese
`join` es la otra regla del modelo de memoria: después de él, quien esperó
ve todas las escrituras que hizo el hilo esperado antes de terminar, y por
eso el resultado de la otra tarea llega completo.

## Lo que hay que resolver

Todo va en `app/src/main/scala/taller/Ejercicio.scala`. Las tablas usan
estas definiciones de las pruebas:

```scala
val datos = Array.tabulate(1000)(i => i)      // 0, 1, …, 999
val impar = Array.tabulate(1001)(i => i)      // 0, 1, …, 1000
val pares: Int => Boolean = _ % 2 == 0
val mayores: Int => Boolean = _ > 499

val hiloA = List(Leer("A"), Escribir("A", a => a + 1))
val hiloB = List(Leer("B"), Escribir("B", b => b + 10))
```

### Punto 1: repartir sin compartir

```scala
def contarSegmento(datos: Array[Int], desde: Int, hasta: Int, p: Int => Boolean): Int
def contarSecuencial(datos: Array[Int], p: Int => Boolean): Int
def contarParalelo(datos: Array[Int], p: Int => Boolean): Int
```

`contarSegmento` cuenta cuántos elementos entre `desde` (incluido) y `hasta`
(excluido) cumplen `p`. `contarSecuencial` es ese conteo sobre el arreglo
entero. `contarParalelo` parte el arreglo en dos mitades, las cuenta con
`parallel` y suma los dos resultados.

| Llamada | Resultado |
|---|---|
| `contarSegmento(Array(1, 2, 3, 4, 5, 6), 0, 6, pares)` | 3 |
| `contarSegmento(Array(1, 2, 3, 4, 5, 6), 2, 5, pares)` | 1 |
| `contarSegmento(Array(1, 2, 3), 1, 1, pares)` | 0 |
| `contarSecuencial(datos, pares)` | 500 |
| `contarSecuencial(datos, mayores)` | 500 |
| `contarSecuencial(Array(), pares)` | 0 |
| `contarParalelo(datos, pares)` | 500 |
| `contarParalelo(datos, mayores)` | 500 |
| `contarParalelo(impar, pares)` | 501 |
| `contarParalelo(impar, _ == 500)` | 1 |
| `contarParalelo(Array(), pares)` | 0 |
| `contarParalelo(Array(8), pares)` | 1 |

El arreglo de 1001 elementos es el que descubre una división que pierde o
repite el elemento del medio: el 500 tiene que contarse una sola vez.

### Punto 2: las intercalaciones

```scala
def intercalar[A](xs: List[A], ys: List[A]): List[List[A]]
def numeroIntercalaciones(n: Int, m: Int): Int
```

`intercalar(xs, ys)` devuelve todas las formas de mezclar las dos listas
conservando el orden interno de cada una: en cada resultado los elementos de
`xs` aparecen en el orden de `xs`, y los de `ys` en el de `ys`. Dos hilos
con dos pasos cada uno dan seis:

```scala
intercalar(List("A1", "A2"), List("B1", "B2"))
// List(List(A1, A2, B1, B2), List(A1, B1, A2, B2), List(A1, B1, B2, A2),
//      List(B1, A1, A2, B2), List(B1, A1, B2, A2), List(B1, B2, A1, A2))
```

Las pruebas comprueban que salen las seis, que ninguna se repite y que un
hilo de tres pasos con uno de dos da diez, todas de largo cinco y todas con
el orden interno intacto.

| Llamada | Resultado |
|---|---|
| `intercalar(List("A1", "A2"), List("B1", "B2")).length` | 6 |
| `intercalar(List(1, 2, 3), List(4, 5)).length` | 10 |
| `intercalar(List(), List(1, 2))` | `List(List(1, 2))` |
| `intercalar(List(1, 2), List())` | `List(List(1, 2))` |
| `intercalar(List(), List())` | `List(List())` |

`numeroIntercalaciones(n, m)` dice cuántas intercalaciones hay entre un hilo
de `n` pasos y otro de `m`, sin construirlas. La primera operación de
cualquier intercalación es la primera de un hilo o la primera del otro; con
qué se queda cada uno de esos dos comienzos es la misma pregunta, más
pequeña.

| Llamada | Resultado |
|---|---|
| `numeroIntercalaciones(2, 2)` | 6 |
| `numeroIntercalaciones(3, 2)` | 10 |
| `numeroIntercalaciones(1, 1)` | 2 |
| `numeroIntercalaciones(5, 1)` | 6 |
| `numeroIntercalaciones(0, 5)` | 1 |
| `numeroIntercalaciones(0, 0)` | 1 |
| `numeroIntercalaciones(3, 3)` | 20 |
| `numeroIntercalaciones(4, 4)` | 70 |
| `numeroIntercalaciones(10, 10)` | 184756 |

La última fila es la que conviene mirar despacio. Dos hilos de diez pasos
cada uno admiten 184 756 órdenes distintos. Una prueba que corre el programa
mil veces y lo da por bueno visitó una fracción mínima de esos órdenes, y la
intercalación que rompe puede ser la menos frecuente.

### Punto 3: la carrera

El modelo de un paso viene dado en el archivo y no se modifica:

```scala
sealed trait Operacion
case class Leer(hilo: String) extends Operacion
case class Escribir(hilo: String, f: Int => Int) extends Operacion
```

Hay un contador compartido y cada hilo tiene un registro propio. `Leer(h)`
copia el valor del contador al registro de `h`. `Escribir(h, f)` escribe en
el contador `f` aplicada a lo que hay en el registro de `h`, sea lo que sea
el contador en ese momento. Un hilo que escribe sin haber leído trabaja con
`0` en su registro. Con eso, `hiloA` es *lee y escribe a + 1* y `hiloB` es
*lee y escribe b + 10*, los dos hilos de la sesión.

```scala
def valorFinal(inicial: Int, ejecucion: List[Operacion]): Int
def resultadosPosibles(inicial: Int, hiloA: List[Operacion], hiloB: List[Operacion]): Set[Int]
def esDeterminista(inicial: Int, hiloA: List[Operacion], hiloB: List[Operacion]): Boolean
```

`valorFinal` ejecuta las operaciones en el orden dado, partiendo de
`inicial`, y devuelve el contador al terminar. Las seis intercalaciones de
`hiloA` con `hiloB` desde `0` dejan estos valores:

| Orden | Valor final |
|---|---|
| A lee, A escribe, B lee, B escribe | 11 |
| A lee, B lee, A escribe, B escribe | 10 |
| A lee, B lee, B escribe, A escribe | 1 |
| B lee, A lee, A escribe, B escribe | 10 |
| B lee, A lee, B escribe, A escribe | 1 |
| B lee, B escribe, A lee, A escribe | 11 |

Da 11 cuando ningún hilo se mete entre la lectura y la escritura del otro.
Da 10 o 1 cuando los dos leyeron `0` antes de que alguno escribiera: el
último en escribir manda y la suma del otro se pierde.

`resultadosPosibles` es el conjunto de valores finales que puede dejar la
pareja de hilos, uno por cada intercalación, y `esDeterminista` dice si ese
conjunto tiene un solo elemento, que es la única situación en que se puede
razonar sobre el programa como si fuera secuencial.

| Llamada | Resultado |
|---|---|
| `valorFinal(0, hiloA ++ hiloB)` | 11 |
| `valorFinal(0, hiloB ++ hiloA)` | 11 |
| `valorFinal(0, List(Leer("A"), Leer("B"), Escribir("A", a => a + 1), Escribir("B", b => b + 10)))` | 10 |
| `valorFinal(0, List(Leer("A"), Leer("B"), Escribir("B", b => b + 10), Escribir("A", a => a + 1)))` | 1 |
| `valorFinal(0, List(Leer("B"), Leer("A"), Escribir("A", a => a + 1), Escribir("B", b => b + 10)))` | 10 |
| `valorFinal(0, List(Leer("B"), Leer("A"), Escribir("B", b => b + 10), Escribir("A", a => a + 1)))` | 1 |
| `valorFinal(0, dosVeces)` | 2 |
| `valorFinal(4, List(Leer("A")))` | 4 |
| `valorFinal(7, Nil)` | 7 |
| `resultadosPosibles(0, hiloA, hiloB)` | `Set(1, 10, 11)` |
| `resultadosPosibles(100, hiloA, hiloB)` | `Set(101, 110, 111)` |
| `resultadosPosibles(0, dosVeces, unaVez)` | `Set(1, 2, 3)` |
| `resultadosPosibles(0, dosVeces, dosVecesB)` | `Set(2, 3, 4)` |
| `resultadosPosibles(1, hiloA, duplica)` | `Set(2, 3, 4)` |
| `resultadosPosibles(0, List(Escribir("A", _ => 5)), List(Escribir("B", _ => 7)))` | `Set(5, 7)` |
| `resultadosPosibles(0, hiloA, List(Leer("B")))` | `Set(1)` |
| `resultadosPosibles(3, Nil, hiloB)` | `Set(13)` |
| `esDeterminista(0, hiloA, hiloB)` | `false` |
| `esDeterminista(0, hiloA, List(Leer("B")))` | `true` |
| `esDeterminista(3, Nil, hiloB)` | `true` |

Donde `dosVeces` es un hilo A que lee y suma uno dos veces seguidas, `unaVez`
y `dosVecesB` son un hilo B que lo hace una y dos veces, y `duplica` es un
hilo B que lee y escribe el doble.

Tres cosas para pensar con esa tabla. El contador de la sesión puede
terminar en tres valores distintos, con máximo 11 y mínimo 1. Dos hilos que
incrementan dos veces cada uno deberían dejar 4, y el conjunto dice que
también pueden dejar 3 o 2. Y con `duplica` el orden importa aunque ninguna
escritura se pierda: sumar y luego duplicar da 4, duplicar y luego sumar da
3, y las intercalaciones donde los dos leen el `1` inicial dan 2.

Una advertencia sobre `Escribir`. La tentación es aplicar `f` al contador
del momento en vez de al registro del hilo. Con eso todas las
intercalaciones dan 11, la carrera desaparece del modelo y el modelo deja
de describir el programa. La prueba con el orden *A lee, B lee, B escribe,
A escribe* espera 1, y es la que separa las dos lecturas.

### Punto 4: medir la ganancia y su techo

```scala
def cronometrar[A](bloque: => A): (A, Double)
def aceleracion(tiempoSecuencial: Double, tiempoParalelo: Double): Double
def eficiencia(tiempoSecuencial: Double, tiempoParalelo: Double, p: Int): Double
def amdahl(fraccionParalela: Double, p: Int): Double
```

`cronometrar` evalúa el bloque y devuelve su resultado junto con los
milisegundos que tardó. `aceleracion` es el cociente entre el tiempo
secuencial y el paralelo: si el secuencial tarda 100 y el paralelo 50, la
aceleración es 2. `eficiencia` compara esa aceleración con la lineal, que
con `p` procesadores sería `p`: una eficiencia de 1.0 es la ideal.

| Llamada | Resultado |
|---|---|
| `aceleracion(100.0, 50.0)` | 2.0 |
| `aceleracion(100.0, 100.0)` | 1.0 |
| `aceleracion(120.0, 30.0)` | 4.0 |
| `aceleracion(42.0, 24.0)` | 1.75 |
| `aceleracion(42.0, 15.0)` | 2.8 |
| `aceleracion(50.0, 100.0)` | 0.5 |
| `eficiencia(42.0, 24.0, 2)` | 0.875 |
| `eficiencia(42.0, 15.0, 4)` | 0.7 |
| `eficiencia(100.0, 25.0, 4)` | 1.0 |
| `cronometrar(contarSecuencial(datos, pares))` | `(500, t)` con `t >= 0` |

Las filas con 42, 24 y 15 son los tiempos de la sesión: sumar diez millones
de enteros en secuencial, con dos hilos y con cuatro. Con dos hilos se
aprovecha el 87.5 % de lo posible; con cuatro, el 70 %. Cada hilo que se
agrega cuesta lanzarlo y esperarlo, y la parte que divide la entrada y
suma los resultados sigue siendo secuencial. La fila de 0.5 es un paralelo
que tardó el doble que el secuencial: pasa cuando la entrada es pequeña y
lanzar la tarea cuesta más que hacerla.

Las pruebas comprueban el resultado de `cronometrar` y que el tiempo no sea
negativo, no comparan los dos tiempos entre sí: cada máquina da los suyos.
Para ver la aceleración real hay que medirla:

```scala
val grande = Array.tabulate(10000000)(i => i)
val (_, tSec) = cronometrar(contarSecuencial(grande, pares))
val (_, tPar) = cronometrar(contarParalelo(grande, pares))
aceleracion(tSec, tPar)
eficiencia(tSec, tPar, 2)
```

Repítalo con `datos`, de mil elementos, y compare.

La medida dice cuánto se ganó; la ley de Amdahl dice cuánto se podía ganar.
Si una fracción `f` del programa se puede repartir entre `p` procesadores y
el resto corre en un solo hilo, la aceleración no pasa de

```
1 / ((1 - f) + f / p)
```

y eso es lo que calcula `amdahl(f, p)`. En la sesión la fracción que se
nombró fue la secuencial, `1 - f`, y el techo con infinitos procesadores
salió `1 / (1 - f)`: es la misma fórmula cuando `f / p` se va a cero.

| Llamada | Resultado |
|---|---|
| `amdahl(1.0, 4)` | 4.0 |
| `amdahl(1.0, 8)` | 8.0 |
| `amdahl(0.0, 8)` | 1.0 |
| `amdahl(0.5, 4)` | 1.6 |
| `amdahl(0.9, 1000)` | 9.91 |

La última fila es la que conviene mirar despacio. Con el noventa por ciento
del programa repartible y **mil** procesadores, la aceleración no llega a
diez: el diez por ciento que no se reparte fija el techo y agregar máquinas
no lo mueve. La fila de `0.5` con cuatro procesadores da 1.6, no 2: la
mitad que corre en un solo hilo pesa más que la mitad repartida. Compare ese
techo con la eficiencia medida arriba y pregúntese qué fracción de
`contarParalelo` sigue siendo secuencial.

## Cómo está organizado el proyecto

```
app/src/main/scala/common/package.scala   parallel y task
app/src/main/scala/taller/
    App.scala          programa de arranque
    Ejercicio.scala    aquí van los cuatro puntos

app/src/test/scala/taller/
    AppSuite.scala        comprueba que el entorno quedó bien
    EjercicioTest.scala   los casos de las tablas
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
