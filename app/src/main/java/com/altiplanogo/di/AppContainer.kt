package com.altiplanogo.di

import android.content.Context
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.data.repository.TurismoRepositoryLocal

/**
 * Contenedor de dependencias manual (sin Hilt, para mantenerlo simple).
 *
 * Es el ÚNICO lugar que decide qué implementación del repositorio usa la app.
 * Los ViewModels lo reciben así:
 *
 *     class ExplorarViewModel(
 *         private val repo: TurismoRepository = AppContainer.repositorio
 *     ) : ViewModel()
 *
 * Sprint 2 (C-07, C-08): cambiar a TurismoRepositoryApp(context).
 */
object AppContainer {

    lateinit var repositorio: TurismoRepository
        private set

    private var inicializado = false

    @Suppress("UNUSED_PARAMETER") // se usará en el Sprint 2 con Room
    fun init(context: Context) {
        if (inicializado) return
        repositorio = TurismoRepositoryLocal()            // Sprint 1 (C-01)
        // repositorio = TurismoRepositoryApp(context)    // Sprint 2 (C-07, C-08)
        inicializado = true
    }
}
