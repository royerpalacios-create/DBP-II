package com.altiplanogo.ui.home

import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Categoria
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RecomendacionesInicioTest {

    @Test
    fun conFavoritos_priorizaLaMismaCategoriaYExcluyeLosFavoritos() {
        val catalogo = listOf(
            atractivo(1, "Museo", Categoria.CULTURA, 4.0),
            atractivo(2, "Ruinas", Categoria.CULTURA, 4.2),
            atractivo(3, "Fiesta", Categoria.CULTURA, 4.8),
            atractivo(4, "Reserva", Categoria.NATURALEZA, 5.0)
        )

        val resultado = calcularRecomendacionesInicio(catalogo, setOf(1))

        assertEquals(CriterioRecomendacion.MISMA_CATEGORIA_QUE_FAVORITOS, resultado.criterio)
        assertEquals(listOf(3, 2), resultado.atractivos.map { it.id })
        assertFalse(resultado.atractivos.any { it.id == 1 })
    }

    @Test
    fun sinFavoritos_muestraLosMejorCalificados() {
        val catalogo = listOf(
            atractivo(1, "Lugar A", Categoria.LUGARES, 3.9),
            atractivo(2, "Lugar B", Categoria.CULTURA, 4.7),
            atractivo(3, "Lugar C", Categoria.NATURALEZA, 4.3)
        )

        val resultado = calcularRecomendacionesInicio(catalogo, emptySet(), limite = 2)

        assertEquals(CriterioRecomendacion.MEJOR_CALIFICADOS_SIN_FAVORITOS, resultado.criterio)
        assertEquals(listOf(2, 3), resultado.atractivos.map { it.id })
    }

    @Test
    fun sinCoincidenciasDeCategoria_recurreALosMejorCalificados() {
        val catalogo = listOf(
            atractivo(1, "Museo", Categoria.CULTURA, 3.0),
            atractivo(2, "Reserva", Categoria.NATURALEZA, 4.6),
            atractivo(3, "Mirador", Categoria.LUGARES, 4.8)
        )

        val resultado = calcularRecomendacionesInicio(catalogo, setOf(1))

        assertEquals(CriterioRecomendacion.MEJOR_CALIFICADOS_SIN_COINCIDENCIAS, resultado.criterio)
        assertEquals(listOf(3, 2), resultado.atractivos.map { it.id })
    }

    private fun atractivo(
        id: Int,
        nombre: String,
        categoria: Categoria,
        calificacion: Double
    ) = Atractivo(
        id = id,
        nombre = nombre,
        categoria = categoria,
        descripcionCorta = "",
        descripcionCompleta = "",
        imagen = 0,
        latitud = 0.0,
        longitud = 0.0,
        calificacion = calificacion
    )
}
