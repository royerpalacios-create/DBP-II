package com.altiplanogo.ui.itinerarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Itinerario
import com.altiplanogo.data.model.Lugar
import com.altiplanogo.data.model.Parada
import com.altiplanogo.data.repository.ItinerariosRepository
import com.altiplanogo.data.repository.NegociosRepository
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.data.rutas.ErrorRuta
import com.altiplanogo.data.rutas.Punto
import com.altiplanogo.data.rutas.Ruta
import com.altiplanogo.data.rutas.RutaException
import com.altiplanogo.data.rutas.RutasRepository
import com.altiplanogo.data.ubicacion.UbicacionRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Resultado de "Ruta óptima".
 * - ordenSugerido: paradas en el orden más rápido por carretera.
 * - sinCarretera: paradas a las que no se llega en auto (islas): se visitan en bote.
 * - desdeUbicacion: true si la ruta parte de la ubicación actual del usuario.
 */
data class EstadoRutaOptima(
    val cargando: Boolean = false,
    val ruta: Ruta? = null,
    val ordenSugerido: List<Parada> = emptyList(),
    val paradasEnMapa: List<Punto> = emptyList(),
    val sinCarretera: List<Parada> = emptyList(),
    val desdeUbicacion: Boolean = false,
    val error: ErrorRuta? = null
) {
    val visible get() = cargando || ruta != null || error != null
}

/** Un itinerario: ordenar y quitar paradas, editar nombre y fecha, eliminarlo y calcular su ruta óptima. */
@OptIn(ExperimentalCoroutinesApi::class)
class ItinerarioDetalleViewModel(
    private val repo: ItinerariosRepository = AppContainer.itinerarios,
    private val turismo: TurismoRepository = AppContainer.repositorio,
    private val negocios: NegociosRepository = AppContainer.negocios,
    private val rutas: RutasRepository = AppContainer.rutas,
    private val gps: UbicacionRepository = AppContainer.ubicacion
) : ViewModel() {

    private val id = MutableStateFlow<String?>(null)

    val itinerario: StateFlow<Itinerario?> = id.filterNotNull()
        .flatMapLatest { repo.porId(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _formulario = MutableStateFlow(FormularioItinerario())
    val formulario: StateFlow<FormularioItinerario> = _formulario.asStateFlow()

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error.asStateFlow()

    fun limpiarError() { _error.value = false }

    fun cargar(itinerarioId: String) { id.value = itinerarioId }

    /** Mueve la parada [indice] una posición arriba (-1) o abajo (+1). */
    fun mover(indice: Int, direccion: Int) {
        val actual = itinerario.value ?: return
        val destino = indice + direccion
        if (indice !in actual.paradas.indices || destino !in actual.paradas.indices) return
        val nuevas = actual.paradas.toMutableList().apply { add(destino, removeAt(indice)) }
        guardar(actual.copy(paradas = nuevas))
    }

    fun quitar(indice: Int) {
        val actual = itinerario.value ?: return
        guardar(actual.copy(paradas = actual.paradas.filterIndexed { i, _ -> i != indice }))
    }

    fun abrirEdicion() {
        val actual = itinerario.value ?: return
        _formulario.value = FormularioItinerario(visible = true, nombre = actual.nombre, fecha = actual.fecha)
    }

    fun cerrarFormulario() = _formulario.update { it.copy(visible = false) }
    fun onNombre(valor: String) = _formulario.update { it.copy(nombre = valor, errorNombre = false) }
    fun onFecha(valor: String) = _formulario.update { it.copy(fecha = valor, errorFecha = false) }

    fun guardarEdicion() {
        val actual = itinerario.value ?: return
        val validado = _formulario.value.validado()
        _formulario.value = validado
        if (!validado.esValido) return
        guardar(actual.copy(nombre = validado.nombre.trim(), fecha = validado.fecha.trim()))
        _formulario.value = FormularioItinerario()
    }

    fun eliminar(alTerminar: () -> Unit) {
        val actual = itinerario.value ?: return
        viewModelScope.launch {
            repo.eliminar(actual.id)
                .onSuccess { alTerminar() }
                .onFailure { _error.value = true }
        }
    }

    private fun guardar(itinerario: Itinerario) {
        viewModelScope.launch {
            _error.value = false
            repo.guardar(itinerario).onFailure { _error.value = true }
        }
    }

    // ---------- Ruta óptima (OSRM) ----------

    private val _rutaOptima = MutableStateFlow(EstadoRutaOptima())
    val rutaOptima: StateFlow<EstadoRutaOptima> = _rutaOptima.asStateFlow()

    /** Ordena las paradas para recorrerlas en el menor tiempo; parte de tu ubicación si hay permiso. */
    fun calcularRutaOptima() {
        val actual = itinerario.value ?: return
        val conCoordenadas = actual.paradas.mapNotNull { parada -> coordenadas(parada)?.let { parada to it } }
        viewModelScope.launch {
            _rutaOptima.value = EstadoRutaOptima(cargando = true)
            val yo = if (gps.tienePermiso()) gps.ubicacionActual() else null
            val inicio = yo?.let { Punto(it.latitud, it.longitud) }
            _rutaOptima.value = rutas.rutaOptima(inicio, conCoordenadas.map { it.second }).fold(
                onSuccess = { ruta ->
                    val ordenadas = ruta.orden.map { conCoordenadas[it] }
                    EstadoRutaOptima(
                        ruta = ruta,
                        ordenSugerido = ordenadas.map { it.first },
                        paradasEnMapa = ordenadas.map { it.second },
                        sinCarretera = ruta.sinCarretera.map { conCoordenadas[it].first },
                        desdeUbicacion = inicio != null
                    )
                },
                onFailure = { EstadoRutaOptima(error = (it as? RutaException)?.tipo ?: ErrorRuta.SIN_CONEXION) }
            )
        }
    }

    /** Guarda el orden sugerido; las paradas sin carretera quedan al final. */
    fun aplicarOrdenSugerido() {
        val actual = itinerario.value ?: return
        val sugerido = _rutaOptima.value
        val nuevas = sugerido.ordenSugerido + sugerido.sinCarretera
        val restantes = actual.paradas.filter { it !in nuevas }
        guardar(actual.copy(paradas = nuevas + restantes))
        cerrarRutaOptima()
    }

    fun cerrarRutaOptima() { _rutaOptima.value = EstadoRutaOptima() }

    private fun coordenadas(parada: Parada): Punto? = when (parada.tipo) {
        Lugar.TIPO_ATRACTIVO -> parada.id.toIntOrNull()?.let(turismo::obtenerPorId)?.let { Punto(it.latitud, it.longitud) }
        Lugar.TIPO_NEGOCIO -> negocios.porId(parada.id)?.let { Punto(it.latitud, it.longitud) }
        else -> null
    }
}
