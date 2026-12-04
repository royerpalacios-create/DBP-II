package com.altiplanogo.ui.explorar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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

/**
 * Pantalla "con estado": le pide los datos al ViewModel y se los pasa a ExplorarContenido.
 * Solo habla con su ViewModel (regla 1) y recibe lambdas de navegación (regla 2).
 */
@Composable
fun ExplorarScreen(
    onAbrirDetalle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExplorarViewModel = viewModel()
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val atractivos by viewModel.resultados.collectAsStateWithLifecycle()

    ExplorarContenido(
        query = query,
        atractivos = atractivos,
        onQueryChange = viewModel::onQueryChange,
        onAbrirDetalle = onAbrirDetalle,
        onFavorito = viewModel::alternarFavorito,
        modifier = modifier
    )
}

/** Parte visual, sin ViewModel: por eso se puede ver en @Preview. */
@Composable
fun ExplorarContenido(
    query: String,
    atractivos: List<Atractivo>,
    onQueryChange: (String) -> Unit,
    onAbrirDetalle: (Int) -> Unit,
    onFavorito: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier
        .fillMaxSize()
        .safeDrawingPadding()) {
        EncabezadoPantalla(titulo = stringResource(R.string.titulo_explorar))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.explorar_buscar)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        if (atractivos.isEmpty()) {
            EstadoVacio(
                titulo = stringResource(R.string.explorar_sin_resultados),
                mensaje = stringResource(R.string.explorar_sin_resultados_ayuda)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(atractivos, key = { it.id }) { atractivo ->
                AttractionCard(
                    atractivo = atractivo,
                    onClick = { onAbrirDetalle(atractivo.id) },
                    onFavorito = { onFavorito(atractivo.id) }
                )
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun ExplorarContenidoPreview() {
    AltiplanoGoTheme {
        ExplorarContenido(
            query = "",
            atractivos = com.altiplanogo.data.local.DatosLocales.atractivos,
            onQueryChange = {}, onAbrirDetalle = {}, onFavorito = {}
        )
    }
}
