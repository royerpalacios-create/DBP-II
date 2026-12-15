package com.altiplanogo.ui.mapa

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.altiplanogo.data.rutas.Punto
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

/**
 * Mapa pequeño (OpenStreetMap) que dibuja una ruta y sus paradas numeradas.
 * Se usa en la ruta óptima del itinerario.
 */
@Composable
fun MapaRuta(
    trazo: List<Punto>,
    paradas: List<Punto>,
    colorRuta: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mapa = remember { crearMapaRuta(context) }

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

    // Encuadra toda la ruta.
    LaunchedEffect(trazo) {
        val puntos = (trazo.ifEmpty { paradas }).map { GeoPoint(it.latitud, it.longitud) }
        if (puntos.size >= 2) {
            mapa.post { mapa.zoomToBoundingBox(BoundingBox.fromGeoPoints(puntos).increaseByScale(1.3f), false) }
        }
    }

    AndroidView(
        factory = { mapa },
        modifier = modifier,
        update = { vista ->
            vista.overlays.removeAll { it is Marker || it is Polyline }
            if (trazo.size >= 2) {
                vista.overlays.add(Polyline(vista).apply {
                    setPoints(trazo.map { GeoPoint(it.latitud, it.longitud) })
                    outlinePaint.color = colorRuta
                    outlinePaint.strokeWidth = 10f
                })
            }
            paradas.forEachIndexed { i, punto ->
                vista.overlays.add(Marker(vista).apply {
                    position = GeoPoint(punto.latitud, punto.longitud)
                    title = "${i + 1}"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = ContextCompat.getDrawable(vista.context, org.osmdroid.library.R.drawable.marker_default)
                        ?.mutate()
                        ?.apply { setTint(colorRuta) }
                })
            }
            vista.invalidate()
        }
    )
}

private fun crearMapaRuta(context: Context): MapView {
    Configuration.getInstance().apply {
        userAgentValue = context.packageName
        osmdroidBasePath = context.cacheDir
        osmdroidTileCache = context.cacheDir.resolve("osmdroid")
    }
    return MapView(context).apply {
        setTileSource(TileSourceFactory.MAPNIK)
        setMultiTouchControls(true)
        zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
        controller.setZoom(9.0)
        controller.setCenter(GeoPoint(-15.84, -70.02))
    }
}
