package com.altiplanogo.data.repository

import com.altiplanogo.data.model.Resena
import com.altiplanogo.data.remote.MapeoFirestore
import com.altiplanogo.data.remote.esperarEscritura
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** Calificaciones (1 a 5) y comentarios de atractivos y negocios (módulo 6). */
interface ResenasRepository {
    /** Reseñas de un lugar, de la más nueva a la más antigua. */
    fun resenasDe(lugarId: String): Flow<List<Resena>>

    /** Últimas reseñas de toda la app, para que el administrador las modere. */
    fun recientes(): Flow<List<Resena>>

    /** Crea o reemplaza la reseña del usuario en ese lugar (una por persona). */
    suspend fun guardar(lugarId: String, calificacion: Int, comentario: String): Result<Unit>

    /** El autor borra la suya; el administrador puede borrar cualquiera. */
    suspend fun eliminar(resena: Resena): Result<Unit>
}

class ResenasRepositoryFirebase(
    private val auth: AuthRepository,
    private val mapeo: MapeoFirestore,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ResenasRepository {

    private val coleccion get() = db.collection("resenas")

    override fun resenasDe(lugarId: String): Flow<List<Resena>> =
        escuchar(coleccion.whereEqualTo("lugarId", lugarId))

    override fun recientes(): Flow<List<Resena>> =
        escuchar(coleccion.orderBy("fecha", Query.Direction.DESCENDING).limit(50))

    override suspend fun guardar(lugarId: String, calificacion: Int, comentario: String): Result<Unit> {
        val usuario = auth.usuario.value ?: return Result.failure(IllegalStateException("Sin sesión"))
        // El id lugarId_uid impide reseñas duplicadas; las reglas del servidor lo exigen.
        return coleccion.document("${lugarId}_${usuario.uid}").set(
            mapOf(
                "lugarId" to lugarId,
                "uid" to usuario.uid,
                "nombre" to usuario.nombre,
                "calificacion" to calificacion,
                "comentario" to comentario,
                "fecha" to FieldValue.serverTimestamp()
            )
        ).esperarEscritura()
    }

    override suspend fun eliminar(resena: Resena): Result<Unit> =
        coleccion.document(resena.id).delete().esperarEscritura()

    private fun escuchar(consulta: Query): Flow<List<Resena>> = callbackFlow {
        val registro = consulta.addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            trySend(snapshot.documents.mapNotNull(mapeo::resena).sortedByDescending { it.fecha })
        }
        awaitClose { registro.remove() }
    }
}
