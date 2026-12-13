package com.altiplanogo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.altiplanogo.R

/** Corazón sobre un círculo oscuro semitransparente (para ponerlo encima de una foto). */
@Composable
fun FavoritoBoton(
    esFavorito: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.background(
            MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
            CircleShape
        )
    ) {
        Icon(
            imageVector = if (esFavorito) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = stringResource(
                if (esFavorito) R.string.favorito_quitar else R.string.favorito_agregar
            ),
            tint = if (esFavorito) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}
