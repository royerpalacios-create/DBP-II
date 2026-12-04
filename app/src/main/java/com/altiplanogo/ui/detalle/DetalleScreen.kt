package com.altiplanogo.ui.detalle

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.local.DatosLocales
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/**
 * Detalle de un atractivo. Recibe solo el id (viene de la ruta detalle/{id});
 * el ViewModel busca el atractivo y avisa si es favorito.
 */
@Composable
fun DetalleScreen(
    atractivoId: Int,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetalleViewModel = viewModel()
) {
    LaunchedEffect(atractivoId) { viewModel.cargar(atractivoId) }
    val atractivo by viewModel.atractivo.collectAsStateWithLifecycle()

    DetalleContenido(
        atractivo = atractivo,
        onVolver = onVolver,
        onFavorito = viewModel::alternarFavorito,
        modifier = modifier
    )
}

@Composable
fun DetalleContenido(
    atractivo: Atractivo?,
    onVolver: () -> Unit,
    onFavorito: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (atractivo == null) {
        Column(modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()) {
            EncabezadoPantalla(titulo = "", onVolver = onVolver)
            EstadoVacio(
                titulo = stringResource(R.string.detalle_no_encontrado),
                mensaje = ""
            )
        }
        return
    }

    val context = LocalContext.current
    var sinAppMapas by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box {
            Image(
                painter = painterResource(atractivo.imagen),
                contentDescription = atractivo.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            )
            IconButton(
                onClick = onVolver,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(8.dp)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.accion_volver)
                )
            }
        }

        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = atractivo.categoria.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = atractivo.nombre,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }
                IconButton(onClick = onFavorito) {
                    Icon(
                        imageVector = if (atractivo.esFavorito) Icons.Filled.Favorite
                        else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(
                            if (atractivo.esFavorito) R.string.favorito_quitar
                            else R.string.favorito_agregar
                        ),
                        tint = if (atractivo.esFavorito) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.detalle_acerca),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = atractivo.descripcionCompleta,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.detalle_ubicacion),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(
                    R.string.detalle_coordenadas,
                    atractivo.latitud.toString(),
                    atractivo.longitud.toString()
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
            if (sinAppMapas) {
                Text(
                    text = stringResource(R.string.detalle_sin_app_mapas),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    val uri = Uri.parse(
                        "geo:${atractivo.latitud},${atractivo.longitud}" +
                            "?q=${atractivo.latitud},${atractivo.longitud}(${Uri.encode(atractivo.nombre)})"
                    )
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    } catch (e: ActivityNotFoundException) {
                        sinAppMapas = true // plan B: se muestran las coordenadas
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Place, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.detalle_ver_mapa))
            }
        }
        Spacer(Modifier.navigationBarsPadding())
    }
}

@Preview(showSystemUi = true)
@Composable
private fun DetalleContenidoPreview() {
    AltiplanoGoTheme {
        DetalleContenido(
            atractivo = DatosLocales.atractivos.first().copy(esFavorito = true),
            onVolver = {}, onFavorito = {}
        )
    }
}
