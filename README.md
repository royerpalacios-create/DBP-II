# Altiplano GO

Guía turística para Android de la región **Puno, Perú**: lagos, islas, sitios arqueológicos y cultura del altiplano en el bolsillo.

**Versión:** 1.0.0 · **Plataforma:** Android 7.0+ (API 24) · **Lenguaje:** Kotlin · **Interfaz:** Jetpack Compose

<p align="center">
  <img src="docs/capturas/login.jpg" width="150" alt="Login">
  <img src="docs/capturas/inicio.jpg" width="150" alt="Inicio">
  <img src="docs/capturas/explorar.jpg" width="150" alt="Explorar">
  <img src="docs/capturas/detalle.jpg" width="150" alt="Detalle">
  <img src="docs/capturas/mapa.jpg" width="150" alt="Mapa">
  <img src="docs/capturas/perfil.jpg" width="150" alt="Perfil">
</p>

## Funciones

- **Inicio:** saludo, buscador, atractivo destacado, 6 categorías, carrusel de destacados y experiencias.
- **Explorar:** los 8 atractivos de Puno con búsqueda por nombre y filtro por categoría (Lugares, Cultura, Gastronomía, Naturaleza, Aventura, Artesanía).
- **Detalle:** foto, duración, altitud, calificación, descripción, galería, cómo llegar, recomendaciones y lugares cercanos.
- **Mapa:** mapa de OpenStreetMap con un pin por atractivo, filtros por categoría y tarjeta del lugar. Desde el Detalle, *Ver en el mapa* abre el Mapa centrado en ese lugar.
- **Favoritos:** se marcan con el corazón y aparecen en su pestaña y en el contador del Perfil.
- **Gastronomía y Festividades:** platos típicos y fiestas de la región.
- **Cuentas reales (Firebase):** registro, inicio de sesión, recuperación de contraseña y cierre de sesión. Si ya hay sesión, el Splash entra directo a Inicio.
- **Favoritos en la nube:** se guardan en Firestore y siguen ahí al cerrar la app.
- **Acerca de:** versión y créditos de fotografías y mapa.

## Instalar la app

