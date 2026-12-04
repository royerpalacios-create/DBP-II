package com.altiplanogo.ui.gastronomia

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
import com.altiplanogo.data.model.Plato
import com.altiplanogo.ui.components.EncabezadoPantalla
import com.altiplanogo.ui.components.TarjetaInfo
import com.altiplanogo.ui.theme.AltiplanoGoTheme

@Composable
fun GastronomiaScreen(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GastronomiaViewModel = viewModel()
) {
    val platos by viewModel.platos.collectAsStateWithLifecycle()
    GastronomiaContenido(platos = platos, onVolver = onVolver, modifier = modifier)
}

@Composable
fun GastronomiaContenido(
    platos: List<Plato>,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier
        .fillMaxSize()
        .safeDrawingPadding()) {
        EncabezadoPantalla(titulo = stringResource(R.string.titulo_gastronomia), onVolver = onVolver)
        Text(
            text = stringResource(R.string.gastronomia_ayuda),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(platos, key = { it.id }) { plato ->
                TarjetaInfo(
                    titulo = plato.nombre,
                    descripcion = plato.descripcion,
                    imagen = plato.imagen
                )
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun GastronomiaPreview() {
    AltiplanoGoTheme { GastronomiaContenido(DatosLocales.platos, {}) }
}
