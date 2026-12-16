package com.altiplanogo.data.repository

import com.altiplanogo.data.model.CategoriaMarket
import com.altiplanogo.data.model.EstadoPublicacion
import com.altiplanogo.data.model.Publicacion
import com.altiplanogo.data.model.RegistroModeracion
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.data.remote.esperarEscritura
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * MARKETPLACE: publicaciones de vendedores, artesanos y empresas.
 *
 * Flujo de revisión:
 *   el vendedor crea o edita → PENDING → un moderador aprueba (APPROVED)
 *   o rechaza con motivo (REJECTED); también puede suspender (SUSPENDED).
 *   Cualquier cambio del vendedor vuelve a PENDING y deja de ser público hasta otra aprobación.
 * Las reglas de Firestore hacen cumplir todo esto en el servidor.
 */
interface MarketplaceRepository {
    /** Publicaciones aprobadas (lo que ve cualquier turista). */
    val publicas: StateFlow<List<Publicacion>>

    /** Ids de las publicaciones que el usuario guardó como favoritas. */
    val favoritos: StateFlow<Set<String>>

    fun mias(): Flow<List<Publicacion>>
    fun pendientes(): Flow<List<Publicacion>>
    fun historial(id: String): Flow<List<RegistroModeracion>>
    suspend fun porId(id: String): Publicacion?
    suspend fun fotos(id: String): List<String>

    /** Crea o edita. [fotos] = null deja las fotos como están. Devuelve el id. */
    suspend fun guardar(publicacion: Publicacion, fotos: List<String>?): Result<String>
    suspend fun pausar(publicacion: Publicacion, pausar: Boolean): Result<Unit>
    suspend fun eliminar(publicacion: Publicacion): Result<Unit>
    suspend fun alternarFavorito(id: String): Result<Unit>

    // Moderación (moderador o admin)
    suspend fun decidir(publicacion: Publicacion, estado: EstadoPublicacion, motivo: String): Result<Unit>
    suspend fun verificarVendedor(uid: String, verificado: Boolean): Result<Unit>
}

