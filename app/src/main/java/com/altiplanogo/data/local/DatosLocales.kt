package com.altiplanogo.data.local

import com.altiplanogo.R
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Categoria
import com.altiplanogo.data.model.Festividad
import com.altiplanogo.data.model.Plato

object DatosLocales {

    // Se conserva como imagen provisional para platos y festividades; C-11 cambia las fichas de atractivos.
    private val imagenProvisional = R.drawable.placeholder_atractivo

    // Calificaciones ilustrativas para la maqueta: no son reseñas verificadas ni provienen de usuarios.
    val atractivos = listOf(
        Atractivo(
            id = 1,
            nombre = "Lago Titicaca",
            categoria = Categoria.NATURALEZA,
            descripcionCorta = "Gran lago altoandino compartido por Perú y Bolivia, rodeado de paisajes y comunidades del altiplano.",
            descripcionCompleta = "El lago Titicaca se encuentra a unos 3,810 m s. n. m. y forma parte de la frontera entre Perú y Bolivia. En la bahía de Puno se organizan recorridos lacustres hacia las islas y comunidades del lago. Es un paisaje natural y cultural de gran importancia para la región; las condiciones y rutas dependen del punto de visita elegido.",
            imagen = R.drawable.foto_lago_titicaca_1,
            latitud = -15.8402,
            longitud = -70.02,
            fuente = "MINCETUR: SIG Destino Lago Titicaca y ficha 960 (Uros; altura referencial).",
            calificacion = 4.8,
            altitud = 3810,
            duracion = "2–3 h",
            galeria = listOf(R.drawable.foto_lago_titicaca_2, R.drawable.foto_lago_titicaca_3),
            comoLlegar = "Desde Puno, dirígete al puerto lacustre y toma una embarcación autorizada hacia el sector que quieras visitar. La longitud del punto del mapa es referencial para la bahía de Puno. Duración sugerida: 2–3 h, estimada y sin contar traslados.",
            recomendaciones = listOf(
                "Aclimátate a la altura, hidrátate y lleva protección solar.",
                "Consulta el estado del lago y la salida de embarcaciones antes de viajar.",
                "Respeta las indicaciones de las comunidades y no dejes residuos."
            )
        ),
        Atractivo(
            id = 2,
            nombre = "Islas Uros",
            categoria = Categoria.CULTURA,
            descripcionCorta = "Islas flotantes construidas con totora y habitadas por comunidades uro en la bahía de Puno.",
            descripcionCompleta = "Las Islas Flotantes de los Uros se ubican en la bahía de Puno, dentro de la Reserva Nacional del Titicaca, a unos 6 km de la ciudad. Las islas se construyen y mantienen con capas de totora, una planta acuática del lago. La visita permite conocer prácticas comunitarias vinculadas al uso de la totora, la pesca y la vida lacustre; hazlo con respeto a la comunidad anfitriona.",
            imagen = R.drawable.foto_uros_1,
            latitud = -15.8000,
            longitud = -69.9667,
            fuente = "MINCETUR: ficha de inventario 960, Islas Flotantes de los Uros.",
            calificacion = 4.7,
            altitud = 3810,
            duracion = "2–3 h",
            galeria = listOf(R.drawable.foto_uros_2, R.drawable.foto_uros_3),
            comoLlegar = "Desde la Plaza de Armas de Puno, camina aproximadamente 1.5 km (15 min) hasta el puerto. Desde allí, la lancha recorre cerca de 6 km (30 min) hasta las islas. La ficha de MINCETUR registra visita todo el año, entre 06:00 y 15:00; confirma salidas localmente. La duración sugerida de 2–3 h incluye navegación y es estimada.",
            recomendaciones = listOf(
                "Pide permiso antes de fotografiar a personas o ingresar a espacios comunitarios.",
                "Lleva una capa cortaviento y protección solar para el trayecto en lancha.",
                "Sigue las indicaciones de la comunidad y de la Reserva Nacional."
            )
        ),
        Atractivo(
            id = 3,
            nombre = "Isla Taquile",
            categoria = Categoria.CULTURA,
            descripcionCorta = "Isla del Titicaca reconocida por su tradición textil, inscrita por UNESCO como patrimonio cultural inmaterial.",
            descripcionCompleta = "Taquile es una isla del lago Titicaca, a unos 36 km al este de Puno, en el distrito de Amantaní. La comunidad mantiene una tradición textil practicada por personas de distintas edades; UNESCO la inscribió en la Lista Representativa del Patrimonio Cultural Inmaterial en 2008, tras su proclamación original en 2005. El recorrido incluye caminos y subidas, con vistas del lago y espacios de vida comunitaria.",
            imagen = R.drawable.foto_taquile_1,
            latitud = -15.7667,
            longitud = -69.6833,
            fuente = "MINCETUR: ficha 959, Isla Taquile; UNESCO: elemento 00166.",
            calificacion = 4.8,
            altitud = 3950,
            duracion = "2–3 h",
            galeria = listOf(R.drawable.foto_taquile_2, R.drawable.foto_taquile_3),
            comoLlegar = "Desde la Plaza de Armas de Puno, llega al puerto lacustre y toma una lancha a Taquile: MINCETUR registra 36 km y 3 h de lancha por tramo. En la isla se accede a pie; desde Puerto Chilcano hay una subida de 540 gradas y un sendero. Reserva 2–3 h para la visita a la isla (estimado), además del viaje en lancha.",
            recomendaciones = listOf(
                "Usa calzado cómodo: hay escalinatas y senderos con pendientes.",
                "Aclimátate a la altura y calcula el tiempo de navegación de ida y vuelta.",
                "Compra artesanía directamente a la comunidad y solicita permiso para fotos."
            )
        ),
        Atractivo(
            id = 4,
            nombre = "Sillustani",
            categoria = Categoria.LUGARES,
            descripcionCorta = "Complejo funerario prehispánico de chullpas junto a la laguna Umayo.",
            descripcionCompleta = "El Complejo Arqueológico de Sillustani, en el distrito de Atuncolla, es un centro funerario de aproximadamente 60 hectáreas con 91 torres funerarias o chullpas. Se encuentra en una península junto a la laguna Umayo. Entre sus estructuras destaca la chullpa conocida como del Lagarto. El sitio reúne construcciones de distintas etapas de las sociedades Colla e Inca del altiplano.",
            imagen = R.drawable.foto_sillustani_1,
            latitud = -15.7214,
            longitud = -70.1586,
            fuente = "MINCETUR: ficha de inventario 424; Ministerio de Cultura: reapertura y ubicación de Sillustani.",
            calificacion = 4.8,
            altitud = 3902,
            duracion = "2–3 h",
            galeria = listOf(R.drawable.foto_sillustani_2, R.drawable.foto_sillustani_3),
            comoLlegar = "Desde Puno, toma transporte hacia la carretera Puno–Juliaca y el desvío a Atuncolla; continúa hasta el estacionamiento de Sillustani. MINCETUR registra un tramo final de unos 500 m a pie. El Ministerio de Cultura sitúa el complejo a 31 km de Puno. Calcula 2–3 h para el recorrido (estimado).",
            recomendaciones = listOf(
                "Permanece en los senderos y no toques ni escales las chullpas.",
                "Lleva abrigo: el viento junto a la laguna puede ser intenso.",
                "Confirma horarios y tarifas vigentes con la administración del sitio."
            )
        ),
        Atractivo(
            id = 5,
            nombre = "Chucuito — Inka Uyo",
            categoria = Categoria.CULTURA,
            descripcionCorta = "Sitio arqueológico de Chucuito, antigua capital Lupaca, junto al templo de Santo Domingo.",
            descripcionCompleta = "Inka Uyo es un sitio arqueológico ubicado en la ciudad de Chucuito, a unos 18 km al sur de Puno. MINCETUR describe un recinto de estilo inca con muros de piedra labrada, cuya función original no está establecida con certeza. La denominación popular «Templo de la Fertilidad» no debe presentarse como una conclusión arqueológica: la ficha de MINCETUR advierte que esa interpretación carece de respaldo histórico documentado.",
            imagen = R.drawable.foto_chucuito_1,
            latitud = -15.8947,
            longitud = -69.8889,
            fuente = "MINCETUR: ficha de inventario 425, Sitio Arqueológico Inka Uyu.",
            calificacion = 4.4,
            altitud = 3873,
            duracion = "1–2 h",
            galeria = listOf(R.drawable.foto_chucuito_2, R.drawable.foto_chucuito_3),
            comoLlegar = "Desde Puno, toma una combi hacia Chucuito (MINCETUR registra 18 km y unos 20 min). Desde la plaza de armas, el sitio queda a unos 300 m, aproximadamente 5 min a pie. La visita puede tomar 1–2 h (estimado).",
            recomendaciones = listOf(
                "Interpreta el sitio como patrimonio arqueológico; evita repetir leyendas como hechos comprobados.",
                "Respeta las piedras y las indicaciones de conservación.",
                "MINCETUR lista visita diaria de 08:00 a 16:00; confirma el horario antes de salir."
            )
        ),
        Atractivo(
            id = 6,
            nombre = "Pucará",
            categoria = Categoria.LUGARES,
            descripcionCorta = "Localidad de Lampa cuyo Museo Lítico conserva estelas y monolitos de la cultura Pukara.",
            descripcionCompleta = "Pucará, en la provincia de Lampa, es un destino cultural asociado a la cultura preincaica Pukara. El Museo Lítico de Pukara, administrado por el Ministerio de Cultura, conserva estelas de granito y monolitos con figuras zoomorfas y antropomorfas. El museo está en Jr. Lima s/n y el horario publicado es de martes a domingo, de 08:30 a 17:30. La altitud mostrada es una estimación topográfica para el punto del mapa.",
            imagen = R.drawable.foto_pucara_1,
            latitud = -15.0420,
            longitud = -70.3681,
            fuente = "Ministerio de Cultura: Museo Lítico de Pukara; altura aproximada SRTM 90 m vía OpenTopoData.",
            calificacion = 4.5,
            altitud = 3884,
            duracion = "1–2 h",
            galeria = listOf(R.drawable.foto_pucara_2, R.drawable.foto_pucara_3),
            comoLlegar = "Llega a la localidad de Pucará y dirígete al Museo Lítico, en Jr. Lima s/n. La página del Ministerio de Cultura publica el horario de martes a domingo, 08:30–17:30; confirma el traslado y la apertura antes del viaje. Reserva 1–2 h para visitar el museo (estimado).",
            recomendaciones = listOf(
                "Planifica la visita dentro del horario publicado por el Ministerio de Cultura.",
                "No toques las piezas expuestas ni uses flash donde esté restringido.",
                "Si visitas otros espacios de la localidad, consulta previamente su acceso."
            )
        ),
        Atractivo(
            id = 7,
            nombre = "Cañón de Tinajani",
            categoria = Categoria.NATURALEZA,
            descripcionCorta = "Paisaje geológico de formaciones sedimentarias rojizas, a 14 km al sur de Ayaviri.",
            descripcionCompleta = "El Cañón de Tinajani, en la provincia de Melgar, comprende unas 250 hectáreas de formaciones sedimentarias rojizas. MINCETUR registra una altitud de 3,960 m s. n. m. y lo ubica a 14 km al sur de Ayaviri. Es un paisaje de interés geológico y cultural, visitado para caminatas, observación del entorno y actividades comunitarias. El acceso requiere coordinación previa con la comunidad de Tinajani.",
            imagen = R.drawable.foto_tinajani_1,
            latitud = -14.9833,
            longitud = -70.6167,
            fuente = "MINCETUR: ficha de inventario 462, Cañón de Tinajani.",
            calificacion = 4.7,
            altitud = 3960,
            duracion = "2–3 h",
            galeria = listOf(R.drawable.foto_tinajani_2),
            comoLlegar = "Desde Ayaviri, el inventario de MINCETUR registra unos 14 km y 21 min en automóvil hasta Tinajani. El ingreso es libre, previa coordinación con la comunidad. Confirma el acceso y el estado de la ruta antes de salir. Calcula 2–3 h para el recorrido (estimado).",
            recomendaciones = listOf(
                "Coordina la visita con la comunidad local antes de ingresar.",
                "Lleva agua, abrigo y calzado para terreno irregular; el sitio está a gran altitud.",
                "No subas a formaciones inestables ni dejes residuos."
            )
        ),
        Atractivo(
            id = 8,
            nombre = "Cutimbo",
            categoria = Categoria.LUGARES,
            descripcionCorta = "Complejo arqueológico de Pichacani-Laraqueri con estructuras funerarias tipo chullpa.",
            descripcionCompleta = "Cutimbo es un complejo arqueológico del distrito de Pichacani-Laraqueri, en la región Puno. El Ministerio de Cultura describe estructuras funerarias tipo chullpa y técnicas constructivas vinculadas a las sociedades prehispánicas del altiplano. La altitud mostrada es una estimación topográfica para el punto del mapa (modelo SRTM de 90 m), no una cifra publicada en la nota del Ministerio de Cultura.",
            imagen = R.drawable.foto_cutimbo_1,
            latitud = -16.0167,
            longitud = -70.0500,
            fuente = "Ministerio de Cultura: nota sobre Cutimbo (04-05-2026); altura aproximada SRTM 90 m vía OpenTopoData.",
            calificacion = 4.5,
            altitud = 3943,
            duracion = "1–2 h",
            galeria = listOf(R.drawable.foto_cutimbo_2, R.drawable.foto_cutimbo_3),
            comoLlegar = "El sitio se encuentra en el distrito de Pichacani-Laraqueri. Organiza el traslado desde Puno con un operador o contacto local y confirma previamente el acceso y horario con la Dirección Desconcentrada de Cultura de Puno; la fuente consultada no publica una ruta detallada. La visita sugerida dura 1–2 h (estimado); confirma previamente la apertura.",
            recomendaciones = listOf(
                "Confirma con la autoridad cultural local si el acceso está habilitado el día de la visita.",
                "Respeta las estructuras, permanece en los recorridos habilitados y no muevas piedras.",
                "Lleva agua, protección solar y abrigo para las condiciones del altiplano."
            )
        ),
        // ---------- Aventura ----------
        Atractivo(
            id = 9,
            nombre = "Kayak a las islas Uros",
            categoria = Categoria.AVENTURA,
            descripcionCorta = "Remar desde el puerto de Puno hasta las islas flotantes, entre totorales del lago Titicaca.",
            descripcionCompleta = "Operadores de Puno organizan salidas en kayak desde el puerto de la ciudad hacia las islas flotantes de los Uros, dentro de la Reserva Nacional del Titicaca. Antes de salir se dan indicaciones de seguridad y de técnica de remo; luego se navega entre totorales hasta las islas, donde la comunidad recibe a los visitantes. Es una forma activa de conocer la bahía de Puno.",
            imagen = R.drawable.foto_uros_2,
            latitud = -15.835746,
            longitud = -70.015473,
            fuente = "Operadores de turismo de Puno (salidas en kayak a los Uros); ubicación del Puerto Puno según OpenStreetMap.",
            calificacion = 4.6,
            altitud = 3810,
            duracion = "3–4 h",
            galeria = listOf(R.drawable.foto_lago_titicaca_3, R.drawable.foto_uros_3),
            comoLlegar = "El punto de partida es el Puerto Puno, en la Av. Titicaca, a unos 15 minutos a pie de la Plaza de Armas. Reserva con un operador autorizado: suelen incluir el kayak, el chaleco salvavidas y un guía. Duración aproximada: 3–4 h.",
            recomendaciones = listOf(
                "Usa siempre el chaleco salvavidas y sigue al guía.",
                "Sal por la mañana: por la tarde suele aumentar el viento en el lago.",
                "Lleva protección solar, gorro y ropa que se pueda mojar."
            )
        ),
        Atractivo(
            id = 10,
            nombre = "Caminata en el Cañón de Tinajani",
            categoria = Categoria.AVENTURA,
            descripcionCorta = "Senderos entre gigantescas formaciones rocosas, entre 3,960 y 4,150 m s. n. m.",
            descripcionCompleta = "El Cañón de Tinajani, cerca de Ayaviri, tiene rutas de caminata de distinta dificultad entre sus formaciones de roca labradas por la erosión. Los recorridos van desde paseos cortos hasta subidas más exigentes, aproximadamente entre 3,960 y 4,150 m s. n. m. Es una buena opción para quienes buscan trekking y paisaje en el norte de Puno.",
            imagen = R.drawable.foto_tinajani_2,
            latitud = -14.9833,
            longitud = -70.6167,
            fuente = "MINCETUR: ficha de inventario 462, Cañón de Tinajani; guías de excursiones locales (altitudes de las caminatas).",
            calificacion = 4.6,
            altitud = 3960,
            duracion = "2–4 h",
            galeria = listOf(R.drawable.foto_tinajani_1),
            comoLlegar = "Desde Ayaviri son unos 14 km hasta el cañón (alrededor de 20 minutos en auto o mototaxi). Desde Puno, el viaje hasta Ayaviri por Juliaca toma unas 2 h 30 min. Coordina la visita con la comunidad de Tinajani.",
            recomendaciones = listOf(
                "Elige la ruta según tu condición física y la aclimatación a la altura.",
                "Lleva agua, abrigo cortaviento y calzado de trekking.",
                "No escales formaciones inestables y quédate en los senderos."
            )
        ),
        Atractivo(
            id = 11,
            nombre = "Mirador Kuntur Wasi",
            categoria = Categoria.AVENTURA,
            descripcionCorta = "La \"Casa del Cóndor\": más de 700 escalones hasta una vista de Puno y la bahía.",
            descripcionCompleta = "Kuntur Wasi significa \"Casa del Cóndor\" en quechua. Es un mirador construido en homenaje al cóndor andino, en un cerro de la ciudad de Puno, a unos 3,990 m s. n. m. Se llega subiendo más de 700 escalones, y desde arriba se ve toda la ciudad y la bahía del lago Titicaca. Es muy visitado al atardecer.",
            imagen = R.drawable.foto_lago_titicaca_2,
            latitud = -15.847158,
            longitud = -70.029975,
            fuente = "Guías de turismo de Puno (altitud y escalinata); ubicación según OpenStreetMap. Foto: bahía de Puno (vista referencial).",
            calificacion = 4.5,
            altitud = 3990,
            duracion = "1–2 h",
            comoLlegar = "Desde la Plaza de Armas se puede subir a pie por las escalinatas (más de 700 escalones) o tomar un taxi de 5 a 7 minutos hasta cerca de la cima.",
            recomendaciones = listOf(
                "Sube despacio: a esta altura la escalinata cansa más de lo normal.",
                "Ve al atardecer para la mejor vista de la bahía y lleva abrigo.",
                "Visítalo de día o acompañado y no dejes residuos."
            )
        ),
        Atractivo(
            id = 12,
            nombre = "Caminata a Pachatata y Pachamama",
            categoria = Categoria.AVENTURA,
            descripcionCorta = "Subida a las dos cumbres sagradas de la isla Amantaní, con restos ceremoniales y vista al lago.",
            descripcionCompleta = "La isla Amantaní tiene dos cerros, Pachatata (Padre Tierra) y Pachamama (Madre Tierra), ambos de más de 4,000 m s. n. m. y coronados por antiguos recintos ceremoniales. Los senderos suben entre andenes de cultivo y ofrecen vistas del lago Titicaca; al atardecer la vista es especialmente bonita. La isla no tiene autos, así que todo se recorre a pie.",
            imagen = R.drawable.foto_amantani,
            latitud = -15.672493,
            longitud = -69.717080,
            fuente = "Guías de turismo sobre la isla Amantaní; ubicación de Pachamama según OpenStreetMap. Foto: Ingo Mehling (Wikimedia Commons, CC BY-SA 4.0).",
            calificacion = 4.7,
            altitud = 4000,
            duracion = "2–3 h",
            galeria = listOf(R.drawable.foto_taquile_3),
            comoLlegar = "Desde el puerto de Puno salen lanchas a Amantaní por la mañana; lo usual es visitarla con un tour de dos días que incluye alojamiento con una familia de la isla. Desde el pueblo, la subida a cualquiera de las dos cumbres se hace a pie.",
            recomendaciones = listOf(
                "Sube despacio y descansa: la caminata supera los 4,000 m de altura.",
                "Lleva linterna si vas al atardecer, para el regreso.",
                "Respeta los recintos ceremoniales: algunos siguen usándose para ofrendas."
            )
        ),
        Atractivo(
            id = 13,
            nombre = "Kayak y caminata en Llachón",
            categoria = Categoria.AVENTURA,
            descripcionCorta = "Turismo rural comunitario en la península de Capachica, con kayak, playas y senderos junto al lago.",
            descripcionCompleta = "Llachón es una comunidad de la península de Capachica, a orillas del lago Titicaca, conocida por su turismo rural comunitario. Desde la península salen rutas de kayak (por ejemplo, unos 5 km entre Capachica y Llachón) y caminatas por la orilla. En la zona hay playas del lago como Chifrón y Ccotos.",
            imagen = R.drawable.foto_capachica,
            latitud = -15.72292,
            longitud = -69.78393,
            fuente = "Guías de turismo sobre Llachón y Capachica; ubicación según OpenStreetMap. Foto: Miro Denck (Wikimedia Commons, CC BY-SA 4.0).",
            calificacion = 4.6,
            altitud = 3810,
            duracion = "Medio día o 1 día",
            comoLlegar = "Se llega por carretera desde Puno pasando por el distrito de Capachica, o con un operador que organice el kayak y el traslado. Para quedarte a dormir, coordina con las familias o asociaciones de turismo rural de Llachón.",
            recomendaciones = listOf(
                "Usa chaleco salvavidas y sal con guía para el kayak.",
                "Lleva protección solar fuerte: en el lago el sol y el viento son intensos.",
                "Apoya a la comunidad comprando y alojándote con familias locales."
            )
        ),
        // ---------- Artesanía ----------
        Atractivo(
            id = 14,
            nombre = "Arte textil de Taquile",
            categoria = Categoria.ARTESANIA,
            descripcionCorta = "Tejidos reconocidos por la UNESCO como Patrimonio Cultural Inmaterial de la Humanidad.",
            descripcionCompleta = "En la isla Taquile el tejido es parte de la vida diaria y lo practican hombres y mujeres. Los varones tejen a mano chullos y otras prendas, y las mujeres trabajan en telar fajas, chuspas y chalecos. Su arte textil fue proclamado Obra Maestra del Patrimonio Oral e Inmaterial de la Humanidad por la UNESCO en 2005 e inscrito en su Lista Representativa en 2008.",
            imagen = R.drawable.foto_taquile_2,
            latitud = -15.7667,
            longitud = -69.6833,
            fuente = "UNESCO: \"Taquile y su arte textil\" (Lista Representativa del Patrimonio Cultural Inmaterial).",
            calificacion = 4.8,
            altitud = 3950,
            duracion = "Medio día (con la visita a la isla)",
            galeria = listOf(R.drawable.foto_taquile_1),
            comoLlegar = "Taquile se visita en lancha desde el puerto de Puno; el viaje dura unas 3 horas. Los tejidos se venden en la tienda comunal de la plaza principal de la isla.",
            recomendaciones = listOf(
                "Compra directamente a la comunidad para apoyar a los tejedores.",
                "Pregunta el significado de los diseños: cada prenda cuenta algo de la vida de la isla.",
                "Pide permiso antes de fotografiar a las personas."
            )
        ),
        Atractivo(
            id = 15,
            nombre = "Artesanía de totora de los Uros",
            categoria = Categoria.ARTESANIA,
            descripcionCorta = "Balsas, canastas y adornos hechos con totora, la planta del lago con la que se construyen las islas.",
            descripcionCompleta = "La totora es una planta acuática del lago Titicaca. Con ella las familias uros construyen sus islas flotantes y también elaboran artesanías: balsas en miniatura, canastas, esteras y adornos, además de coloridos bordados. Se venden en las mismas islas a quienes las visitan.",
            imagen = R.drawable.foto_uros_3,
            latitud = -15.8000,
            longitud = -69.9667,
            fuente = "MINCETUR: ficha de inventario 960, Islas Flotantes de los Uros; reportajes sobre la artesanía de totora.",
            calificacion = 4.5,
            altitud = 3810,
            duracion = "1 h (durante la visita a los Uros)",
            galeria = listOf(R.drawable.foto_uros_1),
            comoLlegar = "Las artesanías se encuentran en las islas Uros, a unos 30 minutos en lancha desde el puerto de Puno.",
            recomendaciones = listOf(
                "Compra a las familias de la isla que visitas.",
                "Las piezas de totora son livianas, pero protégelas para el viaje.",
                "Si te muestran cómo trabajan la totora, pregunta y aprende el proceso."
            )
        ),
        Atractivo(
            id = 16,
            nombre = "Torito de Pucará",
            categoria = Categoria.ARTESANIA,
            descripcionCorta = "La cerámica más emblemática de Puno, símbolo de protección y buena suerte para el hogar.",
            descripcionCompleta = "El torito de Pucará es una figura de cerámica pintada que se coloca en los techos de las casas como símbolo de protección, fertilidad y buena suerte. Se originó en la comunidad ceramista de Checca Pupuja y tomó el nombre de Pucará porque se vendía en su estación de tren. Las técnicas de cerámica de Checca Pupuja son Patrimonio Cultural de la Nación y cada 18 de marzo se celebra el Día Nacional del Torito de Pucará.",
            imagen = R.drawable.foto_torito_pucara,
            latitud = -15.0420,
            longitud = -70.3681,
            fuente = "Ministerio de Cultura (Día Nacional del Torito de Pucará, Ley 31492); Agencia Andina. Foto: Pierre André Leclercq (Wikimedia Commons, CC BY-SA 4.0).",
            calificacion = 4.7,
            altitud = 3884,
            duracion = "1 h",
            comoLlegar = "Pucará está en la carretera de Juliaca a Cusco. En el pueblo hay talleres y tiendas de cerámica donde se pueden ver y comprar los toritos.",
            recomendaciones = listOf(
                "Visita un taller para ver cómo se moldean y pintan.",
                "Envuélvelos bien: son de cerámica y se rompen con facilidad.",
                "Compra a los artesanos locales para apoyar la tradición."
            )
        )
    )

