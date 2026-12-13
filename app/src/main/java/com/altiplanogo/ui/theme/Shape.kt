package com.altiplanogo.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Esquinas redondeadas del diseño Stitch.
val Formas = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),   // chips, campos
    medium = RoundedCornerShape(16.dp),  // tarjetas, fotos
    large = RoundedCornerShape(20.dp),   // tarjetas grandes
    extraLarge = RoundedCornerShape(28.dp)
)