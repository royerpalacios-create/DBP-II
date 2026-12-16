package com.altiplanogo.ui.navigation

import com.altiplanogo.ui.marketplace.EditarPublicacionScreen
import com.altiplanogo.ui.marketplace.MarketplaceScreen
import com.altiplanogo.ui.marketplace.MisPublicacionesScreen
import com.altiplanogo.ui.marketplace.ModeracionScreen
import com.altiplanogo.ui.marketplace.PublicacionDetalleScreen
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.altiplanogo.ui.negocios.NegociosScreen
import com.altiplanogo.ui.negocios.NegocioDetalleScreen
import com.altiplanogo.ui.itinerarios.ItinerariosScreen
import com.altiplanogo.ui.itinerarios.ItinerarioDetalleScreen
import com.altiplanogo.ui.admin.AdminScreen
import com.altiplanogo.data.model.Lugar
import com.altiplanogo.ui.components.BottomNavigationBar
import com.altiplanogo.ui.detalle.DetalleScreen
import com.altiplanogo.ui.explorar.ExplorarScreen
import com.altiplanogo.ui.favoritos.FavoritosScreen
import com.altiplanogo.ui.festividades.FestividadesScreen
import com.altiplanogo.ui.gastronomia.GastronomiaScreen
import com.altiplanogo.ui.home.HomeScreen
import com.altiplanogo.ui.login.LoginScreen
import com.altiplanogo.ui.mapa.MapaScreen
import com.altiplanogo.ui.onboarding.OnboardingScreen
import com.altiplanogo.ui.perfil.PerfilScreen
import com.altiplanogo.ui.splash.SplashScreen
import kotlinx.coroutines.launch
import com.altiplanogo.ui.splash.EntradaViewModel
import com.altiplanogo.ui.splash.DestinoInicial
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.rememberCoroutineScope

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
 * J-12: Mapa con OpenStreetMap (MapaScreen).
 * Firebase: itinerarios, negocios y panel de administración.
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
                // Con sesión (Firebase) va a Inicio; si ya vio el onboarding (DataStore), a Login.
                val entrada: EntradaViewModel = viewModel()
                val alcance = rememberCoroutineScope()
                SplashScreen(onTerminar = {
                    alcance.launch {
                        val ruta = when (entrada.destino()) {
                            DestinoInicial.INICIO -> Rutas.HOME
                            DestinoInicial.LOGIN -> Rutas.LOGIN
                            DestinoInicial.ONBOARDING -> Rutas.ONBOARDING
                        }
                        irYLimpiarPila(navController, ruta)
                    }
                })
            }

            composable(Rutas.ONBOARDING) {
                // K-11: 3 páginas; "Empezar" y "Omitir" van a Login. Se guarda que ya lo vio.
                val entrada: EntradaViewModel = viewModel()
                OnboardingScreen(onEmpezar = {
                    entrada.marcarOnboardingVisto()
                    irYLimpiarPila(navController, Rutas.LOGIN)
                })
            }

            composable(Rutas.LOGIN) {
                // Firebase Auth: entra a Inicio solo si el servidor acepta las credenciales.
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
                    onFestividades = { navController.navigate(Rutas.FESTIVIDADES) },
                    onMarketplace = { navController.navigate(Rutas.MARKETPLACE) }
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
                    onAbrirDetalle = { id -> navController.navigate(Rutas.detalle(id)) },
                    onAbrirNegocio = { negocioId -> navController.navigate(Rutas.negocio(negocioId)) }
                )
            }

            composable(
                route = Rutas.MAPA_RUTA,
                arguments = listOf(
                    navArgument(Rutas.ARG_ATRACTIVO) {
                        type = NavType.IntType
                        defaultValue = -1 // -1 = sin atractivo elegido
                    }
                )
            ) { entry ->
                // J-12: mapa con un pin por atractivo; la tarjeta abre el Detalle.
                // Si viene desde "Ver en el mapa", se abre centrado en ese atractivo.
                val id = entry.arguments?.getInt(Rutas.ARG_ATRACTIVO) ?: -1
                MapaScreen(
                    atractivoInicial = id.takeIf { it >= 0 },
                    onAbrirDetalle = { otroId -> navController.navigate(Rutas.detalle(otroId)) },
                    onAbrirNegocio = { negocioId ->
                        // Los locales aprobados del marketplace abren su publicación.
                        if (negocioId.startsWith(Rutas.PREFIJO_PUBLICACION)) {
                            navController.navigate(Rutas.publicacion(negocioId.removePrefix(Rutas.PREFIJO_PUBLICACION)))
                        } else {
                            navController.navigate(Rutas.negocio(negocioId))
                        }
                    }
                )
            }

            composable(Rutas.FAVORITOS) {
                FavoritosScreen(onAbrirDetalle = { id -> navController.navigate(Rutas.detalle(id)) })
            }

            composable(Rutas.PERFIL) {
                // K-14
                PerfilScreen(
                    onFavoritos = { irASeccion(navController, Rutas.FAVORITOS) },
                    onItinerarios = { navController.navigate(Rutas.ITINERARIOS) },
                    onNegocios = { navController.navigate(Rutas.NEGOCIOS) },
                    onAdmin = { navController.navigate(Rutas.ADMIN) },
                    onMarketplace = { navController.navigate(Rutas.MARKETPLACE) },
                    onMiNegocio = { navController.navigate(Rutas.MIS_PUBLICACIONES) },
                    onModeracion = { navController.navigate(Rutas.MODERACION) },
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
                    onAbrirDetalle = { otroId -> navController.navigate(Rutas.detalle(otroId)) },
                    onVerEnMapa = { atractivoId -> irASeccion(navController, Rutas.mapa(atractivoId)) }
                )
            }

            composable(Rutas.GASTRONOMIA) {
                GastronomiaScreen(onVolver = { navController.popBackStack() })
            }

            composable(Rutas.FESTIVIDADES) {
                FestividadesScreen(onVolver = { navController.popBackStack() })
            }

            // ---------- Firebase: itinerarios, negocios y administración ----------

            composable(Rutas.ITINERARIOS) {
                ItinerariosScreen(
                    onVolver = { navController.popBackStack() },
                    onAbrir = { id -> navController.navigate(Rutas.itinerario(id)) }
                )
            }

            composable(
                route = Rutas.ITINERARIO_DETALLE,
                arguments = listOf(navArgument(Rutas.ARG_ITINERARIO) { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString(Rutas.ARG_ITINERARIO) ?: return@composable
                ItinerarioDetalleScreen(
                    itinerarioId = id,
                    onVolver = { navController.popBackStack() },
                    onAbrirParada = { parada ->
                        when (parada.tipo) {
                            Lugar.TIPO_ATRACTIVO -> parada.id.toIntOrNull()?.let { navController.navigate(Rutas.detalle(it)) }
                            Lugar.TIPO_NEGOCIO -> navController.navigate(Rutas.negocio(parada.id))
                        }
                    }
                )
            }

            composable(Rutas.NEGOCIOS) {
                NegociosScreen(
                    onVolver = { navController.popBackStack() },
                    onAbrir = { id -> navController.navigate(Rutas.negocio(id)) }
                )
            }

            composable(
                route = Rutas.NEGOCIO_DETALLE,
                arguments = listOf(navArgument(Rutas.ARG_NEGOCIO) { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString(Rutas.ARG_NEGOCIO) ?: return@composable
                NegocioDetalleScreen(negocioId = id, onVolver = { navController.popBackStack() })
            }

            composable(Rutas.ADMIN) {
                AdminScreen(onVolver = { navController.popBackStack() })
            }

            // ---------- Marketplace ----------

            composable(Rutas.MARKETPLACE) {
                MarketplaceScreen(
                    onVolver = { navController.popBackStack() },
                    onAbrir = { id -> navController.navigate(Rutas.publicacion(id)) },
                    onMiNegocio = { navController.navigate(Rutas.MIS_PUBLICACIONES) },
                    onModeracion = { navController.navigate(Rutas.MODERACION) }
                )
            }

            composable(
                route = Rutas.PUBLICACION,
                arguments = listOf(navArgument(Rutas.ARG_PUBLICACION) { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString(Rutas.ARG_PUBLICACION) ?: return@composable
                PublicacionDetalleScreen(
                    publicacionId = id,
                    onVolver = { navController.popBackStack() },
                    onVerMapa = { irASeccion(navController, Rutas.MAPA) }
                )
            }

            composable(Rutas.MIS_PUBLICACIONES) {
                MisPublicacionesScreen(
                    onVolver = { navController.popBackStack() },
                    onNueva = { navController.navigate(Rutas.editarPublicacion(null)) },
                    onEditar = { id -> navController.navigate(Rutas.editarPublicacion(id)) },
                    onVer = { id -> navController.navigate(Rutas.publicacion(id)) }
                )
            }

            composable(
                route = Rutas.EDITAR_PUBLICACION,
                arguments = listOf(navArgument(Rutas.ARG_PUBLICACION) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { entry ->
                EditarPublicacionScreen(
                    publicacionId = entry.arguments?.getString(Rutas.ARG_PUBLICACION),
                    onVolver = { navController.popBackStack() },
                    onGuardado = { navController.popBackStack() }
                )
            }

            composable(Rutas.MODERACION) {
                ModeracionScreen(
                    onVolver = { navController.popBackStack() },
                    onAbrir = { id -> navController.navigate(Rutas.publicacion(id)) }
                )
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