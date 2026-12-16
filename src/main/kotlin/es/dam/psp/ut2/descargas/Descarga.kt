package main.kotlin.es.dam.psp.ut2.descargas

import kotlin.random.Random

class Descarga(nombre: String, val tamañoMb: Int): Thread(nombre) {

    @Volatile var descargados = 0
        private set

    val porcentaje: Int
        get() = descargados * 100 /tamañoMb

    override fun run() {
        try {

            while (descargados < tamañoMb) {
                //simulamos la espera
                sleep(Random.nextLong(from = 100, until = 301))

                descargados++
            }
        }catch (e : InterruptedException) {
            print("Descarga interrumpida ($name): ${e.message}")
        }
    }
}