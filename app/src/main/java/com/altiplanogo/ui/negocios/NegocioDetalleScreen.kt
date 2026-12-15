package com.altiplanogo.ui.negocios

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.Lugar
import com.altiplanogo.data.model.Negocio
import com.altiplanogo.data.model.Parada
import com.altiplanogo.ui.components.CampoTexto
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.itinerarios.DialogoAgregarAItinerario
import com.altiplanogo.ui.resenas.ResenasSeccion

/** Ficha de un negocio: datos de contacto, añadir al itinerario, editar (si corresponde) y reseñas. */
@Composable
fun NegocioDetalleScreen(
    negocioId: String,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NegocioDetalleViewModel = viewModel()
) {
    LaunchedEffect(negocioId) { viewModel.cargar(negocioId) }
    val negocio by viewModel.negocio.collectAsStateWithLifecycle()
    val puedeEditar by viewModel.puedeEditar.collectAsStateWithLifecycle()
    val resultado by viewModel.resultado.collectAsStateWithLifecycle()
    var editando by rememberSaveable { mutableStateOf(false) }
    var agregando by rememberSaveable { mutableStateOf(false) }
    val contexto = LocalContext.current

    LaunchedEffect(resultado) {
        val ok = resultado ?: return@LaunchedEffect
        Toast.makeText(
            contexto,
            contexto.getString(if (ok) R.string.negocios_guardado else R.string.negocios_error),
            Toast.LENGTH_SHORT
        ).show()
        viewModel.limpiarResultado()
    }

    Column(modifier = modifier.fillMaxSize().safeDrawingPadding()) {
        EncabezadoPantalla(titulo = negocio?.nombre.orEmpty(), onVolver = onVolver)
        val actual = negocio
        if (actual == null) {
            EstadoVacio(titulo = stringResource(R.string.negocios_no_encontrado), mensaje = "")
            return@Column
        }
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Etiqueta(actual.tipo.etiqueta)
                if (actual.esMuestra) Etiqueta(stringResource(R.string.negocios_muestra))
            }
            Text(actual.descripcion, style = MaterialTheme.typography.bodyLarge)
            Dato(Icons.Rounded.Place, stringResource(R.string.negocios_direccion), actual.direccion)
            Dato(Icons.Rounded.DateRange, stringResource(R.string.negocios_horario), actual.horario)
            Dato(Icons.Rounded.Phone, stringResource(R.string.negocios_telefono), actual.telefono)

            OutlinedButton(onClick = { agregando = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.itinerarios_agregar))
            }
            if (puedeEditar) {
                OutlinedButton(onClick = { editando = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.negocios_editar))
                }
            }

            ResenasSeccion(lugarId = Lugar.negocio(actual.id))
            Spacer(Modifier.padding(8.dp))
        }

        if (agregando) {
            DialogoAgregarAItinerario(
                parada = Parada(Lugar.TIPO_NEGOCIO, actual.id, actual.nombre),
                onCerrar = { agregando = false }
            )
        }
        if (editando) {
            DialogoEditarNegocio(
                negocio = actual,
                onGuardar = { viewModel.guardar(it); editando = false },
                onCancelar = { editando = false }
            )
        }
    }
}

@Composable
private fun Dato(icono: ImageVector, etiqueta: String, valor: String) {
    if (valor.isBlank()) return
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(valor, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun DialogoEditarNegocio(negocio: Negocio, onGuardar: (Negocio) -> Unit, onCancelar: () -> Unit) {
    var descripcion by remember { mutableStateOf(negocio.descripcion) }
    var direccion by remember { mutableStateOf(negocio.direccion) }
    var horario by remember { mutableStateOf(negocio.horario) }
    var telefono by remember { mutableStateOf(negocio.telefono) }
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(stringResource(R.string.negocios_editar)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                CampoTexto(descripcion, { descripcion = it }, stringResource(R.string.negocios_descripcion), Modifier.fillMaxWidth())
                CampoTexto(direccion, { direccion = it }, stringResource(R.string.negocios_direccion), Modifier.fillMaxWidth())
                CampoTexto(horario, { horario = it }, stringResource(R.string.negocios_horario), Modifier.fillMaxWidth())
                CampoTexto(telefono, { telefono = it }, stringResource(R.string.negocios_telefono), Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onGuardar(
                    negocio.copy(
                        descripcion = descripcion.trim(),
                        direccion = direccion.trim(),
                        horario = horario.trim(),
                        telefono = telefono.trim()
                    )
                )
            }) { Text(stringResource(R.string.itinerarios_guardar)) }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text(stringResource(R.string.itinerarios_cancelar)) } },
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    )
}
