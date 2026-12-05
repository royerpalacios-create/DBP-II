package com.altiplanogo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.altiplanogo.ui.navigation.AppNavigation
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/**
 * Única Activity de la app. No contiene lógica: aplica el tema de Altiplano GO
 * y entrega el control a AppNavigation, que decide qué pantalla mostrar.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AltiplanoGoTheme {
                AppNavigation()
            }
        }
    }
}
