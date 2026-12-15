package com.altiplanogo.ui.itinerarios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Itinerario
import com.altiplanogo.data.repository.ItinerariosRepository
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

/** Un itinerario: ordenar y quitar paradas, editar nombre y fecha, eliminarlo. */
@OptIn(ExperimentalCoroutinesApi::class)
class ItinerarioDetalleViewModel(
    private val repo: ItinerariosRepository = AppContainer.itinerarios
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
}
