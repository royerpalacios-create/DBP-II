package com.altiplanogo.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** PROVISIONAL (C-13 de Cristian): usuario de ejemplo y cantidad de favoritos real. */
class PerfilViewModel(
    repo: TurismoRepository = AppContainer.repositorio
) : ViewModel() {

    val nombre: String = "Viajero del Altiplano"
    val correo: String = "viajero@altiplanogo.pe"

    val cantidadFavoritos: StateFlow<Int> =
        repo.favoritos.map { it.size }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)
}
