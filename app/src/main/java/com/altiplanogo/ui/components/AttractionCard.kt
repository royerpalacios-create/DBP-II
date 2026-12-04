package com.altiplanogo.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.altiplanogo.R
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/**
 * Tarjeta de un atractivo: imagen, categoría, nombre, descripción corta y corazón.
 * Recibe el dato y dos lambdas (clic y favorito); no sabe nada de ViewModels ni de navegación.
 */
@Composable
fun AttractionCard(
    atractivo: Atractivo,
    onClick: () -> Unit,
    onFavorito: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column {
            Image(
                painter = painterResource(atractivo.imagen),
                contentDescription = atractivo.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )
            Row(
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = atractivo.categoria.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = atractivo.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = atractivo.descripcionCorta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onFavorito) {
                    Icon(
                        imageVector = if (atractivo.esFavorito) Icons.Filled.Favorite
                        else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(
                            if (atractivo.esFavorito) R.string.favorito_quitar
                            else R.string.favorito_agregar
                        ),
                        tint = if (atractivo.esFavorito) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AttractionCardPreview() {
    AltiplanoGoTheme {
        AttractionCard(
            atractivo = Atractivo(
                id = 1, nombre = "Lago Titicaca", categoria = "Naturaleza",
                descripcionCorta = "El lago navegable más alto del mundo.",
                descripcionCompleta = "…",
                imagen = R.drawable.placeholder_atractivo,
                latitud = -15.84, longitud = -70.02, esFavorito = true
            ),
            onClick = {}, onFavorito = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
