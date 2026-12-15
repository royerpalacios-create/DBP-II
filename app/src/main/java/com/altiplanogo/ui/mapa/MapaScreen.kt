package com.altiplanogo.ui.mapa

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.altiplanogo.util.distanciaKm
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

private val CENTRO_PUNO = GeoPoint(-15.5, -70.0)
private const val ZOOM_INICIAL = 8.0
private const val ZOOM_DETALLE = 11.0

/** Mapa OSM: el permiso se solicita solo al entrar y el mapa funciona aunque se rechace. */
@Composable
fun MapaScreen(
    atractivoInicial: Int?,
    onAbrirDetalle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapaViewModel = viewModel()
) {
    val context = LocalContext.current
    val categoria by viewModel.categoria.collectAsStateWithLifecycle()
    val atractivos by viewModel.atractivos.collectAsStateWithLifecycle()
    val seleccionado by viewModel.seleccionado.collectAsStateWithLifecycle()
    var ubicacion by remember { mutableStateOf<GeoPoint?>(null) }

    val solicitarPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        if (permisos.values.any { it }) ubicacion = ultimaUbicacion(context)
    }

    LaunchedEffect(Unit) {
        if (tienePermisoUbicacion(context)) {
            ubicacion = ultimaUbicacion(context)
        } else {
            solicitarPermiso.launch(
                arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
            )
        }
    }

    LaunchedEffect(atractivoInicial) {
        if (atractivoInicial != null) viewModel.onSeleccionar(atractivoInicial)
    }

    Box(modifier = modifier.fillMaxSize()) {
        MapaOsm(
            atractivos = atractivos,
            seleccionado = seleccionado,
            ubicacion = ubicacion,
            colorPin = MaterialTheme.colorScheme.primary.toArgb(),
            onPinTocado = viewModel::onSeleccionar,
            onMapaTocado = { viewModel.onSeleccionar(null) }
        )

        FiltrosCategoria(
            categoria = categoria,
            onCategoria = viewModel::onCategoria,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.85f))
                .statusBarsPadding()
        )

        seleccionado?.let { atractivo ->
            TarjetaMapa(
                atractivo = atractivo,
                onVerDetalle = { onAbrirDetalle(atractivo.id) },
                distanciaKm = ubicacion?.let {
                    distanciaKm(it.latitude, it.longitude, atractivo.latitud, atractivo.longitud)
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun MapaOsm(
    atractivos: List<Atractivo>,
    seleccionado: Atractivo?,
    ubicacion: GeoPoint?,
    colorPin: Int,
    onPinTocado: (Int) -> Unit,
    onMapaTocado: () -> Unit
) {
    val context = LocalContext.current
    val mapa = remember { crearMapa(context, onMapaTocado) }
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

    LaunchedEffect(seleccionado?.id) {
        seleccionado?.let {
            mapa.controller.animateTo(GeoPoint(it.latitud, it.longitud), ZOOM_DETALLE, 800L)
        }
    }

    AndroidView(
        factory = { mapa },
        modifier = Modifier.fillMaxSize(),
        update = { vista ->
            vista.overlays.removeAll { it is Marker }
            atractivos.forEach { atractivo ->
                vista.overlays.add(crearPin(vista, atractivo, colorPin, onPinTocado))
            }
            ubicacion?.let { vista.overlays.add(crearPinUbicacion(vista, it)) }
            vista.invalidate()
        }
    )
}

private fun crearMapa(context: Context, onMapaTocado: () -> Unit): MapView {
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
        onPinTocado(atractivo.id)
        true
    }
}

private fun crearPinUbicacion(mapa: MapView, ubicacion: GeoPoint): Marker = Marker(mapa).apply {
    position = ubicacion
    title = "Mi ubicación"
    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
    icon = ContextCompat.getDrawable(mapa.context, org.osmdroid.library.R.drawable.marker_default)
        ?.mutate()
        ?.apply { setTint(0xff2e7d32.toInt()) }
}

private fun tienePermisoUbicacion(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

/** Lee una ubicación ya disponible; no inicia seguimiento fuera de la pantalla del mapa. */
private fun ultimaUbicacion(context: Context): GeoPoint? {
    if (!tienePermisoUbicacion(context)) return null
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
    val ubicaciones = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        .mapNotNull { proveedor ->
            try {
                manager.getLastKnownLocation(proveedor)
            } catch (_: SecurityException) {
                null
            }
        }
    return ubicaciones.maxByOrNull { it.time }?.let { GeoPoint(it.latitude, it.longitude) }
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
