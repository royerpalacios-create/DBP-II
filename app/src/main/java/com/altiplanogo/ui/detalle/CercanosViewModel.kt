package com.altiplanogo.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.di.AppContainer
import com.altiplanogo.util.lugaresCercanos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * PROVISIONAL (C-12 de Cristian): los 3 lugares más cercanos al que se está viendo.
 * Cuando Cristian suba su versión, DetalleScreen pasa a usarla.
 */
class CercanosViewModel(
    private val repo: TurismoRepository = AppContainer.repositorio
) : ViewModel() {

    private val _id = MutableStateFlow<Int?>(null)

    val cercanos: StateFlow<List<Atractivo>> =
        _id.map { id ->
            val actual = id?.let { repo.obtenerPorId(it) }
            if (actual == null) emptyList() else lugaresCercanos(actual, repo.obtenerAtractivos())
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun cargar(id: Int) { _id.value = id }
}
