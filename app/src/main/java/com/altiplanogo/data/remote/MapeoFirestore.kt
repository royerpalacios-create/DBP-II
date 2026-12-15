package com.altiplanogo.data.remote

import com.altiplanogo.data.local.DatosLocales
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Categoria
import com.altiplanogo.data.model.Festividad
import com.altiplanogo.data.model.Itinerario
import com.altiplanogo.data.model.Negocio
import com.altiplanogo.data.model.Parada
import com.altiplanogo.data.model.Plato
import com.altiplanogo.data.model.Resena
import com.altiplanogo.data.model.TipoNegocio
import com.google.firebase.firestore.DocumentSnapshot

/**
 * Conversión entre documentos de Firestore y los modelos de la app.
 * Si un documento viene incompleto se descarta (devuelve null) en lugar de cerrar la app.
 */
class MapeoFirestore(private val imagenes: RecursosImagen) {

    // ---------- Atractivos ----------

    fun atractivo(doc: DocumentSnapshot): Atractivo? {
        if (doc.getBoolean("publicado") == false) return null
        val id = doc.numero("id")?.toInt() ?: return null
        val nombre = doc.getString("nombre") ?: return null
        return Atractivo(
            id = id,
            nombre = nombre,
            categoria = Categoria.entries.firstOrNull { it.name == doc.getString("categoria") }
                ?: Categoria.LUGARES,
            descripcionCorta = doc.getString("descripcionCorta").orEmpty(),
            descripcionCompleta = doc.getString("descripcionCompleta").orEmpty(),
            imagen = imagenes.id(doc.getString("imagen")),
            latitud = doc.numero("latitud") ?: 0.0,
            longitud = doc.numero("longitud") ?: 0.0,
            fuente = doc.getString("fuente").orEmpty(),
            calificacion = doc.numero("calificacion") ?: 0.0,
            altitud = doc.numero("altitud")?.toInt() ?: 0,
            duracion = doc.getString("duracion").orEmpty(),
            galeria = doc.textos("galeria").map(imagenes::id),
            comoLlegar = doc.getString("comoLlegar").orEmpty(),
            recomendaciones = doc.textos("recomendaciones")
        )
    }

    fun datos(a: Atractivo): Map<String, Any> = mapOf(
        "id" to a.id,
        "nombre" to a.nombre,
        "categoria" to a.categoria.name,
        "descripcionCorta" to a.descripcionCorta,
        "descripcionCompleta" to a.descripcionCompleta,
        "imagen" to imagenes.nombre(a.imagen),
        "latitud" to a.latitud,
        "longitud" to a.longitud,
        "fuente" to a.fuente,
        "calificacion" to a.calificacion,
        "altitud" to a.altitud,
        "duracion" to a.duracion,
        "galeria" to a.galeria.map(imagenes::nombre),
        "comoLlegar" to a.comoLlegar,
        "recomendaciones" to a.recomendaciones,
        "publicado" to true
    )

    // ---------- Platos y festividades ----------

    fun plato(doc: DocumentSnapshot): Plato? {
        return Plato(
            id = doc.numero("id")?.toInt() ?: return null,
            nombre = doc.getString("nombre") ?: return null,
            descripcion = doc.getString("descripcion").orEmpty(),
            imagen = imagenes.id(doc.getString("imagen"))
        )
    }

    fun datos(p: Plato): Map<String, Any> = mapOf(
        "id" to p.id, "nombre" to p.nombre, "descripcion" to p.descripcion,
        "imagen" to imagenes.nombre(p.imagen)
    )

    fun festividad(doc: DocumentSnapshot): Festividad? {
        val id = doc.numero("id")?.toInt() ?: return null
        return Festividad(
            id = id,
            nombre = doc.getString("nombre") ?: return null,
            fecha = doc.getString("fecha").orEmpty(),
            lugar = doc.getString("lugar").orEmpty(),
            descripcion = doc.getString("descripcion").orEmpty(),
            // Si el documento no trae foto (o el nombre no existe en la app), se usa la foto local
            // de la misma festividad en vez del paisaje provisional.
            imagen = imagenes.idONull(doc.getString("imagen"))
                ?: DatosLocales.festividades.firstOrNull { it.id == id }?.imagen
                ?: imagenes.id(null)
        )
    }

    fun datos(f: Festividad): Map<String, Any> = mapOf(
        "id" to f.id, "nombre" to f.nombre, "fecha" to f.fecha, "lugar" to f.lugar,
        "descripcion" to f.descripcion, "imagen" to imagenes.nombre(f.imagen)
    )

    // ---------- Negocios ----------

    fun negocio(doc: DocumentSnapshot): Negocio? {
        if (doc.getBoolean("publicado") == false) return null
        return Negocio(
            id = doc.id,
            nombre = doc.getString("nombre") ?: return null,
            tipo = TipoNegocio.desdeTexto(doc.getString("tipo")),
            descripcion = doc.getString("descripcion").orEmpty(),
            direccion = doc.getString("direccion").orEmpty(),
            horario = doc.getString("horario").orEmpty(),
            telefono = doc.getString("telefono").orEmpty(),
            latitud = doc.numero("latitud") ?: 0.0,
            longitud = doc.numero("longitud") ?: 0.0,
            responsableUid = doc.getString("responsableUid").orEmpty(),
            esMuestra = doc.getBoolean("esMuestra") ?: false
        )
    }

    fun datos(n: Negocio): Map<String, Any> = mapOf(
        "nombre" to n.nombre,
        "tipo" to n.tipo.name,
        "descripcion" to n.descripcion,
        "direccion" to n.direccion,
        "horario" to n.horario,
        "telefono" to n.telefono,
        "latitud" to n.latitud,
        "longitud" to n.longitud,
        "responsableUid" to n.responsableUid,
        "esMuestra" to n.esMuestra,
        "publicado" to true
    )

    // ---------- Reseñas ----------

    fun resena(doc: DocumentSnapshot): Resena? {
        return Resena(
            id = doc.id,
            lugarId = doc.getString("lugarId") ?: return null,
            uid = doc.getString("uid") ?: return null,
            nombre = doc.getString("nombre").orEmpty(),
            calificacion = doc.numero("calificacion")?.toInt() ?: return null,
            comentario = doc.getString("comentario").orEmpty(),
            fecha = doc.getTimestamp("fecha", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()?.time ?: 0L
        )
    }

    // ---------- Itinerarios ----------

    fun itinerario(doc: DocumentSnapshot): Itinerario? {
        return Itinerario(
            id = doc.id,
            uid = doc.getString("uid") ?: return null,
            nombre = doc.getString("nombre").orEmpty(),
            fecha = doc.getString("fecha").orEmpty(),
            paradas = (doc.get("paradas") as? List<*>).orEmpty().mapNotNull { item ->
                val mapa = item as? Map<*, *> ?: return@mapNotNull null
                Parada(
                    tipo = mapa["tipo"] as? String ?: return@mapNotNull null,
                    id = mapa["id"] as? String ?: return@mapNotNull null,
                    nombre = mapa["nombre"] as? String ?: ""
                )
            }
        )
    }

    fun paradas(lista: List<Parada>): List<Map<String, String>> =
        lista.map { mapOf("tipo" to it.tipo, "id" to it.id, "nombre" to it.nombre) }

    // ---------- Ayudas ----------

    private fun DocumentSnapshot.numero(campo: String): Double? = (get(campo) as? Number)?.toDouble()

    private fun DocumentSnapshot.textos(campo: String): List<String> =
        (get(campo) as? List<*>).orEmpty().filterIsInstance<String>()
}
