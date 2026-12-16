package com.altiplanogo.data.model

/**
 * Usuario con sesión iniciada.
 * Se guarda en Firestore en usuarios/{uid}. El rol lo verifica el servidor
 * con las reglas de seguridad (docs/firestore.rules), no la app.
 *
 * Roles:
 * - usuario     → turista (rol por defecto).
 * - vendedor    → vendedor o artesano: publica en el marketplace.
 * - empresa     → empresa o negocio: publica en el marketplace.
 * - responsable → encargado de un negocio del directorio (rol anterior, se mantiene).
 * - moderador   → revisa publicaciones; no gestiona roles.
 * - admin       → administrador principal. Solo se asigna desde la consola de Firebase.
 */
data class Usuario(
    val uid: String,
    val nombre: String,
    val correo: String,
    val rol: String = ROL_USUARIO,
    val verificado: Boolean = false
) {
    val esAdmin: Boolean get() = rol == ROL_ADMIN
    val esModerador: Boolean get() = rol == ROL_MODERADOR || rol == ROL_ADMIN
    val puedePublicar: Boolean get() = rol in ROLES_COMERCIALES || rol == ROL_ADMIN

    companion object {
        const val ROL_USUARIO = "usuario"
        const val ROL_VENDEDOR = "vendedor"
        const val ROL_EMPRESA = "empresa"
        const val ROL_RESPONSABLE = "responsable"
        const val ROL_MODERADOR = "moderador"
        const val ROL_ADMIN = "admin"

        /** Roles que se pueden elegir al registrarse. */
        val ROLES_REGISTRO = listOf(ROL_USUARIO, ROL_VENDEDOR, ROL_EMPRESA)

        /** Roles que pueden crear publicaciones en el marketplace. */
        val ROLES_COMERCIALES = listOf(ROL_VENDEDOR, ROL_EMPRESA, ROL_RESPONSABLE)
    }
}
