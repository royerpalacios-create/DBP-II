package com.altiplanogo.data.repository

import com.altiplanogo.data.model.Usuario
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Sesión con Firebase Authentication (correo y contraseña).
 *
 * - Firebase guarda la contraseña con hash y maneja los tokens: la app nunca la almacena.
 * - Al registrarse se crea el perfil en Firestore: usuarios/{uid} con el rol elegido
 *   (turista, vendedor o empresa).
 *   Las reglas del servidor impiden que alguien se cree a sí mismo como "admin".
 */
class AuthRepositoryFirebase(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AuthRepository {

    private val _usuario = MutableStateFlow(auth.currentUser?.aUsuario())
    override val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    override val haySesion: Boolean
        get() = auth.currentUser != null

    init {
        // Si la sesión cambia (entrar, salir, token vencido), actualiza el usuario y su perfil.
        auth.addAuthStateListener { firebase ->
            val actual = firebase.currentUser
            _usuario.value = actual?.aUsuario()
            if (actual != null) cargarPerfil(actual)
        }
    }

    override suspend fun ingresar(correo: String, contrasena: String): Result<Unit> = intentar {
        auth.signInWithEmailAndPassword(correo, contrasena).await()
    }

    override suspend fun registrar(
        nombre: String,
        correo: String,
        contrasena: String,
        rol: String
    ): Result<Unit> = intentar {
        val rolElegido = rol.takeIf { it in Usuario.ROLES_REGISTRO } ?: Usuario.ROL_USUARIO
        val nuevo = auth.createUserWithEmailAndPassword(correo, contrasena).await().user
            ?: throw AuthException(ErrorAuth.DESCONOCIDO)

        val perfil = UserProfileChangeRequest.Builder().setDisplayName(nombre).build()
        nuevo.updateProfile(perfil).await()

        db.collection(USUARIOS).document(nuevo.uid).set(
            mapOf(
                "nombre" to nombre,
                "correo" to correo,
                "rol" to rolElegido,
                "verificado" to false,
                "creado" to FieldValue.serverTimestamp()
            )
        ).await()

        _usuario.value = Usuario(nuevo.uid, nombre, correo, rolElegido)
    }

    override suspend fun recuperarContrasena(correo: String): Result<Unit> = intentar {
        auth.sendPasswordResetEmail(correo).await()
    }

    override fun cerrarSesion() {
        auth.signOut()
    }

    /** Lee nombre y rol desde usuarios/{uid}. */
    private fun cargarPerfil(firebase: FirebaseUser) {
        db.collection(USUARIOS).document(firebase.uid).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists() || auth.currentUser?.uid != firebase.uid) return@addOnSuccessListener
                _usuario.value = Usuario(
                    uid = firebase.uid,
                    nombre = doc.getString("nombre") ?: firebase.aUsuario().nombre,
                    correo = doc.getString("correo") ?: firebase.email.orEmpty(),
                    rol = doc.getString("rol") ?: Usuario.ROL_USUARIO,
                    verificado = doc.getBoolean("verificado") == true
                )
            }
    }

    /** Ejecuta una operación y convierte los errores de Firebase en [AuthException]. */
    private suspend fun intentar(bloque: suspend () -> Unit): Result<Unit> =
        try {
            bloque()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(AuthException(tipoDeError(e)))
        }

    private fun tipoDeError(e: Exception): ErrorAuth = when (e) {
        is AuthException -> e.tipo
        is FirebaseAuthWeakPasswordException -> ErrorAuth.CONTRASENA_DEBIL // va antes: hereda de InvalidCredentials
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> ErrorAuth.CREDENCIALES
        is FirebaseAuthUserCollisionException -> ErrorAuth.CORREO_EN_USO
        is FirebaseNetworkException -> ErrorAuth.SIN_RED
        else -> ErrorAuth.DESCONOCIDO
    }

    private fun FirebaseUser.aUsuario() = Usuario(
        uid = uid,
        nombre = displayName?.takeIf { it.isNotBlank() } ?: email.orEmpty().substringBefore("@"),
        correo = email.orEmpty()
    )

    private companion object {
        const val USUARIOS = "usuarios"
    }
}
