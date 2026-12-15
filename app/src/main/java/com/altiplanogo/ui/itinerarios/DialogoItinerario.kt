package com.altiplanogo.ui.itinerarios

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.Parada
import com.altiplanogo.ui.components.CampoTexto
import com.altiplanogo.ui.components.coloresTarjeta

/** Diálogo para crear o editar un itinerario (nombre y fecha). */
@Composable
fun DialogoFormularioItinerario(
    formulario: FormularioItinerario,
    titulo: String,
    textoConfirmar: String,
    onNombre: (String) -> Unit,
    onFecha: (String) -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = {
            Column {
                CampoTexto(
                    valor = formulario.nombre,
                    onValorChange = onNombre,
                    etiqueta = stringResource(R.string.itinerarios_nombre),
                    mensajeError = if (formulario.errorNombre) stringResource(R.string.itinerarios_error_nombre) else null,
                    modifier = Modifier.fillMaxWidth()
                )
                CampoTexto(
                    valor = formulario.fecha,
                    onValorChange = onFecha,
                    etiqueta = stringResource(R.string.itinerarios_fecha),
                    tipoTeclado = KeyboardType.Number,
                    mensajeError = if (formulario.errorFecha) stringResource(R.string.itinerarios_error_fecha) else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = { TextButton(onClick = onConfirmar) { Text(textoConfirmar) } },
        dismissButton = { TextButton(onClick = onCancelar) { Text(stringResource(R.string.itinerarios_cancelar)) } },
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    )
}

/**
 * "Añadir a un itinerario": lista los itinerarios del usuario y añade la parada al elegido.
 * También permite crear uno nuevo con esa parada.
 */
@Composable
fun DialogoAgregarAItinerario(
    parada: Parada,
    onCerrar: () -> Unit,
    viewModel: ItinerariosViewModel = viewModel()
) {
    val itinerarios by viewModel.itinerarios.collectAsStateWithLifecycle()
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val avisar: (String) -> Unit = { nombre ->
        Toast.makeText(contexto, contexto.getString(R.string.itinerarios_agregado, nombre), Toast.LENGTH_SHORT).show()
        onCerrar()
    }

    if (formulario.visible) {
        DialogoFormularioItinerario(
            formulario = formulario,
            titulo = stringResource(R.string.itinerarios_nuevo),
            textoConfirmar = stringResource(R.string.itinerarios_crear),
            onNombre = viewModel::onNombre,
            onFecha = viewModel::onFecha,
            onConfirmar = { viewModel.crear(parada, avisar) },
            onCancelar = viewModel::cerrarFormulario
        )
        return
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(stringResource(R.string.itinerarios_elegir)) },
        text = {
            Column {
                itinerarios.forEach { itinerario ->
                    Card(
                        onClick = { viewModel.agregarParada(itinerario, parada, avisar) },
                        colors = coloresTarjeta(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(itinerario.nombre, style = MaterialTheme.typography.titleSmall)
                            Text(
                                itinerario.fecha,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                TextButton(onClick = viewModel::abrirNuevo) {
                    Text("+ " + stringResource(R.string.itinerarios_nuevo))
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text(stringResource(R.string.itinerarios_cancelar)) } },
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    )
}
