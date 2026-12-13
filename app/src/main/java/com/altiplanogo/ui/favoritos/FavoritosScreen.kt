package com.altiplanogo.ui.favoritos

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.ui.components.coloresTarjeta
import com.altiplanogo.data.local.DatosLocales
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.ui.components.Calificacion
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/** Pantalla 07 de Stitch: lista con miniatura, nombre, ubicación y calificación. */
@Composable
fun FavoritosScreen(
    onAbrirDetalle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritosViewModel = viewModel()
) {
    val favoritos by viewModel.favoritos.collectAsStateWithLifecycle()

    FavoritosContenido(
        favoritos = favoritos,
        onAbrirDetalle = onAbrirDetalle,
        onQuitar = viewModel::quitar,
        modifier = modifier
    )
}

@Composable
fun FavoritosContenido(
    favoritos: List<Atractivo>,
    onAbrirDetalle: (Int) -> Unit,
    onQuitar: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        EncabezadoPantalla(titulo = stringResource(R.string.titulo_favoritos))

        if (favoritos.isEmpty()) {
            EstadoVacio(
                titulo = stringResource(R.string.favoritos_vacio),
                mensaje = stringResource(R.string.favoritos_vacio_ayuda),
                emoji = "🤍"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favoritos, key = { it.id }) { atractivo ->
                    FilaFavorito(
                        atractivo = atractivo,
                        onClick = { onAbrirDetalle(atractivo.id) },
                        onQuitar = { onQuitar(atractivo.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaFavorito(
    atractivo: Atractivo,
    onClick: () -> Unit,
    onQuitar: () -> Unit
) {
    Card(colors = coloresTarjeta(), onClick = onClick, modifier = Modifier.fillMaxWidth()) {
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
                    text = stringResource(R.string.favoritos_ubicacion),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Calificacion(valor = atractivo.calificacion)
            }
            IconButton(onClick = onQuitar) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = stringResource(R.string.favorito_quitar),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun FavoritosPreview() {
    AltiplanoGoTheme { FavoritosContenido(DatosLocales.atractivos.take(2), {}, {}) }
}
