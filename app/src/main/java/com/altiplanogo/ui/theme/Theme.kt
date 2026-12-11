package com.altiplanogo.ui.theme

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

// Esquema del diseño Stitch "Premium Dark + Andean Heritage".
private val EsquemaOscuro = darkColorScheme(
    primary = OroPrimario,
    onPrimary = Color.Black,
    primaryContainer = OroOscuro,
    onPrimaryContainer = Color.White,
    secondary = OroClaro,
    onSecondary = Color.Black,
    tertiary = OroClaro,
    onTertiary = Color.Black,
    background = FondoNegro,
    onBackground = Color.White,
    surface = FondoNegro,
    onSurface = Color.White,
    onSurfaceVariant = GrisTexto,
    surfaceContainerLow = SuperficieBaja,
    surfaceContainer = SuperficieTarjeta,
    surfaceContainerHigh = SuperficieAlta,
    outline = BordeDorado,
    outlineVariant = BordeSutil,
    error = RojoError
)

/**
 * Tema de Altiplano GO. Envuelve toda la app en MainActivity.
 * El diseño de Stitch es solo oscuro: darkTheme vale true por defecto
 * aunque el teléfono esté en modo claro. EsquemaClaro se conserva por si
 * se necesita más adelante.
 */
@Composable
fun AltiplanoGoTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = Typography,
        shapes = Formas,
        content = content
    )
}