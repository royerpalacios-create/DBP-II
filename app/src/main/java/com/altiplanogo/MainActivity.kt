package com.altiplanogo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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
        // Barras del sistema transparentes con íconos claros (diseño oscuro).
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            AltiplanoGoTheme {
                AppNavigation()
            }
        }
    }
}