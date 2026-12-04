package com.altiplanogo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import com.altiplanogo.ui.navigation.AppNavigation

/**
 * Única Activity de la app. No contiene lógica: solo aplica el tema
 * y entrega el control a AppNavigation, que decide qué pantalla mostrar.
 *
 * Mañana (J-03) MaterialTheme se reemplaza por AltiplanoGoTheme (ui/theme/Theme.kt)
 * con la paleta de Kevin.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                AppNavigation()
            }
        }
    }
}
