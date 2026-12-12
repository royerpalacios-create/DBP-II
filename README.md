# Altiplano GO

Guía turística para Android de la región Puno.
Kotlin · Jetpack Compose · Material 3 · MVVM.

**Equipo:** Johan (arquitectura y navegación) · Kevin (interfaces) · Cristian (datos, búsqueda, favoritos y pruebas)

## Estado actual — v0.1 en desarrollo (Sprint 1)

| Tarea | Responsable | Estado |
|---|---|---|
| J-01 Proyecto base, `AltiplanoApp`, `AppContainer` | Johan | ✅ |
| J-02 Rutas + `NavHost` con pantallas provisionales | Johan | ✅ |
| J-03 Tema de la app (`Theme.kt`) | Johan | ⏳ viernes |
| C-01 Modelos + interfaz `TurismoRepository` | Cristian | ⏳ viernes 12:00 |
| K-02 Bienvenida e Inicio | Kevin | ⏳ viernes 18:00 |

Hoy todas las rutas muestran una `PantallaPendiente` con botones, para probar la navegación
completa: Bienvenida → Inicio → Explorar → Detalle, Favoritos, Mapa, Gastronomía y Festividades.

## Requisitos

- Android Studio (versión estable más reciente), JDK 17 o superior.
- Emulador con API 34+ o teléfono con depuración USB.
- `minSdk 24`, `compileSdk 35`, paquete `com.altiplanogo`.

## Cómo empezar

```bash
git clone https://github.com/royerpalacios-create/DBP-II.git
cd DBP-II
git checkout develop
git pull origin develop
git checkout -b <tu-rama>
```

Abre la carpeta en Android Studio, espera la sincronización de Gradle y ejecuta ▶ `app`.

| Integrante | Rama del Sprint 1 |
|---|---|
| Johan | `feature/johan-arquitectura-navegacion` |
| Kevin | `feature/kevin-pantallas-ui` |
| Cristian | `feature/cristian-datos-busqueda-favoritos` |

En el Sprint 2 se abre una rama corta por tarea (nombres en el plan de trabajo, Parte IV).

## Estructura

```
app/src/main/java/com/altiplanogo/
├── AltiplanoApp.kt            Johan   Application: inicializa AppContainer
├── MainActivity.kt            Johan   única Activity
├── di/AppContainer.kt         Johan   elige la implementación del repositorio
├── data/
│   ├── model/                 Cristian  Atractivo, Plato, Festividad
│   ├── local/                 Cristian  DatosLocales (S1) / LectorJson (S2)
│   └── repository/            Cristian  TurismoRepository + implementaciones
├── ui/
│   ├── navigation/            Johan   Rutas.kt, AppNavigation.kt
│   ├── components/            Kevin   AttractionCard, BottomNavigationBar…  (PantallaPendiente: Johan, temporal)
│   ├── bienvenida/ home/ explorar/ detalle/ favoritos/
│   ├── gastronomia/ festividades/ mapa/
│   └── theme/                 Color (Cristian) · Theme (Johan) · Type (Kevin)
└── util/                      Cristian  normalizar()
```

Las carpetas vacías tienen un `.gitkeep`; bórralo cuando agregues el primer archivo.

## Reglas de arquitectura (se revisan en cada Pull Request)

1. Las pantallas no conocen al repositorio: solo hablan con su ViewModel.
2. Las pantallas no reciben el `navController`: reciben lambdas. Solo `AppNavigation` navega.
3. Los ViewModels no importan nada de Compose.
4. Una sola fuente de verdad para los favoritos: el repositorio.
5. Solo la capa `data` sabe de dónde salen los datos.
6. Los textos de la interfaz van en `strings.xml`.

## Flujo de Git

- `main`: solo versiones entregables (tags `v0.1.0`, `v1.0.0`).
- `develop`: integración. Nadie hace push directo; todo entra por Pull Request.
- Revisión cruzada: PR de Johan → revisa Kevin · PR de Kevin → revisa Cristian · PR de Cristian → revisa Johan.
- Título del PR con el id de la tarea: `[K-02] feat: pantallas de bienvenida e inicio`.
- Commits: `feat:`, `fix:`, `design:`, `docs:`, `chore:`, `test:`.

## Cómo conectar tu pantalla (Kevin)

En `AppNavigation.kt` reemplaza solo la llamada a `PantallaPendiente` de tu ruta. Ejemplo:

```kotlin
composable(Rutas.WELCOME) {
    WelcomeScreen(onEntrar = { irAInicio(navController) })
}
```

## Cómo conectar el repositorio (Cristian, C-01)

En `di/AppContainer.kt`, descomenta la propiedad `repositorio` y la línea
`repositorio = TurismoRepositoryLocal()` cuando exista la interfaz.


## C-11 — datos y fotografías de atractivos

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
