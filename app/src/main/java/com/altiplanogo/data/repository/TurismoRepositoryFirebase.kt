package com.altiplanogo.data.repository

import com.altiplanogo.data.local.DatosLocales
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Festividad
import com.altiplanogo.data.model.Plato
import com.altiplanogo.data.remote.MapeoFirestore
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Catálogo y favoritos desde Firestore.
 *
 * - atractivos, platos y festividades: colecciones públicas que solo edita el administrador.
 *   Se escuchan en tiempo real: si el admin cambia un dato en la consola, la app se actualiza.
 *   Mientras llega la primera respuesta (o si la colección aún está vacía) se usan los datos locales.
 * - favoritos: usuarios/{uid}/favoritos/{idAtractivo}. Siguen ahí al cerrar la app (CA-05).
 * - Firestore guarda una copia en el teléfono: todo funciona sin internet y se sincroniza después.
 */
class TurismoRepositoryFirebase(
    private val auth: AuthRepository,
    alcance: CoroutineScope,
    private val mapeo: MapeoFirestore,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : TurismoRepository {

    private val _atractivos = MutableStateFlow(DatosLocales.atractivos)
    override val atractivos: StateFlow<List<Atractivo>> = _atractivos.asStateFlow()

    private val platos = MutableStateFlow(DatosLocales.platos)
    private val festividades = MutableStateFlow(DatosLocales.festividades)

    init {
        escuchar("atractivos") { snap -> _atractivos.value = snap.documents.mapNotNull(mapeo::atractivo).sortedBy { it.id } }
        escuchar("platos") { snap -> platos.value = snap.documents.mapNotNull(mapeo::plato).sortedBy { it.id } }
        escuchar("festividades") { snap -> festividades.value = snap.documents.mapNotNull(mapeo::festividad).sortedBy { it.id } }
    }

    override fun obtenerAtractivos(): List<Atractivo> = atractivos.value
    override fun obtenerPorId(id: Int): Atractivo? = buscarPorId(atractivos.value, id)
    override fun buscar(texto: String, categoria: String?): List<Atractivo> = filtrar(atractivos.value, texto, categoria)
    override fun obtenerCategorias(): List<String> = categoriasDe(atractivos.value)
    override fun obtenerPlatos(): List<Plato> = platos.value
    override fun obtenerFestividades(): List<Festividad> = festividades.value

    // ---------- Favoritos ----------

    @OptIn(ExperimentalCoroutinesApi::class)
    override val favoritos: StateFlow<Set<Int>> = auth.usuario
        .map { it?.uid }
        .distinctUntilChanged()
        .flatMapLatest { uid -> if (uid == null) flowOf(emptySet()) else escucharFavoritos(uid) }
        .stateIn(alcance, SharingStarted.Eagerly, emptySet())

    override suspend fun alternarFavorito(id: Int) {
        val uid = auth.usuario.value?.uid ?: return
        val documento = favoritosDe(uid).document(id.toString())
        // Sin await: la copia local se actualiza al instante y el listener avisa del cambio.
        if (id in favoritos.value) {
            documento.delete()
        } else {
            documento.set(mapOf("creado" to FieldValue.serverTimestamp()))
        }
    }

    private fun escucharFavoritos(uid: String): Flow<Set<Int>> = callbackFlow {
        val registro = favoritosDe(uid).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            trySend(snapshot.documents.mapNotNull { it.id.toIntOrNull() }.toSet())
        }
        awaitClose { registro.remove() }
    }

    private fun favoritosDe(uid: String): CollectionReference =
        db.collection("usuarios").document(uid).collection("favoritos")

    /** Escucha una colección pública; si está vacía se quedan los datos locales. */
    private fun escuchar(coleccion: String, alCambiar: (QuerySnapshot) -> Unit) {
        db.collection(coleccion).addSnapshotListener { snapshot, error ->
            if (error == null && snapshot != null && !snapshot.isEmpty) alCambiar(snapshot)
        }
    }
}
