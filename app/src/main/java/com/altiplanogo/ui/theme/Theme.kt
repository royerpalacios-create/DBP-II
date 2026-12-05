package com.altiplanogo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = AzulLago,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E4F5),
    onPrimaryContainer = AzulProfundo,
    secondary = Terracota,
    onSecondary = Color.White,
    tertiary = Dorado,
    onTertiary = AzulProfundo,
    background = Arena,
    onBackground = Piedra,
    surface = Arena,
    onSurface = Piedra
)

private val EsquemaOscuro = darkColorScheme(
    primary = Color(0xFF9CC3EA),
    onPrimary = AzulProfundo,
    primaryContainer = AzulLago,
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFE8987A),
    onSecondary = Color(0xFF4A1A0B),
    tertiary = Dorado,
    onTertiary = AzulProfundo,
    background = Piedra,
    onBackground = Color(0xFFE6E1D9),
    surface = Piedra,
    onSurface = Color(0xFFE6E1D9)
)

/**
 * Tema de Altiplano GO. Envuelve toda la app en MainActivity.
 * No usamos colores dinámicos (Android 12+) para que la app mantenga su identidad.
 */
@Composable
fun AltiplanoGoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        content = content
    )
}
