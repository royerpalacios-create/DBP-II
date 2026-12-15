package com.altiplanogo.data.model

/** Una parada del itinerario: un atractivo o un negocio. */
data class Parada(
    val tipo: String, // Lugar.TIPO_ATRACTIVO o Lugar.TIPO_NEGOCIO
    val id: String,
    val nombre: String
)

/** Itinerario personal: itinerarios/{id}. Solo lo ve y lo cambia su dueño (uid). */
data class Itinerario(
    val id: String,
    val uid: String,
    val nombre: String,
    val fecha: String, // AAAA-MM-DD
    val paradas: List<Parada> = emptyList()
)
