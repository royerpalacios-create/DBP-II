package com.altiplanogo.ui.marketplace

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.altiplanogo.R
import com.altiplanogo.data.model.CategoriaMarket
import com.altiplanogo.data.model.EstadoPublicacion
import com.altiplanogo.data.model.Publicacion
import com.altiplanogo.ui.components.FormaPildora
import com.altiplanogo.ui.components.coloresTarjeta
import com.altiplanogo.util.Imagenes
import java.util.Locale

/** Muestra una foto guardada en Base64 (decodificada una sola vez). */
@Composable
fun ImagenBase64(
    base64: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val imagen = remember(base64) { if (base64.isBlank()) null else Imagenes.decodificar(base64) }
    if (imagen != null) {
        Image(bitmap = imagen, contentDescription = null, contentScale = contentScale, modifier = modifier)
    } else {
        Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
            Text("🛍️", style = MaterialTheme.typography.headlineSmall)
        }
    }
}

/** Tarjeta de una publicación en las listas del marketplace, de "Mi negocio" y de moderación. */
@Composable
fun TarjetaPublicacion(
    publicacion: Publicacion,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    mostrarEstado: Boolean = false
) {
    Card(
        colors = coloresTarjeta(),
        shape = MaterialTheme.shapes.large,
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ImagenBase64(
                base64 = publicacion.miniatura,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = publicacion.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = publicacion.categoria.etiqueta,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = precioTexto(publicacion),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                LineaVendedor(publicacion)
                if (mostrarEstado) {
                    Spacer(Modifier.size(4.dp))
                    EtiquetaEstado(publicacion.estado)
                }
            }
        }
    }
}

/** "Por Ana Quispe ✓ Verificado". */
@Composable
fun LineaVendedor(publicacion: Publicacion) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.market_por, publicacion.vendedor),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (publicacion.vendedorVerificado) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.market_verificado),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/** Pastilla de color con el estado de revisión. */
@Composable
fun EtiquetaEstado(estado: EstadoPublicacion) {
    val color = when (estado) {
        EstadoPublicacion.APPROVED -> Color(0xFF2E7D32)
        EstadoPublicacion.PENDING -> Color(0xFFB7791F)
        EstadoPublicacion.REJECTED, EstadoPublicacion.SUSPENDED -> MaterialTheme.colorScheme.error
        EstadoPublicacion.PAUSED -> MaterialTheme.colorScheme.outline
    }
    Surface(color = color.copy(alpha = 0.18f), shape = FormaPildora) {
        Text(
            text = estado.etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = if (estado == EstadoPublicacion.PAUSED) MaterialTheme.colorScheme.onSurface else color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

/** "S/ 45.00" o "Precio a consultar". */
@Composable
fun precioTexto(publicacion: Publicacion): String =
    publicacion.precio?.let { stringResource(R.string.market_precio, String.format(Locale.US, "%.2f", it)) }
        ?: stringResource(R.string.market_precio_consultar)

/** Emoji de cada categoría (para el mapa y la tarjeta del mapa). */
fun CategoriaMarket.emoji(): String = when (this) {
    CategoriaMarket.ARTESANIA -> "🧶"
    CategoriaMarket.PRODUCTO -> "🧺"
    CategoriaMarket.RESTAURANTE -> "🍽️"
    CategoriaMarket.HOSPEDAJE -> "🏨"
    CategoriaMarket.AGENCIA -> "🧭"
    CategoriaMarket.TOUR -> "🚣"
    CategoriaMarket.SERVICIO -> "🚐"
}

/**
 * Abre WhatsApp con el número del negocio. Los números de Perú tienen 9 dígitos:
 * si el vendedor no puso el código de país, se agrega el 51.
 */
fun abrirWhatsApp(context: Context, numero: String, mensaje: String) {
    val digitos = numero.filter { it.isDigit() }
    val completo = if (digitos.length == 9) "51$digitos" else digitos
    val uri = Uri.parse("https://wa.me/$completo?text=${Uri.encode(mensaje)}")
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
}
