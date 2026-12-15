package com.altiplanogo.data.local

import com.altiplanogo.data.model.Negocio
import com.altiplanogo.data.model.TipoNegocio

/**
 * NEGOCIOS DE DEMOSTRACIÓN. Nombres, teléfonos y horarios son inventados;
 * las coordenadas caen en la ciudad de Puno solo para verlos en el mapa.
 * Se suben a Firestore desde el panel de administración y se muestran con la etiqueta
 * "Dato de muestra", como pide el enunciado.
 */
object NegociosMuestra {
    val lista = listOf(
        Negocio(
            id = "muestra-restaurante-lago",
            nombre = "Restaurante Sabores del Lago",
            tipo = TipoNegocio.RESTAURANTE,
            descripcion = "Cocina puneña: trucha frita, chairo y quinua. Dato de muestra para la demostración.",
            direccion = "Jr. Lima, Cercado de Puno",
            horario = "Lun–Dom 11:00–22:00",
            telefono = "951 000 001",
            latitud = -15.8405, longitud = -70.0262
        ),
        Negocio(
            id = "muestra-cafe-altiplano",
            nombre = "Café Altiplánico",
            tipo = TipoNegocio.RESTAURANTE,
            descripcion = "Café de la selva de Puno y postres de quinua. Dato de muestra.",
            direccion = "Jr. Arequipa, Cercado de Puno",
            horario = "Lun–Sáb 08:00–20:00",
            telefono = "951 000 002",
            latitud = -15.8395, longitud = -70.0245
        ),
        Negocio(
            id = "muestra-picanteria-totorita",
            nombre = "Picantería La Totorita",
            tipo = TipoNegocio.RESTAURANTE,
            descripcion = "Picantes, chairo y thimpo de karachi al estilo de casa. Dato de muestra.",
            direccion = "Jr. Puno, Cercado de Puno",
            horario = "Lun–Dom 10:00–17:00",
            telefono = "951 000 007",
            latitud = -15.8420, longitud = -70.0290
        ),
        Negocio(
            id = "muestra-restaurante-quinua",
            nombre = "Restaurante Quinua Real",
            tipo = TipoNegocio.RESTAURANTE,
            descripcion = "Platos con quinua y trucha del lago, con opciones vegetarianas. Dato de muestra.",
            direccion = "Av. Titicaca, Puno",
            horario = "Lun–Sáb 12:00–22:00",
            telefono = "951 000 008",
            latitud = -15.8375, longitud = -70.0215
        ),
        Negocio(
            id = "muestra-hospedaje-totora",
            nombre = "Hospedaje Casa Totora",
            tipo = TipoNegocio.HOSPEDAJE,
            descripcion = "Habitaciones con calefacción y vista a la bahía. Dato de muestra.",
            direccion = "Av. El Sol, Puno",
            horario = "Recepción 24 h",
            telefono = "951 000 003",
            latitud = -15.8448, longitud = -70.0198
        ),
        Negocio(
            id = "muestra-hostal-titikaka",
            nombre = "Hostal Wiñay",
            tipo = TipoNegocio.HOSPEDAJE,
            descripcion = "Hostal económico cerca del puerto. Dato de muestra.",
            direccion = "Av. Costanera, Puno",
            horario = "Recepción 07:00–23:00",
            telefono = "951 000 004",
            latitud = -15.8352, longitud = -70.0180
        ),
        Negocio(
            id = "muestra-lanchas-uros",
            nombre = "Lanchas Turísticas Bahía",
            tipo = TipoNegocio.TRANSPORTE,
            descripcion = "Paseos en lancha a los Uros y Taquile desde el puerto. Dato de muestra.",
            direccion = "Puerto lacustre de Puno",
            horario = "Salidas 06:30–15:00",
            telefono = "951 000 005",
            latitud = -15.8330, longitud = -70.0150
        ),
        Negocio(
            id = "muestra-agencia-sillustani",
            nombre = "Agencia Rutas del Collao",
            tipo = TipoNegocio.SERVICIO,
            descripcion = "Tours guiados a Sillustani y Chucuito. Dato de muestra.",
            direccion = "Jr. Deústua, Cercado de Puno",
            horario = "Lun–Sáb 09:00–19:00",
            telefono = "951 000 006",
            latitud = -15.8412, longitud = -70.0275
        )
    )
}
