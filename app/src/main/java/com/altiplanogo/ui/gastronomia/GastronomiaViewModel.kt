package com.altiplanogo.ui.gastronomia

import androidx.lifecycle.ViewModel
import com.altiplanogo.data.model.Plato
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GastronomiaViewModel(
    repo: TurismoRepository = AppContainer.repositorio
) : ViewModel() {
    private val _platos = MutableStateFlow(repo.obtenerPlatos())
    val platos: StateFlow<List<Plato>> = _platos.asStateFlow()
}
