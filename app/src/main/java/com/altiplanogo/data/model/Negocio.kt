package com.altiplanogo.data.model

/** Tipos de negocio turístico del módulo 3 del enunciado. */
enum class TipoNegocio(val etiqueta: String) {
    RESTAURANTE("Restaurante"),
    HOSPEDAJE("Hospedaje"),
    TRANSPORTE("Transporte"),
    SERVICIO("Servicio");

    companion object {
        fun desdeTexto(texto: String?): TipoNegocio =
            entries.firstOrNull { it.name == texto } ?: SERVICIO
    }
}

/**
 * Negocio turístico guardado en Firestore: negocios/{id}.
 * responsableUid = usuario con rol "responsable" que puede editar sus datos.
 * esMuestra = true en los datos de demostración (el enunciado pide identificarlos).
 */
data class Negocio(
    val id: String,
    val nombre: String,
    val tipo: TipoNegocio,
    val descripcion: String,
    val direccion: String,
    val horario: String,
    val telefono: String,
    val latitud: Double,
    val longitud: Double,
    val responsableUid: String = "",
    val esMuestra: Boolean = true
)
