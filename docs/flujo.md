# Flujo de datos

## Carga inicial (5 animales al azar)

1. `AnimalesScreen` obtiene `AnimalesViewModel`; su bloque `init` llama a `cargar()`.
2. El estado pasa a `cargando = true` y la Vista muestra el indicador de progreso.
3. `viewModelScope.launch` llama a `AnimalesRepository.obtenerAnimales(5)`.
4. **API 1:** `GET animal/5` → `AnimalesResponse.data` (5 `AnimalDto`).
5. Para cada animal, `lugarParaBuscar()` obtiene el texto del lugar.
6. **API 2:** `GET search?name=<lugar>&count=1&language=es` → primer `LugarDto` o `null`.
7. `aAnimalExtinto(lugarDto)` combina ambos DTO en un `AnimalExtinto`.
8. El repositorio devuelve `Resultado.Exito(lista)`.
9. El ViewModel actualiza el estado (`cargando = false`, `animales = lista`).
10. `collectAsState()` detecta el cambio y Compose recompone la lista de tarjetas.

Total de peticiones: 1 (API 1) + 5 (API 2).

## Búsqueda

1. Cada tecla llama a `cambiarTexto()`, que actualiza `textoBusqueda` en el estado.
2. Al presionar "Buscar" (o la acción del teclado), `buscar()`:
   - con texto vacío, vuelve a `cargar()`;
   - con texto, llama a `AnimalesRepository.buscarAnimales(texto)`.
3. Si `todosLosAnimales` es `null`, se ejecuta `GET animal/804` una sola vez y la lista se guarda en memoria.
4. Se filtra en memoria por `commonName`, `binomialName` o `location` (sin distinguir mayúsculas).
5. Se toman hasta 10 coincidencias y, para cada una, se consulta la API 2 (pasos 5–7 de la carga inicial).
6. La Vista muestra los resultados o "No se encontraron animales para «texto»".

| Búsqueda | Peticiones |
|---|---|
| Primera | 1 (`animal/804`) + hasta 10 (API 2) |
| Siguientes | 0 (memoria) + hasta 10 (API 2) |

## Rotación de pantalla

La Activity se recrea, pero `AnimalesViewModel` se conserva: la Vista nueva recibe el mismo
`uiState` (lista y texto de búsqueda) y no se repiten peticiones.
