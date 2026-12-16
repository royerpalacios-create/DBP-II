package com.altiplanogo.ui.marketplace

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.CategoriaMarket
import com.altiplanogo.data.model.Publicacion
import com.altiplanogo.data.repository.MarketplaceRepository
import com.altiplanogo.data.ubicacion.UbicacionRepository
import com.altiplanogo.di.AppContainer
import com.altiplanogo.util.Imagenes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Campos del formulario. Los números se guardan como texto mientras el usuario escribe. */
data class FormularioPublicacion(
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: CategoriaMarket = CategoriaMarket.ARTESANIA,
    val precio: String = "",
    val precioAConsultar: Boolean = false,
    val whatsapp: String = "",
    val direccion: String = "",
    val horario: String = "",
    val servicios: String = "",
    val latitud: String = "",
    val longitud: String = ""
)

/** Errores de validación que la pantalla marca en rojo. */
data class ErroresFormulario(
    val titulo: Boolean = false,
    val descripcion: Boolean = false,
    val precio: Boolean = false,
    val whatsapp: Boolean = false,
    val ubicacion: Boolean = false,
    val fotos: Boolean = false
) {
    val hayErrores: Boolean get() = titulo || descripcion || precio || whatsapp || ubicacion || fotos
}

/**
 * Crear o editar una publicación. Al guardar, la publicación queda "En revisión"
 * y no se ve en el marketplace hasta que un moderador la apruebe.
 */
class EditarPublicacionViewModel(
    private val market: MarketplaceRepository = AppContainer.marketplace,
    private val gps: UbicacionRepository = AppContainer.ubicacion
) : ViewModel() {

    private val _formulario = MutableStateFlow(FormularioPublicacion())
    val formulario: StateFlow<FormularioPublicacion> = _formulario.asStateFlow()

    private val _errores = MutableStateFlow(ErroresFormulario())
    val errores: StateFlow<ErroresFormulario> = _errores.asStateFlow()

    /** Fotos en Base64 (comprimidas). */
    private val _fotos = MutableStateFlow<List<String>>(emptyList())
    val fotos: StateFlow<List<String>> = _fotos.asStateFlow()

    private val _ocupado = MutableStateFlow(false)
    val ocupado: StateFlow<Boolean> = _ocupado.asStateFlow()

    /** true = guardado (la pantalla vuelve); false = el servidor lo rechazó. */
    private val _resultado = MutableStateFlow<Boolean?>(null)
    val resultado: StateFlow<Boolean?> = _resultado.asStateFlow()

    private var original: Publicacion? = null
    private var fotosCambiadas = false
    private var cargadoId: String? = null

    fun cargar(id: String?) {
        if (id == null || id == cargadoId) return
        cargadoId = id
        viewModelScope.launch {
            _ocupado.value = true
            val pub = market.porId(id)
            original = pub
            if (pub != null) {
                _formulario.value = FormularioPublicacion(
                    titulo = pub.titulo,
                    descripcion = pub.descripcion,
                    categoria = pub.categoria,
                    precio = pub.precio?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() }.orEmpty(),
                    precioAConsultar = pub.precio == null,
                    whatsapp = pub.whatsapp,
                    direccion = pub.direccion,
                    horario = pub.horario,
                    servicios = pub.servicios,
                    latitud = pub.latitud?.toString().orEmpty(),
                    longitud = pub.longitud?.toString().orEmpty()
                )
                _fotos.value = market.fotos(id).ifEmpty { listOfNotNull(pub.miniatura.takeIf { it.isNotBlank() }) }
            }
            _ocupado.value = false
        }
    }

    fun actualizar(cambio: (FormularioPublicacion) -> FormularioPublicacion) {
        _formulario.update(cambio)
        _errores.value = ErroresFormulario()
    }

    /** Comprime las fotos elegidas (máximo 3 en total). */
    fun agregarFotos(context: Context, uris: List<Uri>) {
        viewModelScope.launch {
            _ocupado.value = true
            val nuevas = uris.take(Imagenes.MAXIMO_FOTOS - _fotos.value.size).mapNotNull {
                Imagenes.comprimir(context, it, Imagenes.LADO_FOTO, 70)
            }
            if (nuevas.isNotEmpty()) {
                _fotos.update { (it + nuevas).take(Imagenes.MAXIMO_FOTOS) }
                fotosCambiadas = true
            }
            _ocupado.value = false
        }
    }

    fun quitarFoto(indice: Int) {
        _fotos.update { it.filterIndexed { i, _ -> i != indice } }
        fotosCambiadas = true
    }

    /** Llena latitud y longitud con la ubicación actual (el local debe estar donde está el teléfono). */
    fun usarMiUbicacion() {
        viewModelScope.launch {
            gps.ubicacionActual()?.let { u ->
                actualizar { it.copy(latitud = "%.6f".format(java.util.Locale.US, u.latitud), longitud = "%.6f".format(java.util.Locale.US, u.longitud)) }
            }
        }
    }

    fun tienePermisoUbicacion(): Boolean = gps.tienePermiso()

    fun guardar(context: Context) {
        val f = _formulario.value
        val precio = f.precio.replace(',', '.').toDoubleOrNull()
        val lat = f.latitud.replace(',', '.').toDoubleOrNull()
        val lon = f.longitud.replace(',', '.').toDoubleOrNull()
        val conUbicacion = f.categoria.esEstablecimiento
        val errores = ErroresFormulario(
            titulo = f.titulo.trim().length !in 3..80,
            descripcion = f.descripcion.trim().length !in 10..2000,
            precio = !f.precioAConsultar && (precio == null || precio < 0),
            whatsapp = f.whatsapp.filter { it.isDigit() }.length !in 9..15,
            ubicacion = conUbicacion && (lat == null || lon == null || lat !in -90.0..90.0 || lon !in -180.0..180.0),
            fotos = _fotos.value.isEmpty()
        )
        _errores.value = errores
        if (errores.hayErrores || _ocupado.value) return

        viewModelScope.launch {
            _ocupado.value = true
            // La miniatura sale de la primera foto.
            val miniatura = if (fotosCambiadas || original?.miniatura.isNullOrBlank()) {
                crearMiniatura(context, _fotos.value.first())
            } else {
                original!!.miniatura
            }
            val base = original ?: Publicacion()
            val publicacion = base.copy(
                titulo = f.titulo,
                descripcion = f.descripcion,
                categoria = f.categoria,
                precio = if (f.precioAConsultar) null else precio,
                whatsapp = f.whatsapp,
                direccion = if (conUbicacion) f.direccion else "",
                horario = if (conUbicacion) f.horario else "",
                servicios = f.servicios,
                latitud = if (conUbicacion) lat else null,
                longitud = if (conUbicacion) lon else null,
                miniatura = miniatura,
                cantidadFotos = _fotos.value.size
            )
            val fotosAGuardar = if (fotosCambiadas || original == null) _fotos.value else null
            _resultado.value = market.guardar(publicacion, fotosAGuardar).isSuccess
            _ocupado.value = false
        }
    }

    fun limpiarResultado() { _resultado.value = null }

    /** Reduce una foto ya comprimida al tamaño de miniatura. */
    private suspend fun crearMiniatura(context: Context, base64: String): String {
        val archivo = java.io.File(context.cacheDir, "miniatura.jpg")
        archivo.writeBytes(android.util.Base64.decode(base64, android.util.Base64.DEFAULT))
        return Imagenes.comprimir(context, Uri.fromFile(archivo), Imagenes.LADO_MINIATURA, 60).orEmpty()
    }
}
