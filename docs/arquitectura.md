# Arquitectura

Se aplicó MVVM. Cada capa solo conoce a la que tiene debajo.

```
AnimalesScreen ──▶ AnimalesViewModel ──▶ AnimalesRepository ──┬──▶ ExtinctApiService ───▶ Extinct API
   (Vista)          (StateFlow)            │                  └──▶ GeocodingApiService ─▶ Open-Meteo
                                           └──▶ Mapeadores: AnimalDto + LugarDto ─▶ AnimalExtinto
```

## Capas y archivos

| Capa | Archivo | Responsabilidad |
|---|---|---|
| Fuente remota | `data/remote/Dtos.kt` | DTO con la forma exacta de cada JSON (`AnimalesResponse`, `AnimalDto`, `LugaresResponse`, `LugarDto`) |
| Fuente remota | `data/remote/ApiServices.kt` | Una interfaz Retrofit por API (`@Path` en la API 1, `@Query` en la API 2) |
| Fuente remota | `data/remote/RetrofitClient.kt` | Singleton con un `OkHttpClient` compartido y un servicio por URL base |
| Repositorio | `data/AnimalesRepository.kt` | Único acceso a las APIs. Realiza el cruce, la búsqueda y traduce excepciones a `Resultado` |
| Mapper | `data/Mapeadores.kt` | Convierte `AnimalDto` + `LugarDto` en `AnimalExtinto` |
| Modelo | `model/AnimalExtinto.kt` | Modelo del dominio (`AnimalExtinto`, `Lugar`) que consume la Vista |
| Utilidad | `util/Resultado.kt` | `sealed class` con `Exito` y `Error` |
| ViewModel | `ui/AnimalesViewModel.kt` | `AnimalesUiState` en `StateFlow`; acciones `cargar()`, `buscar()`, `cambiarTexto()` |
| Vista | `ui/AnimalesScreen.kt` | Buscador y lista. Dibuja el estado; no accede a la red |

## Mapper (`Mapeadores.kt`)

| Función | Transformación |
|---|---|
| `AnimalDto.lugarParaBuscar()` | Extrae el texto tras la última coma de `location` (`"…, United States"` → `"United States"`) |
| `LugarDto.aLugar()` | Formatea población y coordenadas; país con respaldo `country` → `countryCode` |
| `AnimalDto.aAnimalExtinto(lugarDto)` | Combina ambas APIs: nombres por defecto ante `null`, `imageSrc = "false"` → `null`, miniatura `220px` → `250px` |

La miniatura se normaliza a `250px` porque Wikimedia (origen de las imágenes) solo sirve tamaños
estándar de miniatura a clientes que no son navegadores.

## Manejo de errores

| Fallo | Tratamiento |
|---|---|
| API 1 (`IOException`, `HttpException`) | `Resultado.Error` con mensaje → pantalla de error con "Reintentar" |
| API 2 para un lugar | `buscarLugar()` devuelve `null`; el animal se muestra con su `location` original |
| `CancellationException` | Se relanza: la cancelación de la corrutina no es un error |
| Imagen no disponible | `imagenUrl = null` → recuadro "Sin imagen" |
