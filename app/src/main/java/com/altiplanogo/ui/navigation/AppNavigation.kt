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
import com.altiplanogo.ui.components.Accion
import com.altiplanogo.ui.components.PantallaPendiente

/**
 * Mapa de navegación de Altiplano GO.
 *
 * Reglas (Parte III del plan):
 *  - Solo este archivo usa navController.
 *  - Cada pantalla recibe lambdas (onEntrar, onAbrirDetalle, onVolver...).
 *
 * Hoy todas las rutas muestran PantallaPendiente con botones para probar la navegación.
 * Cuando Kevin entregue cada pantalla, se reemplaza SOLO la llamada dentro de su composable(...).
 * Ejemplo para mañana:
 *     composable(Rutas.WELCOME) { WelcomeScreen(onEntrar = { irAInicio(navController) }) }
 */
@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Rutas.WELCOME) {

        composable(Rutas.WELCOME) {
            PantallaPendiente(
                titulo = stringResource(R.string.titulo_bienvenida),
                acciones = listOf(
                    Accion(stringResource(R.string.accion_entrar)) { irAInicio(navController) }
                )
            )
        }

        composable(Rutas.HOME) {
            PantallaPendiente(
                titulo = stringResource(R.string.titulo_inicio),
                acciones = listOf(
                    Accion(stringResource(R.string.accion_explorar)) { navController.navigate(Rutas.EXPLORAR) },
                    Accion(stringResource(R.string.accion_favoritos)) { navController.navigate(Rutas.FAVORITOS) },
                    Accion(stringResource(R.string.accion_mapa)) { navController.navigate(Rutas.MAPA) },
                    Accion(stringResource(R.string.accion_gastronomia)) { navController.navigate(Rutas.GASTRONOMIA) },
                    Accion(stringResource(R.string.accion_festividades)) { navController.navigate(Rutas.FESTIVIDADES) }
                )
            )
        }

        composable(Rutas.EXPLORAR) {
            PantallaPendiente(
                titulo = stringResource(R.string.titulo_explorar),
                acciones = listOf(
                    Accion(stringResource(R.string.accion_abrir_detalle, 1)) {
                        navController.navigate(Rutas.detalle(1))
                    }
                ),
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument(Rutas.ARG_ID) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(Rutas.ARG_ID) ?: return@composable
            PantallaPendiente(
                titulo = stringResource(R.string.titulo_detalle, id),
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.FAVORITOS) {
            PantallaPendiente(
                titulo = stringResource(R.string.titulo_favoritos),
                acciones = listOf(
                    Accion(stringResource(R.string.accion_abrir_detalle, 2)) {
                        navController.navigate(Rutas.detalle(2))
                    }
                ),
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.MAPA) {
            PantallaPendiente(
                titulo = stringResource(R.string.titulo_mapa),
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.GASTRONOMIA) {
            PantallaPendiente(
                titulo = stringResource(R.string.titulo_gastronomia),
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.FESTIVIDADES) {
            PantallaPendiente(
                titulo = stringResource(R.string.titulo_festividades),
                onVolver = { navController.popBackStack() }
            )
        }
    }
}

/** Va a Inicio y saca la Bienvenida de la pila: el botón atrás no vuelve a ella. */
private fun irAInicio(navController: NavHostController) {
    navController.navigate(Rutas.HOME) {
        popUpTo(Rutas.WELCOME) { inclusive = true }
    }
}
