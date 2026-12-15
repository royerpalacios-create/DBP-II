package com.altiplanogo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.altiplanogo.R
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Categoria
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/** Tarjeta del lugar seleccionado en el mapa (K-10). Johan la muestra al tocar un pin (J-12). */
@Composable
fun TarjetaMapa(
    atractivo: Atractivo,
    onVerDetalle: () -> Unit,
    distanciaKm: Double? = null,
    modifier: Modifier = Modifier
) {
    Card(colors = coloresTarjeta(), modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(atractivo.imagen),
                contentDescription = atractivo.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = atractivo.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = atractivo.categoria.etiqueta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (distanciaKm != null) {
                    Text(
                        text = stringResource(R.string.mapa_distancia, distanciaKm),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Calificacion(valor = atractivo.calificacion)
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onVerDetalle, shape = FormaPildora) {
                Text(stringResource(R.string.tarjeta_ver_detalle))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF090909)
@Composable
private fun TarjetaMapaPreview() {
    AltiplanoGoTheme {
        TarjetaMapa(
            atractivo = Atractivo(
                id = 1, nombre = "Lago Titicaca", categoria = Categoria.NATURALEZA,
                descripcionCorta = "", descripcionCompleta = "",
                imagen = R.drawable.placeholder_atractivo,
                latitud = -15.84, longitud = -70.02, calificacion = 4.8
            ),
            onVerDetalle = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
