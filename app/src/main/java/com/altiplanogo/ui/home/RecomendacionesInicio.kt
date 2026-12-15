package com.altiplanogo.ui.home

import com.altiplanogo.data.model.Atractivo

/** Criterio usado para elegir la lista que aparece en Inicio. */
enum class CriterioRecomendacion {
    MISMA_CATEGORIA_QUE_FAVORITOS,
    MEJOR_CALIFICADOS_SIN_FAVORITOS,
    MEJOR_CALIFICADOS_SIN_COINCIDENCIAS
}

data class RecomendacionesInicio(
    val atractivos: List<Atractivo> = emptyList(),
    val criterio: CriterioRecomendacion = CriterioRecomendacion.MEJOR_CALIFICADOS_SIN_FAVORITOS
)

/**
 * RF-12: excluye los atractivos ya guardados. Si hay favoritos, prioriza otras fichas
 * de sus categorías y las ordena por calificación. Si no hay coincidencias, usa la
 * misma ordenación por calificación para todo el catálogo disponible.
 */
fun calcularRecomendacionesInicio(
    catalogo: List<Atractivo>,
    idsFavoritos: Set<Int>,
    limite: Int = 5
): RecomendacionesInicio {
    val disponibles = catalogo.filter { it.id !in idsFavoritos }
    val tope = limite.coerceAtLeast(0)

    if (idsFavoritos.isEmpty()) {
        return RecomendacionesInicio(
            atractivos = disponibles.ordenadosPorCalificacion().take(tope),
            criterio = CriterioRecomendacion.MEJOR_CALIFICADOS_SIN_FAVORITOS
        )
    }

    val categoriasFavoritas = catalogo
        .filter { it.id in idsFavoritos }
        .map { it.categoria }
        .toSet()
    val relacionados = disponibles
        .filter { it.categoria in categoriasFavoritas }
        .ordenadosPorCalificacion()

    if (relacionados.isNotEmpty()) {
        return RecomendacionesInicio(
            atractivos = relacionados.take(tope),
            criterio = CriterioRecomendacion.MISMA_CATEGORIA_QUE_FAVORITOS
        )
    }

    return RecomendacionesInicio(
        atractivos = disponibles.ordenadosPorCalificacion().take(tope),
        criterio = CriterioRecomendacion.MEJOR_CALIFICADOS_SIN_COINCIDENCIAS
    )
}

private fun List<Atractivo>.ordenadosPorCalificacion(): List<Atractivo> =
    sortedWith(
        compareByDescending<Atractivo> { it.calificacion }
            .thenBy { it.nombre.lowercase() }
            .thenBy { it.id }
    )