1. Ve a **[Releases](https://github.com/royerpalacios-create/DBP-II/releases)** y descarga `app-debug.apk` de la versión **v1.0.0**.
2. Ábrelo en un teléfono Android y acepta *Instalar apps de origen desconocido* si lo pide.
3. El mapa necesita conexión a internet para cargar.

## Abrir el proyecto

Requisitos: Android Studio (versión estable reciente) con **JDK 21** como Gradle JVM, y un emulador o teléfono con API 24 o superior.

```bash
git clone https://github.com/royerpalacios-create/DBP-II.git
cd DBP-II
git checkout develop
```

Antes de abrirlo, copia **`google-services.json`** (configuración de Firebase) dentro de la carpeta `app/`.
El archivo no está en el repositorio: pídelo al equipo o descárgalo desde la consola de Firebase
(proyecto **AltiplanoGO** → Configuración → app Android `com.altiplanogo`).

Abre la carpeta en Android Studio, espera la sincronización de Gradle y ejecuta ▶ `app`.
El mapa usa OpenStreetMap y no necesita API key.

Consulta también el [Manual de instalación y uso](docs/manual.md) y la [Portada del proyecto](docs/portada.md).

## Backend: Firebase

| Servicio | Uso en la app |
|---|---|
| Firebase Authentication | Registro, inicio y cierre de sesión, recuperación de contraseña. Las contraseñas las guarda Firebase con hash. |
| Cloud Firestore | Base de datos documental en `southamerica-west1`: perfiles de usuario con rol y favoritos (`usuarios/{uid}/favoritos`). |
| Reglas de seguridad | [`docs/firestore.rules`](docs/firestore.rules): el servidor verifica sesión, dueño y rol (usuario, responsable, admin). |
| OSRM (vía Retrofit) | Rutas por carretera sobre OpenStreetMap: "Cómo llegar" en el Mapa y "Ruta óptima" del itinerario. Servidor público gratuito, sin API key. |

Plan **Spark** (gratuito, sin tarjeta).

## Tecnologías

| Área | Tecnología |
|---|---|
| Lenguaje | Kotlin 2.1 |
| Interfaz | Jetpack Compose, Material 3 (tema oscuro y dorado basado en el diseño de Stitch) |
| Navegación | Navigation Compose (rutas con argumentos: `detalle/{id}`, `explorar?categoria=`, `mapa?atractivoId=`) |
| Arquitectura | MVVM: pantallas + ViewModels con `StateFlow`, repositorios e inyección manual (`AppContainer`) |
| Backend | Firebase Authentication + Cloud Firestore |
| Mapa | osmdroid 6.1.20 (OpenStreetMap) dentro de Compose con `AndroidView` |
| Build | Gradle 8.11 (Kotlin DSL), AGP 8.7, `compileSdk 35`, `minSdk 24` |

## Arquitectura

```
Pantalla (Compose)  ──eventos──▶  ViewModel  ──▶  TurismoRepository  ──▶  DatosLocales
        ▲                            │
        └──────── StateFlow ─────────┘
```

Reglas que se revisaron en cada Pull Request:

1. Las pantallas solo hablan con su ViewModel; no conocen al repositorio.
2. Las pantallas no reciben el `navController`: reciben lambdas. Solo `AppNavigation` navega.
3. Los ViewModels no importan Compose.
4. Una sola fuente de verdad para los favoritos: el repositorio.
5. Los colores salen de `MaterialTheme.colorScheme` y los textos de `strings.xml`.

```
app/src/main/java/com/altiplanogo/
├── AltiplanoApp.kt, MainActivity.kt
├── di/AppContainer.kt                 elige la implementación del repositorio
├── data/
│   ├── model/                         Atractivo, Categoria, Plato, Festividad
│   ├── local/DatosLocales.kt          los 8 atractivos, platos y festividades
│   └── repository/                    TurismoRepository + TurismoRepositoryLocal
├── ui/
│   ├── navigation/                    Rutas.kt, AppNavigation.kt
│   ├── theme/                         Color, Theme, Shape, Type
│   ├── components/                    tarjetas, botones, chips, buscador, barra inferior…
│   ├── splash/ onboarding/ login/
│   ├── home/ explorar/ detalle/ mapa/ favoritos/ perfil/
│   └── gastronomia/ festividades/
└── util/                              normalizar texto, distancia, validación
```

## Equipo

| Integrante | Responsabilidad |
|---|---|
| **Johan** (`royerpalacios-create`) | Arquitectura y proyecto base, navegación (Splash → Onboarding → Login → Inicio, barra de 5 pestañas), tema oscuro y dorado, pantalla Mapa, integración, revisión de PRs y versiones. |
| **Kevin** (`RYO-ryusei`) | Interfaces: componentes, Splash, Onboarding, Login, Inicio, Explorar, Detalle, Favoritos, Perfil y *Acerca de*. |
| **Cristian** (`Augusto-ox`) | Datos: modelos, repositorio, búsqueda y favoritos, ViewModels, contenido de los atractivos, fuentes y fotografías. |

Diseño de interfaz: prototipo en **Google Stitch** (estilo *Premium Dark + Andean Heritage*).
Parte del código se escribió con ayuda de IA; cada cambio fue revisado y probado por el equipo antes de integrarse.

## Flujo de trabajo en Git

- `main`: solo versiones entregables (**v0.1.0** y **v1.0.0** en Releases).
- `develop`: integración. Todo entra por Pull Request.
- Una rama por tarea (`feature/…`, `fix/…`, `docs/…`) y revisión cruzada entre los tres integrantes.
- Commits con prefijo: `feat:`, `fix:`, `design:`, `docs:`, `chore:`, `test:`.

| Versión | Contenido |
|---|---|
| v0.1.0 | Primer ejecutable: bienvenida, explorar, detalle, favoritos, gastronomía y festividades. |
| v1.0.0 | Rediseño completo con Stitch, mapa, datos y fotografías reales, login y perfil. |

## Mejoras futuras

- Itinerarios, reseñas y negocios en Firestore.
- Catálogo de atractivos leído desde Firestore en lugar de datos locales.
- Contenido en un archivo JSON o en un servidor, para actualizarlo sin publicar otra versión.
- Versión en inglés.
- Más atractivos, rutas sugeridas y modo sin conexión para el mapa.
- Pruebas automáticas e integración continua con GitHub Actions.

## Créditos

- **Mapa:** © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright).
- **Fotografías:** Wikimedia Commons, con las licencias indicadas abajo. Detalle también en [`C11_FOTOS_Y_CREDITOS.md`](C11_FOTOS_Y_CREDITOS.md).
- **Fuentes de los datos turísticos:** [`C11_FUENTES.md`](C11_FUENTES.md) (MINCETUR, Ministerio de Cultura y UNESCO).

