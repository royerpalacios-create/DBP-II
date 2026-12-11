package com.altiplanogo.data.local

import com.altiplanogo.R
import com.altiplanogo.data.model.Atractivo
import com.altiplanogo.data.model.Festividad
import com.altiplanogo.data.model.Plato

object DatosLocales {

    // TODO (C-02): reemplazar por las imágenes reales (lago_titicaca.webp, etc.)
    // en res/drawable. Mientras tanto todos usan esta imagen que ya existe.
    private val imagenProvisional = R.drawable.placeholder_atractivo

    val atractivos = listOf(
        Atractivo(
            id = 1,
            nombre = "Lago Titicaca",
            categoria = "Naturaleza",
            descripcionCorta = "El lago navegable más alto del mundo, sagrado para los incas y compartido entre Perú y Bolivia.",
            descripcionCompleta = "El Lago Titicaca se ubica a 3,810 m s. n. m., con una extensión aproximada de 8,560 km². Es considerado el lago navegable más alto del mundo y forma parte de la cuenca endorreica del sistema Titicaca–Desaguadero–Poopó–Salar de Coipasa. Su origen tectónico glacial y su ecosistema único permiten la vida en el altiplano, actuando como termorregulador ambiental. Alberga un importante componente cultural: es el lugar mítico de origen de la civilización inca, pues según la tradición, Manco Cápac y Mama Ocllo emergieron de sus aguas. Se divide en Lago Mayor (Chucuito) y Lago Menor (Wiñaymarca), unidos por el estrecho de Tiquina, y cuenta con 87 islas terrestres.",
            imagen = imagenProvisional,
            latitud = -15.8402, longitud = -69.3354, // referencial: verificar en Google Maps
            fuente = "MINCETUR — Ficha de inventario del Lago Titicaca; Andina."
        ),
        Atractivo(
            id = 2,
            nombre = "Islas Uros",
            categoria = "Cultura",
            descripcionCorta = "Islas flotantes de totora habitadas por el pueblo uro, una de las culturas más antiguas del altiplano.",
            descripcionCompleta = "Las Islas Flotantes de los Uros se ubican en el lago Titicaca, a unos 10 km al noroeste de Puno, a 3,810 m s. n. m. Están conformadas por aproximadamente 80 islas artificiales construidas con capas de totora, una planta acuática del lago. Cada isla pertenece generalmente a un clan familiar y alberga entre 3 y 10 familias. El pueblo uro se remonta a épocas preincas y se habría establecido en la meseta del Collao alrededor del año 1200 a. C. Su principal actividad económica actual es el turismo, y con la totora construyen sus viviendas, balsas y artesanías.",
            imagen = imagenProvisional,
            latitud = -15.8000, longitud = -69.9667, // referencial
            fuente = "Perú Info — Los Uros: Pueblo ancestral; BBC Mundo."
        ),
        Atractivo(
            id = 3,
            nombre = "Isla Taquile",
            categoria = "Cultura",
            descripcionCorta = "Isla del Titicaca famosa por su arte textil declarado Patrimonio Inmaterial de la Humanidad por la UNESCO.",
            descripcionCompleta = "Taquile, cuyo nombre significa “Tierra sagrada”, se ubica a 3,960 m de altitud en el lago Titicaca y forma parte del distrito de Amantaní. Tiene una longitud máxima de 5.72 km y 1.5 km de ancho, con más de 2,000 habitantes de raíces quechuas. Su arte textil fue reconocido por la UNESCO en 2005 como Patrimonio Cultural Inmaterial de la Humanidad. Los visitantes pueden realizar turismo vivencial, hospedarse con familias locales y recorrer senderos empedrados con vistas privilegiadas al lago. Cuenta además con la playa de Collata, considerada la más alta del mundo.",
            imagen = imagenProvisional,
            latitud = -15.7667, longitud = -69.6833, // referencial
            fuente = "PromPerú — Y tú qué planes?; Andina."
        ),
        Atractivo(
            id = 4,
            nombre = "Sillustani",
            categoria = "Arqueología",
            descripcionCorta = "Necrópolis preincaica con chullpas gigantes de hasta 12 metros, construidas por la cultura Colla.",
            descripcionCompleta = "El Complejo Arqueológico de Sillustani, construido en el siglo XIII por la civilización Colla antes de la dominación inca, es un centro funerario conformado por 91 torres funerarias o chullpas de diferentes dimensiones y estilos. Ocupa aproximadamente 60 hectáreas sobre una península desde donde se aprecia la laguna Umayo. Destaca la chullpa del Lagarto, de 12 metros de altura y 7.17 metros de diámetro en su base, decorada con un lagarto tallado. Las chullpas presentan tres tipos constructivos: bloques labrados, mampostería irregular y revoque de barro. Cada entrada está orientada hacia el este, en dirección al Sol.",
            imagen = imagenProvisional,
            latitud = -15.7214, longitud = -70.1586, // referencial
            fuente = "MINCETUR — Ficha de inventario del Complejo Arqueológico de Sillustani."
        ),
        Atractivo(
            id = 5,
            nombre = "Chucuito",
            categoria = "Cultura",
            descripcionCorta = "Pueblo histórico a orillas del Titicaca, conocido por el Templo de la Fertilidad (Inka Uyo).",
            descripcionCompleta = "Chucuito es una localidad situada en una colina con vistas al lago Titicaca, cerca de Puno. Su principal atractivo arqueológico es Inka Uyo, conocido popularmente como el “Templo de la Fertilidad”, un conjunto de piedras talladas asociado a rituales de fertilidad. El pueblo conserva además una plaza principal de arquitectura colonial y tradiciones aimaras vivas. Se encuentra en la ruta que conecta Puno con otros sitios como Aramu Muru y Juli, y es un punto habitual en los tours de la ruta aimara.",
            imagen = imagenProvisional,
            latitud = -15.8947, longitud = -69.8889, // referencial
            fuente = "GetYourGuide — Tour Chucuito / Ruta Aimara (información descriptiva del destino)."
        ),
        Atractivo(
            id = 6,
            nombre = "Pucará",
            categoria = "Arqueología",
            descripcionCorta = "Cuna de la cultura Pucará (1400 a.C.), famosa por sus monolitos, cerámica y el Torito de Pucará.",
            descripcionCompleta = "Pucará es una localidad ubicada a 61 km al norte de Juliaca, en la provincia de Lampa, a 3,910 m s. n. m. Fue el centro de la cultura Pucará, que se desarrolló aproximadamente desde el año 1400 a. C. y destacó por sus grandes construcciones, monumentos, estelas de piedra tallada y alfarería. Entre sus atractivos figuran el Museo Lítico de Pukara, el Museo de Cerámica, la zona arqueológica de Kalasaya y la Plaza del Torito, donde se celebra la tradición del “Torito de Pucará”. En época republicana, Simón Bolívar pasó por Pucará en 1825, episodio recordado por la “Oración de Pucará”.",
            imagen = imagenProvisional,
            latitud = -15.0420, longitud = -70.3681,
            fuente = "Kiddle — Pucará (Lampa); Municipalidad Distrital de Pucará."
        ),
        Atractivo(
            id = 7,
            nombre = "Cañón de Tinajani",
            categoria = "Naturaleza",
            descripcionCorta = "Bosque de piedra de 250 hectáreas con formaciones rocosas de hasta 50 metros en Ayaviri.",
            descripcionCompleta = "El Cañón de Tinajani se ubica a 14 km al sur de Ayaviri, en la provincia de Melgar, a 3,960 m s. n. m. Se extiende sobre 250 hectáreas de un territorio dominado por gigantes de piedra que superan los 50 metros de altura, esculpidos por el viento, la lluvia y el tiempo. Es un destino ideal para senderismo, escalada y ciclismo. En el sector de Keñuacuyo abundan los queñuales, y desde otro sector se observa “la torre”, un farallón rojizo que aparece en la moneda de un sol. Cada julio se celebra allí un festival de danzas.",
            imagen = imagenProvisional,
            latitud = -14.9833, longitud = -70.6167, // referencial
            fuente = "El Comercio — Checklist Viajero; MINCETUR — Ficha de inventario del Cañón de Tinajani."
        ),
        Atractivo(
            id = 8,
            nombre = "Cutimbo",
            categoria = "Arqueología",
            descripcionCorta = "Sitio arqueológico con chullpas y arte rupestre sobre una meseta con vistas al altiplano.",
            descripcionCompleta = "Cutimbo es un complejo arqueológico ubicado en el distrito de Pichacani, provincia y departamento de Puno, a aproximadamente 4,000 m s. n. m. El sitio se asienta sobre una meseta volcánica y alberga chullpas o torres funerarias de épocas preincaicas e incaicas, además de pinturas rupestres y estructuras asociadas a rituales funerarios. Ofrece vistas panorámicas del altiplano y del lago Titicaca. Es un destino menos concurrido que Sillustani, lo que permite una visita más tranquila y un contacto directo con el paisaje y la arqueología del altiplano.",
            imagen = imagenProvisional,
            latitud = -16.0167, longitud = -70.0500, // referencial
            fuente = "Información turística regional de Puno. Pendiente contrastar con el Ministerio de Cultura o DIRCETUR Puno."
        )
    )

