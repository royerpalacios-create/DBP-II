package com.altiplanogo.data.repository

import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Festividad
import com.altiplanogo.data.model.Plato
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * CONTRATO DE DATOS (C-01). Una vez en develop, no se cambia sin avisar al grupo.
 *
 * Firebase: [atractivos] emite la lista cada vez que cambia en Firestore.
 * Las funciones sin flujo devuelven la última lista recibida.
 */
interface TurismoRepository {
    val favoritos: Flow<Set<Int>> // ids marcados; emite cada cambio
    val atractivos: StateFlow<List<Atractivo>>
    fun obtenerAtractivos(): List<Atractivo>
    fun obtenerPorId(id: Int): Atractivo?
    fun buscar(texto: String, categoria: String? = null): List<Atractivo>
    fun obtenerCategorias(): List<String>
    fun obtenerPlatos(): List<Plato>
    fun obtenerFestividades(): List<Festividad>
    suspend fun alternarFavorito(id: Int)
}
