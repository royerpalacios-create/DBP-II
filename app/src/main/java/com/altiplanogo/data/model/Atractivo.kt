package com.altiplanogo.data.model

data class Atractivo(
    val id: Int,
    val nombre: String,
    val categoria: String,
    val descripcionCorta: String,
    val descripcionCompleta: String,
    val imagen: Int,
    val latitud: Double,
    val longitud: Double,
    val esFavorito: Boolean = false,
    val fuente: String = ""
)
