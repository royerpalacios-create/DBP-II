package com.altiplanogo.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val FORMATO = "yyyy-MM-dd"

/** true si el texto es una fecha real con formato AAAA-MM-DD (por ejemplo 2026-12-20). */
fun fechaValida(texto: String): Boolean {
    if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(texto.trim())) return false
    return runCatching {
        SimpleDateFormat(FORMATO, Locale.US).apply { isLenient = false }.parse(texto.trim())
    }.getOrNull() != null
}

/** Fecha de hoy en formato AAAA-MM-DD. */
fun fechaDeHoy(): String = SimpleDateFormat(FORMATO, Locale.US).format(Date())

/** Fecha y hora corta para el historial de moderación: "16/12 08:30". */
fun fechaCorta(milisegundos: Long): String =
    if (milisegundos <= 0) "—" else SimpleDateFormat("dd/MM HH:mm", Locale.US).format(Date(milisegundos))
