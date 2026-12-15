# Requisitos y casos de uso de Altiplano GO

Esta matriz describe el estado observado en `develop` (`f00c61d`) y el avance de la rama `feature/cristian-recomendaciones`. “Implementado” indica que hay código para el flujo; la aceptación final requiere las pruebas de la [matriz de evidencias](evidencias_pruebas.md).

## Actores y casos de uso

| Actor | Caso de uso | Resultado esperado | Estado observado |
|---|---|---|---|
| Visitante sin sesión | CU-V1. Consultar atractivos, categorías, mapa, gastronomía, festividades, negocios y reseñas públicas. | Puede explorar contenido de lectura pública sin guardar cambios. | Las reglas Firestore permiten leer el catálogo, negocios y reseñas sin sesión. La navegación actual dirige a Login y no ofrece entrada de visitante; falta acordar o implementar el acceso invitado. |
| Usuario registrado | CU-U1. Crear cuenta, ingresar, recuperar contraseña y cerrar sesión. | Firebase Auth administra la sesión y `usuarios/{uid}` mantiene nombre, correo y rol. | Implementado. Probar credenciales válidas y contraseña incorrecta. |
| Usuario registrado | CU-U2. Explorar, buscar, filtrar y abrir atractivos; consultar mapa, platos, festividades y negocios. | La ficha muestra los datos disponibles y permite navegar entre vistas. | Implementado en el flujo actual; catálogo remoto conserva datos locales como respaldo. Falta evidencia de dispositivo conectado a Firebase. |
| Usuario registrado | CU-U3. Marcar y quitar atractivos de favoritos. | La colección `usuarios/{uid}/favoritos` refleja el cambio y mantiene los datos al reabrir la app. | Implementado; falta completar CA-05 con evidencia real. |
| Usuario registrado | CU-U4. Publicar, editar y eliminar su reseña de un atractivo o negocio. | Una reseña por usuario y lugar, calificación de 1–5 y comentario de 3–500 caracteres en la app. | Implementado en ViewModel y repositorio. Las reglas del servidor no exigen el mínimo de caracteres; se registra como brecha en el modelo de datos. |
| Usuario registrado | CU-U5. Crear un itinerario y añadir, editar, ordenar o eliminar paradas. | Solo el dueño puede leer o modificar sus itinerarios. | Hay repositorio, modelo y pantallas Firebase; la guía asigna la validación del flujo completo a CA-04. |
| Usuario registrado | CU-U6. Consultar “Te puede gustar” en Inicio. | Si hay favoritos, ver atractivos no guardados de sus categorías, ordenados por calificación. Sin coincidencias o sin favoritos, ver los mejor calificados. | Implementado en esta rama. La regla aparece explicada junto a las tarjetas y tiene pruebas unitarias añadidas. |
| Responsable | CU-R1. Consultar el negocio asignado y cambiar descripción, dirección, horario y teléfono. | Puede editar solo el negocio cuyo `responsableUid` coincide con su UID. | Repositorio, pantalla y reglas contemplan el flujo. El administrador debe asignar primero el rol y el negocio. Falta validar acceso permitido y denegado. |
| Administrador | CU-A1. Cargar datos de demostración. | Publicar en Firestore atractivos, platos, festividades y negocios de muestra. | Implementado mediante lote en el panel; confirmar en la consola y en la app qué documentos se cargaron. |
| Administrador | CU-A2. Cambiar roles de usuarios. | Asignar `usuario`, `responsable` o `admin`; la app no puede otorgarse privilegios a sí misma. | Implementado en panel y reglas. Falta evidencia del intento denegado con cuenta no admin. |
| Administrador | CU-A3. Asignar un negocio a un responsable. | Guardar `responsableUid` en el negocio elegido. | Implementado en panel y repositorio; falta prueba real con las dos cuentas. |
| Administrador | CU-A4. Moderar reseñas. | Consultar las últimas reseñas y eliminar contenido cuando corresponda. | Implementado; falta evidencia con cuenta admin. |

## Requisitos funcionales citados por la guía

| ID | Alcance resumido | Estado de código en la rama | Validación pendiente |
|---|---|---|---|
| RF-01 | Registro, inicio y cierre de sesión, recuperación de contraseña. | Implementado con Firebase Authentication. | CA-01. |
| RF-02 | Catálogo público de atractivos y detalle. | Firestore más respaldo local. El panel puede cargar datos de demostración. | Verificar carga remota y ficha en CA-02. |
| RF-03 | Directorio y detalle de negocios turísticos. | Modelo, lectura y edición por rol implementados. | Confirmar datos de demostración y permisos. |
| RF-04 / RF-05 | Exploración, búsqueda, filtros y mapa mencionados en la guía anterior. | Las pantallas base están en `develop`. | Confirmar flujos con la rúbrica completa del curso. |
| RF-06 | Ubicación con permiso solicitado al abrir Mapa; el mapa debe seguir sirviendo si se deniega. | La guía asigna la implementación de GPS a Johan. | CA-03; probar permiso concedido y denegado. |
| RF-07 / RF-08 | Crear y administrar itinerarios con paradas. | Repositorio, pantallas y reglas de propietario presentes. | CA-04; comprobar creación, cambios y orden de paradas. |
| RF-09 | Favoritos por usuario, conservados al cerrar y sin conexión. | Subcolección Firebase con caché local. | CA-05 en dispositivo. |
| RF-10 / RF-11 | Reseñas, calificación, promedio, edición y moderación. | Repositorios, formulario, lista y panel implementados. | CA-06 a CA-08. |
| RF-12 | Recomendaciones en Inicio con regla transparente. | Implementado en esta rama: categoría de favoritos; alternativa por mejor calificación. | Prueba unitaria y CA-10. |
| RF-13 / RF-14 | Roles, panel admin y edición de negocios por responsable. | Repositorios, pantallas y reglas Firestore presentes. | CA-07 y CA-08 con cuentas separadas. |
| RF-15 | Carga, estado vacío, aviso de desconexión y reintento. | La guía asigna estos estados de las pantallas Firebase a Kevin. | CA-09; confirmar integración y reintento. |

## Requisitos no funcionales

| ID | Requisito resumido | Estado y siguiente verificación |
|---|---|---|
| RNF-02 | Accesibilidad en controles y prueba con tamaño de texto grande. | Tarea asignada a Kevin; recorrer las pantallas con TalkBack o lector equivalente y tamaño grande. |
| RNF-04 | Firestore valida sesión, propiedad y rol en el servidor. | Reglas en `docs/firestore.rules`; falta adjuntar resultados de intentos permitidos y denegados. |
| RNF-05 | La app pide ubicación solo cuando se necesita y tolera la denegación. | Depende de GPS y CA-03, asignado a Johan. |
| RNF-06 | La falta de red se comunica y permite reintentar. | Estados de carga/error pendientes según la guía; cubrir CA-09. |

## Límites conocidos

El flujo de navegación exige iniciar sesión antes de llegar a Inicio. Aunque Firestore permite lectura pública de varias colecciones, la app aún no ofrece un modo visitante. El equipo debe decidir si añade acceso invitado o elimina ese actor de la entrega.

El panel actual permite cargar un lote de datos de demostración, asignar responsables, cambiar roles y moderar reseñas. No equivale a un editor general de todos los campos del catálogo.

Las contraseñas no se almacenan en `usuarios/{uid}`. Firebase Authentication administra las credenciales. Los detalles de colecciones y campos están en [`modelo_datos.md`](modelo_datos.md).
