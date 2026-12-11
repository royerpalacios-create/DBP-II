package com.altiplanogo.data.model

import java.text.Normalizer

/** Categorías tipadas de Altiplano GO, compartidas por datos y filtros. */
enum class Categoria(val etiqueta: String) {
    LUGARES("Lugares"),
    CULTURA("Cultura"),
    GASTRONOMIA("Gastronomía"),
    NATURALEZA("Naturaleza"),
    AVENTURA("Aventura"),
    ARTESANIA("Artesanía");

    /** Mantiene compatibles las pantallas actuales, que presentan `categoria.uppercase()`. */
    fun uppercase(): String = etiqueta.uppercase()

    companion object {
        /** Convierte tanto las etiquetas nuevas como categorías históricas del proyecto. */
        fun desdeTexto(texto: String): Categoria? {
            val normalizado = Normalizer
                .normalize(texto.trim().lowercase(), Normalizer.Form.NFD)
                .replace("\\p{Mn}+".toRegex(), "")

            return when (normalizado) {
                "lugares", "arqueologia", "arqueologico" -> LUGARES
                "cultura" -> CULTURA
                "gastronomia" -> GASTRONOMIA
                "naturaleza" -> NATURALEZA
                "aventura" -> AVENTURA
                "artesania" -> ARTESANIA
                else -> null
            }
        }
    }
}
