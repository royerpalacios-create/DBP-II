package com.altiplanogo.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/**
 * Logotipo provisional (emoji de alpaca en un círculo dorado).
 * Cuando exportes logo_alpaca.webp desde Stitch, cámbialo aquí por un Image(painterResource(...)).
 */
@Composable
fun LogoAlpaca(modifier: Modifier = Modifier, tamano: Dp = 120.dp) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        modifier = modifier.size(tamano)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = "🦙", fontSize = (tamano.value * 0.5f).sp)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF090909)
@Composable
private fun LogoAlpacaPreview() {
    AltiplanoGoTheme { LogoAlpaca() }
}
