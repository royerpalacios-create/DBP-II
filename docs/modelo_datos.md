# Modelo de datos de Firestore

Este documento refleja los campos que la app lee y escribe en `develop` (`f00c61d`). La conversión entre Firestore y Kotlin está en [`MapeoFirestore.kt`](../app/src/main/java/com/altiplanogo/data/remote/MapeoFirestore.kt). Las reglas vigentes están en [`firestore.rules`](firestore.rules).

## Colecciones y documentos

| Ruta | ID del documento | Campos escritos o leídos por la app |
|---|---|---|
| `usuarios/{uid}` | UID de Firebase Authentication | `nombre: string`, `correo: string`, `rol: string` (`usuario`, `responsable` o `admin`), `creado: timestamp`. La contraseña la gestiona Firebase Authentication y no se guarda en Firestore. |
| `usuarios/{uid}/favoritos/{atractivoId}` | ID numérico del atractivo convertido a texto | `creado: timestamp`. La pertenencia a la subcolección representa el favorito; el identificador permite reconstruir el ID entero. |
| `atractivos/{id}` | ID numérico del atractivo convertido a texto | `id: number`, `nombre: string`, `categoria: string`, `descripcionCorta: string`, `descripcionCompleta: string`, `imagen: string`, `latitud: number`, `longitud: number`, `fuente: string`, `calificacion: number`, `altitud: number`, `duracion: string`, `galeria: string[]`, `comoLlegar: string`, `recomendaciones: string[]`, `publicado: boolean`. |
| `platos/{id}` | ID numérico del plato convertido a texto | `id: number`, `nombre: string`, `descripcion: string`, `imagen: string`. |
| `festividades/{id}` | ID numérico de la festividad convertido a texto | `id: number`, `nombre: string`, `fecha: string`, `lugar: string`, `descripcion: string`, `imagen: string`. |
| `negocios/{id}` | Identificador de negocio en texto | `nombre: string`, `tipo: string`, `descripcion: string`, `direccion: string`, `horario: string`, `telefono: string`, `latitud: number`, `longitud: number`, `responsableUid: string`, `esMuestra: boolean`, `publicado: boolean`. |
| `resenas/{lugarId}_{uid}` | ID compuesto por lugar y UID | `lugarId: string`, `uid: string`, `nombre: string`, `calificacion: number` entero de 1 a 5, `comentario: string`, `fecha: timestamp`. |
| `itinerarios/{id}` | ID generado por Firestore | `uid: string`, `nombre: string`, `fecha: string` con formato `AAAA-MM-DD`, `paradas: array` de mapas `{tipo, id, nombre}`, `actualizado: timestamp`. |

## Convenciones de valores

`atractivos.categoria` usa los nombres de `Categoria`: `LUGARES`, `CULTURA`, `GASTRONOMIA`, `NATURALEZA`, `AVENTURA` o `ARTESANIA`. `negocios.tipo` usa `RESTAURANTE`, `HOSPEDAJE`, `TRANSPORTE` o `SERVICIO`.

Los campos `imagen` y `galeria` contienen nombres de recursos locales, como `foto_uros_1`, no URLs ni bytes de imagen. Los archivos están en `app/src/main/res/drawable/`; [`RecursosImagen.kt`](../app/src/main/java/com/altiplanogo/data/remote/RecursosImagen.kt) convierte los nombres a recursos Android. Si el nombre no existe, la app muestra el placeholder.

El ID de una reseña tiene la forma `atractivo_8_{uid}` o `negocio_{id}_{uid}`. El valor de `lugarId` se construye con `Lugar.atractivo(id)` o `Lugar.negocio(id)`. Una persona tiene un documento de reseña por lugar.

`publicado` se escribe como `true` al cargar los datos de demostración. El mapeador descarta atractivos y negocios si el valor es `false`. Los documentos sin ese campo no se descartan por ese motivo.

## Lectura, escritura y datos de respaldo

Los catálogos se leen de Firestore en tiempo real. Los atractivos, platos y festividades parten de `DatosLocales`; el repositorio conserva esos datos si la colección remota está vacía o todavía no ha emitido información. Por eso, ver contenido en la app no demuestra por sí solo que ya se cargó en Firestore.

El panel de administración carga atractivos, platos, festividades y negocios de muestra mediante un lote. Los favoritos y los itinerarios son privados por usuario. El catálogo, los negocios y las reseñas admiten lectura pública en las reglas actuales. El detalle de permisos está en [`firestore.rules`](firestore.rules).

## Diferencia entre validación de reseñas en app y servidor

El formulario de la app exige una calificación de 1–5 y un comentario de 3–500 caracteres en [`ResenasViewModel.kt`](../app/src/main/java/com/altiplanogo/ui/resenas/ResenasViewModel.kt). Las reglas de `docs/firestore.rules` verifican el rango de calificación y un máximo de 500 caracteres, pero no exigen el mínimo de 3. La prueba de comentario vacío debe comprobar el rechazo en la interfaz. La regla del servidor debe endurecerse por separado para impedir que una escritura directa evada esa validación.
