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
import com.altiplanogo.ui.components.BottomNavigationBar
import com.altiplanogo.ui.components.PantallaPendiente
import com.altiplanogo.ui.detalle.DetalleScreen
import com.altiplanogo.ui.explorar.ExplorarScreen
import com.altiplanogo.ui.favoritos.FavoritosScreen
import com.altiplanogo.ui.festividades.FestividadesScreen
import com.altiplanogo.ui.gastronomia.GastronomiaScreen
import com.altiplanogo.ui.home.HomeScreen
import com.altiplanogo.ui.login.LoginScreen
import com.altiplanogo.ui.onboarding.OnboardingScreen
import com.altiplanogo.ui.perfil.PerfilScreen
import com.altiplanogo.ui.splash.SplashScreen

/** Pantallas que muestran la barra inferior (las 5 pestañas del diseño Stitch). */
private val rutasConBarra = setOf(
    Rutas.HOME, Rutas.EXPLORAR, Rutas.MAPA, Rutas.FAVORITOS, Rutas.PERFIL
)

/**
 * Mapa de navegación de Altiplano GO.
 *
 * Reglas (Parte III del plan):
 *  - Solo este archivo usa navController.
 *  - Cada pantalla recibe lambdas (onEntrar, onAbrirDetalle, onVolver...).
 *
 * J-11 (rediseño Stitch): flujo Splash → Onboarding → Login → Inicio.
 * Ninguna de esas tres pantallas queda en la pila: "atrás" desde Inicio cierra la app.
 * Splash, Onboarding, Login y Perfil ya usan las pantallas de Kevin (K-11, K-14).
 * Mapa sigue como PantallaPendiente hasta J-12.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    val entradaActual by navController.currentBackStackEntryAsState()
    // "explorar?categoria={categoria}" cuenta como "explorar" para la barra inferior
    val rutaActual = entradaActual?.destination?.route?.substringBefore("?")

    Scaffold(
        // Cada pantalla maneja sus propios márgenes del sistema (safeDrawingPadding),
        // así el Splash y el Onboarding pueden ocupar toda la pantalla.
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
            startDestination = Rutas.SPLASH,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {

            // ---------- Flujo de entrada ----------

            composable(Rutas.SPLASH) {
                // K-11: la barra de carga dura 2 s y luego avisa con onTerminar.
                SplashScreen(onTerminar = { irYLimpiarPila(navController, Rutas.ONBOARDING) })
            }

            composable(Rutas.ONBOARDING) {
                // K-11: 3 páginas; "Empezar" y "Omitir" van a Login.
                OnboardingScreen(onEmpezar = { irYLimpiarPila(navController, Rutas.LOGIN) })
            }

            composable(Rutas.LOGIN) {
                // K-14: solo visual; si el formato es válido entra a Inicio.
                LoginScreen(onIngresar = { irYLimpiarPila(navController, Rutas.HOME) })
            }

            // ---------- Pestañas de la barra inferior ----------

            composable(Rutas.HOME) {
                HomeScreen(
                    onBuscar = { irASeccion(navController, Rutas.EXPLORAR) },
                    onCategoria = { categoria -> irASeccion(navController, Rutas.explorar(categoria)) },
                    onAbrirDetalle = { id -> navController.navigate(Rutas.detalle(id)) },
                    onExplorar = { irASeccion(navController, Rutas.EXPLORAR) },
                    onGastronomia = { navController.navigate(Rutas.GASTRONOMIA) },
                    onFestividades = { navController.navigate(Rutas.FESTIVIDADES) }
                )
            }

            composable(
                route = Rutas.EXPLORAR_RUTA,
                arguments = listOf(
                    navArgument(Rutas.ARG_CATEGORIA) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                ExplorarScreen(
                    categoriaInicial = entry.arguments?.getString(Rutas.ARG_CATEGORIA),
                    onAbrirDetalle = { id -> navController.navigate(Rutas.detalle(id)) }
                )
            }

            composable(Rutas.MAPA) {
                // J-12 reemplaza esto por el mapa real.
                PantallaPendiente(titulo = stringResource(R.string.titulo_mapa))
            }

            composable(Rutas.FAVORITOS) {
                FavoritosScreen(onAbrirDetalle = { id -> navController.navigate(Rutas.detalle(id)) })
            }

            composable(Rutas.PERFIL) {
                // K-14
                PerfilScreen(
                    onFavoritos = { irASeccion(navController, Rutas.FAVORITOS) },
                    onCerrarSesion = { irYLimpiarPila(navController, Rutas.LOGIN) }
                )
            }

            // ---------- Pantallas internas (sin barra) ----------

            composable(
                route = Rutas.DETALLE,
                arguments = listOf(navArgument(Rutas.ARG_ID) { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt(Rutas.ARG_ID) ?: return@composable
                DetalleScreen(
                    atractivoId = id,
                    onVolver = { navController.popBackStack() },
                    onAbrirDetalle = { otroId -> navController.navigate(Rutas.detalle(otroId)) }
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

/**
 * Va a [ruta] y borra toda la pila anterior.
 * Se usa en el flujo Splash → Onboarding → Login → Inicio y al cerrar sesión,
 * para que "atrás" nunca vuelva a esas pantallas.
 */
private fun irYLimpiarPila(navController: NavHostController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo(navController.graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

/**
 * Cambia de pestaña (Inicio, Explorar, Mapa, Favoritos, Perfil) sin apilar pantallas
 * repetidas: desde cualquier pestaña, "atrás" vuelve a Inicio y luego cierra la app.
 */
private fun irASeccion(navController: NavHostController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo(Rutas.HOME)
        launchSingleTop = true
    }
}