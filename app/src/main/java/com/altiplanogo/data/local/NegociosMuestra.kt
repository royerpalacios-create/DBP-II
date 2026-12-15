package com.altiplanogo.data.local

import com.altiplanogo.data.model.Negocio
import com.altiplanogo.data.model.TipoNegocio

/**
 * NEGOCIOS DEL DIRECTORIO.
 * - Restaurantes: son restaurantes REALES del centro de Puno. Nombre y dirección tomados de
 *   información pública; las coordenadas vienen de OpenStreetMap (© colaboradores de OpenStreetMap).
 *   Horario y teléfono se dejan vacíos cuando no los pudimos confirmar: el responsable los completa.
 * - Hospedaje, transporte y servicio: siguen siendo DATOS DE MUESTRA (nombres inventados) y se
 *   muestran con la etiqueta "Dato de muestra", como pide el enunciado.
 * Se suben a Firestore desde el panel de administración.
 */
object NegociosMuestra {
    val lista = listOf(
        Negocio(
            id = "restaurante-mojsa",
            nombre = "Mojsa Restaurant",
            tipo = TipoNegocio.RESTAURANTE,
            descripcion = "Cocina novoandina con productos de la región, como el ceviche de trucha. Tiene mesas en un balcón frente a la Plaza de Armas.",
            direccion = "Jr. Lima 635, 2.º piso (Plaza de Armas), Puno",
            horario = "",
            telefono = "992 497 939",
            latitud = -15.840510, longitud = -70.027518,
            esMuestra = false
        ),
        Negocio(
            id = "restaurante-la-casona",
            nombre = "La Casona Restaurant",
            tipo = TipoNegocio.RESTAURANTE,
            descripcion = "Cocina andina e internacional en una casona decorada con antigüedades, a media cuadra de la Plaza de Armas.",
            direccion = "Jr. Lima 423, Puno",
            horario = "",
            telefono = "951 608 671",
            latitud = -15.839101, longitud = -70.027949,
            esMuestra = false
        ),
        Negocio(
            id = "restaurante-balcones-de-puno",
            nombre = "Balcones de Puno",
            tipo = TipoNegocio.RESTAURANTE,
            descripcion = "Comida peruana y del altiplano en pleno centro de la ciudad.",
            direccion = "Jr. Libertad 354, Puno",
            horario = "",
            telefono = "",
            latitud = -15.838921, longitud = -70.027832,
            esMuestra = false
        ),
        Negocio(
            id = "restaurante-casa-del-corregidor",
            nombre = "La Casa del Corregidor",
            tipo = TipoNegocio.RESTAURANTE,
            descripcion = "Café bar en una casona colonial junto a la Catedral: cafés, postres y platos ligeros.",
            direccion = "Jr. Deustua, junto a la Catedral, Puno",
            horario = "",
            telefono = "",
            latitud = -15.840509, longitud = -70.028843,
            esMuestra = false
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

    /** Restaurantes de muestra que ya no se usan: el panel de administración los borra de Firestore. */
    val retirados = listOf(
        "muestra-restaurante-lago",
        "muestra-cafe-altiplano",
        "muestra-picanteria-totorita",
        "muestra-restaurante-quinua"
    )
}
