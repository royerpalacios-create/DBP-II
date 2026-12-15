package com.altiplanogo.data.repository

import com.altiplanogo.data.local.DatosLocales
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Categoria
import com.altiplanogo.util.normalizar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Sprint 1: datos en listas de Kotlin y favoritos en memoria. Sirve para pruebas y vistas previas. */
class TurismoRepositoryLocal : TurismoRepository {

    override val atractivos: StateFlow<List<Atractivo>> = MutableStateFlow(DatosLocales.atractivos)
    private val _favoritos = MutableStateFlow<Set<Int>>(emptySet())

    override val favoritos: Flow<Set<Int>> = _favoritos.asStateFlow()

    override fun obtenerAtractivos() = atractivos.value

    override fun obtenerPorId(id: Int) = buscarPorId(atractivos.value, id)

    override fun obtenerCategorias() = categoriasDe(atractivos.value)

    override fun obtenerPlatos() = DatosLocales.platos

    override fun obtenerFestividades() = DatosLocales.festividades

    override fun buscar(texto: String, categoria: String?) = filtrar(atractivos.value, texto, categoria)

    override suspend fun alternarFavorito(id: Int) {
        _favoritos.update { actuales ->
            if (id in actuales) actuales - id else actuales + id
        }
    }
}

// Lógica de búsqueda compartida por las dos implementaciones.

internal fun buscarPorId(lista: List<Atractivo>, id: Int) = lista.find { it.id == id }

internal fun categoriasDe(lista: List<Atractivo>) = lista.map { it.categoria.etiqueta }.distinct()

internal fun filtrar(lista: List<Atractivo>, texto: String, categoria: String?): List<Atractivo> {
    val q = texto.normalizar()
    val categoriaFiltro = categoria?.let(Categoria::desdeTexto)
    return lista
        .filter { categoria == null || it.categoria == categoriaFiltro }
        .filter { q.isBlank() || it.nombre.normalizar().contains(q) }
}
