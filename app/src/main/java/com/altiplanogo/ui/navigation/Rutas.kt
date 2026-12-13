package com.altiplanogo.ui.navigation

import android.net.Uri

/**
 * Todas las rutas de la app en un solo lugar.
 * Nadie escribe "detalle/3" a mano: se usa Rutas.detalle(3).
 *
 * J-11: rutas del rediseño Stitch (Splash, Onboarding, Login y Perfil).
 * La antigua WELCOME se reemplaza por ONBOARDING.
 */
object Rutas {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val HOME = "home"
    const val EXPLORAR = "explorar"
    const val DETALLE = "detalle/{id}"
    const val FAVORITOS = "favoritos"
    const val MAPA = "mapa"
    const val PERFIL = "perfil"
    const val GASTRONOMIA = "gastronomia"
    const val FESTIVIDADES = "festividades"

    const val ARG_ID = "id"
    const val ARG_CATEGORIA = "categoria"

    /** J-12: el Mapa acepta un atractivo opcional para abrirse centrado en él. */
    const val ARG_ATRACTIVO = "atractivoId"
    const val MAPA_RUTA = "mapa?atractivoId={atractivoId}"

    /** Explorar acepta una categoría opcional para abrirse ya filtrado (K-12). */
    const val EXPLORAR_RUTA = "explorar?categoria={categoria}"

    fun detalle(id: Int) = "detalle/$id"
    fun mapa(atractivoId: Int) = "mapa?atractivoId=$atractivoId"
    fun explorar(categoria: String) = "explorar?categoria=${Uri.encode(categoria)}"
}