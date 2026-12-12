package com.altiplanogo.util

import com.altiplanogo.data.model.Atractivo
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Distancia en km entre dos coordenadas (fórmula de Haversine). PROVISIONAL (C-12 de Cristian). */
fun distanciaKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val radioTierraKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    return 2 * radioTierraKm * asin(sqrt(a))
}

/** Los [cantidad] atractivos más cercanos a [base] (sin incluirlo). */
fun lugaresCercanos(base: Atractivo, todos: List<Atractivo>, cantidad: Int = 3): List<Atractivo> =
    todos.filter { it.id != base.id }
        .sortedBy { distanciaKm(base.latitud, base.longitud, it.latitud, it.longitud) }
        .take(cantidad)
