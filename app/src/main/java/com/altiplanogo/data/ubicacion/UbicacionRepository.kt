package com.altiplanogo.data.ubicacion

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

/** Coordenadas del usuario. Solo viven en memoria: no se guardan (RNF-05). */
data class Ubicacion(val latitud: Double, val longitud: Double)

/** GPS del teléfono. */
interface UbicacionRepository {
    /** true si el usuario ya concedió el permiso de ubicación. */
    fun tienePermiso(): Boolean

    /** Ubicación actual, o null si no hay permiso, el GPS está apagado o no hay señal. */
    suspend fun ubicacionActual(): Ubicacion?
}

/** Implementación con Fused Location Provider de Google Play Services. */
class UbicacionRepositoryAndroid(private val context: Context) : UbicacionRepository {

    private val cliente = LocationServices.getFusedLocationProviderClient(context)

    override fun tienePermiso(): Boolean =
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).any {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

    @SuppressLint("MissingPermission") // se comprueba con tienePermiso() justo antes
    override suspend fun ubicacionActual(): Ubicacion? {
        if (!tienePermiso()) return null
        return try {
            val actual = cliente.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                CancellationTokenSource().token
            ).await() ?: cliente.lastLocation.await() // si no hay lectura nueva, la última conocida
            actual?.let { Ubicacion(it.latitude, it.longitude) }
        } catch (e: Exception) {
            null // GPS apagado, sin señal o permiso retirado: la app sigue sin ubicación
        }
    }
}
