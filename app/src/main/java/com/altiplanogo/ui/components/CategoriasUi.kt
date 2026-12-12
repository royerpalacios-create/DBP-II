package com.altiplanogo.ui.components

import com.altiplanogo.data.model.Categoria

/** Emoji de cada una de las 6 categorías del diseño de Stitch. */
fun Categoria.emoji(): String = when (this) {
    Categoria.LUGARES -> "📍"
    Categoria.CULTURA -> "🎭"
    Categoria.GASTRONOMIA -> "🍲"
    Categoria.NATURALEZA -> "🌿"
    Categoria.AVENTURA -> "🧗"
    Categoria.ARTESANIA -> "🧶"
}
