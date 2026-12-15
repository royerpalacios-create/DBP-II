package com.altiplanogo.ui.negocios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Negocio
import com.altiplanogo.data.model.TipoNegocio
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.data.repository.AuthRepository
import com.altiplanogo.data.repository.NegociosRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Directorio de negocios con filtro por tipo. */
class NegociosViewModel(
    repo: NegociosRepository = AppContainer.negocios
) : ViewModel() {

    private val _tipo = MutableStateFlow<TipoNegocio?>(null)
    val tipo: StateFlow<TipoNegocio?> = _tipo.asStateFlow()

    val negocios: StateFlow<List<Negocio>> =
        combine(repo.negocios, _tipo) { lista, tipo -> lista.filter { tipo == null || it.tipo == tipo } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repo.negocios.value)

    fun onTipo(nuevo: TipoNegocio?) { _tipo.value = nuevo }
}

/** Ficha de un negocio. Su responsable o el administrador pueden editar los datos operativos. */
class NegocioDetalleViewModel(
    private val repo: NegociosRepository = AppContainer.negocios,
    auth: AuthRepository = AppContainer.auth
) : ViewModel() {

    private val id = MutableStateFlow<String?>(null)

    val negocio: StateFlow<Negocio?> =
        combine(repo.negocios, id) { lista, actual -> lista.find { it.id == actual } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** En la app solo decide si se ve el botón; quien de verdad lo controla son las reglas del servidor. */
    val puedeEditar: StateFlow<Boolean> =
        combine(negocio, auth.usuario) { n, u ->
            n != null && u != null && (u.rol == Usuario.ROL_ADMIN || n.responsableUid == u.uid)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _resultado = MutableStateFlow<Boolean?>(null) // true = guardado, false = error
    val resultado: StateFlow<Boolean?> = _resultado.asStateFlow()

    fun cargar(negocioId: String) { id.value = negocioId }

    fun guardar(editado: Negocio) {
        viewModelScope.launch {
            _resultado.value = repo.actualizar(editado).isSuccess
        }
    }

    fun limpiarResultado() { _resultado.value = null }
}
