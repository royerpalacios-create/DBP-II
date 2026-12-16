package com.altiplanogo.data.repository

import com.altiplanogo.data.model.Usuario
import kotlinx.coroutines.flow.StateFlow

/** Tipos de error de inicio de sesión. La pantalla los traduce a textos de strings.xml. */
enum class ErrorAuth { CREDENCIALES, CORREO_EN_USO, CONTRASENA_DEBIL, SIN_RED, DESCONOCIDO }

/** Excepción que devuelven las funciones de [AuthRepository] cuando algo falla. */
class AuthException(val tipo: ErrorAuth) : Exception(tipo.name)

/**
 * CONTRATO DE SESIÓN. Las pantallas no saben que detrás está Firebase:
 * solo hablan con este repositorio a través de su ViewModel.
 */
interface AuthRepository {
    /** Usuario actual, o null si no hay sesión. Emite cada cambio. */
    val usuario: StateFlow<Usuario?>

    /** true si ya hay una sesión guardada (se usa en el Splash). */
    val haySesion: Boolean

    suspend fun ingresar(correo: String, contrasena: String): Result<Unit>
    /** [rol] = turista ("usuario"), "vendedor" o "empresa". Las reglas rechazan cualquier otro. */
    suspend fun registrar(
        nombre: String,
        correo: String,
        contrasena: String,
        rol: String = Usuario.ROL_USUARIO
    ): Result<Unit>
    suspend fun recuperarContrasena(correo: String): Result<Unit>
    fun cerrarSesion()
}
