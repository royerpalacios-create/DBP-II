package com.altiplanogo.ui.itinerarios

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.Parada
import com.altiplanogo.ui.components.EncabezadoPantalla
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.OutlinedButton
import com.altiplanogo.ui.components.EstadoError
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.components.coloresTarjeta

/** Un itinerario con sus paradas en orden. Se pueden subir, bajar y quitar. */
@Composable
fun ItinerarioDetalleScreen(
    itinerarioId: String,
    onVolver: () -> Unit,
    onAbrirParada: (Parada) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ItinerarioDetalleViewModel = viewModel()
) {
    LaunchedEffect(itinerarioId) { viewModel.cargar(itinerarioId) }
    val itinerario by viewModel.itinerario.collectAsStateWithLifecycle()
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val rutaOptima by viewModel.rutaOptima.collectAsStateWithLifecycle()
    var confirmarBorrado by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier
        .fillMaxSize()
        .safeDrawingPadding()) {
        EncabezadoPantalla(titulo = itinerario?.nombre.orEmpty(), onVolver = onVolver)
        val actual = itinerario
        if (error) {
            EstadoError(onReintentar = viewModel::limpiarError)
            return@Column
        }
        if (actual == null) {
            EstadoVacio(
                titulo = stringResource(R.string.itinerarios_no_encontrado),
                mensaje = ""
            )
            return@Column
        }

        Row(
            Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${actual.fecha} · " + stringResource(
                    R.string.itinerarios_paradas,
                    actual.paradas.size
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = viewModel::abrirEdicion) {
                Icon(
                    Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.itinerarios_editar)
                )
            }
            IconButton(onClick = { confirmarBorrado = true }) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = stringResource(R.string.itinerarios_eliminar),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

        // Ruta óptima: ordena las paradas por el camino más rápido (OSRM)
        if (actual.paradas.size >= 2) {
            if (rutaOptima.visible) {
                TarjetaRutaOptima(
                    estado = rutaOptima,
                    onAplicar = viewModel::aplicarOrdenSugerido,
                    onCerrar = viewModel::cerrarRutaOptima,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else {
                OutlinedButton(
                    onClick = viewModel::calcularRutaOptima,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Icon(Icons.Rounded.Place, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.ruta_optima))
                }
            }
        }

        if (actual.paradas.isEmpty()) {
            Text(
                stringResource(R.string.itinerarios_sin_paradas),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(
                    actual.paradas,
                    key = { _, p -> "${p.tipo}_${p.id}" }) { indice, parada ->
                    FilaParada(
                        numero = indice + 1,
                        parada = parada,
                        puedeSubir = indice > 0,
                        puedeBajar = indice < actual.paradas.lastIndex,
                        onAbrir = { onAbrirParada(parada) },
                        onSubir = { viewModel.mover(indice, -1) },
                        onBajar = { viewModel.mover(indice, +1) },
                        onQuitar = { viewModel.quitar(indice) }
                    )
                }
            }
        }
    }

    if (formulario.visible) {
        DialogoFormularioItinerario(
            formulario = formulario,
            titulo = stringResource(R.string.itinerarios_editar),
            textoConfirmar = stringResource(R.string.itinerarios_guardar),
            onNombre = viewModel::onNombre,
            onFecha = viewModel::onFecha,
            onConfirmar = viewModel::guardarEdicion,
            onCancelar = viewModel::cerrarFormulario
        )
    }

    if (confirmarBorrado) {
        AlertDialog(
            onDismissRequest = { confirmarBorrado = false },
            title = { Text(stringResource(R.string.itinerarios_eliminar)) },
            text = { Text(stringResource(R.string.itinerarios_eliminar_confirmar)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmarBorrado = false
                    viewModel.eliminar(alTerminar = onVolver)
                }) {
                    Text(
                        stringResource(R.string.itinerarios_eliminar_si),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarBorrado = false }) {
                    Text(stringResource(R.string.itinerarios_cancelar))
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    }
}

@Composable
private fun FilaParada(
    numero: Int,
    parada: Parada,
    puedeSubir: Boolean,
    puedeBajar: Boolean,
    onAbrir: () -> Unit,
    onSubir: () -> Unit,
    onBajar: () -> Unit,
    onQuitar: () -> Unit
) {
    Card(onClick = onAbrir, colors = coloresTarjeta(), modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("$numero", color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(Modifier.width(12.dp))
            Text(
                parada.nombre,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onSubir, enabled = puedeSubir) {
                Icon(
                    Icons.Rounded.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.itinerarios_subir)
                )
            }
            IconButton(onClick = onBajar, enabled = puedeBajar) {
                Icon(
                    Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.itinerarios_bajar)
                )
            }
            IconButton(onClick = onQuitar) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.itinerarios_quitar)
                )
            }
        }
    }
}
