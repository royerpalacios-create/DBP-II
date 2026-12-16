package com.altiplanogo.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

/**
 * Fotos del marketplace sin Firebase Storage (plan gratuito Spark):
 * cada foto se reduce y se comprime a JPEG, y se guarda como texto Base64 en Firestore.
 * - Foto completa: lado mayor 1024 px, calidad 70  → unos 100–200 KB.
 * - Miniatura: lado mayor 320 px, calidad 60        → unos 15–25 KB.
 * Firestore admite documentos de hasta 1 MB, así que cada foto cabe en su propio documento.
 */
object Imagenes {

    const val LADO_FOTO = 1024
    const val LADO_MINIATURA = 320
    const val MAXIMO_FOTOS = 3

    /** Lee una imagen elegida por el usuario y la devuelve en Base64, reducida a [lado] px. */
    suspend fun comprimir(context: Context, uri: Uri, lado: Int, calidad: Int): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                // 1) Solo medir, sin cargar la imagen completa en memoria.
                val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, medidas) }
                var muestra = 1
                while (medidas.outWidth / (muestra * 2) >= lado && medidas.outHeight / (muestra * 2) >= lado) {
                    muestra *= 2
                }
                // 2) Cargar ya reducida y ajustar al tamaño final.
                val opciones = BitmapFactory.Options().apply { inSampleSize = muestra }
                val original = resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opciones)
                } ?: return@runCatching null
                val escala = lado.toFloat() / maxOf(original.width, original.height)
                val final = if (escala < 1f) {
                    Bitmap.createScaledBitmap(
                        original,
                        (original.width * escala).toInt(),
                        (original.height * escala).toInt(),
                        true
                    )
                } else {
                    original
                }
                val salida = ByteArrayOutputStream()
                final.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
                Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
            }.getOrNull()
        }

    /** Convierte el texto Base64 guardado en Firestore en una imagen para Compose. */
    fun decodificar(base64: String): ImageBitmap? =
        runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
}
