# Flujo de datos

## Carga inicial (5 animales al azar)

1. `AnimalesScreen` obtiene `AnimalesViewModel`; su bloque `init` llama a `cargar()`.
2. El estado pasa a `cargando = true` y la Vista muestra el indicador de progreso.
3. `viewModelScope.launch` llama a `AnimalesRepository.obtenerAnimales(5)`.
4. **Caché de animales:** `obtenerTodos()` consulta `animalCacheDao.contar()`.
   - Si la tabla `animales_cache` está vacía (primera ejecución), llama a **API 1** (`GET animal/804`), convierte los resultados con `aEntidadCache()` e inserta la totalidad en Room.
   - Lee todos los registros de `animales_cache` desde Room y los convierte a `AnimalDto`.
5. Se seleccionan 5 animales al azar (`shuffled().take(5)`).
6. Para cada animal, `buscarLugar()` consulta `lugarCacheDao.buscar(nombre)` en Room:
   - Si el lugar ya existía en caché, devuelve el registro transformado con `aDto()`.
   - Si no existía, realiza la petición a **API 2** (`GET search?name=<lugar>&count=1&language=es`), guarda el resultado en `lugares_cache` con `insertar()` y lo devuelve.
7. `aAnimalExtinto(lugarDto)` combina ambos DTO en un `AnimalExtinto`.
8. El repositorio devuelve `Resultado.Exito(lista)`.
9. `AnimalesViewModel` actualiza `_estadoApi` (`cargando = false`, `animales = lista`).
10. `combine` une `_estadoApi` con el `Flow` de claves de favoritos emitido por `FavoritosRepository.observarClaves()`.
11. `collectAsState()` detecta la actualización y Compose recompone la lista de tarjetas.

## Búsqueda

1. Cada tecla llama a `cambiarTexto()`, que actualiza `textoBusqueda` en el estado.
2. Al presionar "Buscar" (o la acción del teclado), `buscar()`:
   - con texto vacío, vuelve a `cargar()`;
   - con texto, llama a `AnimalesRepository.buscarAnimales(texto)`.
3. `obtenerTodos()` recupera la lista completa de animales desde la tabla `animales_cache` de Room.
4. Se filtra en memoria por `commonName`, `binomialName` o `location` (sin distinguir mayúsculas).
5. Se toman hasta 10 coincidencias (`take(10)`) y, para cada una, `buscarLugar()` consulta primero la caché de Room en `lugares_cache` antes de acudir a la red.
6. La Vista muestra los resultados o el mensaje "No se encontraron animales para «texto»".

| Operación | Comportamiento de Red / Persistencia |
|---|---|
| Primera ejecución (caché vacía) | 1 petición API 1 (`animal/804`) → se inserta en Room. Consultas a API 2 de lugares no en caché. |
| Ejecuciones posteriores | 0 peticiones API 1 (se lee de Room). Solo se consulta API 2 para lugares no almacenados en `lugares_cache`. |

## Marcar un favorito

1. El usuario presiona el botón de corazón en `TarjetaAnimal` (en `AnimalesScreen` o `FavoritosScreen`).
2. Se ejecuta la lambda `onFavoritoClick`, invocando `AnimalesViewModel.alternarFavorito(animal)` o `FavoritosViewModel.quitar(animal)`.
3. `AnimalesViewModel` verifica si `animal.nombreCientifico` pertenece a `favoritosClaves`:
   - Si ya es favorito, ejecuta `favoritosRepositorio.quitar(nombreCientifico)`, que ejecuta `DELETE` en la tabla `favoritos` a través de `FavoritoDao`.
   - Si no es favorito, ejecuta `favoritosRepositorio.agregar(animal)`, que convierte el modelo a `FavoritoEntity` y ejecuta `INSERT` en Room.
4. `FavoritoDao` emite automáticamente el cambio en la tabla a través de sus objetos `Flow` (`observarFavoritos()` y `observarClavesFavoritos()`).
5. En `AnimalesViewModel`, la función `combine` actualiza `uiState` con el nuevo conjunto de `favoritosClaves`. En `FavoritosViewModel`, el operador `map` actualiza la lista de `favoritos`.
6. Compose detecta el nuevo estado e interactúa recomponiendo la UI (el corazón cambia entre lleno/vacío o se actualiza la lista de la pantalla Favoritos).

## Uso sin internet

1. **Poblado inicial con conexión:** La primera vez que se inicia la app se requiere internet para descargar y guardar los 804 animales en `animales_cache`.
2. **Consultas sin conexión:** Al no haber red, `obtenerTodos()` y `buscarAnimales()` leen directamente de Room sin lanzar errores.
3. **Caché de imágenes:** `PracticaApplication` configura `ImageLoader` de Coil con `respectCacheHeaders(false)` para servir desde la memoria/disco del dispositivo las imágenes visualizadas previamente.
4. **Limitaciones offline:**
   - Si se requiere un lugar que no fue previamente guardado en `lugares_cache`, `buscarLugar()` captura la excepción de red y devuelve `null`, mostrando el lugar original sin coordenadas/país.
   - Las imágenes que nunca se descargaron no se muestran offline: queda el espacio vacío de la imagen (el recuadro "Sin imagen" solo aparece cuando la API no tiene foto)
   - Si la app se ejecuta por primera vez sin conexión (con `animales_cache` vacía), `obtenerTodos()` falla al intentar llamar a la API y el repositorio devuelve `Resultado.Error`, mostrando la pantalla de error con "Reintentar".

## Rotación de pantalla

La Activity se recrea, pero `AnimalesViewModel` y `FavoritosViewModel` se conservan: la Vista nueva recibe el mismo `uiState` proveniente del `StateFlow` y los datos en Room persisten sin requerir reconsultas.
