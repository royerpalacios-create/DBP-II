package com.altiplanogo.ui.marketplace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.EstadoPublicacion
import com.altiplanogo.data.model.Publicacion
import com.altiplanogo.data.model.RegistroModeracion
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.data.repository.AuthRepository
import com.altiplanogo.data.repository.MarketplaceRepository
import com.altiplanogo.data.repository.esDe
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Ficha de una publicación. Si quien la ve es moderador, también puede aprobar, rechazar o suspender. */
class PublicacionDetalleViewModel(
    private val market: MarketplaceRepository = AppContainer.marketplace,
    auth: AuthRepository = AppContainer.auth
) : ViewModel() {

    val usuario: StateFlow<Usuario?> = auth.usuario

    private val _publicacion = MutableStateFlow<Publicacion?>(null)
    val publicacion: StateFlow<Publicacion?> = _publicacion.asStateFlow()

    private val _fotos = MutableStateFlow<List<String>>(emptyList())
    val fotos: StateFlow<List<String>> = _fotos.asStateFlow()

    private val _historial = MutableStateFlow<List<RegistroModeracion>>(emptyList())
    val historial: StateFlow<List<RegistroModeracion>> = _historial.asStateFlow()

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    /** true = la acción de moderación se guardó; false = el servidor la rechazó. */
    private val _resultado = MutableStateFlow<Boolean?>(null)
    val resultado: StateFlow<Boolean?> = _resultado.asStateFlow()

    private var idActual: String? = null
    private var trabajoHistorial: Job? = null

    val esFavorito: StateFlow<Boolean> = market.favoritos
        .map { idActual in it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun cargar(id: String) {
        if (id == idActual) return
        idActual = id
        viewModelScope.launch {
            _cargando.value = true
            _publicacion.value = market.publicas.value.find { it.id == id } ?: market.porId(id)
            _cargando.value = false
            _fotos.value = market.fotos(id)
            val pub = _publicacion.value
            val actual = usuario.value
            // El historial lo ven el dueño y los moderadores.
            if (pub != null && (pub.esDe(actual) || actual?.esModerador == true)) {
                trabajoHistorial?.cancel()
                trabajoHistorial = launch { market.historial(id).collect { _historial.value = it } }
            }
        }
    }

    fun alternarFavorito() {
        val id = idActual ?: return
        viewModelScope.launch { market.alternarFavorito(id) }
    }

    fun decidir(estado: EstadoPublicacion, motivo: String = "") {
        val pub = _publicacion.value ?: return
        viewModelScope.launch {
            val ok = market.decidir(pub, estado, motivo).isSuccess
            _resultado.value = ok
            if (ok) {
                _publicacion.value = pub.copy(
                    estado = estado,
                    motivoRechazo = if (estado == EstadoPublicacion.APPROVED) "" else motivo
                )
            }
        }
    }

    fun limpiarResultado() { _resultado.value = null }
}
