package com.altiplanogo.di

import android.content.Context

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
 * Pendiente de Cristian (tarea C-01), cuando exista la interfaz TurismoRepository:
 *   1. Descomentar la propiedad `repositorio` y su import.
 *   2. Descomentar la línea de TurismoRepositoryLocal() dentro de init().
 * Sprint 2 (C-07, C-08): cambiar a TurismoRepositoryApp(context).
 */
object AppContainer {

    // import com.altiplanogo.data.repository.TurismoRepository
    // lateinit var repositorio: TurismoRepository
    //     private set

    private var inicializado = false

    @Suppress("UNUSED_PARAMETER") // se usará en el Sprint 2 con Room
    fun init(context: Context) {
        if (inicializado) return
        // repositorio = TurismoRepositoryLocal()            // Sprint 1 (C-01)
        // repositorio = TurismoRepositoryApp(context)       // Sprint 2 (C-07, C-08)
        inicializado = true
    }
}
