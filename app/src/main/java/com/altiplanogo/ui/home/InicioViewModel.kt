package com.altiplanogo.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Festividad
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** PROVISIONAL (C-12 de Cristian): destacados = mejor calificación; experiencias = festividades. */
class InicioViewModel(
    repo: TurismoRepository = AppContainer.repositorio
) : ViewModel() {

    // Firebase: se recalcula cuando cambia el catálogo en Firestore.
    val destacados: StateFlow<List<Atractivo>> = repo.atractivos
        .map { lista -> lista.sortedByDescending { it.calificacion }.take(5) }
        .stateIn(
            viewModelScope, SharingStarted.WhileSubscribed(5_000),
            repo.obtenerAtractivos().sortedByDescending { it.calificacion }.take(5)
        )

    /** RF-12: actualiza la selección cuando cambian los favoritos o el catálogo. */
    val recomendaciones: StateFlow<RecomendacionesInicio> = combine(
        repo.atractivos,
        repo.favoritos
    ) { catalogo, favoritos -> calcularRecomendacionesInicio(catalogo, favoritos) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            calcularRecomendacionesInicio(repo.obtenerAtractivos(), emptySet())
        )

    private val _experiencias = MutableStateFlow(repo.obtenerFestividades())
    val experiencias: StateFlow<List<Festividad>> = _experiencias.asStateFlow()
}