    val platos = listOf(
        Plato(
            id = 1,
            nombre = "Trucha frita",
            descripcion = "Trucha criada en las aguas frías del Titicaca, frita y servida con papas, arroz y ensalada. Es el plato más pedido por los visitantes de Puno.",
            imagen = R.drawable.plato_trucha_frita
        ),
        Plato(
            id = 2,
            nombre = "Pesque de quinua",
            descripcion = "Preparación cremosa de quinua cocida con leche y queso, muy tradicional en el altiplano. Se sirve caliente, a veces con mantequilla.",
            imagen = R.drawable.plato_pesque_quinua
        ),
        Plato(
            id = 3,
            nombre = "Chairo",
            descripcion = "Sopa espesa de chuño, verduras y carne, típica de la cocina andina de Puno. Es un plato contundente pensado para el frío del altiplano.",
            imagen = R.drawable.plato_chairo
        ),
        Plato(
            id = 4,
            nombre = "Thimpo de karachi",
            descripcion = "Caldo de karachi, un pequeño pez nativo del lago Titicaca, cocido con papas, chuño y hierbas andinas. Es uno de los platos más antiguos de la cocina lacustre.",
            imagen = R.drawable.plato_thimpo_karachi
        ),
        Plato(
            id = 5,
            nombre = "Chuño phuti",
            descripcion = "Chuño (papa deshidratada por helada) remojado y cocido, mezclado con huevo y queso fresco. Acompaña carnes o se come solo en el desayuno.",
            imagen = R.drawable.plato_chuno_phuti
        ),
        Plato(
            id = 6,
            nombre = "Cancacho",
            descripcion = "Carne de cordero o de cerdo adobada con ají y especias, horneada lentamente. Es tradicional de Ayaviri y Lampa, en la parte norte de Puno.",
            imagen = R.drawable.plato_cancacho
        ),
        Plato(
            id = 7,
            nombre = "Huatia",
            descripcion = "Papas, ocas y habas cocidas bajo tierra en un horno de terrones calientes. Se prepara en el campo durante la cosecha y se comparte en familia.",
            imagen = R.drawable.plato_huatia
        ),
        Plato(
            id = 8,
            nombre = "Kispiño",
            descripcion = "Panecillo de harina de quinua cocido al vapor, de forma pequeña y textura firme. Se lleva como fiambre en los viajes por el altiplano.",
            imagen = R.drawable.plato_kispino
        )
    )

    val festividades = listOf(
        Festividad(
            id = 1,
            nombre = "Virgen de la Candelaria",
            fecha = "2 de febrero",
            lugar = "Puno",
            descripcion = "La fiesta más importante de Puno. Cientos de danzas y bandas desfilan en honor a la Virgen de la Candelaria. Es Patrimonio Cultural Inmaterial de la Humanidad según la UNESCO.",
            imagen = R.drawable.festividad_candelaria
        ),
        Festividad(
            id = 2,
            nombre = "Semana de Puno",
            fecha = "Primera semana de noviembre",
            lugar = "Puno",
            descripcion = "Celebración por el aniversario de la ciudad, con desfiles, danzas y actos culturales. Se recuerda la leyenda de Manco Cápac y Mama Ocllo, surgidos del lago Titicaca.",
            imagen = R.drawable.festividad_semana_puno
        ),
        Festividad(
            id = 3,
            nombre = "Festival de danzas de Tinajani",
            fecha = "Julio",
            lugar = "Cañón de Tinajani, Ayaviri",
            descripcion = "Cada julio se realiza un festival de danzas en el cañón de Tinajani, rodeado de formaciones de piedra de más de 50 metros de altura.",
            imagen = R.drawable.festividad_tinajani
        )
    )
}
