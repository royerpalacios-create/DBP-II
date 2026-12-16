package com.altiplanogo.ui.mapa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Categoria
import com.altiplanogo.data.model.Negocio
import com.altiplanogo.data.model.TipoNegocio
import com.altiplanogo.data.repository.MarketplaceRepository
import com.altiplanogo.data.repository.NegociosRepository
import com.altiplanogo.data.model.CategoriaMarket
import com.altiplanogo.data.model.Publicacion
import com.altiplanogo.ui.navigation.Rutas
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.data.rutas.ErrorRuta
import com.altiplanogo.data.rutas.Punto
import com.altiplanogo.data.rutas.Ruta
import com.altiplanogo.data.rutas.RutaException
import com.altiplanogo.data.rutas.RutasRepository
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

/** Ruta "Cómo llegar" desde tu ubicación hasta el atractivo o restaurante elegido. */
data class EstadoRuta(
    val cargando: Boolean = false,
    val ruta: Ruta? = null,
    val error: ErrorRuta? = null
)

/**
 * J-12: estado de la pantalla Mapa.
 * - categoria: chip elegido (null = Todos).
 * - atractivos: los que se dibujan como pines, ya filtrados.
 * - seleccionado: el pin tocado; su TarjetaMapa aparece abajo.
 * - restaurantes: restaurantes reales del directorio (pines de otro color), visibles en
 *   "Todos" y en "Gastronomía". Solo puede haber un pin elegido a la vez.
 */
class MapaViewModel(
    private val repo: TurismoRepository = AppContainer.repositorio,
    private val gps: UbicacionRepository = AppContainer.ubicacion,
    private val rutas: RutasRepository = AppContainer.rutas,
    private val negocios: NegociosRepository = AppContainer.negocios,
    private val marketplace: MarketplaceRepository = AppContainer.marketplace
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

    // ---------- Restaurantes y locales del marketplace ----------

    /**
     * Todos los locales con pin: restaurantes del directorio + locales físicos APROBADOS
     * del marketplace (restaurantes, hospedajes y agencias). Es la misma fuente que el
     * marketplace, así que al aprobar, pausar o suspender una publicación el mapa cambia solo.
     * Los productos sueltos no van al mapa.
     */
    private val locales = combine(negocios.negocios, marketplace.publicas) { directorio, publicas ->
        directorio.filter { it.tipo == TipoNegocio.RESTAURANTE && it.latitud != 0.0 } +
            publicas.filter { it.vaAlMapa }.map { it.aNegocio() }
    }

    val restaurantes: StateFlow<List<Negocio>> =
        combine(_categoria, locales) { categoria, lista ->
            when (categoria) {
                null -> lista
                Categoria.GASTRONOMIA.etiqueta -> lista.filter { it.tipo == TipoNegocio.RESTAURANTE }
                else -> emptyList()
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _restauranteId = MutableStateFlow<String?>(null)

    val restauranteSeleccionado: StateFlow<Negocio?> =
        combine(_restauranteId, locales) { id, lista -> lista.find { it.id == id } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onCategoria(categoria: String?) {
        _categoria.value = categoria
        // al cambiar el filtro se cierra la tarjeta
        _seleccionadoId.value = null
        _restauranteId.value = null
        limpiarRuta()
    }

    fun onSeleccionar(id: Int?) {
        if (id != _seleccionadoId.value || _restauranteId.value != null) limpiarRuta()
        _restauranteId.value = null
        _seleccionadoId.value = id
    }

    fun onSeleccionarRestaurante(id: String) {
        if (id != _restauranteId.value || _seleccionadoId.value != null) limpiarRuta()
        _seleccionadoId.value = null
        _restauranteId.value = id
    }

    // ---------- GPS ----------

    private val _gps = MutableStateFlow(EstadoUbicacion())
    val estadoUbicacion: StateFlow<EstadoUbicacion> = _gps.asStateFlow()

    fun tienePermiso(): Boolean = gps.tienePermiso()

    /** Resultado del diálogo de permisos de Android. */
    fun onPermiso(concedido: Boolean) {
        if (concedido) {
            buscarUbicacion()
        } else {
            destinoPendiente = null
            _gps.update { it.copy(aviso = AvisoUbicacion.PERMISO_DENEGADO, buscando = false) }
        }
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
            // Si el usuario tocó "Cómo llegar" sin ubicación, la ruta se calcula ahora.
            val pendiente = destinoPendiente
            destinoPendiente = null
            if (actual != null && pendiente != null) calcularRuta(pendiente)
        }
    }

    // ---------- Cómo llegar (OSRM) ----------

    private val _ruta = MutableStateFlow(EstadoRuta())
    val estadoRuta: StateFlow<EstadoRuta> = _ruta.asStateFlow()

    /** Destino que espera a que llegue la ubicación. */
    private var destinoPendiente: Punto? = null

    fun comoLlegar(destino: Atractivo): Boolean = comoLlegar(Punto(destino.latitud, destino.longitud))

    fun comoLlegar(destino: Negocio): Boolean = comoLlegar(Punto(destino.latitud, destino.longitud))

    /** Devuelve false si primero hay que pedir el permiso de ubicación. */
    private fun comoLlegar(destino: Punto): Boolean {
        if (_gps.value.ubicacion != null) {
            calcularRuta(destino)
            return true
        }
        destinoPendiente = destino
        if (!gps.tienePermiso()) return false
        buscarUbicacion()
        return true
    }

    private fun calcularRuta(destino: Punto) {
        val yo = _gps.value.ubicacion ?: return
        viewModelScope.launch {
            _ruta.value = EstadoRuta(cargando = true)
            _ruta.value = rutas.comoLlegar(Punto(yo.latitud, yo.longitud), destino).fold(
                onSuccess = { EstadoRuta(ruta = it) },
                onFailure = { EstadoRuta(error = (it as? RutaException)?.tipo ?: ErrorRuta.SIN_CONEXION) }
            )
        }
    }

    fun limpiarRuta() { _ruta.value = EstadoRuta() }

    fun cerrarAviso() = _gps.update { it.copy(aviso = null) }
}

/** Un local aprobado del marketplace, con la forma que usa el mapa (pin terracota + tarjeta). */
private fun Publicacion.aNegocio(): Negocio = Negocio(
    id = Rutas.PREFIJO_PUBLICACION + id,
    nombre = titulo,
    tipo = when (categoria) {
        CategoriaMarket.RESTAURANTE -> TipoNegocio.RESTAURANTE
        CategoriaMarket.HOSPEDAJE -> TipoNegocio.HOSPEDAJE
        else -> TipoNegocio.SERVICIO
    },
    descripcion = descripcion,
    direccion = direccion,
    horario = horario,
    telefono = whatsapp,
    latitud = latitud ?: 0.0,
    longitud = longitud ?: 0.0,
    responsableUid = uid,
    esMuestra = false
)
