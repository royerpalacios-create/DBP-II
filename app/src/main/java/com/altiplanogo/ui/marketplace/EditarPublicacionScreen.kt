package com.altiplanogo.ui.marketplace

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.CategoriaMarket
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.components.ChipFiltro
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.FormaPildora
import com.altiplanogo.util.Imagenes

/** Formulario para crear o corregir una publicación. Al guardar se envía a revisión. */
@Composable
fun EditarPublicacionScreen(
    publicacionId: String?,
    onVolver: () -> Unit,
    onGuardado: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditarPublicacionViewModel = viewModel()
) {
    LaunchedEffect(publicacionId) { viewModel.cargar(publicacionId) }
    val f by viewModel.formulario.collectAsStateWithLifecycle()
    val errores by viewModel.errores.collectAsStateWithLifecycle()
    val fotos by viewModel.fotos.collectAsStateWithLifecycle()
    val ocupado by viewModel.ocupado.collectAsStateWithLifecycle()
    val resultado by viewModel.resultado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    val textoEnviado = stringResource(R.string.market_enviada_revision)
    val textoError = stringResource(R.string.market_error_guardar)
    LaunchedEffect(resultado) {
        resultado?.let { ok ->
            Toast.makeText(contexto, if (ok) textoEnviado else textoError, Toast.LENGTH_LONG).show()
            viewModel.limpiarResultado()
            if (ok) onGuardado()
        }
    }

    // Selector de fotos del sistema (no pide permisos de almacenamiento).
    val elegirFotos = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(Imagenes.MAXIMO_FOTOS)
    ) { uris -> if (uris.isNotEmpty()) viewModel.agregarFotos(contexto, uris) }

    val pedirUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos -> if (permisos.values.any { it }) viewModel.usarMiUbicacion() }

    Column(modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
        EncabezadoPantalla(
            titulo = stringResource(if (publicacionId == null) R.string.market_nueva else R.string.market_editar_titulo),
            onVolver = onVolver
        )
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ---- Fotos ----
            Text(stringResource(R.string.market_fotos, fotos.size, Imagenes.MAXIMO_FOTOS), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                fotos.forEachIndexed { i, foto ->
                    Box {
                        ImagenBase64(foto, Modifier.size(96.dp).clip(RoundedCornerShape(12.dp)))
                        IconButton(onClick = { viewModel.quitarFoto(i) }, modifier = Modifier.align(Alignment.TopEnd).size(28.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.market_quitar_foto))
                        }
                    }
                }
                if (fotos.size < Imagenes.MAXIMO_FOTOS) {
                    OutlinedButton(
                        onClick = { elegirFotos.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(96.dp)
                    ) { Text("+", style = MaterialTheme.typography.headlineMedium) }
                }
            }
            if (errores.fotos) MensajeError(stringResource(R.string.market_error_fotos))

            // ---- Datos ----
            Campo(f.titulo, { v -> viewModel.actualizar { it.copy(titulo = v.take(80)) } }, stringResource(R.string.market_campo_titulo), errores.titulo, stringResource(R.string.market_error_titulo))
            Campo(f.descripcion, { v -> viewModel.actualizar { it.copy(descripcion = v.take(2000)) } }, stringResource(R.string.market_campo_descripcion), errores.descripcion, stringResource(R.string.market_error_descripcion), lineas = 4)

            Text(stringResource(R.string.market_campo_categoria), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                CategoriaMarket.entries.forEach { cat ->
                    ChipFiltro(cat.etiqueta, f.categoria == cat, { viewModel.actualizar { it.copy(categoria = cat) } })
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.market_precio_consultar), modifier = Modifier.weight(1f))
                Switch(checked = f.precioAConsultar, onCheckedChange = { v -> viewModel.actualizar { it.copy(precioAConsultar = v) } })
            }
            if (!f.precioAConsultar) {
                Campo(f.precio, { v -> viewModel.actualizar { it.copy(precio = v) } }, stringResource(R.string.market_campo_precio), errores.precio, stringResource(R.string.market_error_precio), teclado = KeyboardType.Decimal)
            }
            Campo(f.whatsapp, { v -> viewModel.actualizar { it.copy(whatsapp = v) } }, stringResource(R.string.market_campo_whatsapp), errores.whatsapp, stringResource(R.string.market_error_whatsapp), teclado = KeyboardType.Phone)
            Campo(f.servicios, { v -> viewModel.actualizar { it.copy(servicios = v.take(300)) } }, stringResource(R.string.market_campo_servicios), false, "")

            // ---- Local físico: va al mapa ----
            if (f.categoria.esEstablecimiento) {
                Text(stringResource(R.string.market_local_titulo), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.market_local_ayuda), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Campo(f.direccion, { v -> viewModel.actualizar { it.copy(direccion = v.take(150)) } }, stringResource(R.string.market_direccion), false, "")
                Campo(f.horario, { v -> viewModel.actualizar { it.copy(horario = v.take(100)) } }, stringResource(R.string.market_horario), false, "")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Campo(f.latitud, { v -> viewModel.actualizar { it.copy(latitud = v) } }, stringResource(R.string.market_latitud), errores.ubicacion, "", Modifier.weight(1f), teclado = KeyboardType.Text)
                    Campo(f.longitud, { v -> viewModel.actualizar { it.copy(longitud = v) } }, stringResource(R.string.market_longitud), errores.ubicacion, "", Modifier.weight(1f), teclado = KeyboardType.Text)
                }
                if (errores.ubicacion) MensajeError(stringResource(R.string.market_error_ubicacion))
                OutlinedButton(
                    onClick = {
                        if (viewModel.tienePermisoUbicacion()) viewModel.usarMiUbicacion()
                        else pedirUbicacion.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    },
                    shape = FormaPildora,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(stringResource(R.string.market_usar_ubicacion)) }
            }

            Text(stringResource(R.string.market_aviso_revision), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (ocupado) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                BotonDorado(
                    texto = stringResource(R.string.market_enviar_revision),
                    onClick = { viewModel.guardar(contexto) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Campo(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    conError: Boolean,
    mensajeError: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    lineas: Int = 1,
    teclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = conError,
        supportingText = if (conError && mensajeError.isNotBlank()) { { Text(mensajeError) } } else null,
        minLines = lineas,
        singleLine = lineas == 1,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = modifier
    )
}

@Composable
private fun MensajeError(texto: String) {
    Text(texto, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
}
