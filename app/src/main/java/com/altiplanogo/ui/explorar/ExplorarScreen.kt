package com.altiplanogo.ui.explorar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.local.DatosLocales
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Categoria
import com.altiplanogo.ui.components.AttractionCard
import com.altiplanogo.ui.components.Buscador
import com.altiplanogo.ui.components.ChipFiltro
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/**
 * Pantalla 04 de Stitch. `categoriaInicial` viene de la ruta: si Inicio manda una categoría,
 * Explorar se abre ya filtrado. Búsqueda y chips funcionan juntos (lo combina el ViewModel).
 */
@Composable
fun ExplorarScreen(
    categoriaInicial: String?,
    onAbrirDetalle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExplorarViewModel = viewModel()
) {
    LaunchedEffect(categoriaInicial) { viewModel.onCategoria(categoriaInicial) }

    val query by viewModel.query.collectAsStateWithLifecycle()
    val categoria by viewModel.categoria.collectAsStateWithLifecycle()
    val atractivos by viewModel.resultados.collectAsStateWithLifecycle()

    ExplorarContenido(
        query = query,
        categoria = categoria,
        atractivos = atractivos,
        onQueryChange = viewModel::onQueryChange,
        onCategoria = viewModel::onCategoria,
        onAbrirDetalle = onAbrirDetalle,
        onFavorito = viewModel::alternarFavorito,
        modifier = modifier
    )
}

@Composable
fun ExplorarContenido(
    query: String,
    categoria: String?,
    atractivos: List<Atractivo>,
    onQueryChange: (String) -> Unit,
    onCategoria: (String?) -> Unit,
    onAbrirDetalle: (Int) -> Unit,
    onFavorito: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        EncabezadoPantalla(titulo = stringResource(R.string.titulo_explorar))

        Buscador(
            valor = query,
            onValorChange = onQueryChange,
            placeholder = stringResource(R.string.explorar_buscar),
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ChipFiltro(
                    texto = stringResource(R.string.explorar_todos),
                    seleccionado = categoria == null,
                    onClick = { onCategoria(null) }
                )
            }
            items(Categoria.entries, key = { it.name }) { cat ->
                ChipFiltro(
                    texto = cat.etiqueta,
                    seleccionado = categoria == cat.etiqueta,
                    onClick = { onCategoria(cat.etiqueta) }
                )
            }
        }

        if (atractivos.isEmpty()) {
            EstadoVacio(
                titulo = stringResource(R.string.explorar_sin_resultados),
                mensaje = stringResource(R.string.explorar_sin_resultados_ayuda)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
private fun ExplorarPreview() {
    AltiplanoGoTheme {
        ExplorarContenido(
            query = "", categoria = "Naturaleza",
            atractivos = DatosLocales.atractivos.take(2),
            onQueryChange = {}, onCategoria = {}, onAbrirDetalle = {}, onFavorito = {}
        )
    }
}