class MarketplaceRepositoryFirebase(
    private val auth: AuthRepository,
    alcance: CoroutineScope,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : MarketplaceRepository {

    private val _publicas = MutableStateFlow<List<Publicacion>>(emptyList())
    override val publicas: StateFlow<List<Publicacion>> = _publicas.asStateFlow()

    private val _favoritos = MutableStateFlow<Set<String>>(emptySet())
    override val favoritos: StateFlow<Set<String>> = _favoritos.asStateFlow()

    private var registroFavoritos: ListenerRegistration? = null

    init {
        // Lo público se escucha siempre: el mapa y el marketplace se actualizan solos.
        db.collection(PUBLICACIONES)
            .whereEqualTo("estado", EstadoPublicacion.APPROVED.name)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    _publicas.value = snapshot.documents.mapNotNull(::aPublicacion)
                        .sortedByDescending { it.actualizado }
                }
            }
        // Favoritos del usuario con sesión (cambian al entrar o salir).
        alcance.launch {
            auth.usuario.collect { usuario ->
                registroFavoritos?.remove()
                _favoritos.value = emptySet()
                if (usuario != null) {
                    registroFavoritos = db.collection(USUARIOS).document(usuario.uid)
                        .collection(FAVORITOS).addSnapshotListener { snapshot, _ ->
                            if (snapshot != null) _favoritos.value = snapshot.documents.map { it.id }.toSet()
                        }
                }
            }
        }
    }

    override fun mias(): Flow<List<Publicacion>> {
        val uid = auth.usuario.value?.uid ?: return emptyFlow()
        return escuchar { db.collection(PUBLICACIONES).whereEqualTo("uid", uid) }
    }

    override fun pendientes(): Flow<List<Publicacion>> =
        escuchar { db.collection(PUBLICACIONES).whereEqualTo("estado", EstadoPublicacion.PENDING.name) }

    override fun historial(id: String): Flow<List<RegistroModeracion>> = callbackFlow {
        val registro = db.collection(PUBLICACIONES).document(id).collection(HISTORIAL)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(
                    snapshot.documents.map { doc ->
                        RegistroModeracion(
                            accion = EstadoPublicacion.desdeTexto(doc.getString("accion")),
                            motivo = doc.getString("motivo").orEmpty(),
                            por = doc.getString("porNombre").orEmpty(),
                            fecha = doc.getTimestamp("fecha")?.toDate()?.time ?: 0
                        )
                    }.sortedByDescending { it.fecha }
                )
            }
        awaitClose { registro.remove() }
    }

    override suspend fun porId(id: String): Publicacion? =
        runCatching { aPublicacion(db.collection(PUBLICACIONES).document(id).get().await()) }.getOrNull()

    override suspend fun fotos(id: String): List<String> =
        runCatching {
            db.collection(PUBLICACIONES).document(id).collection(FOTOS).get().await()
                .documents.sortedBy { it.id }.mapNotNull { it.getString("datos") }
        }.getOrDefault(emptyList())

    override suspend fun guardar(publicacion: Publicacion, fotos: List<String>?): Result<String> {
        val usuario = auth.usuario.value ?: return Result.failure(IllegalStateException("sin sesión"))
        val nueva = publicacion.id.isBlank()
        val ref = if (nueva) db.collection(PUBLICACIONES).document()
                  else db.collection(PUBLICACIONES).document(publicacion.id)

        val datos = mutableMapOf<String, Any?>(
            "uid" to usuario.uid,
            "vendedor" to usuario.nombre,
            "vendedorVerificado" to if (nueva) false else publicacion.vendedorVerificado,
            "titulo" to publicacion.titulo.trim(),
            "descripcion" to publicacion.descripcion.trim(),
            "categoria" to publicacion.categoria.name,
            "precio" to publicacion.precio,
            "whatsapp" to publicacion.whatsapp.filter { it.isDigit() },
            "direccion" to publicacion.direccion.trim(),
            "horario" to publicacion.horario.trim(),
            "servicios" to publicacion.servicios.trim(),
            "latitud" to publicacion.latitud,
            "longitud" to publicacion.longitud,
            "miniatura" to publicacion.miniatura,
            "cantidadFotos" to (fotos?.size ?: publicacion.cantidadFotos),
            // Todo cambio vuelve a revisión y deja de ser público hasta que lo aprueben.
            "estado" to EstadoPublicacion.PENDING.name,
            "motivoRechazo" to "",
            "actualizado" to FieldValue.serverTimestamp()
        )
        val lote = db.batch()
        lote.set(ref, datos)
        if (fotos != null) {
            // Se reemplazan las fotos: 0, 1, 2… (las que sobran se borran).
            fotos.forEachIndexed { i, foto -> lote.set(ref.collection(FOTOS).document(i.toString()), mapOf("datos" to foto)) }
            for (i in fotos.size until MAXIMO_DOCUMENTOS_FOTO) lote.delete(ref.collection(FOTOS).document(i.toString()))
        }
        return lote.commit().esperarEscritura().map { ref.id }
    }

    override suspend fun pausar(publicacion: Publicacion, pausar: Boolean): Result<Unit> =
        db.collection(PUBLICACIONES).document(publicacion.id).update(
            mapOf(
                "estado" to if (pausar) EstadoPublicacion.PAUSED.name else EstadoPublicacion.APPROVED.name,
                "actualizado" to FieldValue.serverTimestamp()
            )
        ).esperarEscritura()

    override suspend fun eliminar(publicacion: Publicacion): Result<Unit> {
        val ref = db.collection(PUBLICACIONES).document(publicacion.id)
        // Primero las fotos (las reglas consultan al dueño en el documento principal).
        val lote = db.batch()
        for (i in 0 until MAXIMO_DOCUMENTOS_FOTO) lote.delete(ref.collection(FOTOS).document(i.toString()))
        return lote.commit().esperarEscritura().mapCatching { ref.delete().esperarEscritura().getOrThrow() }
    }

    override suspend fun alternarFavorito(id: String): Result<Unit> {
        val uid = auth.usuario.value?.uid ?: return Result.failure(IllegalStateException("sin sesión"))
        val ref = db.collection(USUARIOS).document(uid).collection(FAVORITOS).document(id)
        return if (id in _favoritos.value) ref.delete().esperarEscritura()
        else ref.set(mapOf("creado" to FieldValue.serverTimestamp())).esperarEscritura()
    }

    override suspend fun decidir(
        publicacion: Publicacion,
        estado: EstadoPublicacion,
        motivo: String
    ): Result<Unit> {
        val moderador = auth.usuario.value ?: return Result.failure(IllegalStateException("sin sesión"))
        val ref = db.collection(PUBLICACIONES).document(publicacion.id)
        // Al aprobar se copia si el vendedor está verificado (los moderadores pueden leer usuarios).
        val verificado = runCatching {
            db.collection(USUARIOS).document(publicacion.uid).get().await().getBoolean("verificado") == true
        }.getOrDefault(publicacion.vendedorVerificado)

        val lote = db.batch()
        lote.update(
            ref,
            mapOf(
                "estado" to estado.name,
                "motivoRechazo" to if (estado == EstadoPublicacion.APPROVED) "" else motivo.trim(),
                "revisadoPor" to moderador.uid,
                "revisadoEn" to FieldValue.serverTimestamp(),
                "vendedorVerificado" to verificado
            )
        )
        // Historial de moderación: nadie puede editarlo ni borrarlo.
        lote.set(
            ref.collection(HISTORIAL).document(),
            mapOf(
                "accion" to estado.name,
                "motivo" to motivo.trim(),
                "por" to moderador.uid,
                "porNombre" to moderador.nombre,
                "fecha" to FieldValue.serverTimestamp()
            )
        )
        return lote.commit().esperarEscritura()
    }

    override suspend fun verificarVendedor(uid: String, verificado: Boolean): Result<Unit> = runCatching {
        db.collection(USUARIOS).document(uid).update("verificado", verificado).await()
        // La insignia se actualiza en sus publicaciones ya existentes.
        val suyas = db.collection(PUBLICACIONES).whereEqualTo("uid", uid).get().await()
        if (!suyas.isEmpty) {
            val lote = db.batch()
            suyas.documents.forEach { lote.update(it.reference, "vendedorVerificado", verificado) }
            lote.commit().await()
        }
    }

    // ---------- Ayudas ----------

    private fun escuchar(consulta: () -> com.google.firebase.firestore.Query): Flow<List<Publicacion>> =
        callbackFlow {
            val registro = consulta().addSnapshotListener { snapshot, error ->
                // Si Firestore niega el permiso o falla la red, se muestra la lista vacía en vez de cargar para siempre.
                if (error != null || snapshot == null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                trySend(snapshot.documents.mapNotNull(::aPublicacion).sortedByDescending { it.actualizado })
            }
            awaitClose { registro.remove() }
        }

    private fun aPublicacion(doc: DocumentSnapshot): Publicacion? {
        if (!doc.exists()) return null
        return Publicacion(
            id = doc.id,
            uid = doc.getString("uid") ?: return null,
            vendedor = doc.getString("vendedor").orEmpty(),
            vendedorVerificado = doc.getBoolean("vendedorVerificado") == true,
            titulo = doc.getString("titulo") ?: return null,
            descripcion = doc.getString("descripcion").orEmpty(),
            categoria = CategoriaMarket.desdeTexto(doc.getString("categoria")),
            precio = doc.getDouble("precio"),
            whatsapp = doc.getString("whatsapp").orEmpty(),
            direccion = doc.getString("direccion").orEmpty(),
            horario = doc.getString("horario").orEmpty(),
            servicios = doc.getString("servicios").orEmpty(),
            latitud = doc.getDouble("latitud"),
            longitud = doc.getDouble("longitud"),
            miniatura = doc.getString("miniatura").orEmpty(),
            cantidadFotos = doc.getLong("cantidadFotos")?.toInt() ?: 0,
            estado = EstadoPublicacion.desdeTexto(doc.getString("estado")),
            motivoRechazo = doc.getString("motivoRechazo").orEmpty(),
            actualizado = (doc.get("actualizado") as? Timestamp)?.toDate()?.time ?: Long.MAX_VALUE
        )
    }

    private companion object {
        const val PUBLICACIONES = "publicaciones"
        const val FOTOS = "fotos"
        const val HISTORIAL = "historial"
        const val USUARIOS = "usuarios"
        const val FAVORITOS = "favoritosMarket"
        const val MAXIMO_DOCUMENTOS_FOTO = 3
    }
}

/** Atajo para las pantallas: ¿este usuario es el dueño de la publicación? */
fun Publicacion.esDe(usuario: Usuario?): Boolean = usuario != null && usuario.uid == uid
