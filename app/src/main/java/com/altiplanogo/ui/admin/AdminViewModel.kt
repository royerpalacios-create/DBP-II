package com.altiplanogo.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Negocio
import com.altiplanogo.data.model.Resena
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.data.repository.AdminRepository
import com.altiplanogo.data.repository.NegociosRepository
import com.altiplanogo.data.repository.ResenasRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Mensaje que la pantalla muestra después de una acción. */
sealed interface AvisoAdmin {
    data class DatosCargados(val total: Int) : AvisoAdmin
    data object NegocioAsignado : AvisoAdmin
    data object Error : AvisoAdmin
}

/**
 * Panel del administrador. La app solo muestra el panel a quien tiene rol "admin",
 * pero el control real está en las reglas de Firestore: otro usuario recibiría un error.
 */
class AdminViewModel(
    private val admin: AdminRepository = AppContainer.admin,
    private val resenas: ResenasRepository = AppContainer.resenas,
    private val negociosRepo: NegociosRepository = AppContainer.negocios
) : ViewModel() {

    val usuarios: StateFlow<List<Usuario>> =
        admin.usuarios.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recientes: StateFlow<List<Resena>> =
        resenas.recientes().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val negocios: StateFlow<List<Negocio>> = negociosRepo.negocios


    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _aviso = MutableStateFlow<AvisoAdmin?>(null)
    val aviso: StateFlow<AvisoAdmin?> = _aviso.asStateFlow()

    fun cargarDatos() {
        viewModelScope.launch {
            _cargando.value = true
            _aviso.value = admin.cargarDatosDemostracion()
                .fold({ AvisoAdmin.DatosCargados(it) }, { AvisoAdmin.Error })
            _cargando.value = false
        }
    }

    fun cambiarRol(uid: String, rol: String) {
        viewModelScope.launch {
            admin.cambiarRol(uid, rol).onFailure { _aviso.value = AvisoAdmin.Error }
        }
    }

    fun asignarNegocio(negocioId: String, uid: String) {
        viewModelScope.launch {
            _aviso.value = negociosRepo.asignarResponsable(negocioId, uid)
                .fold({ AvisoAdmin.NegocioAsignado }, { AvisoAdmin.Error })
        }
    }

    fun eliminarResena(resena: Resena) {
        viewModelScope.launch {
            resenas.eliminar(resena).onFailure { _aviso.value = AvisoAdmin.Error }
        }
    }

    fun limpiarAviso() { _aviso.value = null }
}
