package com.altiplanogo.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetalleViewModel(
    private val repo: TurismoRepository = AppContainer.repositorio
) : ViewModel() {

    private val _id = MutableStateFlow<Int?>(null)

    // El atractivo con su estado de favorito actualizado
    val atractivo: StateFlow<Atractivo?> =
        combine(_id, repo.favoritos, repo.atractivos) { id, favs, _ ->
            id?.let { repo.obtenerPorId(it) }?.let { a -> a.copy(esFavorito = a.id in favs) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun cargar(id: Int) { _id.value = id }

    fun alternarFavorito() {
        val id = _id.value ?: return
        viewModelScope.launch { repo.alternarFavorito(id) }
    }
}
