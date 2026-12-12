package com.altiplanogo.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.altiplanogo.ui.theme.AltiplanoGoTheme

/** Chip de filtro en forma de píldora: dorado oscuro cuando está seleccionado. */
@Composable
fun ChipFiltro(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(texto) },
        shape = FormaPildora,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = modifier
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF090909)
@Composable
private fun ChipFiltroPreview() {
    AltiplanoGoTheme {
        Row(Modifier.padding(16.dp)) {
            ChipFiltro("Todos", seleccionado = true, onClick = {})
            ChipFiltro("Naturaleza", seleccionado = false, onClick = {}, modifier = Modifier.padding(start = 8.dp))
        }
    }
}
