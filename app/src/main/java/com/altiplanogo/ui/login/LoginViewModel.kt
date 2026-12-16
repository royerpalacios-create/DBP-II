package com.altiplanogo.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.data.repository.AuthException
import com.altiplanogo.data.repository.AuthRepository
import com.altiplanogo.data.repository.ErrorAuth
import com.altiplanogo.di.AppContainer
import com.altiplanogo.util.contrasenaValida
import com.altiplanogo.util.correoValido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val modoRegistro: Boolean = false,
    val nombre: String = "",
    /** Tipo de cuenta al registrarse: turista ("usuario"), vendedor o empresa. */
    val rol: String = Usuario.ROL_USUARIO,
    val correo: String = "",
    val contrasena: String = "",
    val errorNombre: Boolean = false,
    val errorCorreo: Boolean = false,
    val errorContrasena: Boolean = false,
    val cargando: Boolean = false,
    val errorServidor: ErrorAuth? = null,
    val avisoRecuperacion: Boolean = false,
    val ingresoExitoso: Boolean = false
)

/**
 * Login y registro reales con Firebase Authentication.
 * Primero valida en la app (formato y longitud); luego el servidor valida las credenciales.
 */
class LoginViewModel(
    private val auth: AuthRepository = AppContainer.auth
) : ViewModel() {

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun onModo(registro: Boolean) = _estado.update {
        it.copy(modoRegistro = registro, errorServidor = null, avisoRecuperacion = false)
    }
    fun onRol(valor: String) = _estado.update { it.copy(rol = valor) }
    fun onNombre(valor: String) = _estado.update { it.copy(nombre = valor, errorNombre = false) }
    fun onCorreo(valor: String) = _estado.update { it.copy(correo = valor, errorCorreo = false) }
    fun onContrasena(valor: String) = _estado.update { it.copy(contrasena = valor, errorContrasena = false) }

    /** Valida los campos y, si están bien, inicia sesión o crea la cuenta. */
    fun enviar() {
        if (_estado.value.cargando || !validar()) return
        val actual = _estado.value

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorServidor = null, avisoRecuperacion = false) }
            val correo = actual.correo.trim()
            val resultado = if (actual.modoRegistro) {
                auth.registrar(actual.nombre.trim(), correo, actual.contrasena, actual.rol)
            } else {
                auth.ingresar(correo, actual.contrasena)
            }
            resultado
                .onSuccess { _estado.update { it.copy(cargando = false, ingresoExitoso = true) } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, errorServidor = tipoDe(e)) } }
        }
    }

    /** "¿Olvidaste tu contraseña?": Firebase envía un correo para cambiarla. */
    fun recuperarContrasena() {
        val correo = _estado.value.correo.trim()
        if (!correoValido(correo)) {
            _estado.update { it.copy(errorCorreo = true) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorServidor = null) }
            auth.recuperarContrasena(correo)
                .onSuccess { _estado.update { it.copy(cargando = false, avisoRecuperacion = true) } }
                .onFailure { e -> _estado.update { it.copy(cargando = false, errorServidor = tipoDe(e)) } }
        }
    }

    /** Marca los errores de formato y devuelve true solo si todo es válido. */
    private fun validar(): Boolean {
        val actual = _estado.value
        val nombreOk = !actual.modoRegistro || actual.nombre.isNotBlank()
        val correoOk = correoValido(actual.correo)
        val contrasenaOk = contrasenaValida(actual.contrasena)
        _estado.update {
            it.copy(errorNombre = !nombreOk, errorCorreo = !correoOk, errorContrasena = !contrasenaOk)
        }
        return nombreOk && correoOk && contrasenaOk
    }

    private fun tipoDe(e: Throwable): ErrorAuth = (e as? AuthException)?.tipo ?: ErrorAuth.DESCONOCIDO
}
