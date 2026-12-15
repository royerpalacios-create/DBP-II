package com.altiplanogo.ui.mapa

import android.content.Context
import android.Manifest
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.rounded.Place
import com.altiplanogo.data.rutas.ErrorRuta
import com.altiplanogo.data.rutas.Punto
import com.altiplanogo.util.kmTexto
import com.altiplanogo.util.tiempoTexto
import org.osmdroid.util.BoundingBox
import org.osmdroid.views.overlay.Polyline
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.altiplanogo.data.ubicacion.Ubicacion
import com.altiplanogo.ui.components.FormaPildora
import com.altiplanogo.util.distanciaKm
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Categoria
import com.altiplanogo.data.model.Negocio
import com.altiplanogo.ui.theme.Terracota
import com.altiplanogo.ui.components.ChipFiltro
import com.altiplanogo.ui.components.TarjetaMapa
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

/** Centro inicial: región Puno, con el lago y los atractivos a la vista. */
private val CENTRO_PUNO = GeoPoint(-15.5, -70.0)
private const val ZOOM_INICIAL = 8.0
private const val ZOOM_DETALLE = 11.0
private const val ZOOM_CIUDAD = 17.0

/**
 * Pantalla 06 de Stitch (J-12): mapa de OpenStreetMap (osmdroid) con sus colores normales,
 * un pin dorado por atractivo, chips de categoría arriba y la TarjetaMapa de Kevin
 * abajo al tocar un pin. No necesita API key ni cuenta de facturación.
 *
 * GPS: el botón "Mi ubicación" explica el uso, pide el permiso en ese momento y muestra
 * el pin "Estás aquí" y la distancia a cada atractivo. Si se niega, todo lo demás sigue igual.
 */
@Composable
fun MapaScreen(
    atractivoInicial: Int?,
    onAbrirDetalle: (Int) -> Unit,
    onAbrirNegocio: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapaViewModel = viewModel()
) {
    val categoria by viewModel.categoria.collectAsStateWithLifecycle()
    val atractivos by viewModel.atractivos.collectAsStateWithLifecycle()
    val seleccionado by viewModel.seleccionado.collectAsStateWithLifecycle()
    val restaurantes by viewModel.restaurantes.collectAsStateWithLifecycle()
    val restaurante by viewModel.restauranteSeleccionado.collectAsStateWithLifecycle()
    val gps by viewModel.estadoUbicacion.collectAsStateWithLifecycle()
    val estadoRuta by viewModel.estadoRuta.collectAsStateWithLifecycle()
    var explicarPermiso by rememberSaveable { mutableStateOf(false) }

    // Diálogo de permisos de Android. Si lo niega, el mapa y la lista siguen funcionando.
    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { respuesta -> viewModel.onPermiso(respuesta.values.any { it }) }

    // Desde "Ver en el mapa" del Detalle: abre la tarjeta de ese atractivo.
    LaunchedEffect(atractivoInicial) {
        if (atractivoInicial != null) viewModel.onSeleccionar(atractivoInicial)
    }

    Box(modifier = modifier.fillMaxSize()) {
        MapaOsm(
            atractivos = atractivos,
            seleccionado = seleccionado,
            colorPin = MaterialTheme.colorScheme.primary.toArgb(),
            onPinTocado = viewModel::onSeleccionar,
            onMapaTocado = { viewModel.onSeleccionar(null) },
            restaurantes = restaurantes,
            restauranteSeleccionado = restaurante,
            colorRestaurante = Terracota.toArgb(),
            onRestauranteTocado = viewModel::onSeleccionarRestaurante,
            ubicacion = gps.ubicacion,
            colorUsuario = MaterialTheme.colorScheme.tertiary.toArgb(),
            textoUsuario = stringResource(R.string.ubicacion_aqui),
            trazo = estadoRuta.ruta?.trazo.orEmpty(),
            colorRuta = MaterialTheme.colorScheme.primary.toArgb()
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            // Chips de categoría flotando sobre el mapa
            FiltrosCategoria(
                categoria = categoria,
                onCategoria = viewModel::onCategoria,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.85f))
                    .statusBarsPadding()
            )
            // Aviso del GPS: permiso denegado o sin señal
            gps.aviso?.let { aviso ->
                AvisoGps(
                    texto = stringResource(
                        if (aviso == AvisoUbicacion.PERMISO_DENEGADO) R.string.ubicacion_denegada
                        else R.string.ubicacion_sin_senal
                    ),
                    onCerrar = viewModel::cerrarAviso
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Botón "Mi ubicación": pide el permiso solo cuando el usuario lo usa (RNF-05)
            FloatingActionButton(
                onClick = {
                    if (viewModel.tienePermiso()) viewModel.buscarUbicacion() else explicarPermiso = true
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                if (gps.buscando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Rounded.LocationOn, contentDescription = stringResource(R.string.ubicacion_mi_ubicacion))
                }
            }

            // Tarjeta del pin seleccionado, con la distancia si conocemos la ubicación
            seleccionado?.let { atractivo ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    gps.ubicacion?.let { yo ->
                        val km = distanciaKm(yo.latitud, yo.longitud, atractivo.latitud, atractivo.longitud)
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = FormaPildora) {
                            Text(
                                text = stringResource(R.string.ubicacion_distancia, String.format(Locale.US, "%.1f", km)),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    // Cómo llegar: ruta por carretera con OSRM
                    BotonComoLlegar(
                        estado = estadoRuta,
                        onClick = { if (!viewModel.comoLlegar(atractivo)) explicarPermiso = true }
                    )
                    Spacer(Modifier.height(8.dp))
                    TarjetaMapa(
                        atractivo = atractivo,
                        onVerDetalle = { onAbrirDetalle(atractivo.id) }
                    )
                }
            }

            // Tarjeta del restaurante elegido: también tiene "Cómo llegar"
            restaurante?.let { negocio ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    gps.ubicacion?.let { yo ->
                        val km = distanciaKm(yo.latitud, yo.longitud, negocio.latitud, negocio.longitud)
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = FormaPildora) {
                            Text(
                                text = stringResource(R.string.ubicacion_distancia, String.format(Locale.US, "%.1f", km)),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    BotonComoLlegar(
                        estado = estadoRuta,
                        onClick = { if (!viewModel.comoLlegar(negocio)) explicarPermiso = true }
                    )
                    Spacer(Modifier.height(8.dp))
                    TarjetaRestaurante(
                        negocio = negocio,
                        onVerDetalle = { onAbrirNegocio(negocio.id) }
                    )
                }
            }
        }
    }

    // Explica para qué se usa la ubicación ANTES del diálogo del sistema.
    if (explicarPermiso) {
        AlertDialog(
            onDismissRequest = { explicarPermiso = false },
            title = { Text(stringResource(R.string.ubicacion_permiso_titulo)) },
            text = { Text(stringResource(R.string.ubicacion_permiso_texto)) },
            confirmButton = {
                TextButton(onClick = {
                    explicarPermiso = false
                    pedirPermiso.launch(
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                    )
                }) { Text(stringResource(R.string.ubicacion_permitir)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    explicarPermiso = false
                    viewModel.onPermiso(false)
                }) { Text(stringResource(R.string.ubicacion_ahora_no)) }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    }
}

/** Botón "Cómo llegar" con el resumen de la ruta (km y minutos) o el motivo si no hay ruta. */
@Composable
private fun BotonComoLlegar(estado: EstadoRuta, onClick: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = FormaPildora) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            TextButton(onClick = onClick, enabled = !estado.cargando) {
                if (estado.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.ruta_como_llegar))
            }
            val ruta = estado.ruta
            val texto = when {
                ruta != null -> stringResource(R.string.ruta_resumen, kmTexto(ruta.distanciaKm), tiempoTexto(ruta.duracionMin))
                estado.error == ErrorRuta.SIN_CARRETERA -> stringResource(R.string.ruta_sin_carretera)
                estado.error != null -> stringResource(R.string.ruta_sin_conexion)
                else -> null
            }
            if (texto != null) {
                Text(
                    texto,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .widthIn(max = 200.dp)
                )
            }
        }
    }
}

