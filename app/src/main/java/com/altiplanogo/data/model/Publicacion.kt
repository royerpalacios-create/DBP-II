package com.altiplanogo.data.model

/** Categorías del marketplace. [esEstablecimiento] = tiene un local físico que va al mapa. */
enum class CategoriaMarket(val etiqueta: String, val esEstablecimiento: Boolean) {
    ARTESANIA("Artesanías y textiles", false),
    PRODUCTO("Productos típicos", false),
    RESTAURANTE("Restaurantes", true),
    HOSPEDAJE("Hoteles y hospedajes", true),
    AGENCIA("Agencias de turismo", true),
    TOUR("Tours y experiencias", false),
    SERVICIO("Transporte y otros servicios", false);

    companion object {
        fun desdeTexto(texto: String?): CategoriaMarket =
            entries.firstOrNull { it.name == texto } ?: ARTESANIA
    }
}

/**
 * Estado de revisión de una publicación. Los valores se guardan tal cual en Firestore.
 * Solo las APPROVED son públicas; las reglas del servidor ocultan las demás.
 */
enum class EstadoPublicacion(val etiqueta: String) {
    PENDING("En revisión"),
    APPROVED("Publicada"),
    REJECTED("Rechazada"),
    SUSPENDED("Suspendida"),
    PAUSED("Pausada");

    companion object {
        fun desdeTexto(texto: String?): EstadoPublicacion =
            entries.firstOrNull { it.name == texto } ?: PENDING
    }
}

/**
 * Publicación del marketplace: publicaciones/{id}.
 * Las fotos completas van en la subcolección publicaciones/{id}/fotos (una por documento);
 * aquí solo se guarda una miniatura para las listas.
 * precio = null significa "precio a consultar".
 */
data class Publicacion(
    val id: String = "",
    val uid: String = "",
    val vendedor: String = "",
    val vendedorVerificado: Boolean = false,
    val titulo: String = "",
    val descripcion: String = "",
    val categoria: CategoriaMarket = CategoriaMarket.ARTESANIA,
    val precio: Double? = null,
    val whatsapp: String = "",
    val direccion: String = "",
    val horario: String = "",
    val servicios: String = "",
    val latitud: Double? = null,
    val longitud: Double? = null,
    val miniatura: String = "",
    val cantidadFotos: Int = 0,
    val estado: EstadoPublicacion = EstadoPublicacion.PENDING,
    val motivoRechazo: String = "",
    val actualizado: Long = 0
) {
    /** Va al mapa solo si es un local físico con ubicación. */
    val vaAlMapa: Boolean
        get() = categoria.esEstablecimiento && latitud != null && longitud != null
}

/** Una decisión de moderación (historial): publicaciones/{id}/historial/{autoId}. */
data class RegistroModeracion(
    val accion: EstadoPublicacion,
    val motivo: String,
    val por: String,
    val fecha: Long
)
