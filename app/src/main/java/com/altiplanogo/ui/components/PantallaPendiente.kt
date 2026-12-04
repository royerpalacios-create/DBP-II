package com.altiplanogo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.altiplanogo.R

/** Un botón de una pantalla provisional: texto + qué hace al tocarlo. */
data class Accion(val texto: String, val onClick: () -> Unit)

/**
 * Pantalla provisional usada mientras Kevin construye las pantallas reales.
 * Permite probar todas las rutas desde el primer día.
 * Se borra cuando ninguna ruta de AppNavigation la use (fin del Sprint 1).
 */
@Composable
fun PantallaPendiente(
    titulo: String,
    acciones: List<Accion> = emptyList(),
    onVolver: (() -> Unit)? = null
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.en_construccion),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(24.dp))

            acciones.forEach { accion ->
                Button(
                    onClick = accion.onClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(accion.texto)
                }
            }

            if (onVolver != null) {
                OutlinedButton(
                    onClick = onVolver,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(stringResource(R.string.accion_volver))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PantallaPendientePreview() {
    MaterialTheme {
        PantallaPendiente(
            titulo = "Inicio",
            acciones = listOf(Accion("Explorar atractivos") {}),
            onVolver = {}
        )
    }
}
