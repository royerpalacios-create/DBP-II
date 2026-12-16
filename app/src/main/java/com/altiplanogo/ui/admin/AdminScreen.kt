package com.altiplanogo.ui.admin

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.Negocio
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.components.ChipFiltro
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.coloresTarjeta
import com.altiplanogo.ui.resenas.Estrellas

/** Panel de administración: datos de demostración, roles y moderación de reseñas (módulo 8). */
@Composable
fun AdminScreen(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminViewModel = viewModel()
) {
    val usuarios by viewModel.usuarios.collectAsStateWithLifecycle()
    val recientes by viewModel.recientes.collectAsStateWithLifecycle()
    val negocios by viewModel.negocios.collectAsStateWithLifecycle()
    val cargando by viewModel.cargando.collectAsStateWithLifecycle()
    val aviso by viewModel.aviso.collectAsStateWithLifecycle()
    var asignandoA by rememberSaveable { mutableStateOf<String?>(null) } // uid del responsable
    val contexto = LocalContext.current

    LaunchedEffect(aviso) {
        val texto = when (val a = aviso) {
            is AvisoAdmin.DatosCargados -> contexto.getString(R.string.admin_datos_ok, a.total)
            AvisoAdmin.NegocioAsignado -> contexto.getString(R.string.admin_asignado)
            AvisoAdmin.Error -> contexto.getString(R.string.admin_error)
            null -> return@LaunchedEffect
        }
        Toast.makeText(contexto, texto, Toast.LENGTH_LONG).show()
        viewModel.limpiarAviso()
    }

    Column(modifier = modifier.fillMaxSize().safeDrawingPadding()) {
        EncabezadoPantalla(titulo = stringResource(R.string.admin_titulo), onVolver = onVolver)
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ---- Datos de demostración ----
            Seccion(stringResource(R.string.admin_datos_titulo)) {
                Text(
                    stringResource(R.string.admin_datos_texto),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (cargando) {
                    CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                } else {
                    BotonDorado(
                        texto = stringResource(R.string.admin_datos_boton),
                        icono = Icons.Rounded.Refresh,
                        onClick = viewModel::cargarDatos,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // ---- Usuarios y roles ----
            Seccion(stringResource(R.string.admin_usuarios_titulo)) {
                usuarios.forEach { usuario ->
                    FilaUsuario(
                        usuario = usuario,
                        negocios = negocios.filter { it.responsableUid == usuario.uid },
                        onRol = { rol -> viewModel.cambiarRol(usuario.uid, rol) },
                        onAsignar = { asignandoA = usuario.uid }
                    )
                }
            }

            // ---- Moderación de reseñas ----
            Seccion(stringResource(R.string.admin_resenas_titulo)) {
                if (recientes.isEmpty()) {
                    Text(stringResource(R.string.admin_resenas_vacio), style = MaterialTheme.typography.bodyMedium)
                }
                recientes.forEach { resena ->
                    Card(colors = coloresTarjeta(), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${resena.nombre} · ${resena.lugarId}", style = MaterialTheme.typography.labelMedium)
                                Estrellas(valor = resena.calificacion, onElegir = null, tamano = 14)
                                Text(resena.comentario, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { viewModel.eliminarResena(resena) }) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = stringResource(R.string.admin_eliminar_resena),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    asignandoA?.let { uid ->
        DialogoAsignarNegocio(
            negocios = negocios,
            onElegir = { negocio ->
                viewModel.asignarNegocio(negocio.id, uid)
                asignandoA = null
            },
            onCerrar = { asignandoA = null }
        )
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(titulo, style = MaterialTheme.typography.titleLarge)
        contenido()
    }
}

@Composable
private fun FilaUsuario(
    usuario: Usuario,
    negocios: List<Negocio>,
    onRol: (String) -> Unit,
    onAsignar: () -> Unit
) {
    Card(colors = coloresTarjeta(), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(usuario.nombre, style = MaterialTheme.typography.titleSmall)
            Text(usuario.correo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // El rol "admin" no se da desde la app: solo desde la consola de Firebase (entorno confiable).
                if (usuario.rol == Usuario.ROL_ADMIN) {
                    ChipFiltro(stringResource(R.string.rol_admin), true, {})
                } else {
                    ChipFiltro(stringResource(R.string.rol_usuario), usuario.rol == Usuario.ROL_USUARIO, { onRol(Usuario.ROL_USUARIO) })
                    ChipFiltro(stringResource(R.string.rol_vendedor), usuario.rol == Usuario.ROL_VENDEDOR, { onRol(Usuario.ROL_VENDEDOR) })
                    ChipFiltro(stringResource(R.string.rol_empresa), usuario.rol == Usuario.ROL_EMPRESA, { onRol(Usuario.ROL_EMPRESA) })
                    ChipFiltro(stringResource(R.string.rol_responsable), usuario.rol == Usuario.ROL_RESPONSABLE, { onRol(Usuario.ROL_RESPONSABLE) })
                    ChipFiltro(stringResource(R.string.rol_moderador), usuario.rol == Usuario.ROL_MODERADOR, { onRol(Usuario.ROL_MODERADOR) })
                }
            }
            if (usuario.rol == Usuario.ROL_RESPONSABLE) {
                negocios.forEach {
                    Text("• ${it.nombre}", style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = onAsignar) { Text(stringResource(R.string.admin_asignar_negocio)) }
            }
        }
    }
}

@Composable
private fun DialogoAsignarNegocio(negocios: List<Negocio>, onElegir: (Negocio) -> Unit, onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(stringResource(R.string.admin_asignar_negocio)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                negocios.forEach { negocio ->
                    TextButton(onClick = { onElegir(negocio) }, modifier = Modifier.fillMaxWidth()) {
                        Text(negocio.nombre, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text(stringResource(R.string.itinerarios_cancelar)) } },
        containerColor = MaterialTheme.colorScheme.surfaceContainer
    )
}
