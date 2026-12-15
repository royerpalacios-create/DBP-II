package com.altiplanogo.data.preferencias

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Un solo DataStore para toda la app (archivo "preferencias"). */
private val Context.dataStore by preferencesDataStore(name = "preferencias")

/**
 * Preferencias ligeras del dispositivo con DataStore (sección 9 del enunciado).
 * No guarda datos del dominio ni contraseñas: eso está en Firebase.
 */
interface PreferenciasRepository {
    /** true después de ver el onboarding una vez: la próxima vez se salta. */
    val onboardingVisto: Flow<Boolean>
    suspend fun marcarOnboardingVisto()
}

class PreferenciasRepositoryDataStore(private val context: Context) : PreferenciasRepository {

    override val onboardingVisto: Flow<Boolean> =
        context.dataStore.data.map { it[ONBOARDING_VISTO] ?: false }

    override suspend fun marcarOnboardingVisto() {
        context.dataStore.edit { it[ONBOARDING_VISTO] = true }
    }

    private companion object {
        val ONBOARDING_VISTO = booleanPreferencesKey("onboarding_visto")
    }
}
