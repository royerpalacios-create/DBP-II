package com.altiplanogo.ui.detalle

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.ui.components.coloresTarjeta
import com.altiplanogo.data.local.DatosLocales
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.components.Calificacion
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.EstadoVacio
import com.altiplanogo.ui.components.FavoritoBoton
import com.altiplanogo.ui.theme.AltiplanoGoTheme
import com.altiplanogo.ui.components.FormaPildora
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.altiplanogo.data.model.Lugar
import com.altiplanogo.data.model.Parada
import com.altiplanogo.ui.itinerarios.DialogoAgregarAItinerario
import com.altiplanogo.ui.resenas.ResenasSeccion
import java.util.Locale

/**
 * Pantalla 05 de Stitch. Recibe solo el id (viene de la ruta detalle/{id}); el ViewModel busca
 * el atractivo, sabe si es favorito y calcula los lugares cercanos.
 */
@Composable
fun DetalleScreen(
    atractivoId: Int,
    onVolver: () -> Unit,
    onAbrirDetalle: (Int) -> Unit,
    onVerEnMapa: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetalleViewModel = viewModel(),
    cercanosViewModel: CercanosViewModel = viewModel()
) {
    LaunchedEffect(atractivoId) {
        viewModel.cargar(atractivoId)
        cercanosViewModel.cargar(atractivoId)
    }
    val atractivo by viewModel.atractivo.collectAsStateWithLifecycle()
    val cercanos by cercanosViewModel.cercanos.collectAsStateWithLifecycle()
    var agregando by rememberSaveable { mutableStateOf(false) }

    DetalleContenido(
        atractivo = atractivo,
        cercanos = cercanos,
        onVolver = onVolver,
        onFavorito = viewModel::alternarFavorito,
        onAbrirDetalle = onAbrirDetalle,
        onVerEnMapa = onVerEnMapa,
        modifier = modifier,
        // Firebase: añadir al itinerario y reseñas del atractivo.
        extra = { actual ->
            OutlinedButton(onClick = { agregando = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.itinerarios_agregar))
            }
            ResenasSeccion(lugarId = Lugar.atractivo(actual.id))
        }
    )

    val actual = atractivo
    if (agregando && actual != null) {
        DialogoAgregarAItinerario(
            parada = Parada(Lugar.TIPO_ATRACTIVO, actual.id.toString(), actual.nombre),
            onCerrar = { agregando = false }
        )
    }
}

@Composable
fun DetalleContenido(
    atractivo: Atractivo?,
    cercanos: List<Atractivo>,
    onVolver: () -> Unit,
    onFavorito: () -> Unit,
    onAbrirDetalle: (Int) -> Unit,
    onVerEnMapa: (Int) -> Unit,
    modifier: Modifier = Modifier,
    extra: @Composable (Atractivo) -> Unit = {}
) {
    if (atractivo == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            EncabezadoPantalla(titulo = "", onVolver = onVolver)
            EstadoVacio(
                titulo = stringResource(R.string.detalle_no_encontrado),
                mensaje = ""
            )
        }
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // ---- Foto grande con botones atrás y favorito ----
            Box {
                Image(
                    painter = painterResource(atractivo.imagen),
                    contentDescription = atractivo.nombre,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                )
                IconButton(
                    onClick = onVolver,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(8.dp)
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.accion_volver)
                    )
                }
                FavoritoBoton(
                    esFavorito = atractivo.esFavorito,
                    onClick = onFavorito,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(8.dp)
                )
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // ---- Nombre y categoría ----
                Column {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = FormaPildora
                    ) {
                        Text(
                            text = atractivo.categoria.etiqueta,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = atractivo.nombre,
                        style = MaterialTheme.typography.headlineMedium
                    )
                }

                // ---- Datos rápidos ----
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DatoRapido("⏱️", stringResource(R.string.detalle_duracion), atractivo.duracion, Modifier.weight(1f))
                    DatoRapido(
                        "⛰️", stringResource(R.string.detalle_altitud),
                        if (atractivo.altitud > 0) "${atractivo.altitud} m" else "",
                        Modifier.weight(1f)
                    )
                    DatoRapido(
                        "⭐", stringResource(R.string.detalle_calificacion),
                        if (atractivo.calificacion > 0) String.format(Locale.US, "%.1f", atractivo.calificacion) else "",
                        Modifier.weight(1f)
                    )
                }

                // ---- Sobre este lugar ----
                Seccion(stringResource(R.string.detalle_acerca)) {
                    Text(
                        text = atractivo.descripcionCompleta,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // ---- Galería ----
                if (atractivo.galeria.isNotEmpty()) {
                    Seccion(stringResource(R.string.detalle_galeria)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            itemsIndexed(atractivo.galeria) { _, foto ->
                                Image(
                                    painter = painterResource(foto),
                                    contentDescription = atractivo.nombre,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 180.dp, height = 120.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                )
                            }
                        }
                    }
                }

                // ---- Cómo llegar ----
                if (atractivo.comoLlegar.isNotBlank()) {
                    Seccion(stringResource(R.string.detalle_como_llegar)) {
                        Card(colors = coloresTarjeta(), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Place,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = atractivo.comoLlegar,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                // ---- Recomendaciones ----
                if (atractivo.recomendaciones.isNotEmpty()) {
                    Seccion(stringResource(R.string.detalle_recomendaciones)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            atractivo.recomendaciones.forEach { texto ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(text = texto, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                // ---- Itinerario y reseñas (Firebase) ----
                extra(atractivo)

                // ---- Lugares cercanos ----
                if (cercanos.isNotEmpty()) {
                    Seccion(stringResource(R.string.detalle_cercanos)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(cercanos, key = { it.id }) { cercano ->
                                TarjetaCercano(cercano, onClick = { onAbrirDetalle(cercano.id) })
                            }
                        }
                    }
                }
            }
        }

        // ---- Botón dorado fijo abajo ----
        Surface(color = MaterialTheme.colorScheme.background) {
            BotonDorado(
                texto = stringResource(R.string.detalle_ver_mapa),
                icono = Icons.Rounded.Place,
                // J-12: abre la pestaña Mapa de la app, centrada en este atractivo.
                onClick = { onVerEnMapa(atractivo.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = titulo, style = MaterialTheme.typography.titleLarge)
        contenido()
    }
}

@Composable
private fun DatoRapido(emoji: String, etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Card(colors = coloresTarjeta(), modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 20.sp)
            Text(
                text = valor.ifBlank { "—" },
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TarjetaCercano(atractivo: Atractivo, onClick: () -> Unit) {
    Card(colors = coloresTarjeta(), onClick = onClick, modifier = Modifier.width(160.dp)) {
        Image(
            painter = painterResource(atractivo.imagen),
            contentDescription = atractivo.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
        )
        Column(Modifier.padding(10.dp)) {
            Text(
                text = atractivo.nombre,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Calificacion(valor = atractivo.calificacion)
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun DetallePreview() {
    AltiplanoGoTheme {
        DetalleContenido(
            atractivo = DatosLocales.atractivos.first().copy(esFavorito = true),
            cercanos = DatosLocales.atractivos.drop(1).take(3),
            onVolver = {}, onFavorito = {}, onAbrirDetalle = {}, onVerEnMapa = {}
        )
    }
}
