package com.altiplanogo.ui.itinerarios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.Itinerario
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoCarga
import com.altiplanogo.ui.components.EstadoError
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.components.coloresTarjeta

/** Mis itinerarios: lista ordenada por fecha y botón para crear uno nuevo. */
@Composable
fun ItinerariosScreen(
    onVolver: () -> Unit,
    onAbrir: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ItinerariosViewModel = viewModel()
) {
    val itinerarios by viewModel.itinerarios.collectAsStateWithLifecycle()
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    var cargando by remember { mutableStateOf(true) }
    LaunchedEffect(itinerarios) { cargando = false }

    Column(modifier = modifier.fillMaxSize().safeDrawingPadding()) {
        EncabezadoPantalla(titulo = stringResource(R.string.itinerarios_titulo), onVolver = onVolver)
        BotonDorado(
            texto = stringResource(R.string.itinerarios_nuevo),
            icono = Icons.Rounded.Add,
            onClick = viewModel::abrirNuevo,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
        if (cargando) {
            EstadoCarga()
        } else if (error && itinerarios.isEmpty()) {
            EstadoError(onReintentar = viewModel::limpiarError)
        } else if (itinerarios.isEmpty()) {
            EstadoVacio(
                titulo = stringResource(R.string.itinerarios_vacio_titulo),
                mensaje = stringResource(R.string.itinerarios_vacio_mensaje),
                emoji = "🗺️"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(itinerarios, key = { it.id }) { itinerario ->
                    TarjetaItinerario(itinerario, onClick = { onAbrir(itinerario.id) })
                }
            }
        }
    }

    if (formulario.visible) {
        DialogoFormularioItinerario(
            formulario = formulario,
            titulo = stringResource(R.string.itinerarios_nuevo),
            textoConfirmar = stringResource(R.string.itinerarios_crear),
            onNombre = viewModel::onNombre,
            onFecha = viewModel::onFecha,
            onConfirmar = { viewModel.crear() },
            onCancelar = viewModel::cerrarFormulario
        )
    }
}

@Composable
private fun TarjetaItinerario(itinerario: Itinerario, onClick: () -> Unit) {
    Card(onClick = onClick, colors = coloresTarjeta(), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(itinerario.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${itinerario.fecha} · " + stringResource(R.string.itinerarios_paradas, itinerario.paradas.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