@Composable
private fun AvisoGps(texto: String, onCerrar: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp)) {
            Text(texto, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            IconButton(onClick = onCerrar) {
                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.ubicacion_cerrar))
            }
        }
    }
}

/**
 * El MapView de osmdroid es una vista clásica de Android, así que se envuelve
 * con AndroidView. Los pines se vuelven a dibujar cada vez que cambia la lista.
 */
@Composable
private fun MapaOsm(
    atractivos: List<Atractivo>,
    seleccionado: Atractivo?,
    colorPin: Int,
    onPinTocado: (Int) -> Unit,
    onMapaTocado: () -> Unit,
    restaurantes: List<Negocio>,
    restauranteSeleccionado: Negocio?,
    colorRestaurante: Int,
    onRestauranteTocado: (String) -> Unit,
    ubicacion: Ubicacion?,
    colorUsuario: Int,
    textoUsuario: String,
    trazo: List<Punto>,
    colorRuta: Int
) {
    val context = LocalContext.current
    val mapa = remember { crearMapa(context, onMapaTocado) }

    // El mapa necesita saber cuándo la pantalla se pausa o se reanuda.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> mapa.onResume()
                Lifecycle.Event.ON_PAUSE -> mapa.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observador)
            mapa.onDetach()
        }
    }

    // Centra el mapa en el pin elegido (desde el Detalle o al tocarlo).
    LaunchedEffect(seleccionado?.id) {
        seleccionado?.let {
            mapa.controller.animateTo(GeoPoint(it.latitud, it.longitud), ZOOM_DETALLE, 800L)
        }
    }

    // Los restaurantes están en el centro de Puno: se acerca más para distinguirlos.
    LaunchedEffect(restauranteSeleccionado?.id) {
        restauranteSeleccionado?.let {
            mapa.controller.animateTo(GeoPoint(it.latitud, it.longitud), ZOOM_CIUDAD, 800L)
        }
    }

    // Al obtener la ubicación, el mapa se centra en el usuario.
    LaunchedEffect(ubicacion) {
        ubicacion?.let { mapa.controller.animateTo(GeoPoint(it.latitud, it.longitud), ZOOM_DETALLE, 800L) }
    }

    // Con una ruta nueva, el mapa se ajusta para mostrarla completa.
    LaunchedEffect(trazo) {
        if (trazo.size >= 2) {
            val caja = BoundingBox.fromGeoPoints(trazo.map { GeoPoint(it.latitud, it.longitud) })
            mapa.post { mapa.zoomToBoundingBox(caja.increaseByScale(1.3f), true) }
        }
    }

    AndroidView(
        factory = { mapa },
        modifier = Modifier.fillMaxSize(),
        update = { vista ->
            // Quita la ruta y los pines anteriores, y dibuja los actuales.
            vista.overlays.removeAll { it is Marker || it is Polyline }
            if (trazo.size >= 2) {
                vista.overlays.add(Polyline(vista).apply {
                    setPoints(trazo.map { GeoPoint(it.latitud, it.longitud) })
                    outlinePaint.color = colorRuta
                    outlinePaint.strokeWidth = 12f
                })
            }
            atractivos.forEach { atractivo ->
                vista.overlays.add(crearPin(vista, atractivo, colorPin, onPinTocado))
            }
            // Restaurantes con pin terracota
            restaurantes.forEach { negocio ->
                vista.overlays.add(crearPinRestaurante(vista, negocio, colorRestaurante, onRestauranteTocado))
            }
            // Pin "Estás aquí" con otro color
            ubicacion?.let { yo ->
                vista.overlays.add(Marker(vista).apply {
                    position = GeoPoint(yo.latitud, yo.longitud)
                    title = textoUsuario
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = ContextCompat.getDrawable(vista.context, org.osmdroid.library.R.drawable.marker_default)
                        ?.mutate()
                        ?.apply { setTint(colorUsuario) }
                })
            }
            vista.invalidate()
        }
    )
}

