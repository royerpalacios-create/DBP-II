package com.altiplanogo.data.model

/**
 * Usuario con sesión iniciada.
 * Se guarda en Firestore en usuarios/{uid}. El rol lo verifica el servidor
 * con las reglas de seguridad (docs/firestore.rules), no la app.
 */
data class Usuario(
    val uid: String,
    val nombre: String,
    val correo: String,
    val rol: String = ROL_USUARIO
) {
    companion object {
        const val ROL_USUARIO = "usuario"
        const val ROL_RESPONSABLE = "responsable"
        const val ROL_ADMIN = "admin"
    }
}
