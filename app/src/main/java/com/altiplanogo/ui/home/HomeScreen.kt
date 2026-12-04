package com.altiplanogo.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altiplanogo.R
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/**
 * Pantalla de inicio: un acceso grande a Explorar y cuatro accesos directos.
 * Cada destino llega como lambda; esta pantalla no usa navController.
 */
@Composable
fun HomeScreen(
    onExplorar: () -> Unit,
    onFavoritos: () -> Unit,
    onGastronomia: () -> Unit,
    onFestividades: () -> Unit,
    onMapa: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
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

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(text = "🗺️", fontSize = 40.sp)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.home_explorar_titulo),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = stringResource(R.string.home_explorar_descripcion),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onExplorar, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.accion_explorar))
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccesoDirecto("❤️", stringResource(R.string.titulo_favoritos), onFavoritos, Modifier.weight(1f))
            AccesoDirecto("🍲", stringResource(R.string.titulo_gastronomia), onGastronomia, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccesoDirecto("🎉", stringResource(R.string.titulo_festividades), onFestividades, Modifier.weight(1f))
            AccesoDirecto("📍", stringResource(R.string.titulo_mapa), onMapa, Modifier.weight(1f))
        }
    }
}

@Composable
private fun AccesoDirecto(
    emoji: String,
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 32.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    AltiplanoGoTheme {
        HomeScreen({}, {}, {}, {}, {})
    }
}
