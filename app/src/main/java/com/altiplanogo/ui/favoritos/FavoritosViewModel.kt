package com.altiplanogo.ui.favoritos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FavoritosViewModel(
    private val repo: TurismoRepository = AppContainer.repositorio
) : ViewModel() {

    val favoritos: StateFlow<List<Atractivo>> =
        combine(repo.favoritos, repo.atractivos) { ids, lista ->
            lista.filter { it.id in ids }.map { it.copy(esFavorito = true) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun quitar(id: Int) { viewModelScope.launch { repo.alternarFavorito(id) } }
}
