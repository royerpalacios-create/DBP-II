package com.altiplanogo.ui.itinerarios

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.altiplanogo.R
import com.altiplanogo.data.rutas.ErrorRuta
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.components.coloresTarjeta
import com.altiplanogo.ui.mapa.MapaRuta
import com.altiplanogo.util.kmTexto
import com.altiplanogo.util.tiempoTexto

/** Resultado de la ruta óptima: mapa, km y tiempo, orden sugerido y paradas sin carretera. */
@Composable
fun TarjetaRutaOptima(
    estado: EstadoRutaOptima,
    onAplicar: () -> Unit,
    onCerrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(colors = coloresTarjeta(), modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.ruta_optima), style = MaterialTheme.typography.titleMedium)

            when {
                estado.cargando -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator()
                    Text(
                        stringResource(R.string.ruta_calculando),
                        modifier = Modifier.padding(start = 12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                estado.error != null -> Text(
                    stringResource(
                        when (estado.error) {
                            ErrorRuta.POCAS_PARADAS -> R.string.ruta_pocas_paradas
                            ErrorRuta.SIN_CARRETERA -> R.string.ruta_sin_carretera
                            ErrorRuta.SIN_CONEXION -> R.string.ruta_sin_conexion
                        }
                    ),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )

                estado.ruta != null -> {
                    MapaRuta(
                        trazo = estado.ruta.trazo,
                        paradas = estado.paradasEnMapa,
                        colorRuta = MaterialTheme.colorScheme.primary.toArgb(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                    Text(
                        stringResource(
                            R.string.ruta_resumen,
                            kmTexto(estado.ruta.distanciaKm),
                            tiempoTexto(estado.ruta.duracionMin)
                        ) + if (estado.desdeUbicacion) " · " + stringResource(R.string.ruta_desde_ubicacion) else "",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    estado.ordenSugerido.forEachIndexed { i, parada ->
                        Text("${i + 1}. ${parada.nombre}", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (estado.sinCarretera.isNotEmpty()) {
                        Text(
                            stringResource(
                                R.string.ruta_en_bote,
                                estado.sinCarretera.joinToString { it.nombre }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BotonDorado(
                        texto = stringResource(R.string.ruta_aplicar),
                        onClick = onAplicar,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            TextButton(onClick = onCerrar, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(R.string.ubicacion_cerrar))
            }
        }
    }
}
