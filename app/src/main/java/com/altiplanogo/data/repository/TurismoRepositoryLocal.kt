package com.altiplanogo.data.repository

import com.altiplanogo.data.local.DatosLocales
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Categoria
import com.altiplanogo.util.normalizar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Sprint 1: datos en listas de Kotlin y favoritos en memoria (un solo lugar). */
class TurismoRepositoryLocal : TurismoRepository {

    private val atractivos = DatosLocales.atractivos
    private val _favoritos = MutableStateFlow<Set<Int>>(emptySet())

    override val favoritos: Flow<Set<Int>> = _favoritos.asStateFlow()

    override fun obtenerAtractivos() = atractivos

    override fun obtenerPorId(id: Int) = atractivos.find { it.id == id }

    override fun obtenerCategorias() = atractivos.map { it.categoria.etiqueta }.distinct()

    override fun obtenerPlatos() = DatosLocales.platos

    override fun obtenerFestividades() = DatosLocales.festividades

    override fun buscar(texto: String, categoria: String?): List<Atractivo> {
        val q = texto.normalizar()
        val categoriaFiltro = categoria?.let(Categoria::desdeTexto)
        return atractivos
            .filter { categoria == null || it.categoria == categoriaFiltro }
            .filter { q.isBlank() || it.nombre.normalizar().contains(q) }
    }

    override suspend fun alternarFavorito(id: Int) {
        _favoritos.update { actuales ->
            if (id in actuales) actuales - id else actuales + id
        }
    }
}
