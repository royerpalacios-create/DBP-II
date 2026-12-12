package com.altiplanogo.ui.components

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.altiplanogo.R
import com.altiplanogo.ui.navigation.Rutas
import com.altiplanogo.ui.theme.AltiplanoGoTheme
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place



private data class Destino(val ruta: String, @StringRes val etiqueta: Int, val icono: ImageVector)

private val destinos = listOf(
    Destino(Rutas.HOME, R.string.nav_inicio, Icons.Filled.Home),
    Destino(Rutas.EXPLORAR, R.string.nav_explorar, Icons.Filled.Search),
    Destino(Rutas.MAPA, R.string.nav_mapa, Icons.Filled.Place),
    Destino(Rutas.FAVORITOS, R.string.nav_favoritos, Icons.Filled.Favorite),
    Destino(Rutas.PERFIL, R.string.nav_perfil, Icons.Filled.Person)
)

/**
 * Barra inferior (diseño de Kevin). Johan la coloca en el Scaffold de AppNavigation (J-04):
 *
 *     val entrada by navController.currentBackStackEntryAsState()
 *     val ruta = entrada?.destination?.route
 *     Scaffold(bottomBar = {
 *         if (ruta in listOf(Rutas.HOME, Rutas.EXPLORAR, Rutas.FAVORITOS)) {
 *             BottomNavigationBar(rutaActual = ruta, onNavegar = { destino ->
 *                 navController.navigate(destino) {
 *                     popUpTo(Rutas.HOME)
 *                     launchSingleTop = true
 *                 }
 *             })
 *         }
 *     }) { innerPadding ->
 *         NavHost(..., modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding))
 *     }
 *
 * El consumeWindowInsets evita que las pantallas sumen otra vez el espacio de la barra de estado.
 */
@Composable
fun BottomNavigationBar(
    rutaActual: String?,
    onNavegar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        destinos.forEach { destino ->
            val etiqueta = stringResource(destino.etiqueta)
            NavigationBarItem(
                selected = rutaActual == destino.ruta,
                onClick = { onNavegar(destino.ruta) },
                icon = { Icon(destino.icono, contentDescription = etiqueta) },
                label = { Text(etiqueta) }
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
