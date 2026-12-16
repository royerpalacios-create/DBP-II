package com.altiplanogo.ui.marketplace

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.CategoriaMarket
import com.altiplanogo.ui.components.Buscador
import com.altiplanogo.ui.components.ChipFiltro
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.components.FormaPildora

/** Marketplace: artesanías, productos, restaurantes, hospedajes, agencias, tours y servicios aprobados. */
@Composable
fun MarketplaceScreen(
    onVolver: () -> Unit,
    onAbrir: (String) -> Unit,
    onMiNegocio: () -> Unit,
    onModeracion: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MarketplaceViewModel = viewModel()
) {
    val resultados by viewModel.resultados.collectAsStateWithLifecycle()
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()
    val categoria by viewModel.categoria.collectAsStateWithLifecycle()
    val soloGuardados by viewModel.soloGuardados.collectAsStateWithLifecycle()
    val usuario by viewModel.usuario.collectAsStateWithLifecycle()

    Column(modifier.fillMaxSize().safeDrawingPadding()) {
        EncabezadoPantalla(titulo = stringResource(R.string.market_titulo), onVolver = onVolver)

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.market_subtitulo),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Accesos según el rol: vendedores y empresas publican; moderadores revisan.
            if (usuario?.puedePublicar == true || usuario?.esModerador == true) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (usuario?.puedePublicar == true) {
                            OutlinedButton(onClick = onMiNegocio, shape = FormaPildora, modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.market_mi_negocio))
                            }
                        }
                        if (usuario?.esModerador == true) {
                            OutlinedButton(onClick = onModeracion, shape = FormaPildora, modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.market_moderacion))
                            }
                        }
                    }
                }
            }
            item {
                Buscador(
                    valor = busqueda,
                    onValorChange = viewModel::onBusqueda,
                    placeholder = stringResource(R.string.market_buscar),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    ChipFiltro(stringResource(R.string.market_todos), categoria == null && !soloGuardados, { viewModel.onCategoria(null) })
                    ChipFiltro(stringResource(R.string.market_guardados), soloGuardados, viewModel::onGuardados)
                    CategoriaMarket.entries.forEach { cat ->
                        ChipFiltro(cat.etiqueta, categoria == cat, { viewModel.onCategoria(cat) })
                    }
                }
            }
            if (resultados.isEmpty()) {
                item {
                    EstadoVacio(
                        titulo = stringResource(R.string.market_vacio_titulo),
                        mensaje = stringResource(R.string.market_vacio_mensaje),
                        emoji = "🛍️"
                    )
                }
            }
            items(resultados, key = { it.id }) { pub ->
                TarjetaPublicacion(publicacion = pub, onClick = { onAbrir(pub.id) })
            }
        }
    }
}
