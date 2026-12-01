# Persistencia local con Room

Se implementó persistencia en base de datos local SQLite utilizando la biblioteca **Room 2.8.5** con el procesador de anotaciones **KSP 2.3.5**. La base de datos se guarda en el archivo `animales.db` del dispositivo.

## Tablas de la base de datos

### 1. Tabla `favoritos` (`FavoritoEntity`)

Almacena los animales marcados explícitamente por el usuario. Posee los atributos del lugar aplanados en la misma tabla.

| Columna | Tipo SQLite | Nulo | Descripción / Clave |
|---|---|---|---|
| `nombreCientifico` | `TEXT` | No | Nombre binomial del animal (`PRIMARY KEY`) |
| `nombreComun` | `TEXT` | No | Nombre común del animal |
| `ultimoRegistro` | `TEXT` | No | Año o época del último registro |
| `descripcion` | `TEXT` | No | Descripción corta |
| `imagenUrl` | `TEXT` | Sí | URL de la imagen en Wikimedia |
| `lugarOriginal` | `TEXT` | No | Texto de ubicación original proveniente de la API |
| `lugarNombre` | `TEXT` | Sí | Nombre del lugar devuelto por Open-Meteo |
| `lugarPais` | `TEXT` | Sí | País en español |
| `lugarPoblacion` | `TEXT` | Sí | Población formateada |
| `lugarCoordenadas` | `TEXT` | Sí | Coordenadas latitud/longitud formateadas |
| `agregadoEn` | `INTEGER` | No | Marca de tiempo epoch (`ms`) para ordenamiento |

### 2. Tabla `animales_cache` (`AnimalCacheEntity`)

Copia local del catálogo completo de 804 animales de la Extinct API.

| Columna | Tipo SQLite | Nulo | Descripción / Clave |
|---|---|---|---|
| `nombreCientifico` | `TEXT` | No | Nombre binomial (`PRIMARY KEY`) |
| `nombreComun` | `TEXT` | Sí | Nombre común |
| `lugar` | `TEXT` | No | Texto de ubicación (`location`) |
| `wikiLink` | `TEXT` | Sí | Enlace a Wikipedia |
| `imagenSrc` | `TEXT` | No | URL de la imagen |
| `descripcion` | `TEXT` | Sí | Descripción corta |
| `ultimoRegistro` | `TEXT` | No | Último registro |

### 3. Tabla `lugares_cache` (`LugarCacheEntity`)

Caché de consultas geográficas realizadas a Open-Meteo.

| Columna | Tipo SQLite | Nulo | Descripción / Clave |
|---|---|---|---|
| `consulta` | `TEXT` | No | Texto original de consulta enviado (`PRIMARY KEY`) |
| `nombre` | `TEXT` | No | Nombre del lugar devuelto por la API |
| `latitud` | `REAL` | Sí | Latitud geográfica |
| `longitud` | `REAL` | Sí | Longitud geográfica |
| `poblacion` | `INTEGER` | Sí | Cantidad de habitantes |
| `pais` | `TEXT` | Sí | Nombre del país |
| `codigoPais` | `TEXT` | Sí | Código de país de 2 letras (ej. `"US"`) |

## Separación de la tabla `favoritos` y las cachés

- **Persistencia de usuario vs. Datos temporales:** La tabla `favoritos` contiene datos explícitos del usuario que no deben perderse al limpiar cachés de red.
- **Formato aplanado:** `favoritos` guarda la información del animal junto con los datos geográficos resueltos en una única fila (`lugarNombre`, `lugarPais`, etc.), asegurando que un favorito guardado pueda visualizarse completo en el futuro de forma offline sin depender de JOINs ni de la existencia previa en `lugares_cache`.
- **Independencia de ciclo de vida:** `animales_cache` y `lugares_cache` actúan como una réplica local de red que puede refrescarse o borrarse sin afectar las selecciones de favoritos del usuario.

## Migración de versión 1 a 2 (`MIGRACION_1_2`)

La versión inicial 1 de la base de datos contenía únicamente la tabla `favoritos`.

Al incrementar la versión a 2 (`version = 2`), se definió el objeto `MIGRACION_1_2`:

```kotlin
private val MIGRACION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `animales_cache` ...")
        db.execSQL("CREATE TABLE IF NOT EXISTS `lugares_cache` ...")
    }
}
```

La migración crea las dos tablas nuevas mediante `CREATE TABLE IF NOT EXISTS` sin modificar la tabla `favoritos` existente ni destruir sus datos previos.

### Elección de KSP sobre kapt

- **Incompatibilidad de kapt con AGP 9:** el proyecto usa AGP 9.5.3, que trae Kotlin integrado.
  El plugin `org.jetbrains.kotlin.kapt` que usa el manual del curso es incompatible con el Kotlin
  integrado, por lo que se usó KSP, que Room soporta.
- **Versión de KSP:** con la versión 2.2.10-2.0.2 la compilación falló con
  "Using kotlin.sourceSets DSL to add Kotlin sources is not allowed with built-in Kotlin".
  Se resolvió actualizando a KSP 2.3.5, sin desactivar la verificación en `gradle.properties`.

## Pruebas de persistencia realizadas

| Caso de Prueba | Procedimiento | Resultado Esperado | Estado |
|---|---|---|---|
| Persistencia al cerrar app | Marcar favorito, cerrar app totalmente desde multitarea y reabrir. | El animal permanece marcado con el corazón y aparece en "Mis favoritos". | Pasó |
| Migración v1 → v2 | Guardar favoritos en v1 y actualizar la app a la v2 con las tablas de caché. | La app inicia sin fallar y mantiene intactos los favoritos existentes. | Pasó |
| Buscador sin internet | Descargar datos la primera vez, activar modo avión y buscar animales. | La búsqueda muestra resultados desde `animales_cache` sin lanzar error de red. | Pasó |
| Primera ejecución offline | Limpiar datos de la app, activar modo avión e iniciar la app por primera vez. | Muestra pantalla de error con el mensaje de fallo de red y el botón "Reintentar". | Pasó |
