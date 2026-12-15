package com.altiplanogo.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.preferencias.PreferenciasRepository
import com.altiplanogo.data.repository.AuthRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** A dónde va la app después del Splash. */
enum class DestinoInicial { INICIO, LOGIN, ONBOARDING }

/**
 * Decide el flujo de entrada:
 * - con sesión guardada (Firebase) → Inicio;
 * - sin sesión, pero ya vio el onboarding (DataStore) → Login;
 * - primera vez → Onboarding.
 */
class EntradaViewModel(
    private val auth: AuthRepository = AppContainer.auth,
    private val preferencias: PreferenciasRepository = AppContainer.preferencias
) : ViewModel() {

    suspend fun destino(): DestinoInicial = when {
        auth.haySesion -> DestinoInicial.INICIO
        preferencias.onboardingVisto.first() -> DestinoInicial.LOGIN
        else -> DestinoInicial.ONBOARDING
    }

    fun marcarOnboardingVisto() {
        viewModelScope.launch { preferencias.marcarOnboardingVisto() }
    }
}
