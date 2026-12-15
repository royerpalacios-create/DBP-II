package com.altiplanogo.data.remote

import android.annotation.SuppressLint
import android.content.Context
import com.altiplanogo.R

/**
 * Las fotos siguen dentro de la app (res/drawable). En Firestore se guarda su NOMBRE
 * ("foto_uros_1") y aquí se convierte al id que usa painterResource.
 */
class RecursosImagen(private val context: Context) {

    fun nombre(recurso: Int): String =
        runCatching { context.resources.getResourceEntryName(recurso) }.getOrDefault("")

    /** Id del drawable con ese nombre, o null si el nombre está vacío o no existe en la app. */
    @SuppressLint("DiscouragedApi") // se busca por nombre porque el dato viene de Firestore
    fun idONull(nombre: String?): Int? {
        if (nombre.isNullOrBlank() || nombre.startsWith("placeholder")) return null
        val id = context.resources.getIdentifier(nombre, "drawable", context.packageName)
        return if (id != 0) id else null
    }

    fun id(nombre: String?): Int = idONull(nombre) ?: R.drawable.placeholder_atractivo
}
