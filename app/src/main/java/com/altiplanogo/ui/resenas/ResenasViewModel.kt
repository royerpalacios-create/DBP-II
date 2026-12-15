package com.altiplanogo.ui.resenas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Resena
import com.altiplanogo.data.repository.AuthRepository
import com.altiplanogo.data.repository.ResenasRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResenasUiState(
    val resenas: List<Resena> = emptyList(),
    val promedio: Double = 0.0,
    val mia: Resena? = null,
    val cargando: Boolean = true
)

data class FormularioResena(
    val estrellas: Int = 0,
    val comentario: String = "",
    val errorEstrellas: Boolean = false,
    val errorComentario: Boolean = false,
    val enviando: Boolean = false,
    val errorServidor: Boolean = false,
    val guardada: Boolean = false,
    val editado: Boolean = false // el usuario ya tocó el formulario
)

/**
 * Reseñas de un lugar (atractivo o negocio). Valida en la app (1–5 estrellas, 3–500 caracteres);
 * las reglas de Firestore vuelven a validar en el servidor.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ResenasViewModel(
    private val repo: ResenasRepository = AppContainer.resenas,
    private val auth: AuthRepository = AppContainer.auth
) : ViewModel() {

    private val lugarId = MutableStateFlow<String?>(null)

    val estado: StateFlow<ResenasUiState> =
        combine(lugarId.filterNotNull().flatMapLatest { repo.resenasDe(it) }, auth.usuario) { lista, usuario ->
            ResenasUiState(
                resenas = lista,
                promedio = if (lista.isEmpty()) 0.0 else lista.map { it.calificacion }.average(),
                mia = lista.find { it.uid == usuario?.uid },
                cargando = false
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ResenasUiState())

    private val _formulario = MutableStateFlow(FormularioResena())
    val formulario: StateFlow<FormularioResena> = _formulario.asStateFlow()

    fun cargar(id: String) {
        if (lugarId.value == id) return
        lugarId.value = id
        _formulario.value = FormularioResena()
    }

    /** Rellena el formulario con la reseña propia, si el usuario aún no lo tocó. */
    fun rellenar(mia: Resena) {
        if (_formulario.value.editado) return
        _formulario.update { it.copy(estrellas = mia.calificacion, comentario = mia.comentario) }
    }

    fun onEstrellas(valor: Int) = _formulario.update {
        it.copy(estrellas = valor, errorEstrellas = false, guardada = false, editado = true)
    }

    fun onComentario(valor: String) = _formulario.update {
        it.copy(comentario = valor, errorComentario = false, guardada = false, editado = true)
    }

    fun publicar() {
        val id = lugarId.value ?: return
        val actual = _formulario.value
        val comentario = actual.comentario.trim()
        val estrellasOk = actual.estrellas in 1..5
        val comentarioOk = comentario.length in 3..500
        if (!estrellasOk || !comentarioOk) {
            _formulario.update { it.copy(errorEstrellas = !estrellasOk, errorComentario = !comentarioOk) }
            return
        }
        viewModelScope.launch {
            _formulario.update { it.copy(enviando = true, errorServidor = false) }
            repo.guardar(id, actual.estrellas, comentario)
                .onSuccess { _formulario.update { it.copy(enviando = false, guardada = true, editado = false) } }
                .onFailure { _formulario.update { it.copy(enviando = false, errorServidor = true) } }
        }
    }

    fun eliminar() {
        val mia = estado.value.mia ?: return
        viewModelScope.launch {
            repo.eliminar(mia)
            _formulario.value = FormularioResena(editado = true)
        }
    }
}
