package com.altiplanogo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.altiplanogo.R
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/**
 * Logotipo de Altiplano GO dentro de un círculo con borde dorado (Splash y Login).
 * Usa la misma imagen que el ícono de la app (ic_launcher_foreground), sobre el mismo
 * fondo oscuro del ícono. Esa imagen trae margen transparente (zona segura del ícono
 * adaptable), por eso se amplía un poco para que el dibujo llene el círculo.
 */
@Composable
fun LogoAlpaca(modifier: Modifier = Modifier, tamano: Dp = 120.dp) {
    Surface(
        shape = CircleShape,
        color = FondoIcono,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        modifier = modifier.size(tamano)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(scaleX = 1.35f, scaleY = 1.35f)
        )
    }
}

/** El mismo color de fondo que el ícono (res/values/ic_launcher_background.xml). */
private val FondoIcono = Color(0xFF0C0C0C)

@Preview(showBackground = true, backgroundColor = 0xFF090909)
@Composable
private fun LogoAlpacaPreview() {
    AltiplanoGoTheme { LogoAlpaca() }
}
