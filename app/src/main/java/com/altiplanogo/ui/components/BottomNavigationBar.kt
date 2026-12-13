package com.altiplanogo.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.altiplanogo.R
import com.altiplanogo.ui.navigation.Rutas
import com.altiplanogo.ui.theme.AltiplanoGoTheme

private data class Destino(val ruta: String, @StringRes val etiqueta: Int, val icono: ImageVector)

private val destinos = listOf(
    Destino(Rutas.HOME, R.string.nav_inicio, Icons.Rounded.Home),
    Destino(Rutas.EXPLORAR, R.string.nav_explorar, Icons.Rounded.Search),
    Destino(Rutas.MAPA, R.string.nav_mapa, Icons.Rounded.Place),
    Destino(Rutas.FAVORITOS, R.string.nav_favoritos, Icons.Rounded.Favorite),
    Destino(Rutas.PERFIL, R.string.nav_perfil, Icons.Rounded.Person)
)

/** Barra inferior de 5 pestañas: la activa se ve dorada y las demás grises. */
@Composable
fun BottomNavigationBar(
    rutaActual: String?,
    onNavegar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        destinos.forEach { destino ->
            val etiqueta = stringResource(destino.etiqueta)
            NavigationBarItem(
                selected = rutaActual == destino.ruta,
                onClick = { onNavegar(destino.ruta) },
                icon = { Icon(destino.icono, contentDescription = etiqueta) },
                label = { Text(etiqueta) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Preview
@Composable
private fun BottomNavigationBarPreview() {
    AltiplanoGoTheme {
        BottomNavigationBar(rutaActual = Rutas.EXPLORAR, onNavegar = {})
    }
}
