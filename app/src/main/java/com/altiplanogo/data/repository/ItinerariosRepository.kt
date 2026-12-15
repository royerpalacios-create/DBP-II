package com.altiplanogo.data.repository

import com.altiplanogo.data.model.Itinerario
import com.altiplanogo.data.model.Parada
import com.altiplanogo.data.remote.MapeoFirestore
import com.altiplanogo.data.remote.esperarEscritura
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Itinerarios personales (módulo 5). Cada usuario solo ve los suyos. */
interface ItinerariosRepository {
    val itinerarios: StateFlow<List<Itinerario>>
    fun porId(id: String): Flow<Itinerario?>
    /** Devuelve el id del itinerario nuevo. */
    suspend fun crear(nombre: String, fecha: String): Result<String>
    suspend fun guardar(itinerario: Itinerario): Result<Unit>
    suspend fun eliminar(id: String): Result<Unit>
    suspend fun agregarParada(itinerarioId: String, parada: Parada): Result<Unit>
}

class ItinerariosRepositoryFirebase(
    private val auth: AuthRepository,
    alcance: CoroutineScope,
    private val mapeo: MapeoFirestore,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ItinerariosRepository {

    private val coleccion get() = db.collection("itinerarios")

    @OptIn(ExperimentalCoroutinesApi::class)
    override val itinerarios: StateFlow<List<Itinerario>> = auth.usuario
        .map { it?.uid }
        .distinctUntilChanged()
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else escuchar(uid) }
        .stateIn(alcance, SharingStarted.Eagerly, emptyList())

    override fun porId(id: String): Flow<Itinerario?> = itinerarios.map { lista -> lista.find { it.id == id } }

    override suspend fun crear(nombre: String, fecha: String): Result<String> {
        val uid = auth.usuario.value?.uid ?: return Result.failure(IllegalStateException("Sin sesión"))
        val documento = coleccion.document()
        return documento.set(
            mapOf(
                "uid" to uid,
                "nombre" to nombre,
                "fecha" to fecha,
                "paradas" to emptyList<Map<String, String>>(),
                "actualizado" to FieldValue.serverTimestamp()
            )
        ).esperarEscritura().map { documento.id }
    }

    override suspend fun guardar(itinerario: Itinerario): Result<Unit> =
        coleccion.document(itinerario.id).update(
            mapOf(
                "nombre" to itinerario.nombre,
                "fecha" to itinerario.fecha,
                "paradas" to mapeo.paradas(itinerario.paradas),
                "actualizado" to FieldValue.serverTimestamp()
            )
        ).esperarEscritura()

    override suspend fun eliminar(id: String): Result<Unit> =
        coleccion.document(id).delete().esperarEscritura()

    override suspend fun agregarParada(itinerarioId: String, parada: Parada): Result<Unit> =
        // arrayUnion agrega la parada al final sin duplicarla, aunque el itinerario sea recién creado.
        coleccion.document(itinerarioId).update(
            "paradas", FieldValue.arrayUnion(mapeo.paradas(listOf(parada)).first()),
            "actualizado", FieldValue.serverTimestamp()
        ).esperarEscritura()

    /** La consulta filtra por uid: las reglas rechazan leer itinerarios de otra persona. */
    private fun escuchar(uid: String): Flow<List<Itinerario>> = callbackFlow {
        val registro = coleccion.whereEqualTo("uid", uid).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            trySend(snapshot.documents.mapNotNull(mapeo::itinerario).sortedBy { it.fecha })
        }
        awaitClose { registro.remove() }
    }
}
