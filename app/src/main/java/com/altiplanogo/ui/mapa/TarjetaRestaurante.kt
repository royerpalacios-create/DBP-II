package com.altiplanogo.ui.mapa

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.altiplanogo.R
import com.altiplanogo.data.model.Negocio
import com.altiplanogo.ui.components.FormaPildora
import com.altiplanogo.ui.components.coloresTarjeta
import com.altiplanogo.ui.theme.Terracota

/** Tarjeta del restaurante tocado en el mapa. "Ver detalle" abre su ficha del directorio. */
@Composable
fun TarjetaRestaurante(
    negocio: Negocio,
    onVerDetalle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(colors = coloresTarjeta(), modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Terracota)
            ) {
                Text(
                    text = when (negocio.tipo) {
                        com.altiplanogo.data.model.TipoNegocio.RESTAURANTE -> "🍽️"
                        com.altiplanogo.data.model.TipoNegocio.HOSPEDAJE -> "🏨"
                        com.altiplanogo.data.model.TipoNegocio.TRANSPORTE -> "🚐"
                        com.altiplanogo.data.model.TipoNegocio.SERVICIO -> "🧭"
                    },
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = negocio.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = negocio.direccion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(onClick = onVerDetalle, shape = FormaPildora) {
                Text(stringResource(R.string.tarjeta_ver_detalle))
            }
        }
    }
}
