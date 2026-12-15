package com.altiplanogo.ui.negocios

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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.Negocio
import com.altiplanogo.data.model.TipoNegocio
import com.altiplanogo.ui.components.ChipFiltro
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoCarga
import com.altiplanogo.ui.components.EstadoError
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.components.FormaPildora
import com.altiplanogo.ui.components.coloresTarjeta
import com.altiplanogo.util.hayConexion

/** Restaurantes, hospedajes, transporte y servicios (módulo 3). */
@Composable
fun NegociosScreen(
    onVolver: () -> Unit,
    onAbrir: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NegociosViewModel = viewModel()
) {
    val negocios by viewModel.negocios.collectAsStateWithLifecycle()
    val tipo by viewModel.tipo.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    var cargando by remember { mutableStateOf(true) }
    var sinConexion by remember { mutableStateOf(!hayConexion(contexto)) }
    LaunchedEffect(negocios) { cargando = false }

    Column(modifier = modifier.fillMaxSize().safeDrawingPadding()) {
        EncabezadoPantalla(titulo = stringResource(R.string.negocios_titulo), onVolver = onVolver)
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChipFiltro(stringResource(R.string.negocios_todos), tipo == null, onClick = { viewModel.onTipo(null) })
            TipoNegocio.entries.forEach { t ->
                ChipFiltro(t.etiqueta, tipo == t, onClick = { viewModel.onTipo(t) })
            }
        }
        if (sinConexion) {
            EstadoError(
                onReintentar = { sinConexion = !hayConexion(contexto) },
                mensaje = stringResource(R.string.estado_sin_conexion)
            )
        }
        if (cargando) {
            EstadoCarga()
        } else if (negocios.isEmpty()) {
            EstadoVacio(
                titulo = stringResource(R.string.negocios_vacio_titulo),
                mensaje = stringResource(R.string.negocios_vacio_mensaje),
                emoji = "🏪"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(negocios, key = { it.id }) { negocio ->
                    TarjetaNegocio(negocio, onClick = { onAbrir(negocio.id) })
                }
            }
        }
    }
}

@Composable
private fun TarjetaNegocio(negocio: Negocio, onClick: () -> Unit) {
    Card(onClick = onClick, colors = coloresTarjeta(), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Etiqueta(negocio.tipo.etiqueta)
                if (negocio.esMuestra) Etiqueta(stringResource(R.string.negocios_muestra))
            }
            Text(negocio.nombre, style = MaterialTheme.typography.titleMedium)
            Text(
                "${negocio.direccion} · ${negocio.horario}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun Etiqueta(texto: String) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = FormaPildora) {
        Text(
            texto,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
        )
    }
}
