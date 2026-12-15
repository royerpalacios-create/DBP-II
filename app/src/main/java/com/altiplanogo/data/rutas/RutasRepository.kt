package com.altiplanogo.data.rutas

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.Locale

/** Una coordenada (latitud, longitud). */
data class Punto(val latitud: Double, val longitud: Double)

/**
 * Resultado de una ruta.
 * - trazo: puntos de la línea que se dibuja en el mapa.
 * - orden: índices de las paradas en el orden recomendado (solo en la ruta óptima).
 * - sinCarretera: índices de las paradas a las que no se llega en auto (islas del lago).
 */
data class Ruta(
    val trazo: List<Punto>,
    val distanciaKm: Double,
    val duracionMin: Double,
    val orden: List<Int> = emptyList(),
    val sinCarretera: List<Int> = emptyList()
)

/** Errores que la pantalla traduce a mensajes. */
enum class ErrorRuta { SIN_CARRETERA, POCAS_PARADAS, SIN_CONEXION }

class RutaException(val tipo: ErrorRuta) : Exception(tipo.name)

/** Rutas por carretera (módulo 4 y 5): cómo llegar a un lugar y ruta óptima del itinerario. */
interface RutasRepository {
    /** Camino en auto de [origen] a [destino]. */
    suspend fun comoLlegar(origen: Punto, destino: Punto): Result<Ruta>

    /**
     * Ruta óptima: ordena [paradas] para recorrerlas en el menor tiempo posible.
     * Empieza en [inicio] (tu ubicación) o, si es null, en la primera parada.
     */
    suspend fun rutaOptima(inicio: Punto?, paradas: List<Punto>): Result<Ruta>
}

/**
 * Implementación con el servidor público de OSRM y Retrofit.
 * El servidor público es gratuito y sirve para demostraciones (no para miles de usuarios).
 */
class RutasRepositoryOsrm(
    private val api: OsrmApi = Retrofit.Builder()
        .baseUrl(URL_OSRM)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OsrmApi::class.java)
) : RutasRepository {

    override suspend fun comoLlegar(origen: Punto, destino: Punto): Result<Ruta> = intentar {
        val respuesta = api.ruta(coordenadas(listOf(origen, destino)))
        val destinoAjustado = respuesta.waypoints?.getOrNull(1)?.distance ?: 0.0
        // Si la carretera más cercana está a más de 1 km, el lugar no tiene acceso en auto (islas).
        if (destinoAjustado > DISTANCIA_MAXIMA_A_CARRETERA_M) throw RutaException(ErrorRuta.SIN_CARRETERA)
        aRuta(respuesta)
    }

    override suspend fun rutaOptima(inicio: Punto?, paradas: List<Punto>): Result<Ruta> = intentar {
        // Puntos de la consulta: el inicio (si hay) va primero.
        val puntos = listOfNotNull(inicio) + paradas
        val desfase = if (inicio != null) 1 else 0
        val tabla = api.tabla(coordenadas(puntos))

        // Paradas sin carretera cerca: se apartan y se avisan.
        val sinCarretera = paradas.indices.filter { i ->
            (tabla.sources?.getOrNull(i + desfase)?.distance ?: 0.0) > DISTANCIA_MAXIMA_A_CARRETERA_M
        }
        val conCarretera = paradas.indices - sinCarretera.toSet()
        if (conCarretera.size + desfase < 2) throw RutaException(ErrorRuta.POCAS_PARADAS)

        val tiempos = tabla.durations ?: throw RutaException(ErrorRuta.SIN_CONEXION)
        val tiempo = { a: Int, b: Int -> tiempos.getOrNull(a)?.getOrNull(b) ?: Double.MAX_VALUE / 16 }

        // Con inicio fijo (tu ubicación o la primera parada), se prueban todos los órdenes posibles
        // del resto y se elige el de menor tiempo total. Con pocas paradas es instantáneo.
        val origen = if (inicio != null) 0 else conCarretera.first() + desfase
        val resto = conCarretera.map { it + desfase }.filter { it != origen }
        val mejor = mejorOrden(origen, resto, tiempo)

        // Ruta final por carretera en ese orden, para dibujarla y sumar km y minutos.
        val ordenPuntos = listOf(origen) + mejor
        val respuesta = api.ruta(coordenadas(ordenPuntos.map { puntos[it] }))
        aRuta(respuesta).copy(
            orden = ordenPuntos.filter { it >= desfase }.map { it - desfase },
            sinCarretera = sinCarretera
        )
    }

    /** Fuerza bruta con poda: válida hasta unas 8 paradas, que es lo normal en un itinerario. */
    private fun mejorOrden(origen: Int, resto: List<Int>, tiempo: (Int, Int) -> Double): List<Int> {
        if (resto.size > MAXIMO_PARADAS_EXACTO) return vecinoMasCercano(origen, resto, tiempo)
        var mejorCosto = Double.MAX_VALUE
        var mejor = resto
        fun probar(actual: Int, pendientes: List<Int>, camino: List<Int>, costo: Double) {
            if (costo >= mejorCosto) return
            if (pendientes.isEmpty()) {
                mejorCosto = costo
                mejor = camino
                return
            }
            for (siguiente in pendientes) {
                probar(siguiente, pendientes - siguiente, camino + siguiente, costo + tiempo(actual, siguiente))
            }
        }
        probar(origen, resto, emptyList(), 0.0)
        return mejor
    }

    /** Para itinerarios largos: siempre ir a la parada más cercana que falte. */
    private fun vecinoMasCercano(origen: Int, resto: List<Int>, tiempo: (Int, Int) -> Double): List<Int> {
        val pendientes = resto.toMutableList()
        val camino = mutableListOf<Int>()
        var actual = origen
        while (pendientes.isNotEmpty()) {
            val siguiente = pendientes.minBy { tiempo(actual, it) }
            camino += siguiente
            pendientes -= siguiente
            actual = siguiente
        }
        return camino
    }

    private fun aRuta(respuesta: RespuestaRuta): Ruta {
        val ruta = respuesta.routes?.firstOrNull()
        if (respuesta.code != "Ok" || ruta == null) throw RutaException(ErrorRuta.SIN_CARRETERA)
        val trazo = ruta.geometry?.coordinates.orEmpty().mapNotNull { par ->
            if (par.size >= 2) Punto(latitud = par[1], longitud = par[0]) else null
        }
        return Ruta(trazo = trazo, distanciaKm = ruta.distance / 1000.0, duracionMin = ruta.duration / 60.0)
    }

    private fun coordenadas(puntos: List<Punto>): String =
        puntos.joinToString(";") { String.format(Locale.US, "%.6f,%.6f", it.longitud, it.latitud) }

    private suspend fun intentar(bloque: suspend () -> Ruta): Result<Ruta> =
        try {
            Result.success(bloque())
        } catch (e: RutaException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(RutaException(ErrorRuta.SIN_CONEXION))
        }

    private companion object {
        const val URL_OSRM = "https://router.project-osrm.org/"
        const val DISTANCIA_MAXIMA_A_CARRETERA_M = 1_000.0
        const val MAXIMO_PARADAS_EXACTO = 8
    }
}
