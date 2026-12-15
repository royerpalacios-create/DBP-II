package com.altiplanogo.util

import java.util.Locale
import kotlin.math.roundToInt

/** 12.345 → "12.3" (kilómetros con un decimal). */
fun kmTexto(km: Double): String = String.format(Locale.US, "%.1f", km)

/** 75.0 → "1 h 15 min"; 42.0 → "42 min". */
fun tiempoTexto(minutos: Double): String {
    val total = minutos.roundToInt().coerceAtLeast(1)
    val horas = total / 60
    val resto = total % 60
    return when {
        horas == 0 -> "$total min"
        resto == 0 -> "$horas h"
        else -> "$horas h $resto min"
    }
}
