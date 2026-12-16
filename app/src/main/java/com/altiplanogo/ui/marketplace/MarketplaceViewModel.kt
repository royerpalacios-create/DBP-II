package com.altiplanogo.ui.marketplace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.altiplanogo.data.model.CategoriaMarket
import com.altiplanogo.data.model.Publicacion
import com.altiplanogo.data.model.Usuario
import com.altiplanogo.data.repository.AuthRepository
import com.altiplanogo.data.repository.MarketplaceRepository
import com.altiplanogo.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Marketplace público: búsqueda, filtro por categoría y "Guardados" (favoritos). */
class MarketplaceViewModel(
    private val market: MarketplaceRepository = AppContainer.marketplace,
    auth: AuthRepository = AppContainer.auth
) : ViewModel() {

    val usuario: StateFlow<Usuario?> = auth.usuario

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _categoria = MutableStateFlow<CategoriaMarket?>(null)
    val categoria: StateFlow<CategoriaMarket?> = _categoria.asStateFlow()

    private val _soloGuardados = MutableStateFlow(false)
    val soloGuardados: StateFlow<Boolean> = _soloGuardados.asStateFlow()

    val resultados: StateFlow<List<Publicacion>> =
        combine(market.publicas, _busqueda, _categoria, _soloGuardados, market.favoritos) { lista, texto, cat, guardados, favs ->
            val q = texto.trim()
            lista.filter { p ->
                (cat == null || p.categoria == cat) &&
                    (!guardados || p.id in favs) &&
                    (q.isEmpty() || p.titulo.contains(q, true) || p.descripcion.contains(q, true) ||
                        p.vendedor.contains(q, true))
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onBusqueda(texto: String) { _busqueda.value = texto }
    fun onCategoria(cat: CategoriaMarket?) { _categoria.value = cat; _soloGuardados.value = false }
    fun onGuardados() { _soloGuardados.value = !_soloGuardados.value; if (_soloGuardados.value) _categoria.value = null }
}
