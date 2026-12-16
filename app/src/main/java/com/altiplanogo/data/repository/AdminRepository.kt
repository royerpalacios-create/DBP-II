package com.altiplanogo.data.repository

import com.altiplanogo.data.local.DatosLocales
import com.altiplanogo.data.local.NegociosMuestra
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.data.remote.MapeoFirestore
import com.altiplanogo.data.remote.esperarEscritura
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** Operaciones del administrador (módulo 8). Las reglas del servidor rechazan a cualquier otro rol. */
interface AdminRepository {
    val usuarios: Flow<List<Usuario>>
    suspend fun cambiarRol(uid: String, rol: String): Result<Unit>

    /** Sube a Firestore el catálogo de la app y el directorio de negocios. Devuelve cuántos documentos escribió. */
    suspend fun cargarDatosDemostracion(): Result<Int>
}

class AdminRepositoryFirebase(
    private val mapeo: MapeoFirestore,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AdminRepository {

    override val usuarios: Flow<List<Usuario>> = callbackFlow {
        val registro = db.collection("usuarios").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            trySend(
                snapshot.documents.map { doc ->
                    Usuario(
                        uid = doc.id,
                        nombre = doc.getString("nombre").orEmpty(),
                        correo = doc.getString("correo").orEmpty(),
                        rol = doc.getString("rol") ?: Usuario.ROL_USUARIO,
                        verificado = doc.getBoolean("verificado") == true
                    )
                }.sortedBy { it.nombre.lowercase() }
            )
        }
        awaitClose { registro.remove() }
    }

    override suspend fun cambiarRol(uid: String, rol: String): Result<Unit> =
        db.collection("usuarios").document(uid).update("rol", rol).esperarEscritura()

    override suspend fun cargarDatosDemostracion(): Result<Int> {
        val lote = db.batch()
        var total = 0
        DatosLocales.atractivos.forEach {
            lote.set(db.collection("atractivos").document(it.id.toString()), mapeo.datos(it)); total++
        }
        DatosLocales.platos.forEach {
            lote.set(db.collection("platos").document(it.id.toString()), mapeo.datos(it)); total++
        }
        DatosLocales.festividades.forEach {
            lote.set(db.collection("festividades").document(it.id.toString()), mapeo.datos(it)); total++
        }
        NegociosMuestra.lista.forEach {
            lote.set(db.collection("negocios").document(it.id), mapeo.datos(it)); total++
        }
        // Los restaurantes inventados se reemplazaron por restaurantes reales.
        NegociosMuestra.retirados.forEach { lote.delete(db.collection("negocios").document(it)) }
        return lote.commit().esperarEscritura().map { total }
    }
}