private fun crearMapa(context: Context, onMapaTocado: () -> Unit): MapView {
    // osmdroid pide identificar la app ante los servidores de OpenStreetMap
    // y guardar su caché dentro de la carpeta de la app.
    Configuration.getInstance().apply {
        userAgentValue = context.packageName
        osmdroidBasePath = context.cacheDir
        osmdroidTileCache = context.cacheDir.resolve("osmdroid")
    }

    return MapView(context).apply {
        setTileSource(TileSourceFactory.MAPNIK)
        setMultiTouchControls(true)
        zoomController.setVisibility(
            org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER
        )
        controller.setZoom(ZOOM_INICIAL)
        controller.setCenter(CENTRO_PUNO)
        // Tocar el mapa (fuera de un pin) cierra la tarjeta.
        overlays.add(
            MapEventsOverlay(object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                    onMapaTocado()
                    return true
                }

                override fun longPressHelper(p: GeoPoint?): Boolean = false
            })
        )
    }
}

private fun crearPin(
    mapa: MapView,
    atractivo: Atractivo,
    colorPin: Int,
    onPinTocado: (Int) -> Unit
): Marker = Marker(mapa).apply {
    position = GeoPoint(atractivo.latitud, atractivo.longitud)
    title = atractivo.nombre
    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
    icon = ContextCompat.getDrawable(mapa.context, org.osmdroid.library.R.drawable.marker_default)
        ?.mutate()
        ?.apply { setTint(colorPin) }
    setOnMarkerClickListener { _, _ ->
        onPinTocado(atractivo.id) // el centrado lo hace LaunchedEffect(seleccionado)
        true // true = no mostramos la burbuja de osmdroid, usamos la TarjetaMapa
    }
}

@Composable
private fun FiltrosCategoria(
    categoria: String?,
    onCategoria: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            ChipFiltro(
                texto = stringResource(R.string.explorar_todos),
                seleccionado = categoria == null,
                onClick = { onCategoria(null) }
            )
        }
        items(Categoria.entries, key = { it.name }) { cat ->
            ChipFiltro(
                texto = cat.etiqueta,
                seleccionado = categoria == cat.etiqueta,
                onClick = { onCategoria(cat.etiqueta) }
            )
        }
    }
}

private fun crearPinRestaurante(
    mapa: MapView,
    negocio: Negocio,
    colorPin: Int,
    onPinTocado: (String) -> Unit
): Marker = Marker(mapa).apply {
    position = GeoPoint(negocio.latitud, negocio.longitud)
    title = negocio.nombre
    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
    icon = ContextCompat.getDrawable(mapa.context, org.osmdroid.library.R.drawable.marker_default)
        ?.mutate()
        ?.apply { setTint(colorPin) }
    setOnMarkerClickListener { _, _ ->
        onPinTocado(negocio.id)
        true
    }
}
