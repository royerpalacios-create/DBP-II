package com.altiplanogo.ui.login

import androidx.lifecycle.ViewModel
import com.altiplanogo.util.contrasenaValida
import com.altiplanogo.util.correoValido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val modoRegistro: Boolean = false,
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val errorCorreo: Boolean = false,
    val errorContrasena: Boolean = false
)

/** PROVISIONAL (C-13 de Cristian): valida solo el formato del correo y 8+ caracteres. Sin servidor. */
class LoginViewModel : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun onModo(registro: Boolean) = _estado.update { it.copy(modoRegistro = registro) }
    fun onNombre(valor: String) = _estado.update { it.copy(nombre = valor) }
    fun onCorreo(valor: String) = _estado.update { it.copy(correo = valor, errorCorreo = false) }
    fun onContrasena(valor: String) = _estado.update { it.copy(contrasena = valor, errorContrasena = false) }

    /** Marca los errores y devuelve true solo si todo es válido. */
    fun validar(): Boolean {
        val actual = _estado.value
        val correoOk = correoValido(actual.correo)
        val contrasenaOk = contrasenaValida(actual.contrasena)
        _estado.update { it.copy(errorCorreo = !correoOk, errorContrasena = !contrasenaOk) }
        return correoOk && contrasenaOk
    }
}
