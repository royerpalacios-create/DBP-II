package com.altiplanogo.di

import android.content.Context
import com.altiplanogo.data.preferencias.PreferenciasRepository
import com.altiplanogo.data.preferencias.PreferenciasRepositoryDataStore
import com.altiplanogo.data.remote.MapeoFirestore
import com.altiplanogo.data.remote.RecursosImagen
import com.altiplanogo.data.repository.AdminRepository
import com.altiplanogo.data.repository.AdminRepositoryFirebase
import com.altiplanogo.data.repository.AuthRepository
import com.altiplanogo.data.repository.AuthRepositoryFirebase
import com.altiplanogo.data.repository.ItinerariosRepository
import com.altiplanogo.data.repository.MarketplaceRepository
import com.altiplanogo.data.repository.MarketplaceRepositoryFirebase
import com.altiplanogo.data.repository.ItinerariosRepositoryFirebase
import com.altiplanogo.data.repository.NegociosRepository
import com.altiplanogo.data.repository.NegociosRepositoryFirebase
import com.altiplanogo.data.repository.ResenasRepository
import com.altiplanogo.data.repository.ResenasRepositoryFirebase
import com.altiplanogo.data.repository.TurismoRepository
import com.altiplanogo.data.repository.TurismoRepositoryFirebase
import com.altiplanogo.data.rutas.RutasRepository
import com.altiplanogo.data.rutas.RutasRepositoryOsrm
import com.altiplanogo.data.ubicacion.UbicacionRepository
import com.altiplanogo.data.ubicacion.UbicacionRepositoryAndroid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Contenedor de dependencias manual.
 *
 * Es el ÚNICO lugar que decide qué implementación usa la app.
 * Los ViewModels lo reciben así:
 *
 *     class PerfilViewModel(
 *         private val auth: AuthRepository = AppContainer.auth
 *     ) : ViewModel()
 *
 * Backend: Firebase Authentication + Cloud Firestore.
 */
object AppContainer {

    lateinit var auth: AuthRepository
        private set
    lateinit var repositorio: TurismoRepository
        private set
    lateinit var negocios: NegociosRepository
        private set
    lateinit var resenas: ResenasRepository
        private set
    lateinit var itinerarios: ItinerariosRepository
        private set
    lateinit var admin: AdminRepository
        private set
    lateinit var ubicacion: UbicacionRepository
        private set
    lateinit var preferencias: PreferenciasRepository
        private set
    lateinit var rutas: RutasRepository
        private set
    lateinit var marketplace: MarketplaceRepository
        private set

    /** Vive mientras viva la app: mantiene escuchando los datos del usuario. */
    private val alcanceApp = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var inicializado = false

    fun init(context: Context) {
        if (inicializado) return
        val mapeo = MapeoFirestore(RecursosImagen(context.applicationContext))
        auth = AuthRepositoryFirebase()
        repositorio = TurismoRepositoryFirebase(auth, alcanceApp, mapeo)
        negocios = NegociosRepositoryFirebase(mapeo)
        resenas = ResenasRepositoryFirebase(auth, mapeo)
        itinerarios = ItinerariosRepositoryFirebase(auth, alcanceApp, mapeo)
        admin = AdminRepositoryFirebase(mapeo)
        ubicacion = UbicacionRepositoryAndroid(context.applicationContext)
        preferencias = PreferenciasRepositoryDataStore(context.applicationContext)
        rutas = RutasRepositoryOsrm()
        marketplace = MarketplaceRepositoryFirebase(auth, alcanceApp)
        inicializado = true
    }
}
