package com.altiplanogo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.altiplanogo.R
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/** Tarjeta informativa (sin clic) para platos y festividades. */
@Composable
fun TarjetaInfo(
    titulo: String,
    descripcion: String,
    imagen: Int,
    modifier: Modifier = Modifier,
    subtitulo: String? = null
) {
    Card(colors = coloresTarjeta(), modifier = modifier.fillMaxWidth()) {
        Column {
            Image(
                painter = painterResource(imagen),
                contentDescription = titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            )
            Column(Modifier.padding(16.dp)) {
                Text(text = titulo, style = MaterialTheme.typography.titleMedium)
                if (subtitulo != null) {
                    Text(
                        text = subtitulo,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TarjetaInfoPreview() {
    AltiplanoGoTheme {
        TarjetaInfo(
            titulo = "Trucha frita", subtitulo = "Plato típico",
            descripcion = "Trucha del lago Titicaca con papas.",
            imagen = R.drawable.placeholder_atractivo,
            modifier = Modifier.padding(16.dp)
        )
    }
}
