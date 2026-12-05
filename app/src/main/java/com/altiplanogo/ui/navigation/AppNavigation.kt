package com.altiplanogo.ui.navigation

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.altiplanogo.R
import com.altiplanogo.ui.bienvenida.WelcomeScreen
import com.altiplanogo.ui.components.BottomNavigationBar
import com.altiplanogo.ui.components.PantallaPendiente
import com.altiplanogo.ui.detalle.DetalleScreen
import com.altiplanogo.ui.explorar.ExplorarScreen
import com.altiplanogo.ui.favoritos.FavoritosScreen
import com.altiplanogo.ui.festividades.FestividadesScreen
import com.altiplanogo.ui.gastronomia.GastronomiaScreen
import com.altiplanogo.ui.home.HomeScreen

/** Pantallas que muestran la barra inferior. */
private val rutasConBarra = setOf(Rutas.HOME, Rutas.EXPLORAR, Rutas.FAVORITOS)

/**
 * Mapa de navegación de Altiplano GO.
 *
 * Reglas (Parte III del plan):
 *  - Solo este archivo usa navController.
 *  - Cada pantalla recibe lambdas (onEntrar, onAbrirDetalle, onVolver...).
 *
 * J-04: Scaffold con la barra inferior de Kevin en Inicio, Explorar y Favoritos.
 * Mapa sigue como PantallaPendiente hasta el Sprint 2 (J-08).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    Scaffold(
        // Cada pantalla maneja sus propios márgenes del sistema (safeDrawingPadding),
        // así la bienvenida puede ocupar toda la pantalla.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (rutaActual in rutasConBarra) {
                BottomNavigationBar(
                    rutaActual = rutaActual,
                    onNavegar = { destino -> irASeccion(navController, destino) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.WELCOME,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {

            composable(Rutas.WELCOME) {
                WelcomeScreen(onEntrar = { irAInicio(navController) })
            }

            composable(Rutas.HOME) {
                HomeScreen(
                    onExplorar = { irASeccion(navController, Rutas.EXPLORAR) },
                    onFavoritos = { irASeccion(navController, Rutas.FAVORITOS) },
                    onGastronomia = { navController.navigate(Rutas.GASTRONOMIA) },
                    onFestividades = { navController.navigate(Rutas.FESTIVIDADES) },
                    onMapa = { navController.navigate(Rutas.MAPA) }
                )
            }

            composable(Rutas.EXPLORAR) {
                ExplorarScreen(onAbrirDetalle = { id -> navController.navigate(Rutas.detalle(id)) })
            }

            composable(
                route = Rutas.DETALLE,
                arguments = listOf(navArgument(Rutas.ARG_ID) { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt(Rutas.ARG_ID) ?: return@composable
                DetalleScreen(
                    atractivoId = id,
                    onVolver = { navController.popBackStack() }
                )
            }

            composable(Rutas.FAVORITOS) {
                FavoritosScreen(onAbrirDetalle = { id -> navController.navigate(Rutas.detalle(id)) })
            }

            composable(Rutas.MAPA) {
                PantallaPendiente(
                    titulo = stringResource(R.string.titulo_mapa),
                    onVolver = { navController.popBackStack() }
                )
            }

            composable(Rutas.GASTRONOMIA) {
                GastronomiaScreen(onVolver = { navController.popBackStack() })
            }

            composable(Rutas.FESTIVIDADES) {
                FestividadesScreen(onVolver = { navController.popBackStack() })
            }
        }
    }
}

/** Va a Inicio y saca la Bienvenida de la pila: el botón atrás no vuelve a ella. */
private fun irAInicio(navController: NavHostController) {
    navController.navigate(Rutas.HOME) {
        popUpTo(Rutas.WELCOME) { inclusive = true }
    }
}

/**
 * Cambia de sección (Inicio, Explorar, Favoritos) sin apilar pantallas repetidas:
 * desde cualquier sección, "atrás" vuelve a Inicio y luego cierra la app.
 */
private fun irASeccion(navController: NavHostController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo(Rutas.HOME)
        launchSingleTop = true
    }
}
