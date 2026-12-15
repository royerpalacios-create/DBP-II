# Altiplano GO — Manual de instalación y uso

## 1. Requisitos

- Android Studio estable reciente.
- JDK 21 configurado como Gradle JVM.
- Android SDK con API 35; la aplicación funciona desde Android 7.0 (API 24).
- Un emulador o teléfono Android con internet para autenticación, Firestore y el mapa.

## 2. Instalación del proyecto

1. Clonar el repositorio y cambiar a la rama de integración:

   ```bash
   git clone https://github.com/royerpalacios-create/DBP-II.git
   cd DBP-II
   git checkout develop
   ```

2. Descargar desde Firebase Console la configuración de la aplicación Android `com.altiplanogo`.
3. Guardar el archivo como `app/google-services.json`. Este archivo está excluido de Git por seguridad y cada integrante debe obtenerlo por un canal privado.
4. Abrir el proyecto en Android Studio, esperar la sincronización de Gradle y ejecutar el módulo `app`.

## 3. Primera ejecución

1. En la pantalla de bienvenida, seleccionar **Empezar**.
2. Crear una cuenta con nombre, correo y una contraseña de al menos 8 caracteres, o iniciar sesión con una cuenta existente.
3. Firebase Authentication gestiona la sesión y el restablecimiento de contraseña. La aplicación no almacena contraseñas.
4. En el primer acceso, Firebase crea el perfil en `usuarios/{uid}` con rol `usuario`.

## 4. Uso principal

- **Inicio / Explorar:** buscar atractivos y filtrar por categoría.
- **Detalle:** consultar descripción, galería, altitud, duración, recomendaciones y mapa. El botón de corazón guarda el atractivo en favoritos.
- **Mapa:** el botón 📍 *Mi ubicación* explica para qué se usa la ubicación y luego pide el permiso. Si se acepta, muestra el pin "Estás aquí" y la distancia al atractivo seleccionado. Si se rechaza o no hay señal, aparece un aviso y los pines, filtros y la lista siguen funcionando. La ubicación no se guarda.
- **Itinerarios:** desde un atractivo o negocio seleccionar **Añadir a un itinerario**. Se puede crear un itinerario con nombre y fecha, añadir paradas, reordenarlas, quitarlas, editar los datos o eliminar el itinerario.
- **Reseñas:** en el detalle elegir de 1 a 5 estrellas y escribir entre 3 y 500 caracteres. Cada usuario tiene una reseña por lugar y puede editarla o eliminarla.
- **Negocios turísticos:** consultar restaurantes, hospedajes, transportes y servicios. Un responsable puede editar los datos operativos de su negocio.
- **Perfil:** consultar favoritos, itinerarios, negocios y, si la cuenta tiene permisos, el panel administrativo.

## 5. Demostración de roles

Para preparar la demostración, crear tres cuentas y asignar sus roles desde Firebase Console en `usuarios/{uid}`:

- `usuario`: favoritos, itinerarios y reseñas propias.
- `responsable`: además puede editar el negocio cuyo `responsableUid` coincide con su UID.
- `admin`: puede cargar datos de demostración, cambiar roles, asignar negocios y moderar reseñas.

Las reglas de Firestore vuelven a verificar estos permisos en el servidor; ocultar un botón no es la única protección.

## 6. Carga de datos de demostración

Con una cuenta `admin`, abrir **Perfil → Administración → Cargar datos de demostración**. Se subirán a Firestore los atractivos, platos, festividades y negocios de muestra. La operación usa IDs estables y puede repetirse sin duplicar documentos.

## 7. Problemas frecuentes

- **No compila:** verificar JDK 21, SDK API 35 y que `app/google-services.json` corresponda al paquete `com.altiplanogo`.
- **No se ven datos:** comprobar internet y que el administrador haya cargado las colecciones de Firestore.
- **El mapa no muestra ubicación:** habilitar el permiso de ubicación para Altiplano GO. El mapa continúa funcionando sin ese permiso.
- **No se puede editar un negocio:** comprobar que el usuario tenga rol `responsable` y que su UID esté asignado en `responsableUid`, o usar una cuenta `admin`.
- **Reseña rechazada:** usar una calificación entre 1 y 5 y un comentario de 3 a 500 caracteres.

## 8. Privacidad y fuentes

El mapa usa OpenStreetMap. Las fotografías y fuentes de datos turísticos están documentadas en `C11_FOTOS_Y_CREDITOS.md` y `C11_FUENTES.md`. La ubicación se solicita solo para la pantalla del mapa y no se guarda en Firestore.
