package com.altiplanogo.data.model

/**
 * Reseña de un atractivo o negocio: resenas/{lugarId}_{uid}.
 * El id compuesto hace que cada usuario tenga una sola reseña por lugar.
 */
data class Resena(
    val id: String,
    val lugarId: String,
    val uid: String,
    val nombre: String,
    val calificacion: Int,
    val comentario: String,
    val fecha: Long = 0L
)

/** Ids de lugar que comparten reseñas e itinerarios. */
object Lugar {
    const val TIPO_ATRACTIVO = "atractivo"
    const val TIPO_NEGOCIO = "negocio"

    fun atractivo(id: Int) = "${TIPO_ATRACTIVO}_$id"
    fun negocio(id: String) = "${TIPO_NEGOCIO}_$id"
}
