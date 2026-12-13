package com.altiplanogo.ui.mapa

import android.content.Context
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

/**
 * Pantalla 06 de Stitch (J-12): mapa de OpenStreetMap (osmdroid) con sus colores normales,
 * un pin dorado por atractivo, chips de categoría arriba y la TarjetaMapa de Kevin
 * abajo al tocar un pin. No necesita API key ni cuenta de facturación.
 */
@Composable
fun MapaScreen(
    atractivoInicial: Int?,
    onAbrirDetalle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapaViewModel = viewModel()
) {
    val categoria by viewModel.categoria.collectAsStateWithLifecycle()
    val atractivos by viewModel.atractivos.collectAsStateWithLifecycle()
    val seleccionado by viewModel.seleccionado.collectAsStateWithLifecycle()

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
            onMapaTocado = { viewModel.onSeleccionar(null) }
        )

        // Chips de categoría flotando sobre el mapa
        FiltrosCategoria(
            categoria = categoria,
            onCategoria = viewModel::onCategoria,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.85f))
                .statusBarsPadding()
        )

        // Tarjeta del pin seleccionado
        seleccionado?.let { atractivo ->
            TarjetaMapa(
                atractivo = atractivo,
                onVerDetalle = { onAbrirDetalle(atractivo.id) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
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
    onMapaTocado: () -> Unit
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

    AndroidView(
        factory = { mapa },
        modifier = Modifier.fillMaxSize(),
        update = { vista ->
            // Quita los pines anteriores y dibuja los del filtro actual.
            vista.overlays.removeAll { it is Marker }
            atractivos.forEach { atractivo ->
                vista.overlays.add(crearPin(vista, atractivo, colorPin, onPinTocado))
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
