package com.altiplanogo.ui.favoritos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.ui.components.AttractionCard
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.theme.AltiplanoGoTheme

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
    Column(modifier = modifier
        .fillMaxSize()
        .safeDrawingPadding()) {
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
                    AttractionCard(
                        atractivo = atractivo,
                        onClick = { onAbrirDetalle(atractivo.id) },
                        onFavorito = { onQuitar(atractivo.id) }
                    )
                }
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun FavoritosVacioPreview() {
    AltiplanoGoTheme { FavoritosContenido(emptyList(), {}, {}) }
}
