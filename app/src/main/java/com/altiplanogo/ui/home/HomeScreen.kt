package com.altiplanogo.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.altiplanogo.data.model.Festividad
import com.altiplanogo.ui.components.BotonDorado
import com.altiplanogo.ui.components.BuscadorBoton
import com.altiplanogo.ui.components.Calificacion
import com.altiplanogo.data.model.Categoria
import com.altiplanogo.ui.components.emoji
import com.altiplanogo.ui.components.TarjetaInfo
import com.altiplanogo.ui.theme.AltiplanoGoTheme
import com.altiplanogo.ui.components.FormaPildora

/**
 * Pantalla 03 de Stitch. Cada elemento navega mediante lambdas (no usa navController).
 */
@Composable
fun HomeScreen(
    onBuscar: () -> Unit,
    onCategoria: (String) -> Unit,
    onAbrirDetalle: (Int) -> Unit,
    onExplorar: () -> Unit,
    onGastronomia: () -> Unit,
    onFestividades: () -> Unit,
    modifier: Modifier = Modifier,
    onMarketplace: () -> Unit = {},
    viewModel: InicioViewModel = viewModel()
) {
    val destacados by viewModel.destacados.collectAsStateWithLifecycle()
    val experiencias by viewModel.experiencias.collectAsStateWithLifecycle()
    val recomendaciones by viewModel.recomendaciones.collectAsStateWithLifecycle()

    HomeContenido(
        destacados = destacados,
        experiencias = experiencias,
        recomendaciones = recomendaciones,
        onBuscar = onBuscar,
        onCategoria = onCategoria,
        onAbrirDetalle = onAbrirDetalle,
        onExplorar = onExplorar,
        onGastronomia = onGastronomia,
        onFestividades = onFestividades,
        onMarketplace = onMarketplace,
        modifier = modifier
    )
}

@Composable
fun HomeContenido(
    destacados: List<Atractivo>,
    experiencias: List<Festividad>,
    recomendaciones: RecomendacionesInicio = RecomendacionesInicio(),
    onBuscar: () -> Unit,
    onCategoria: (String) -> Unit,
    onAbrirDetalle: (Int) -> Unit,
    onExplorar: () -> Unit,
    onGastronomia: () -> Unit,
    onFestividades: () -> Unit,
    modifier: Modifier = Modifier,
    onMarketplace: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = stringResource(R.string.home_saludo),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = stringResource(R.string.home_subtitulo),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        BuscadorBoton(texto = stringResource(R.string.home_buscar), onClick = onBuscar)

        TarjetaPrincipal(
            imagen = destacados.firstOrNull()?.imagen ?: R.drawable.placeholder_atractivo,
            onExplorar = onExplorar
        )

        Titulo(stringResource(R.string.home_categorias))
        Categoria.entries.chunked(3).forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                fila.forEach { categoria ->
                    CategoriaItem(
                        categoria = categoria,
                        onClick = { onCategoria(categoria.etiqueta) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Titulo(stringResource(R.string.home_destacados))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(destacados, key = { it.id }) { atractivo ->
                TarjetaDestacada(atractivo = atractivo, onClick = { onAbrirDetalle(atractivo.id) })
            }
        }

        Titulo(stringResource(R.string.home_recomendaciones_titulo))
        Text(
            text = stringResource(
                when (recomendaciones.criterio) {
                    CriterioRecomendacion.MISMA_CATEGORIA_QUE_FAVORITOS ->
                        R.string.home_recomendaciones_misma_categoria
                    CriterioRecomendacion.MEJOR_CALIFICADOS_SIN_FAVORITOS ->
                        R.string.home_recomendaciones_sin_favoritos
                    CriterioRecomendacion.MEJOR_CALIFICADOS_SIN_COINCIDENCIAS ->
                        R.string.home_recomendaciones_sin_coincidencias
                }
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (recomendaciones.atractivos.isEmpty()) {
            Text(
                text = stringResource(R.string.home_recomendaciones_vacias),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(recomendaciones.atractivos, key = { it.id }) { atractivo ->
                    TarjetaDestacada(atractivo = atractivo, onClick = { onAbrirDetalle(atractivo.id) })
                }
            }
        }

        Titulo(stringResource(R.string.home_experiencias))
        experiencias.take(3).forEach { fiesta ->
            TarjetaInfo(
                titulo = fiesta.nombre,
                subtitulo = stringResource(R.string.festividad_fecha_lugar, fiesta.fecha, fiesta.lugar),
                descripcion = fiesta.descripcion,
                imagen = fiesta.imagen,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(onClick = onFestividades)
            )
        }
        OutlinedButton(
            onClick = onGastronomia,
            shape = FormaPildora,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.home_sabores), color = MaterialTheme.colorScheme.primary)
        }
        // Marketplace: artesanías, hospedajes, tours y servicios de vendedores locales.
        OutlinedButton(
            onClick = onMarketplace,
            shape = FormaPildora,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.home_marketplace), color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun Titulo(texto: String) {
    Text(text = texto, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun TarjetaPrincipal(imagen: Int, onExplorar: () -> Unit) {
    Card(colors = coloresTarjeta(), shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.height(220.dp)) {
            Image(
                painter = painterResource(imagen),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)))
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_hero_titulo),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Text(
                    text = stringResource(R.string.home_hero_texto),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(12.dp))
                BotonDorado(
                    texto = stringResource(R.string.accion_explorar),
                    onClick = onExplorar
                )
            }
        }
    }
}

@Composable
private fun CategoriaItem(
    categoria: Categoria,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(colors = coloresTarjeta(), onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = categoria.emoji(), fontSize = 26.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text = categoria.etiqueta,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TarjetaDestacada(atractivo: Atractivo, onClick: () -> Unit) {
    Card(colors = coloresTarjeta(), onClick = onClick, modifier = Modifier.width(240.dp)) {
        Image(
            painter = painterResource(atractivo.imagen),
            contentDescription = atractivo.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        )
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = atractivo.nombre,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Calificacion(valor = atractivo.calificacion)
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun HomePreview() {
    AltiplanoGoTheme {
        HomeContenido(
            destacados = DatosLocales.atractivos.take(4),
            experiencias = DatosLocales.festividades,
            recomendaciones = RecomendacionesInicio(
                atractivos = DatosLocales.atractivos.sortedByDescending { it.calificacion }.take(4)
            ),
            onBuscar = {}, onCategoria = {}, onAbrirDetalle = {},
            onExplorar = {}, onGastronomia = {}, onFestividades = {}
        )
    }
}
