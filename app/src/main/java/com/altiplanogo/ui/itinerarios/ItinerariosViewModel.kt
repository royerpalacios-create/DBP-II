package com.altiplanogo.ui.itinerarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Itinerario
import com.altiplanogo.data.model.Parada
import com.altiplanogo.data.repository.ItinerariosRepository
import com.altiplanogo.di.AppContainer
import com.altiplanogo.util.fechaDeHoy
import com.altiplanogo.util.fechaValida
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Datos del diálogo para crear o editar un itinerario. */
data class FormularioItinerario(
    val visible: Boolean = false,
    val nombre: String = "",
    val fecha: String = "",
    val errorNombre: Boolean = false,
    val errorFecha: Boolean = false
) {
    /** Valida y devuelve una copia con los errores marcados. */
    fun validado(): FormularioItinerario =
        copy(errorNombre = nombre.isBlank(), errorFecha = !fechaValida(fecha))

    val esValido get() = !errorNombre && !errorFecha
}

/** Lista de itinerarios del usuario y el diálogo "Añadir a un itinerario". */
class ItinerariosViewModel(
    private val repo: ItinerariosRepository = AppContainer.itinerarios
) : ViewModel() {

    val itinerarios: StateFlow<List<Itinerario>> = repo.itinerarios

    private val _formulario = MutableStateFlow(FormularioItinerario())
    val formulario: StateFlow<FormularioItinerario> = _formulario.asStateFlow()

    private val _error = MutableStateFlow(false)
    val error: StateFlow<Boolean> = _error.asStateFlow()

    fun limpiarError() { _error.value = false }

    fun abrirNuevo() { _formulario.value = FormularioItinerario(visible = true, fecha = fechaDeHoy()) }
    fun cerrarFormulario() = _formulario.update { it.copy(visible = false) }
    fun onNombre(valor: String) = _formulario.update { it.copy(nombre = valor, errorNombre = false) }
    fun onFecha(valor: String) = _formulario.update { it.copy(fecha = valor, errorFecha = false) }

    /** Crea el itinerario; si viene una parada, la añade de una vez. */
    fun crear(parada: Parada? = null, alTerminar: (String) -> Unit = {}) {
        val validado = _formulario.value.validado()
        _formulario.value = validado
        if (!validado.esValido) return
        viewModelScope.launch {
            _error.value = false
            repo.crear(validado.nombre.trim(), validado.fecha.trim())
                .onSuccess { id ->
                    if (parada != null) repo.agregarParada(id, parada)
                    _formulario.value = FormularioItinerario()
                    alTerminar(validado.nombre.trim())
                }
                .onFailure { _error.value = true }
        }
    }

    fun agregarParada(itinerario: Itinerario, parada: Parada, alTerminar: (String) -> Unit) {
        viewModelScope.launch {
            repo.agregarParada(itinerario.id, parada)
                .onSuccess { alTerminar(itinerario.nombre) }
                .onFailure { _error.value = true }
        }
    }
}
