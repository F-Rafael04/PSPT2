package main.kotlin.es.dam.psp.ut2.practicas

import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import kotlin.time.measureTime

data class Recuento(
    val fichero: String,
    val lineas: Long,
    val palabras: Long
)

fun contar(
    fichero: File,
    frecuencias: ConcurrentHashMap<String, Long>
): Recuento {

    var lineas = 0L
    var palabras = 0L

    fichero.forEachLine { linea ->
        lineas++

        val lista = linea.lowercase()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        palabras += lista.size

        lista.forEach { palabra ->
            frecuencias.merge(palabra, 1L) { anterior, nueva ->
                anterior + nueva
            }
        }
    }

    return Recuento(fichero.name, lineas, palabras)
}

fun procesar(
    ficheros: List<File>,
    hilos: Int,
    frecuencias: ConcurrentHashMap<String, Long>
): List<Recuento> {

    val pool = Executors.newFixedThreadPool(hilos)

    try {
        val tareas = ficheros.map { fichero ->
            Callable {
                contar(fichero, frecuencias)
            }
        }

        val resultados = pool.invokeAll(tareas)

        return resultados.map { it.get() }

    } finally {
        pool.shutdown()
    }
}

fun main() {
    val ficheros = File("datos")
        .listFiles { f -> f.extension == "txt" }
        ?.sortedBy { it.name }

    if (ficheros.isNullOrEmpty()) {
        println("Ejecuta antes GeneradorDatos.kt")
        return
    }

    println("Núcleos: ${Runtime.getRuntime().availableProcessors()}")

    for (n in listOf(1, 2, 4, 8)) {

        val frecuencias = ConcurrentHashMap<String, Long>()

        lateinit var r: List<Recuento>

        val tiempo = measureTime {
            r = procesar(ficheros, n, frecuencias)
        }

        println("\n=== $n hilos ===")
        println("Tiempo: $tiempo")
        println("Total de líneas: ${r.sumOf { it.lineas }}")
        println("Total de palabras: ${r.sumOf { it.palabras }}")
        println("Total de frecuencias: ${frecuencias.values.sum()}")

        println("3 palabras más frecuentes:")

        frecuencias.entries
            .sortedByDescending { it.value }
            .take(3)
            .forEach {
                println("${it.key}: ${it.value}")
            }
    }
}