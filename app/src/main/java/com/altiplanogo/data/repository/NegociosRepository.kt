package com.altiplanogo.data.repository

import com.altiplanogo.data.model.Negocio
import com.altiplanogo.data.remote.MapeoFirestore
import com.altiplanogo.data.remote.esperarEscritura
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Directorio de negocios turísticos (módulo 3). */
interface NegociosRepository {
    val negocios: StateFlow<List<Negocio>>
    fun porId(id: String): Negocio?

    /** Solo el responsable del negocio o el administrador (lo verifican las reglas). */
    suspend fun actualizar(negocio: Negocio): Result<Unit>

    /** Solo el administrador: asigna el usuario responsable de un negocio. */
    suspend fun asignarResponsable(negocioId: String, uid: String): Result<Unit>
}

class NegociosRepositoryFirebase(
    private val mapeo: MapeoFirestore,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : NegociosRepository {

    private val _negocios = MutableStateFlow<List<Negocio>>(emptyList())
    override val negocios: StateFlow<List<Negocio>> = _negocios.asStateFlow()

    init {
        db.collection(NEGOCIOS).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            _negocios.value = snapshot.documents.mapNotNull(mapeo::negocio).sortedBy { it.nombre }
        }
    }

    override fun porId(id: String): Negocio? = negocios.value.find { it.id == id }

    override suspend fun actualizar(negocio: Negocio): Result<Unit> =
        db.collection(NEGOCIOS).document(negocio.id).update(
            mapOf(
                "descripcion" to negocio.descripcion,
                "direccion" to negocio.direccion,
                "horario" to negocio.horario,
                "telefono" to negocio.telefono
            )
        ).esperarEscritura()

    override suspend fun asignarResponsable(negocioId: String, uid: String): Result<Unit> =
        db.collection(NEGOCIOS).document(negocioId)
            .update("responsableUid", uid)
            .esperarEscritura()

    private companion object {
        const val NEGOCIOS = "negocios"
    }
}
