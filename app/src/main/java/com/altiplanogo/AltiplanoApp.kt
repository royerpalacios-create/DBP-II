package com.altiplanogo

import android.app.Application
import com.altiplanogo.di.AppContainer

/**
 * Punto de entrada de la aplicación (se ejecuta antes que cualquier pantalla).
 * Inicializa el contenedor de dependencias una sola vez.
 * Registrada en AndroidManifest.xml con android:name=".AltiplanoApp".
 */
class AltiplanoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}
