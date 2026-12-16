package main.kotlin.es.dam.psp.ut2.descargas

import kotlin.concurrent.thread

fun main() {

    val descargas = listOf(
        Descarga("fotos", 10),
        Descarga("Musica", 80),
        Descarga("Video", 35),
    )

    descargas.forEach { println("${it.name}: ${it.state}") }

    val inicio = System.currentTimeMillis()

    descargas.forEach { it.start() }
    println("Descargas lanzadas")

    descargas.forEach { println("${it.name}: ${it.state}") }
    Thread.sleep(200)
    descargas.forEach { println("${it.name}: ${it.state}") }

    thread(isDaemon= true, name = "usuario") {

        while (true) {
            val linea = readlnOrNull() ?: break
            val numero = linea.trim().toIntOrNull()
            if (numero != null && numero in 0 until descargas.size) descargas[numero].interrupt()
        }
    }
    while (descargas.any { it.isAlive }) {
        Thread.sleep(500)
        println(descargas.joinToString(" | ") { "${it.name}: ${it.porcentaje}% ${it.state}" })
    }



    println("descarga terminada en  ${System.currentTimeMillis() - inicio}ms")
}