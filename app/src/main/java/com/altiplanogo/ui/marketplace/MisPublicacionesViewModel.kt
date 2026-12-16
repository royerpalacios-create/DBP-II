package com.altiplanogo.ui.marketplace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Publicacion
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.data.repository.AuthRepository
import com.altiplanogo.data.repository.MarketplaceRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** "Mi negocio": las publicaciones del vendedor con su estado de revisión. Solo ve y cambia las suyas. */
@OptIn(ExperimentalCoroutinesApi::class)
class MisPublicacionesViewModel(
    private val market: MarketplaceRepository = AppContainer.marketplace,
    auth: AuthRepository = AppContainer.auth
) : ViewModel() {

    val usuario: StateFlow<Usuario?> = auth.usuario

    val mias: StateFlow<List<Publicacion>?> = auth.usuario
        .flatMapLatest { if (it == null) flowOf(emptyList()) else market.mias() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error.asStateFlow()

    fun pausar(publicacion: Publicacion, pausar: Boolean) {
        viewModelScope.launch { market.pausar(publicacion, pausar).onFailure { _error.value = true } }
    }

    fun eliminar(publicacion: Publicacion) {
        viewModelScope.launch { market.eliminar(publicacion).onFailure { _error.value = true } }
    }

    fun limpiarError() { _error.value = false }
}
