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

    // Firebase
    const val ITINERARIOS = "itinerarios"
    const val ITINERARIO_DETALLE = "itinerario/{itinerarioId}"
    const val NEGOCIOS = "negocios"
    const val NEGOCIO_DETALLE = "negocio/{negocioId}"
    const val ADMIN = "admin"
    const val ARG_ITINERARIO = "itinerarioId"
    const val ARG_NEGOCIO = "negocioId"

    const val ARG_ID = "id"
    const val ARG_CATEGORIA = "categoria"

    /** J-12: el Mapa acepta un atractivo opcional para abrirse centrado en él. */
    const val ARG_ATRACTIVO = "atractivoId"
    const val MAPA_RUTA = "mapa?atractivoId={atractivoId}"

    /** Explorar acepta una categoría opcional para abrirse ya filtrado (K-12). */
    const val EXPLORAR_RUTA = "explorar?categoria={categoria}"

    fun detalle(id: Int) = "detalle/$id"
    fun itinerario(id: String) = "itinerario/${Uri.encode(id)}"
    fun negocio(id: String) = "negocio/${Uri.encode(id)}"
    fun mapa(atractivoId: Int) = "mapa?atractivoId=$atractivoId"
    fun explorar(categoria: String) = "explorar?categoria=${Uri.encode(categoria)}"
}