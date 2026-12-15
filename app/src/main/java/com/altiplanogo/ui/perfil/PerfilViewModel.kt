package com.altiplanogo.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.data.repository.AuthRepository
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Datos reales del usuario con sesión (Firebase) y su número de favoritos (Firestore). */
class PerfilViewModel(
    repo: TurismoRepository = AppContainer.repositorio,
    private val auth: AuthRepository = AppContainer.auth
) : ViewModel() {

    val usuario: StateFlow<Usuario?> = auth.usuario

    val cantidadFavoritos: StateFlow<Int> =
        repo.favoritos.map { it.size }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun cerrarSesion() = auth.cerrarSesion()
}