### Datos y fotografías de los atractivos

Las ocho fichas de atractivos incluyen descripciones, coordenadas, categoría, altitud, duración sugerida, ruta de acceso y recomendaciones. Las calificaciones son ilustrativas y no representan reseñas verificadas. Las duraciones son estimaciones editoriales. Las altitudes de Pucará y Cutimbo son aproximaciones topográficas; las demás se basan en las fuentes citadas en `DatosLocales.kt`. La longitud del punto del Lago Titicaca se ajustó a `-70.02`.

Las imágenes de esta tarea proceden de Wikimedia Commons. Se limitaron a 1080 px por lado y se convirtieron a WebP; todas pesan menos de 300 KB. Tinajani tiene por ahora dos fotos distintas en total: una portada y una imagen de galería. La guía pide 2–3 imágenes de galería, así que falta una tercera foto libre y autorizada. No se duplicó ninguna imagen para simular que el requisito está completo.

A continuación se indican el autor, la licencia y el archivo original de cada imagen. Las conversiones se basan en los originales enlazados.

| Archivo WebP | Autor | Licencia | Original en Wikimedia Commons |
|---|---|---|---|
| `foto_lago_titicaca_1.webp` | Diego Delso | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Amanecer en el lago Titicaca, DD 01](https://commons.wikimedia.org/wiki/File%3AAmanecer_en_el_lago_Titicaca,_Puno,_Per%C3%BA,_2015-08-01,_DD_01.JPG) |
| `foto_lago_titicaca_2.webp` | Diego Delso | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Amanecer en el lago Titicaca, DD 03](https://commons.wikimedia.org/wiki/File%3AAmanecer_en_el_lago_Titicaca,_Puno,_Per%C3%BA,_2015-08-01,_DD_03.jpg) |
| `foto_lago_titicaca_3.webp` | Diego Delso | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Lago Titicaca, DD 14](https://commons.wikimedia.org/wiki/File%3ALago_Titicaca,_Puno,_Per%C3%BA,_2015-08-01,_DD_14.JPG) |
| `foto_uros_1.webp` | Diego Delso | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Islas flotantes de los Uros, DD 17](https://commons.wikimedia.org/wiki/File%3AIslas_flotantes_de_los_Uros,_Lago_Titicaca,_Per%C3%BA,_2015-08-01,_DD_17.JPG) |
| `foto_uros_2.webp` | Diego Delso | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Islas flotantes de los Uros, DD 21](https://commons.wikimedia.org/wiki/File%3AIslas_flotantes_de_los_Uros,_Lago_Titicaca,_Per%C3%BA,_2015-08-01,_DD_21.JPG) |
| `foto_uros_3.webp` | Diego Delso | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Islas flotantes de los Uros, DD 25](https://commons.wikimedia.org/wiki/File%3AIslas_flotantes_de_los_Uros,_Lago_Titicaca,_Per%C3%BA,_2015-08-01,_DD_25.JPG) |
| `foto_taquile_1.webp` | Draceane | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Isla Taquile, 2023 (040)](https://commons.wikimedia.org/wiki/File%3AIsla_Taquile,_2023_(040).jpg) |
| `foto_taquile_2.webp` | Draceane | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Isla Taquile, 2023 (041)](https://commons.wikimedia.org/wiki/File%3AIsla_Taquile,_2023_(041).jpg) |
| `foto_taquile_3.webp` | Ingo Mehling | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Taquile from Amantani](https://commons.wikimedia.org/wiki/File%3ATaquile_from_Amantani.jpg) |
| `foto_sillustani_1.webp` | Diego Delso | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Urna funeraria, Sillustani, DD 92](https://commons.wikimedia.org/wiki/File%3AUrna_funeraria,_Sillustani,_Per%C3%BA,_2015-08-01,_DD_92.JPG) |
| `foto_sillustani_2.webp` | Diego Delso | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Sillustani, DD 84](https://commons.wikimedia.org/wiki/File%3ASillustani,_Per%C3%BA,_2015-08-01,_DD_84.JPG) |
| `foto_sillustani_3.webp` | Diego Delso | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Sillustani, panorámica DD 88–91](https://commons.wikimedia.org/wiki/File%3ASillustani,_Per%C3%BA,_2015-08-01,_DD_88-91_PAN.JPG) |
| `foto_chucuito_1.webp` | Silvia Margaret Bardales Quispe | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Inka Uyo, caminata fotográfica 16](https://commons.wikimedia.org/wiki/File%3ACaminata_fotogr%C3%A1fica_en_el_sitio_arqueol%C3%B3gico_Inka_Uyo,_Chucuito,_Puno,_Per%C3%BA_%E2%80%93_Junio_2025_16.jpg) |
| `foto_chucuito_2.webp` | Silvia Margaret Bardales Quispe | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Inka Uyo, caminata fotográfica 09](https://commons.wikimedia.org/wiki/File%3ACaminata_fotogr%C3%A1fica_en_el_sitio_arqueol%C3%B3gico_Inka_Uyo,_Chucuito,_Puno,_Per%C3%BA_%E2%80%93_Junio_2025_09.jpg) |
| `foto_chucuito_3.webp` | AgainErick | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Inka uyu — main temple](https://commons.wikimedia.org/wiki/File%3AInka_uyu_-_main_temple.jpg) |
| `foto_pucara_1.webp` | Marie Thérèse Hébert & Jean Robert Thibault | [CC BY-SA 2.0](https://creativecommons.org/licenses/by-sa/2.0) | [Museo Lítico, estatuas de Pukara](https://commons.wikimedia.org/wiki/File%3AP1040078_P%C3%A9rou,_Pukara,_Museo_L%C3%ADtico,_statues_de_la_civilisation_de_Pukara_(%C3%A9poque_pr%C3%A9inca)_(10384088126).jpg) |
| `foto_pucara_2.webp` | Pierre André Leclercq | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Iglesia Santa Isabel de Pukara](https://commons.wikimedia.org/wiki/File%3AEglise_Santa_Isabel_%C3%A0_Pukara_(1).jpg) |
| `foto_pucara_3.webp` | Randy Haas | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [The approach to Pukara](https://commons.wikimedia.org/wiki/File%3AThe_approach_to_Pukara.jpg) |
| `foto_tinajani_1.webp` | CarlosE Duarte | [CC BY 3.0](https://creativecommons.org/licenses/by/3.0) | [Cañón de Tinajani, panoramio](https://commons.wikimedia.org/wiki/File%3ACa%C3%B1on_de_Tinajani,_Peru_-_panoramio.jpg) |
| `foto_tinajani_2.webp` | CarlosE Duarte | [CC BY 3.0](https://creativecommons.org/licenses/by/3.0) | [Cañón de Tinajani, panoramio (1)](https://commons.wikimedia.org/wiki/File%3ACa%C3%B1on_de_Tinajani,_Peru_-_panoramio_(1).jpg) |
| `foto_cutimbo_1.webp` | BrunoLocatelli | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Chullpas of Cutimbo](https://commons.wikimedia.org/wiki/File%3AChullpas_of_Cutimbo_in_Peru.jpg) |
| `foto_cutimbo_2.webp` | BrunoLocatelli | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Cutimbo, Peru](https://commons.wikimedia.org/wiki/File%3ACutimbo,_Peru.jpg) |
| `foto_cutimbo_3.webp` | Migueltitikaka | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0) | [Cutimbo funeral tower](https://commons.wikimedia.org/wiki/File%3ACutimbo_funeral_tower.jpg) |


Fuentes de los datos turísticos y criterios de las estimaciones: [`C11_FUENTES.md`](C11_FUENTES.md).
