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
