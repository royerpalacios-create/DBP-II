package com.altiplanogo.ui.festividades

import androidx.lifecycle.ViewModel
import com.altiplanogo.data.model.Festividad
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FestividadesViewModel(
    repo: TurismoRepository = AppContainer.repositorio
) : ViewModel() {
    private val _festividades = MutableStateFlow(repo.obtenerFestividades())
    val festividades: StateFlow<List<Festividad>> = _festividades.asStateFlow()
}
