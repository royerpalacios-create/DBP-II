package com.altiplanogo.ui.festividades

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.altiplanogo.R
import com.altiplanogo.data.local.DatosLocales
import com.altiplanogo.data.model.Festividad
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.TarjetaInfo
import com.altiplanogo.ui.theme.AltiplanoGoTheme

@Composable
fun FestividadesScreen(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FestividadesViewModel = viewModel()
) {
    val festividades by viewModel.festividades.collectAsStateWithLifecycle()
    FestividadesContenido(festividades = festividades, onVolver = onVolver, modifier = modifier)
}

@Composable
fun FestividadesContenido(
    festividades: List<Festividad>,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier
        .fillMaxSize()
        .safeDrawingPadding()) {
        EncabezadoPantalla(titulo = stringResource(R.string.titulo_festividades), onVolver = onVolver)
        Text(
            text = stringResource(R.string.festividades_ayuda),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(festividades, key = { it.id }) { fiesta ->
                TarjetaInfo(
                    titulo = fiesta.nombre,
                    subtitulo = stringResource(R.string.festividad_fecha_lugar, fiesta.fecha, fiesta.lugar),
                    descripcion = fiesta.descripcion,
                    imagen = fiesta.imagen
                )
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun FestividadesPreview() {
    AltiplanoGoTheme { FestividadesContenido(DatosLocales.festividades, {}) }
}
