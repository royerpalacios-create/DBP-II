package com.altiplanogo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.altiplanogo.R
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Categoria
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/**
 * Tarjeta grande de Stitch: foto, chip de categoría, corazón, nombre, calificación y descripción.
 * Recibe el dato y dos lambdas (clic y favorito); no sabe nada de ViewModels ni de navegación.
 */
@Composable
fun AttractionCard(
    atractivo: Atractivo,
    onClick: () -> Unit,
    onFavorito: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(colors = coloresTarjeta(), 
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth()
    ) {
        Box {
            Image(
                painter = painterResource(atractivo.imagen),
                contentDescription = atractivo.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Surface(
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                shape = FormaPildora,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = atractivo.categoria.etiqueta,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
            FavoritoBoton(
                esFavorito = atractivo.esFavorito,
                onClick = onFavorito,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            )
        }
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = atractivo.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Calificacion(valor = atractivo.calificacion)
            }
            Text(
                text = atractivo.descripcionCorta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF090909)
@Composable
private fun AttractionCardPreview() {
    AltiplanoGoTheme {
        AttractionCard(
            atractivo = Atractivo(
                id = 1, nombre = "Lago Titicaca", categoria = Categoria.NATURALEZA,
                descripcionCorta = "El lago navegable más alto del mundo.",
                descripcionCompleta = "…",
                imagen = R.drawable.placeholder_atractivo,
                latitud = -15.84, longitud = -70.02,
                esFavorito = true, calificacion = 4.8
            ),
            onClick = {}, onFavorito = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