    val platos = listOf(
        Plato(
            id = 1,
            nombre = "Trucha frita",
            descripcion = "Trucha criada en las aguas frías del Titicaca, frita y servida con papas, arroz y ensalada. Es el plato más pedido por los visitantes de Puno.",
            imagen = imagenProvisional
        ),
        Plato(
            id = 2,
            nombre = "Pesque de quinua",
            descripcion = "Preparación cremosa de quinua cocida con leche y queso, muy tradicional en el altiplano. Se sirve caliente, a veces con mantequilla.",
            imagen = imagenProvisional
        ),
        Plato(
            id = 3,
            nombre = "Chairo",
            descripcion = "Sopa espesa de chuño, verduras y carne, típica de la cocina andina de Puno. Es un plato contundente pensado para el frío del altiplano.",
            imagen = imagenProvisional
        )
    )

    val festividades = listOf(
        Festividad(
            id = 1,
            nombre = "Virgen de la Candelaria",
            fecha = "2 de febrero",
            lugar = "Puno",
            descripcion = "La fiesta más importante de Puno. Cientos de danzas y bandas desfilan en honor a la Virgen de la Candelaria. Es Patrimonio Cultural Inmaterial de la Humanidad según la UNESCO.",
            imagen = imagenProvisional
        ),
        Festividad(
            id = 2,
            nombre = "Semana de Puno",
            fecha = "Primera semana de noviembre",
            lugar = "Puno",
            descripcion = "Celebración por el aniversario de la ciudad, con desfiles, danzas y actos culturales. Se recuerda la leyenda de Manco Cápac y Mama Ocllo, surgidos del lago Titicaca.",
            imagen = imagenProvisional
        ),
        Festividad(
            id = 3,
            nombre = "Festival de danzas de Tinajani",
            fecha = "Julio",
            lugar = "Cañón de Tinajani, Ayaviri",
            descripcion = "Cada julio se realiza un festival de danzas en el cañón de Tinajani, rodeado de formaciones de piedra de más de 50 metros de altura.",
            imagen = imagenProvisional
        )
    )
}
