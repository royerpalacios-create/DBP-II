package com.altiplanogo.data.model

data class Atractivo(
    val id: Int,
    val nombre: String,
    val categoria: Categoria,
    val descripcionCorta: String,
    val descripcionCompleta: String,
    val imagen: Int,
    val latitud: Double,
    val longitud: Double,
    val esFavorito: Boolean = false,
    val fuente: String = "",
    // C-10: datos añadidos para el rediseño, con defaults para conservar usos existentes.
    val calificacion: Double = 0.0,
    val altitud: Int = 0,
    val duracion: String = "",
    val galeria: List<Int> = emptyList(),
    val comoLlegar: String = "",
    val recomendaciones: List<String> = emptyList()
) {
    /** Compatibilidad con los constructores históricos que pasan categoría como String. */
    constructor(
        id: Int,
        nombre: String,
        categoria: String,
        descripcionCorta: String,
        descripcionCompleta: String,
        imagen: Int,
        latitud: Double,
        longitud: Double,
        esFavorito: Boolean = false,
        fuente: String = ""
    ) : this(
        id = id,
        nombre = nombre,
        categoria = Categoria.desdeTexto(categoria) ?: Categoria.LUGARES,
        descripcionCorta = descripcionCorta,
        descripcionCompleta = descripcionCompleta,
        imagen = imagen,
        latitud = latitud,
        longitud = longitud,
        esFavorito = esFavorito,
        fuente = fuente
    )
}
