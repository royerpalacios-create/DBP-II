package com.altiplanogo.ui.marketplace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Publicacion
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.data.repository.AdminRepository
import com.altiplanogo.data.repository.AuthRepository
import com.altiplanogo.data.repository.MarketplaceRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PestanaModeracion { PENDIENTES, PUBLICADAS, VENDEDORES, MODERADORES }

/**
 * Panel de moderación. Moderadores: revisan publicaciones y verifican vendedores.
 * Solo el administrador ve la pestaña "Moderadores" (crear y revocar).
 * El servidor (reglas de Firestore) vuelve a comprobar cada permiso.
 */
class ModeracionViewModel(
    market: MarketplaceRepository = AppContainer.marketplace,
    private val admin: AdminRepository = AppContainer.admin,
    auth: AuthRepository = AppContainer.auth
) : ViewModel() {

    private val marketRepo = market

    val usuario: StateFlow<Usuario?> = auth.usuario

    private val _pestana = MutableStateFlow(PestanaModeracion.PENDIENTES)
    val pestana: StateFlow<PestanaModeracion> = _pestana.asStateFlow()

    val pendientes: StateFlow<List<Publicacion>> =
        market.pendientes().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val publicadas: StateFlow<List<Publicacion>> = market.publicas

    val usuarios: StateFlow<List<Usuario>> =
        admin.usuarios.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error.asStateFlow()

    fun onPestana(p: PestanaModeracion) { _pestana.value = p }

    fun verificar(u: Usuario, verificado: Boolean) {
        viewModelScope.launch { marketRepo.verificarVendedor(u.uid, verificado).onFailure { _error.value = true } }
    }

    /** Solo admin: da o quita el rol de moderador (quitar = vuelve a turista). */
    fun moderador(u: Usuario, esModerador: Boolean) {
        viewModelScope.launch {
            admin.cambiarRol(u.uid, if (esModerador) Usuario.ROL_MODERADOR else Usuario.ROL_USUARIO)
                .onFailure { _error.value = true }
        }
    }

    fun limpiarError() { _error.value = false }
}
