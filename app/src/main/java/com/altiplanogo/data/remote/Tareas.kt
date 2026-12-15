package com.altiplanogo.data.remote

import com.google.android.gms.tasks.Task
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

/**
 * Espera una escritura de Firestore.
 * - Si el servidor la rechaza (reglas, datos inválidos) devuelve el error.
 * - Si no hay internet, Firestore la guarda en el teléfono y la envía después:
 *   tras unos segundos sin respuesta se da por buena para no congelar la pantalla.
 */
suspend fun Task<*>.esperarEscritura(): Result<Unit> =
    try {
        withTimeout(TIEMPO_MAXIMO_MS) { await() }
        Result.success(Unit)
    } catch (e: TimeoutCancellationException) {
        Result.success(Unit) // pendiente de sincronizar
    } catch (e: Exception) {
        Result.failure(e)
    }

private const val TIEMPO_MAXIMO_MS = 4_000L
