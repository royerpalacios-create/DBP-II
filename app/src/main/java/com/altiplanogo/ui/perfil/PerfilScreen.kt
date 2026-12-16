package com.altiplanogo.ui.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.Usuario
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.DateRange
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.coloresTarjeta
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/** Pantalla 08 de Stitch: nombre y correo del usuario con sesión y su número real de favoritos. */
@Composable
fun PerfilScreen(
    onFavoritos: () -> Unit,
    onItinerarios: () -> Unit,
    onNegocios: () -> Unit,
    onAdmin: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    onMarketplace: () -> Unit = {},
    onMiNegocio: () -> Unit = {},
    onModeracion: () -> Unit = {},
    viewModel: PerfilViewModel = viewModel()
) {
    val favoritos by viewModel.cantidadFavoritos.collectAsStateWithLifecycle()
    val usuario by viewModel.usuario.collectAsStateWithLifecycle()

    PerfilContenido(
        nombre = usuario?.nombre.orEmpty(),
        correo = usuario?.correo.orEmpty(),
        rol = usuario?.rol ?: Usuario.ROL_USUARIO,
        cantidadFavoritos = favoritos,
        onFavoritos = onFavoritos,
        onItinerarios = onItinerarios,
        onNegocios = onNegocios,
        onAdmin = onAdmin,
        onMarketplace = onMarketplace,
        onMiNegocio = onMiNegocio,
        onModeracion = onModeracion,
        onCerrarSesion = {
            viewModel.cerrarSesion()
            onCerrarSesion()
        },
        modifier = modifier
    )
}

@Composable
fun PerfilContenido(
    nombre: String,
    correo: String,
    cantidadFavoritos: Int,
    onFavoritos: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    rol: String = Usuario.ROL_USUARIO,
    onItinerarios: () -> Unit = {},
    onNegocios: () -> Unit = {},
    onAdmin: () -> Unit = {},
    onMarketplace: () -> Unit = {},
    onMiNegocio: () -> Unit = {},
    onModeracion: () -> Unit = {}
) {
    // rememberSaveable: el diálogo no se cierra al girar el teléfono
    var mostrarAcercaDe by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoPantalla(titulo = stringResource(R.string.perfil_titulo))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = nombre.take(1).uppercase(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(text = nombre, style = MaterialTheme.typography.titleLarge)
            Text(
                text = correo,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.perfil_rol, rol),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = pluralStringResource(
                    R.plurals.perfil_contador_favoritos,
                    cantidadFavoritos,
                    cantidadFavoritos
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Card(colors = coloresTarjeta(), modifier = Modifier.padding(horizontal = 16.dp)) {
            FilaMenu(Icons.Rounded.Favorite, stringResource(R.string.perfil_menu_favoritos), onFavoritos)
            FilaMenu(Icons.Rounded.DateRange, stringResource(R.string.perfil_menu_itinerarios), onItinerarios)
            FilaMenu(Icons.Rounded.Home, stringResource(R.string.perfil_menu_negocios), onNegocios)
            FilaMenu(Icons.Rounded.ShoppingCart, stringResource(R.string.market_titulo), onMarketplace)
            if (rol in Usuario.ROLES_COMERCIALES || rol == Usuario.ROL_ADMIN) {
                FilaMenu(Icons.Rounded.Edit, stringResource(R.string.market_mi_negocio), onMiNegocio)
            }
            if (rol == Usuario.ROL_MODERADOR || rol == Usuario.ROL_ADMIN) {
                FilaMenu(Icons.Rounded.CheckCircle, stringResource(R.string.market_moderacion), onModeracion)
            }
            if (rol == Usuario.ROL_ADMIN) {
                FilaMenu(Icons.Rounded.Settings, stringResource(R.string.perfil_menu_admin), onAdmin)
            }
            FilaMenu(
                icono = Icons.Rounded.Info,
                texto = stringResource(R.string.perfil_menu_acerca),
                onClick = { mostrarAcercaDe = true }
            )
            FilaMenu(
                icono = Icons.AutoMirrored.Rounded.ExitToApp,
                texto = stringResource(R.string.perfil_cerrar_sesion),
                onClick = onCerrarSesion,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(Modifier.height(16.dp))
    }

    // Diálogo "Acerca de": versión y créditos de fotos y mapa (las licencias piden dar crédito)
    if (mostrarAcercaDe) {
        AlertDialog(
            onDismissRequest = { mostrarAcercaDe = false },
            title = { Text(stringResource(R.string.acerca_titulo)) },
            text = { Text(stringResource(R.string.acerca_texto)) },
            confirmButton = {
                TextButton(onClick = { mostrarAcercaDe = false }) {
                    Text(stringResource(R.string.acerca_cerrar))
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    }
}

@Composable
private fun FilaMenu(
    icono: ImageVector,
    texto: String,
    onClick: () -> Unit,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icono, contentDescription = null, tint = color)
            Spacer(Modifier.width(16.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyLarge,
                color = color,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun PerfilPreview() {
    AltiplanoGoTheme {
        PerfilContenido("Viajero del Altiplano", "viajero@altiplanogo.pe", 3, {}, {})
    }
}
