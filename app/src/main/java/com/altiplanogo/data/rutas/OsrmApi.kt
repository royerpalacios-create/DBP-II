package com.altiplanogo.data.rutas

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * API REST de OSRM (Open Source Routing Machine), que calcula rutas con los datos de OpenStreetMap.
 * Las coordenadas van como "longitud,latitud;longitud,latitud;..."
 * Documentación: https://project-osrm.org/docs/v5.24.0/api/
 */
interface OsrmApi {

    /** Camino por carretera que pasa por los puntos en el orden dado. */
    @GET("route/v1/driving/{coordenadas}")
    suspend fun ruta(
        @Path("coordenadas", encoded = true) coordenadas: String,
        @Query("overview") detalle: String = "full",
        @Query("geometries") geometria: String = "geojson"
    ): RespuestaRuta

    /** Matriz de tiempos (s) y distancias (m) entre todos los puntos: base de la ruta óptima. */
    @GET("table/v1/driving/{coordenadas}")
    suspend fun tabla(
        @Path("coordenadas", encoded = true) coordenadas: String,
        @Query("annotations") anotaciones: String = "duration,distance"
    ): RespuestaTabla
}

// ---------- Respuestas JSON (solo los campos que usa la app) ----------

data class RespuestaRuta(
    val code: String? = null,
    val routes: List<RutaOsrm>? = null,
    val waypoints: List<PuntoAjustado>? = null
)

data class RutaOsrm(
    val distance: Double = 0.0, // metros
    val duration: Double = 0.0, // segundos
    val geometry: Geometria? = null
)

/** GeoJSON: lista de [longitud, latitud]. */
data class Geometria(val coordinates: List<List<Double>>? = null)

data class RespuestaTabla(
    val code: String? = null,
    val durations: List<List<Double?>>? = null,
    val distances: List<List<Double?>>? = null,
    val sources: List<PuntoAjustado>? = null
)

/** Punto de carretera más cercano a la coordenada pedida; distance = metros hasta él. */
data class PuntoAjustado(val distance: Double = 0.0)
