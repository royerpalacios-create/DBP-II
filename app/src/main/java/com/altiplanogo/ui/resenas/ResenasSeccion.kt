package com.altiplanogo.ui.resenas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.Resena
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.components.CampoTexto
import com.altiplanogo.ui.components.EstadoCarga
import com.altiplanogo.ui.components.coloresTarjeta
import java.util.Locale

/**
 * Sección "Reseñas" para el Detalle de un atractivo o de un negocio.
 * [lugarId] = Lugar.atractivo(id) o Lugar.negocio(id).
 */
@Composable
fun ResenasSeccion(
    lugarId: String,
    modifier: Modifier = Modifier,
    viewModel: ResenasViewModel = viewModel(key = "resenas_$lugarId")
) {
    LaunchedEffect(lugarId) { viewModel.cargar(lugarId) }
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()

    LaunchedEffect(estado.mia) { estado.mia?.let(viewModel::rellenar) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = stringResource(R.string.resenas_titulo), style = MaterialTheme.typography.titleLarge)
        if (estado.cargando) {
            EstadoCarga()
        } else if (estado.resenas.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        R.string.resenas_promedio,
                        String.format(Locale.US, "%.1f", estado.promedio),
                        estado.resenas.size
                    ),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        // ---- Formulario: crear o editar la reseña propia ----
        Card(colors = coloresTarjeta(), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.resenas_tu_resena), style = MaterialTheme.typography.titleSmall)
                Estrellas(valor = formulario.estrellas, onElegir = viewModel::onEstrellas)
                if (formulario.errorEstrellas) {
                    Text(
                        stringResource(R.string.resenas_error_estrellas),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                CampoTexto(
                    valor = formulario.comentario,
                    onValorChange = viewModel::onComentario,
                    etiqueta = stringResource(R.string.resenas_comentario),
                    mensajeError = if (formulario.errorComentario) stringResource(R.string.resenas_error_comentario) else null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (formulario.errorServidor) {
                    Column {
                        Text(
                            stringResource(R.string.resenas_error_servidor),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = viewModel::publicar) {
                            Text(stringResource(R.string.estado_error_reintentar))
                        }
                    }
                }
                if (formulario.guardada) {
                    Text(
                        stringResource(R.string.resenas_guardada),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (formulario.enviando) {
                    CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                } else {
                    BotonDorado(
                        texto = stringResource(
                            if (estado.mia == null) R.string.resenas_publicar else R.string.resenas_actualizar
                        ),
                        onClick = viewModel::publicar,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (estado.mia != null) {
                    TextButton(onClick = viewModel::eliminar, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text(stringResource(R.string.resenas_eliminar), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // ---- Lista ----
        if (estado.resenas.isEmpty()) {
            Text(
                stringResource(R.string.resenas_vacio),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            estado.resenas.forEach { TarjetaResena(it) }
        }
    }
}

/** Cinco estrellas tocables (1 a 5). */
@Composable
fun Estrellas(valor: Int, onElegir: ((Int) -> Unit)?, tamano: Int = 32) {
    Row {
        for (n in 1..5) {
            val color = if (n <= valor) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
            val descripcion = stringResource(R.string.resenas_estrella, n)
            if (onElegir != null) {
                IconButton(onClick = { onElegir(n) }, modifier = Modifier.size((tamano + 8).dp)) {
                    Icon(Icons.Rounded.Star, contentDescription = descripcion, tint = color, modifier = Modifier.size(tamano.dp))
                }
            } else {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = color, modifier = Modifier.size(tamano.dp))
            }
        }
    }
}

@Composable
private fun TarjetaResena(resena: Resena) {
    Card(colors = coloresTarjeta(), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(resena.nombre, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Estrellas(valor = resena.calificacion, onElegir = null, tamano = 16)
            }
            Text(
                resena.comentario,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
