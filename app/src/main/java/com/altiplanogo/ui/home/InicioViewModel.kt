package com.altiplanogo.ui.home

import androidx.lifecycle.ViewModel
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Festividad
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** PROVISIONAL (C-12 de Cristian): destacados = mejor calificación; experiencias = festividades. */
class InicioViewModel(
    repo: TurismoRepository = AppContainer.repositorio
) : ViewModel() {

    private val _destacados = MutableStateFlow(
        repo.obtenerAtractivos().sortedByDescending { it.calificacion }.take(5)
    )
    val destacados: StateFlow<List<Atractivo>> = _destacados.asStateFlow()

    private val _experiencias = MutableStateFlow(repo.obtenerFestividades())
    val experiencias: StateFlow<List<Festividad>> = _experiencias.asStateFlow()
}
