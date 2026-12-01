# Arquitectura

Se aplicó MVVM. Cada capa solo conoce a la que tiene debajo. Se integró una capa de persistencia local con Room para gestión de favoritos y caché *offline-first*.

```
[FavoritosScreen] ──▶ [FavoritosViewModel] ──▶ [FavoritosRepository] ──┐
   (Vista)               (StateFlow/map)                                │
                                                                        ▼
[AnimalesScreen]  ──▶ [AnimalesViewModel]  ──▶ [AnimalesRepository] ───┼──▶ [AnimalesDatabase] (Room)
   (Vista)             (StateFlow/combine)            │                 │     ├── FavoritoDao
                                                      ├─▶ ExtinctApi    │     ├── AnimalCacheDao
                                                      └─▶ GeocodingApi  │     └── LugarCacheDao
                                                                        │
                                   Mapeadores ◀─────────────────────────┘
```

## Capas y archivos

| Capa | Archivo | Responsabilidad |
|---|---|---|
| Fuente remota | `data/remote/Dtos.kt` | DTO con la forma exacta de cada JSON (`AnimalesResponse`, `AnimalDto`, `LugaresResponse`, `LugarDto`) |
| Fuente remota | `data/remote/ApiServices.kt` | Una interfaz Retrofit por API (`@Path` en la API 1, `@Query` en la API 2) |
| Fuente remota | `data/remote/RetrofitClient.kt` | Singleton con un `OkHttpClient` compartido y un servicio por URL base |
| Fuente local | `data/local/FavoritoEntity.kt` | Fila de la tabla `favoritos` con datos del animal y lugar aplanados |
| Fuente local | `data/local/AnimalCacheEntity.kt` | Fila de la tabla `animales_cache` (copia de los 804 animales de la API) |
| Fuente local | `data/local/LugarCacheEntity.kt` | Fila de la tabla `lugares_cache` (lugares consultados en Open-Meteo) |
| Fuente local | `data/local/FavoritoDao.kt` | DAO de Room para consulta en `Flow` e inserción/eliminación de favoritos |
| Fuente local | `data/local/AnimalCacheDao.kt` | DAO de Room para almacenamiento y lectura de la caché de animales |
| Fuente local | `data/local/LugarCacheDao.kt` | DAO de Room para almacenamiento y búsqueda en la caché de lugares |
| Fuente local | `data/local/AnimalesDatabase.kt` | Singleton `RoomDatabase` (`animales.db`, v2) con migración `MIGRACION_1_2` |
| Repositorio | `data/AnimalesRepository.kt` | Fuente única de verdad. Maneja la caché local (*offline-first*), la consulta remota y traduce excepciones a `Resultado` |
| Repositorio | `data/FavoritosRepository.kt` | Acceso a favoritos almacenados en Room, expuestos mediante `Flow` |
| Application | `PracticaApplication.kt` | Implementa `ImageLoaderFactory` de Coil con `respectCacheHeaders(false)` para soporte de fotos offline |
| Mapper | `data/Mapeadores.kt` | Convierte DTOs ↔ `AnimalExtinto`, DTOs ↔ Entidades de Room y `FavoritoEntity` ↔ `AnimalExtinto` |
| Modelo | `model/AnimalExtinto.kt` | Modelo del dominio (`AnimalExtinto`, `Lugar`) que consume la Vista |
| Utilidad | `util/Resultado.kt` | `sealed class` con `Exito` y `Error` |
| ViewModel | `ui/AnimalesViewModel.kt` | `AndroidViewModel`. Une `_estadoApi` y el `Flow` de favoritos mediante `combine` en un `StateFlow` |
| ViewModel | `ui/FavoritosViewModel.kt` | `AndroidViewModel`. Transforma el `Flow` de `FavoritosRepository` mediante `map` en un `StateFlow` |
| Vista | `ui/AnimalesScreen.kt` | Buscador, indicador de estado y lista principal con botón de corazón |
| Vista | `ui/FavoritosScreen.kt` | Pantalla "Mis favoritos" con contador y lista obtenida desde Room |

## Mapper (`Mapeadores.kt`)

| Función | Transformación |
|---|---|
| `AnimalDto.lugarParaBuscar()` | Extrae el texto tras la última coma de `location` (`"…, United States"` → `"United States"`) |
| `LugarDto.aLugar()` | Formatea población y coordenadas; país con respaldo `country` → `countryCode` |
| `AnimalDto.aAnimalExtinto(lugarDto)` | Combina ambas APIs: nombres por defecto ante `null`, `imageSrc = "false"` → `null`, miniatura `220px` → `250px` |
| `AnimalDto.aEntidadCache()` | Convierte DTO de la API a `AnimalCacheEntity` para Room |
| `AnimalCacheEntity.aDto()` | Convierte `AnimalCacheEntity` de Room a `AnimalDto` |
| `LugarDto.aEntidadCache(consulta)` | Convierte DTO de Open-Meteo a `LugarCacheEntity` para Room |
| `LugarCacheEntity.aDto()` | Convierte `LugarCacheEntity` de Room a `LugarDto` |
| `AnimalExtinto.aEntidad()` | Convierte el modelo de dominio a `FavoritoEntity` aplanando los atributos del lugar |
| `FavoritoEntity.aAnimalExtinto()` | Reconstruye `AnimalExtinto` a partir de una fila de la tabla `favoritos` |

## Manejo de errores

| Fallo | Tratamiento |
|---|---|
| API 1 sin conexión (caché vacía) | `Resultado.Error` con mensaje → pantalla de error con botón "Reintentar" |
| API 1 sin conexión (caché poblada) | Se lee el catálogo completo desde `animales_cache` sin generar error de red |
| API 2 para un lugar no almacenado | `buscarLugar()` devuelve `null`; el animal se muestra con su `location` original |
| `CancellationException` | Se relanza: la cancelación de la corrutina no es un error |
| Imagen no disponible u offline no vista | `imagenUrl = null` → recuadro "Sin imagen"; imagen no descargada sin internet → espacio vacío (Coil solo muestra las ya vistas) |
