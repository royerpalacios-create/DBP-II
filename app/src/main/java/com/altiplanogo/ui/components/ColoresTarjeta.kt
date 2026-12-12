package com.altiplanogo.ui.components

import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/** Gris de las tarjetas de Stitch (surfaceContainer). Todas las tarjetas de la app lo usan. */
@Composable
fun coloresTarjeta(): CardColors = CardDefaults.cardColors(
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
    contentColor = MaterialTheme.colorScheme.onSurface
)
