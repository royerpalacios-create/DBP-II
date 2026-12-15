package com.altiplanogo.ui.mapa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.data.ubicacion.Ubicacion
import com.altiplanogo.data.ubicacion.UbicacionRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Avisos del GPS que la pantalla muestra en una franja. */
enum class AvisoUbicacion { PERMISO_DENEGADO, SIN_SENAL }

/** Estado del GPS en el mapa. La ubicación solo vive aquí, en memoria (RNF-05). */
data class EstadoUbicacion(
    val ubicacion: Ubicacion? = null,
    val buscando: Boolean = false,
    val aviso: AvisoUbicacion? = null
)

/**
 * J-12: estado de la pantalla Mapa.
 * - categoria: chip elegido (null = Todos).
 * - atractivos: los que se dibujan como pines, ya filtrados.
 * - seleccionado: el pin tocado; su TarjetaMapa aparece abajo.
 */
class MapaViewModel(
    private val repo: TurismoRepository = AppContainer.repositorio,
    private val gps: UbicacionRepository = AppContainer.ubicacion
) : ViewModel() {

    private val _categoria = MutableStateFlow<String?>(null)
    val categoria: StateFlow<String?> = _categoria.asStateFlow()

    val atractivos: StateFlow<List<Atractivo>> =
        combine(_categoria, repo.atractivos) { categoria, _ -> repo.buscar("", categoria) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repo.buscar("", null))

    private val _seleccionadoId = MutableStateFlow<Int?>(null)

    val seleccionado: StateFlow<Atractivo?> =
        combine(_seleccionadoId, repo.atractivos) { id, _ -> id?.let { repo.obtenerPorId(it) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onCategoria(categoria: String?) {
        _categoria.value = categoria
        _seleccionadoId.value = null // al cambiar el filtro se cierra la tarjeta
    }

    fun onSeleccionar(id: Int?) {
        _seleccionadoId.value = id
    }

    // ---------- GPS ----------

    private val _gps = MutableStateFlow(EstadoUbicacion())
    val estadoUbicacion: StateFlow<EstadoUbicacion> = _gps.asStateFlow()

    fun tienePermiso(): Boolean = gps.tienePermiso()

    /** Resultado del diálogo de permisos de Android. */
    fun onPermiso(concedido: Boolean) {
        if (concedido) buscarUbicacion()
        else _gps.update { it.copy(aviso = AvisoUbicacion.PERMISO_DENEGADO, buscando = false) }
    }

    fun buscarUbicacion() {
        viewModelScope.launch {
            _gps.update { it.copy(buscando = true, aviso = null) }
            val actual = gps.ubicacionActual()
            _gps.update {
                it.copy(
                    ubicacion = actual ?: it.ubicacion,
                    buscando = false,
                    aviso = if (actual == null) AvisoUbicacion.SIN_SENAL else null
                )
            }
        }
    }

    fun cerrarAviso() = _gps.update { it.copy(aviso = null) }
}
