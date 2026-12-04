package com.altiplanogo.ui.navigation

/**
 * Todas las rutas de la app en un solo lugar.
 * Nadie escribe "detalle/3" a mano: se usa Rutas.detalle(3).
 */
object Rutas {
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val EXPLORAR = "explorar"
    const val DETALLE = "detalle/{id}"
    const val FAVORITOS = "favoritos"
    const val MAPA = "mapa"
    const val GASTRONOMIA = "gastronomia"
    const val FESTIVIDADES = "festividades"

    const val ARG_ID = "id"

    fun detalle(id: Int) = "detalle/$id"
}
