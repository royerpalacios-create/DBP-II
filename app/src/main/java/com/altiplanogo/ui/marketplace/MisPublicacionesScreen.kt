package com.altiplanogo.ui.marketplace

import android.widget.Toast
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.altiplanogo.data.model.EstadoPublicacion
import com.altiplanogo.data.model.Publicacion
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoCarga
import com.altiplanogo.ui.components.EstadoVacio

/** MI NEGOCIO / MIS PUBLICACIONES: crear, editar, pausar, eliminar y ver el resultado de la revisión. */
@Composable
fun MisPublicacionesScreen(
    onVolver: () -> Unit,
    onNueva: () -> Unit,
    onEditar: (String) -> Unit,
    onVer: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MisPublicacionesViewModel = viewModel()
) {
    val usuario by viewModel.usuario.collectAsStateWithLifecycle()
    val mias by viewModel.mias.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    var porEliminar by remember { mutableStateOf<Publicacion?>(null) }
    val contexto = LocalContext.current
    val textoError = stringResource(R.string.market_error_guardar)

    LaunchedEffect(error) {
        if (error) {
            Toast.makeText(contexto, textoError, Toast.LENGTH_SHORT).show()
            viewModel.limpiarError()
        }
    }

    Column(modifier.fillMaxSize().safeDrawingPadding()) {
        EncabezadoPantalla(titulo = stringResource(R.string.market_mi_negocio), onVolver = onVolver)
        if (usuario?.puedePublicar != true) {
            EstadoVacio(
                titulo = stringResource(R.string.market_solo_vendedores),
                mensaje = stringResource(R.string.market_solo_vendedores_mensaje),
                emoji = "🧑‍🌾"
            )
            return@Column
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BotonDorado(
                    texto = stringResource(R.string.market_nueva),
                    onClick = onNueva,
                    icono = Icons.Rounded.Add,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Text(
                    stringResource(R.string.market_aviso_revision),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            val lista = mias
            when {
                lista == null -> item { EstadoCarga() }
                lista.isEmpty() -> item {
                    EstadoVacio(
                        titulo = stringResource(R.string.market_sin_publicaciones),
                        mensaje = stringResource(R.string.market_sin_publicaciones_mensaje),
                        emoji = "🛍️"
                    )
                }
                else -> items(lista, key = { it.id }) { pub ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        TarjetaPublicacion(publicacion = pub, onClick = { onVer(pub.id) }, mostrarEstado = true)
                        if (pub.motivoRechazo.isNotBlank() &&
                            (pub.estado == EstadoPublicacion.REJECTED || pub.estado == EstadoPublicacion.SUSPENDED)
                        ) {
                            Text(
                                stringResource(R.string.market_motivo, pub.motivoRechazo),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                        Row {
                            if (pub.estado != EstadoPublicacion.SUSPENDED) {
                                TextButton(onClick = { onEditar(pub.id) }) {
                                    Text(
                                        stringResource(
                                            if (pub.estado == EstadoPublicacion.REJECTED) R.string.market_corregir
                                            else R.string.market_editar
                                        )
                                    )
                                }
                            }
                            if (pub.estado == EstadoPublicacion.APPROVED) {
                                TextButton(onClick = { viewModel.pausar(pub, true) }) {
                                    Text(stringResource(R.string.market_pausar))
                                }
                            }
                            if (pub.estado == EstadoPublicacion.PAUSED) {
                                TextButton(onClick = { viewModel.pausar(pub, false) }) {
                                    Text(stringResource(R.string.market_reactivar))
                                }
                            }
                            TextButton(onClick = { porEliminar = pub }) {
                                Text(stringResource(R.string.market_eliminar), color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }

    porEliminar?.let { pub ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text(stringResource(R.string.market_eliminar_titulo)) },
            text = { Text(stringResource(R.string.market_eliminar_texto, pub.titulo)) },
            confirmButton = {
                TextButton(onClick = { viewModel.eliminar(pub); porEliminar = null }) {
                    Text(stringResource(R.string.market_eliminar), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text(stringResource(R.string.market_cancelar)) } },
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    }
}
