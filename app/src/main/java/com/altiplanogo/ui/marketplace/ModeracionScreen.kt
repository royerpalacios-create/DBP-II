package com.altiplanogo.ui.marketplace

import android.widget.Toast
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.ui.components.ChipFiltro
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.components.coloresTarjeta

/** Moderación: pendientes, publicadas (para suspender), vendedores (verificar) y moderadores (solo admin). */
@Composable
fun ModeracionScreen(
    onVolver: () -> Unit,
    onAbrir: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ModeracionViewModel = viewModel()
) {
    val usuario by viewModel.usuario.collectAsStateWithLifecycle()
    val pestana by viewModel.pestana.collectAsStateWithLifecycle()
    val pendientes by viewModel.pendientes.collectAsStateWithLifecycle()
    val publicadas by viewModel.publicadas.collectAsStateWithLifecycle()
    val usuarios by viewModel.usuarios.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val textoError = stringResource(R.string.market_error_guardar)
    LaunchedEffect(error) {
        if (error) {
            Toast.makeText(contexto, textoError, Toast.LENGTH_SHORT).show()
            viewModel.limpiarError()
        }
    }

    Column(modifier.fillMaxSize().safeDrawingPadding()) {
        EncabezadoPantalla(titulo = stringResource(R.string.market_moderacion), onVolver = onVolver)
        if (usuario?.esModerador != true) {
            EstadoVacio(
                titulo = stringResource(R.string.market_sin_permiso),
                mensaje = stringResource(R.string.market_sin_permiso_mensaje),
                emoji = "🔒"
            )
            return@Column
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            ChipFiltro(stringResource(R.string.market_pendientes, pendientes.size), pestana == PestanaModeracion.PENDIENTES, { viewModel.onPestana(PestanaModeracion.PENDIENTES) })
            ChipFiltro(stringResource(R.string.market_publicadas), pestana == PestanaModeracion.PUBLICADAS, { viewModel.onPestana(PestanaModeracion.PUBLICADAS) })
            ChipFiltro(stringResource(R.string.market_vendedores), pestana == PestanaModeracion.VENDEDORES, { viewModel.onPestana(PestanaModeracion.VENDEDORES) })
            if (usuario?.esAdmin == true) {
                ChipFiltro(stringResource(R.string.market_moderadores), pestana == PestanaModeracion.MODERADORES, { viewModel.onPestana(PestanaModeracion.MODERADORES) })
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (pestana) {
                PestanaModeracion.PENDIENTES -> {
                    if (pendientes.isEmpty()) item {
                        EstadoVacio(stringResource(R.string.market_nada_pendiente), stringResource(R.string.market_nada_pendiente_mensaje), emoji = "✅")
                    }
                    items(pendientes, key = { it.id }) { pub ->
                        TarjetaPublicacion(pub, onClick = { onAbrir(pub.id) }, mostrarEstado = true)
                    }
                }
                PestanaModeracion.PUBLICADAS -> items(publicadas, key = { it.id }) { pub ->
                    TarjetaPublicacion(pub, onClick = { onAbrir(pub.id) }, mostrarEstado = true)
                }
                PestanaModeracion.VENDEDORES -> {
                    val comerciales = usuarios.filter { it.rol in Usuario.ROLES_COMERCIALES }
                    if (comerciales.isEmpty()) item {
                        EstadoVacio(stringResource(R.string.market_sin_vendedores), stringResource(R.string.market_sin_vendedores_mensaje), emoji = "🧑‍🌾")
                    }
                    items(comerciales, key = { it.uid }) { u ->
                        FilaUsuario(u, etiquetaSwitch = stringResource(R.string.market_verificado_switch), activo = u.verificado) {
                            viewModel.verificar(u, it)
                        }
                    }
                }
                PestanaModeracion.MODERADORES -> {
                    // El admin principal no aparece: ese rol solo se cambia desde la consola de Firebase.
                    items(usuarios.filter { !it.esAdmin }, key = { it.uid }) { u ->
                        FilaUsuario(u, etiquetaSwitch = stringResource(R.string.market_es_moderador), activo = u.rol == Usuario.ROL_MODERADOR) {
                            viewModel.moderador(u, it)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaUsuario(usuario: Usuario, etiquetaSwitch: String, activo: Boolean, onCambio: (Boolean) -> Unit) {
    Card(colors = coloresTarjeta(), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(usuario.nombre, style = MaterialTheme.typography.titleSmall)
                Text(usuario.correo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(stringResource(R.string.perfil_rol, usuario.rol), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Switch(checked = activo, onCheckedChange = onCambio)
                Text(etiquetaSwitch, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
