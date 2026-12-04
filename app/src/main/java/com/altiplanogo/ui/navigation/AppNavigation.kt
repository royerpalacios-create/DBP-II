package com.altiplanogo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.altiplanogo.R
import com.altiplanogo.ui.bienvenida.WelcomeScreen
import com.altiplanogo.ui.components.PantallaPendiente
import com.altiplanogo.ui.detalle.DetalleScreen
import com.altiplanogo.ui.explorar.ExplorarScreen
import com.altiplanogo.ui.favoritos.FavoritosScreen
import com.altiplanogo.ui.festividades.FestividadesScreen
import com.altiplanogo.ui.gastronomia.GastronomiaScreen
import com.altiplanogo.ui.home.HomeScreen

/**
 * Mapa de navegación de Altiplano GO.
 *
 * Reglas (Parte III del plan):
 *  - Solo este archivo usa navController.
 *  - Cada pantalla recibe lambdas (onEntrar, onAbrirDetalle, onVolver...).
 *
 * K-02..K-05 (Kevin): Bienvenida, Inicio, Explorar, Detalle, Favoritos, Gastronomía y
 * Festividades ya usan sus pantallas reales. Solo Mapa sigue como PantallaPendiente (J-08, Sprint 2).
 */
@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Rutas.WELCOME) {

        composable(Rutas.WELCOME) {
            WelcomeScreen(onEntrar = { irAInicio(navController) })
        }

        composable(Rutas.HOME) {
            HomeScreen(
                onExplorar = { navController.navigate(Rutas.EXPLORAR) },
                onFavoritos = { navController.navigate(Rutas.FAVORITOS) },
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

/** Va a Inicio y saca la Bienvenida de la pila: el botón atrás no vuelve a ella. */
private fun irAInicio(navController: NavHostController) {
    navController.navigate(Rutas.HOME) {
        popUpTo(Rutas.WELCOME) { inclusive = true }
    }
}
