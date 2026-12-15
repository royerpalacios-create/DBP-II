package com.altiplanogo.ui.explorar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExplorarViewModel(
    private val repo: TurismoRepository = AppContainer.repositorio
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _categoria = MutableStateFlow<String?>(null) // se usa en el Sprint 2 (K-08)
    val categoria: StateFlow<String?> = _categoria.asStateFlow()

    // Combina texto, categoría y favoritos para pintar el corazón correcto
    val resultados: StateFlow<List<Atractivo>> =
        combine(_query, _categoria, repo.favoritos, repo.atractivos) { q, cat, favs, _ ->
            repo.buscar(q, cat).map { it.copy(esFavorito = it.id in favs) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repo.obtenerAtractivos())

    fun onQueryChange(nuevo: String) { _query.value = nuevo }
    fun onCategoria(cat: String?) { _categoria.value = cat }
    fun alternarFavorito(id: Int) { viewModelScope.launch { repo.alternarFavorito(id) } }
}
